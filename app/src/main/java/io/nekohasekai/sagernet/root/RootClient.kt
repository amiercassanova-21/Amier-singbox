package io.nekohasekai.sagernet.root

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import android.os.RemoteException
import androidx.core.content.ContextCompat
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.SagerNet
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

object RootClient {
    init {
        Shell.enableVerboseLogging = BuildConfig.DEBUG
        Shell.setDefaultBuilder(
            Shell.Builder.create()
                .setFlags(Shell.FLAG_MOUNT_MASTER)
                .setTimeout(10),
        )
    }

    private val _rootAvailable = MutableStateFlow<Boolean?>(null)
    val rootAvailable: StateFlow<Boolean?> = _rootAvailable

    private val _serviceConnected = MutableStateFlow(false)
    val serviceConnected: StateFlow<Boolean> = _serviceConnected

    private var service: IRootService? = null
    private var connection: ServiceConnection? = null
    private val connectionMutex = Mutex()

    suspend fun checkRootAvailable(): Boolean {
        Shell.getCachedShell()?.close()
        return suspendCancellableCoroutine { continuation ->
            Shell.getShell { shell ->
                val available = shell.isRoot
                _rootAvailable.value = available
                if (continuation.isActive) {
                    continuation.resume(available)
                }
            }
        }
    }

    suspend fun bindService(): IRootService = connectionMutex.withLock {
        service?.let { return it }

        if (Shell.isAppGrantedRoot() == false) {
            throw IOException("permission denied")
        }

        return withTimeout(15_000L) {
            withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { continuation ->
                    val conn = object : ServiceConnection {
                        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                            val svc = IRootService.Stub.asInterface(binder)
                            service = svc
                            connection = this
                            _serviceConnected.value = true
                            if (continuation.isActive) {
                                continuation.resume(svc)
                            }
                        }

                        override fun onServiceDisconnected(name: ComponentName?) {
                            service = null
                            connection = null
                            _serviceConnected.value = false
                        }
                    }

                    val app = SagerNet.application
                    val intent = Intent(app, RootServer::class.java)
                    val task = RootService.bindOrTask(
                        intent,
                        ContextCompat.getMainExecutor(app),
                        conn,
                    )

                    if (task == null) {
                        // Already connected, onServiceConnected will fire
                    } else {
                        Shell.EXECUTOR.execute {
                            try {
                                val shell = Shell.getShell()
                                if (shell.isRoot) {
                                    shell.execTask(task)
                                } else if (continuation.isActive) {
                                    continuation.resumeWithException(
                                        IOException("permission denied"),
                                    )
                                }
                            } catch (e: Exception) {
                                if (continuation.isActive) {
                                    continuation.resumeWithException(e)
                                }
                            }
                        }
                    }

                    continuation.invokeOnCancellation {
                        RootService.unbind(conn)
                    }
                }
            }
        }
    }

    fun unbindService() {
        connection?.let {
            RootService.unbind(it)
            connection = null
            service = null
            _serviceConnected.value = false
        }
    }

    suspend fun startAutoRedirect(
        options: ByteArray,
        handler: IAutoRedirectHandler,
    ): IAutoRedirectSession {
        val svc = bindService()
        try {
            return svc.startAutoRedirect(options, handler)
        } catch (e: RemoteException) {
            throw e.rethrowAsRuntime()
        }
    }

    private fun RemoteException.rethrowAsRuntime(): RuntimeException = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        rethrowFromSystemServer()
    } else {
        RuntimeException(this)
    }
}
