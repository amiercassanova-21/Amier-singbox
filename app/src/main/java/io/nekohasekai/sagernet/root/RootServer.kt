package io.nekohasekai.sagernet.root

import android.content.Intent
import android.os.IBinder
import android.os.RemoteException
import android.util.Log
import com.topjohnwu.superuser.ipc.RootService
import java.io.IOException
import libcore.AutoRedirectHandler
import libcore.AutoRedirectSession
import libcore.Libcore

class RootServer : RootService() {

    private val autoRedirectSessions = mutableSetOf<AutoRedirectSessionBinder>()
    private var destroyed = false

    // libsu exits the process right after onDestroy, so a session whose Start
    // is still running when the client dies must be registered before onDestroy
    // sweeps the set.
    private val autoRedirectLifecycle = Any()

    private val binder = object : IRootService.Stub() {
        override fun destroy() {
            stopSelf()
        }

        // Binder only marshals a handful of exception types; a Go error or a
        // RemoteException escaping here reaches the app as a bare failure
        // without the message, so everything is converted to IllegalStateException.
        override fun startAutoRedirect(
            options: ByteArray?,
            handler: IAutoRedirectHandler?,
        ): IAutoRedirectSession = try {
            requireNotNull(options)
            val autoRedirectHandler = requireNotNull(handler)
            synchronized(autoRedirectLifecycle) {
                if (destroyed) throw IllegalStateException("root service destroyed")
                startAutoRedirectLocked(options, autoRedirectHandler)
            }
        } catch (e: Exception) {
            throw IllegalStateException(e.message ?: e.toString())
        }

        private fun startAutoRedirectLocked(
            options: ByteArray,
            handler: IAutoRedirectHandler,
        ): IAutoRedirectSession {
            val session = Libcore.newAutoRedirectService(
                options,
                object : AutoRedirectHandler {
                    override fun writeLog(level: Int, message: String?) {
                        try {
                            handler.writeLog(level, message)
                        } catch (_: RemoteException) {
                        }
                    }

                    override fun judgeFlowFileDescriptor(): Int = try {
                        val judgeFlow = handler.judgeFlow
                            ?: throw IOException("no judge flow socket")
                        judgeFlow.detachFd()
                    } catch (e: RemoteException) {
                        throw IOException(e)
                    }

                    override fun redirectListenerFileDescriptor(): Int = try {
                        val listener = handler.redirectListener
                            ?: throw IOException("no redirect listener")
                        listener.detachFd()
                    } catch (e: RemoteException) {
                        throw IOException(e)
                    }

                    override fun routeAddressSetFileDescriptor(): Int = try {
                        val addressSet = handler.routeAddressSet
                            ?: throw IOException("no route address set")
                        addressSet.detachFd()
                    } catch (e: RemoteException) {
                        throw IOException(e)
                    }
                },
            )
            val binder = AutoRedirectSessionBinder(session, handler.asBinder())
            synchronized(autoRedirectSessions) {
                autoRedirectSessions.add(binder)
            }
            try {
                handler.asBinder().linkToDeath(binder, 0)
            } catch (e: RemoteException) {
                binder.closeSession()
                throw e
            }
            return binder
        }
    }

    private inner class AutoRedirectSessionBinder(
        private val session: AutoRedirectSession,
        private val handlerBinder: IBinder,
    ) : IAutoRedirectSession.Stub(),
        IBinder.DeathRecipient {

        private var closed = false

        override fun binderDied() {
            Log.w(TAG, "auto-redirect handler died, closing session")
            closeSession()
        }

        override fun close() {
            try {
                closeSession()
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }
            try {
                handlerBinder.unlinkToDeath(this, 0)
            } catch (_: NoSuchElementException) {
            }
        }

        override fun updateRouteAddressSet() {
            try {
                session.updateRouteAddressSet()
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }
        }

        // libsu terminates the root process as soon as the last client dies,
        // so the Go-side cleanup must finish inside this call and onDestroy
        // must block on it.
        fun closeSession() {
            synchronized(this) {
                if (closed) return
                closed = true
                try {
                    session.close()
                } finally {
                    synchronized(autoRedirectSessions) {
                        autoRedirectSessions.remove(this)
                    }
                }
            }
        }
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onDestroy() {
        val autoRedirects = synchronized(autoRedirectLifecycle) {
            destroyed = true
            synchronized(autoRedirectSessions) {
                autoRedirectSessions.toList()
            }
        }
        for (session in autoRedirects) {
            try {
                session.closeSession()
            } catch (_: Exception) {
            }
        }
        super.onDestroy()
    }

    companion object {
        private const val TAG = "RootServer"
    }
}
