package io.nekohasekai.sagernet.bg

import org.json.JSONObject
import kotlinx.coroutines.delay
import io.nekohasekai.sagernet.ktx.runOnMainDispatcher
import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.*
import android.widget.Toast
import androidx.core.content.ContextCompat
import io.nekohasekai.sagernet.Action
import io.nekohasekai.sagernet.BootReceiver
import io.nekohasekai.sagernet.LocalNetworkPermission
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.aidl.ILogCallback
import io.nekohasekai.sagernet.aidl.ISagerNetService
import io.nekohasekai.sagernet.aidl.ISagerNetServiceCallback
import io.nekohasekai.sagernet.aidl.SpeedTestData
import io.nekohasekai.sagernet.bg.proto.ProxyInstance
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.*
import io.nekohasekai.sagernet.plugin.PluginManager
import io.nekohasekai.sagernet.utils.network.DefaultNetworkListener
import io.nekohasekai.sagernet.utils.network.NetworkInterfacesPolicy
import io.nekohasekai.sagernet.utils.network.NetworkSharingPolicy
import io.nekohasekai.sagernet.utils.network.NetworkSharingPreferences
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import libcore.Libcore
import libcore.LogBatch
import libcore.LogStreamListener
import libcore.LogStreamSubscription
import libcore.SpeedTestListener
import libcore.SpeedTestSession
import libcore.SpeedTestStatus
import moe.matsuri.nb4a.Protocols
import moe.matsuri.nb4a.proxy.config.ConfigBean
import moe.matsuri.nb4a.utils.Util

private var amierWifiJob: kotlinx.coroutines.Job? = null

class BaseService {

    enum class State(
        val canStop: Boolean = false,
        val started: Boolean = false,
        val connected: Boolean = false,
    ) {
        /**
         * Idle state is only used by UI and will never be returned by BaseService.
         */
        Idle,
        Connecting(true, true, false),
        Connected(true, true, true),
        Stopping,
        Stopped,
    }

    interface ExpectedException

    class Data internal constructor(private val service: Interface) {
        var state = State.Stopped
        var proxy: ProxyInstance? = null
        var notification: ServiceNotification? = null

        @Volatile
        var connectedSince = 0L

        val receiver = broadcastReceiver { ctx, intent ->
            when (intent.action) {
                Intent.ACTION_SHUTDOWN -> service.persistStats()

                Action.RELOAD -> service.reload(intent.getBooleanExtra(Action.EXTRA_FULL_RELOAD, false))

                // Action.SWITCH_WAKE_LOCK -> runOnDefaultDispatcher { service.switchWakeLock() }
                PowerManager.ACTION_DEVICE_IDLE_MODE_CHANGED -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (SagerNet.power.isDeviceIdleMode) {
                            proxy?.box?.sleep()
                        } else {
                            proxy?.box?.wake()
                            if (DataStore.wakeResetConnections) {
                                Libcore.resetAllConnections(true)
                            }
                        }
                    }
                }

                Action.RESET_UPSTREAM_CONNECTIONS -> runOnDefaultDispatcher {
                    Libcore.resetAllConnections(true)
                    runOnMainDispatcher {
                        Util.collapseStatusBar(ctx)
                        Toast.makeText(ctx, R.string.amier_connections_reset, Toast.LENGTH_SHORT)
                            .show()
                    }
                }

                else -> service.stopRunner()
            }
        }
        var closeReceiverRegistered = false

        val binder = Binder(this)
        var connectingJob: Job? = null

        internal fun restartService() = service.stopRunner(restart = true)

        fun changeState(s: State, msg: String? = null) {
            if (state == s && msg == null) return
            connectedSince = if (s == State.Connected) SystemClock.elapsedRealtime() else 0L
            state = s
            DataStore.serviceState = s
            binder.stateChanged(s, msg)
            io.nekohasekai.sagernet.amier.widget.AmierWidget.refresh(io.nekohasekai.sagernet.SagerNet.application)
        }
    }

    class Binder(private var data: Data? = null) :
        ISagerNetService.Stub(),
        CoroutineScope,
        AutoCloseable {
        private val callbacks = object : RemoteCallbackList<ISagerNetServiceCallback>() {
            override fun onCallbackDied(callback: ISagerNetServiceCallback?, cookie: Any?) {
                super.onCallbackDied(callback, cookie)
                callback?.let { callbackIdMap.remove(it.asBinder()) }
            }
        }

        /** Layar yang tersambung → jenisnya. Kuncinya binder: objek callback selalu baru tiap panggilan. */
        val callbackIdMap = ConcurrentHashMap<IBinder, Int>()

        override val coroutineContext = Dispatchers.Main.immediate + Job()

        override fun getState(): Int = (data?.state ?: State.Idle).ordinal
        override fun getProfileName(): String = data?.proxy?.displayProfileName ?: "Idle"

        override fun registerCallback(cb: ISagerNetServiceCallback, id: Int) {
            if (id == SagerConnection.CONNECTION_ID_RESTART_BG) {
                Runtime.getRuntime().exit(0)
                return
            }
            if (!callbackIdMap.containsKey(cb.asBinder())) {
                callbacks.register(cb)
            }
            callbackIdMap[cb.asBinder()] = id
        }

        private val broadcastMutex = Mutex()

        suspend fun broadcast(work: (ISagerNetServiceCallback) -> Unit) {
            broadcastMutex.withLock {
                val count = callbacks.beginBroadcast()
                try {
                    repeat(count) {
                        try {
                            work(callbacks.getBroadcastItem(it))
                        } catch (_: RemoteException) {
                        } catch (_: Exception) {
                        }
                    }
                } finally {
                    callbacks.finishBroadcast()
                }
            }
        }

        override fun unregisterCallback(cb: ISagerNetServiceCallback) {
            callbackIdMap.remove(cb.asBinder())
            callbacks.unregister(cb)
        }

        override fun resetTraffic(profileIds: LongArray) {
            launch(Dispatchers.Default) {
                data?.proxy?.looper?.resetTraffic(profileIds)
            }
        }

        override fun getConnectedSince(): Long = data?.connectedSince ?: 0L

        override fun isWifiPaused(): Boolean = data?.takeIf { it.state == State.Connected }
            ?.proxy?.takeIf { it.isInitialized() }?.config?.wifiPaused == true

        override fun recordPings(profileIds: LongArray, pings: IntArray) {
            profileIds.forEachIndexed { i, id -> Libcore.recordPing(id.toString(), pings[i]) }
        }

        private fun activeBox() = data?.proxy?.takeIf { it.isInitialized() }?.box

        override fun connectionCount(): Int = activeBox()?.connectionCount() ?: 0

        /** Daftar dari inti ditambah nama akun tiap outbound ("names"), karena layar hanya tahu akun, bukan tag. */
        override fun connections(closed: Boolean): String {
            val list = activeBox()?.connections(closed).orEmpty()
            val proxy = data?.proxy
            if (list.isEmpty() || proxy == null) return ""
            val names = JSONObject()
            SagerDatabase.proxyDao.getEntities(proxy.config.profileTagMap.keys.take(900)).forEach {
                names.put(proxy.config.profileTagMap[it.id].orEmpty(), it.displayName())
            }
            return "{\"names\":$names," + list.substring(1)
        }

        override fun closeConnections(ids: String) {
            activeBox()?.closeConnections(ids)
        }

        override fun urlTest(): Int {
            if (data?.proxy?.box == null) {
                error("core not started")
            }
            try {
                return Libcore.urlTestWithMode(
                    data!!.proxy!!.box,
                    DataStore.connectionTestURL,
                    DataStore.connectionTestTimeout,
                    DataStore.connectionTestUnifiedDelay || DataStore.connectionTestIgnoreHandshakeTime,
                )
            } catch (e: Exception) {
                error(Protocols.genFriendlyMsg(e.readableMessage))
            }
        }

        override fun detectIP(): String {
            val box = data?.proxy?.box ?: return ""
            return runCatching {
                Libcore.detectIP(box, DataStore.ipTestServers, DataStore.connectionTestTimeout) ?: ""
            }.getOrDefault("")
        }

        override fun isChosenDnsBlocked(): Boolean {
            if (!isWifiPaused()) return false
            val box = data?.proxy?.box ?: return false
            return runCatching { !box.dnsAnswers("dns-remote") && box.dnsAnswers("dns-direct") }.getOrDefault(false)
        }

        private val logCallbacks = RemoteCallbackList<ILogCallback>()
        private val logLock = Any()
        private var logSubscription: LogStreamSubscription? = null

        private fun dispatchLogs(reset: Boolean, batch: LogBatch?) {
            val count = batch?.len() ?: 0
            val levels = IntArray(count) { i -> batch!!.level(i) }
            val messages = Array(count) { i -> batch!!.message(i) }
            val n = logCallbacks.beginBroadcast()
            try {
                for (i in 0 until n) {
                    try {
                        logCallbacks.getBroadcastItem(i).onLogs(reset, levels, messages)
                    } catch (_: RemoteException) {
                    }
                }
            } finally {
                logCallbacks.finishBroadcast()
            }
        }

        override fun registerLogCallback(cb: ILogCallback) {
            synchronized(logLock) {
                logCallbacks.register(cb)
                if (logSubscription == null) {
                    Libcore.setLogMaxLines(DataStore.logMaxLine.coerceIn(64, 50000))
                    logSubscription = Libcore.subscribeLogs(object : LogStreamListener {
                        override fun onLogs(reset: Boolean, batch: LogBatch?) {
                            dispatchLogs(reset, batch)
                        }
                    })
                } else {
                    val saved = Libcore.savedLogs()
                    val count = saved?.len() ?: 0
                    val levels = IntArray(count) { i -> saved!!.level(i) }
                    val messages = Array(count) { i -> saved!!.message(i) }
                    try {
                        cb.onLogs(true, levels, messages)
                    } catch (_: RemoteException) {
                    }
                }
            }
        }

        override fun unregisterLogCallback(cb: ILogCallback) {
            synchronized(logLock) {
                logCallbacks.unregister(cb)
                if (logCallbacks.registeredCallbackCount == 0) {
                    logSubscription?.close()
                    logSubscription = null
                }
            }
        }

        override fun clearLogs() {
            Libcore.nekoLogClear()
        }

        private val speedTestMutex = Mutex()
        private var speedTestSession: SpeedTestSession? = null

        @Volatile
        private var latestSpeedTestStatus = SpeedTestData()

        override fun startSpeedTest(
            runId: Long,
            durationMillis: Int,
            connections: Int,
            serverMode: Int,
            serverValue: String?,
            finalResult: Int,
        ) {
            launch(Dispatchers.IO) {
                val startedSession = speedTestMutex.withLock {
                    speedTestSession?.close()
                    speedTestSession = null
                    val currentData = data
                    val activeBox = if (currentData?.state == State.Connected) {
                        currentData.proxy?.takeIf { it.isInitialized() }?.box
                    } else {
                        null
                    }
                    val listener = object : SpeedTestListener {
                        override fun update(status: SpeedTestStatus) {
                            publishSpeedTestStatus(status.toSpeedTestData())
                        }
                    }
                    val session = try {
                        Libcore.newSpeedTestSession(
                            activeBox,
                            runId,
                            durationMillis,
                            connections,
                            serverMode,
                            serverValue.orEmpty(),
                            finalResult,
                            listener,
                        )
                    } catch (e: Exception) {
                        publishSpeedTestStatus(
                            SpeedTestData(
                                runId = runId,
                                phase = SpeedTestData.PHASE_ERROR,
                                errorCode = "invalid_configuration",
                                errorMessage = e.readableMessage,
                            ),
                        )
                        return@withLock null
                    }
                    speedTestSession = session
                    latestSpeedTestStatus = SpeedTestData(
                        runId = runId,
                        phase = SpeedTestData.PHASE_FINDING_SERVER,
                        usingProxy = activeBox != null,
                    )
                    session
                } ?: return@launch
                startedSession.start()
            }
        }

        override fun stopSpeedTest(runId: Long) {
            launch(Dispatchers.IO) {
                stopSpeedTestAndWait(runId)
            }
        }

        override fun speedTestStatus(): SpeedTestData = latestSpeedTestStatus

        suspend fun stopSpeedTestAndWait(runId: Long? = null) {
            speedTestMutex.withLock {
                val session = speedTestSession ?: return@withLock
                if (runId != null && latestSpeedTestStatus.runId != runId) return@withLock
                session.close()
                speedTestSession = null
            }
        }

        private fun publishSpeedTestStatus(status: SpeedTestData) {
            latestSpeedTestStatus = status
            launch {
                broadcast { callback ->
                    callback.cbSpeedTestUpdate(status)
                }
            }
        }

        private fun SpeedTestStatus.toSpeedTestData() = SpeedTestData(
            runId = runID,
            phase = phase,
            progress = progress,
            downloadRate = downloadRate,
            uploadRate = uploadRate,
            downloadedBytes = downloadedBytes,
            uploadedBytes = uploadedBytes,
            latencyMilliseconds = latencyMilliseconds,
            serverName = serverName,
            serverCountry = serverCountry,
            usingProxy = usingProxy,
            errorCode = errorCode,
            errorMessage = errorMessage,
        )

        override fun activeProxyListeners(): String {
            val current = data ?: return "[]"
            if (current.state != State.Connected) return "[]"
            val proxy = current.proxy?.takeIf { it.isInitialized() } ?: return "[]"
            val listeners = runCatching {
                NetworkInterfacesPolicy.listenersFromConfig(proxy.config.config)
            }.getOrDefault(emptyList())
            if (current.state != State.Connected || current.proxy !== proxy) return "[]"
            return NetworkInterfacesPolicy.listenersJson(listeners)
        }

        override fun isNetworkSharingConfigurable(): Boolean {
            val proxy = data?.proxy ?: return false
            return (proxy.profile.requireBean() as? ConfigBean)?.type != 0
        }

        override fun setNetworkSharingEnabled(enabled: Boolean): Boolean = runBlocking(Dispatchers.Main.immediate) {
            val current = data ?: return@runBlocking false
            if (current.state != State.Connected || !isNetworkSharingConfigurable()) return@runBlocking false
            val context = SagerNet.application
            val granted = ContextCompat.checkSelfPermission(
                context,
                LocalNetworkPermission.NAME,
            ) == PackageManager.PERMISSION_GRANTED
            if (NetworkSharingPolicy.permissionRequired(enabled, Build.VERSION.SDK_INT, granted)) {
                return@runBlocking false
            }
            NetworkSharingPreferences.save(enabled)
            current.restartService()
            true
        }

        fun stateChanged(s: State, msg: String?) = launch {
            val profileName = profileName
            broadcast { it.stateChanged(s.ordinal, profileName, msg) }
        }

        fun missingPlugin(pluginName: String) = launch {
            val profileName = profileName
            broadcast { it.missingPlugin(profileName, pluginName) }
        }

        override fun close() {
            synchronized(logLock) {
                runCatching { logSubscription?.close() }
                logSubscription = null
                logCallbacks.kill()
            }
            runCatching { speedTestSession?.close() }
            speedTestSession = null
            callbacks.kill()
            cancel()
            data = null
        }
    }

    interface Interface {
        val data: Data
        val tag: String
        fun createNotification(profileName: String): ServiceNotification

        fun onBind(intent: Intent): IBinder? = if (intent.action == Action.SERVICE) data.binder else null

        /** [full]: konfigurasi berubah, jadi pindah akun di grup selector saja tidak cukup. */
        fun reload(full: Boolean = false) {
            if (DataStore.selectedProxy == 0L) {
                stopRunner(false, (this as Context).getString(R.string.profile_empty))
            }
            if (!full && canReloadSelector()) {
                val ent = SagerDatabase.proxyDao.getById(DataStore.selectedProxy)
                val tag = data.proxy!!.config.profileTagMap[ent?.id] ?: ""
                if (tag.isNotBlank() && ent != null) {
                    // select from GUI
                    data.proxy!!.box.selectOutbound(tag)
                    // or select from webui
                    // => selector_OnProxySelected
                }
                return
            }
            val s = data.state
            when {
                s == State.Stopped -> startRunner()
                s.canStop -> stopRunner(true)
                else -> Logs.w("Illegal state $s when invoking use")
            }
        }

        fun canReloadSelector(): Boolean {
            if ((data.proxy?.config?.selectorGroupId ?: -1L) < 0) return false
            val ent = SagerDatabase.proxyDao.getById(DataStore.selectedProxy) ?: return false
            val tmpBox = ProxyInstance(ent)
            // Config yang tidak bisa disusun dilaporkan oleh mulai ulang biasa.
            runCatching { tmpBox.buildConfigTmp() }.onFailure { return false }
            if (tmpBox.lastSelectorGroupId == data.proxy?.lastSelectorGroupId) {
                return true
            }
            return false
        }

        suspend fun startProcesses() {
            withContext(Dispatchers.IO) {
                data.proxy!!.launch()
            }
        }

        fun startRunner() {
            this as Context
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(Intent(this, javaClass))
            } else {
                startService(Intent(this, javaClass))
            }
        }

        fun killProcesses() {
            data.proxy?.close()
            wakeLock?.apply {
                release()
                wakeLock = null
            }
            runOnDefaultDispatcher {
                DefaultNetworkListener.stop(this)
            }
        }

        fun stopRunner(restart: Boolean = false, msg: String? = null) {
            DataStore.baseService = null
            DataStore.vpnService = null
            DataStore.mixedInboundAuthed = false

            if (data.state == State.Stopping) return
            data.notification?.destroy()
            data.notification = null
            this as Service

            data.changeState(State.Stopping)

            runOnMainDispatcher {
                data.connectingJob?.cancelAndJoin() // ensure stop connecting first
                // we use a coroutineScope here to allow clean-up in parallel
                coroutineScope {
                    data.binder.stopSpeedTestAndWait()
                    killProcesses()
                    val data = data
                    if (data.closeReceiverRegistered) {
                        unregisterReceiver(data.receiver)
                        data.closeReceiverRegistered = false
                    }
                    data.proxy = null
                }

                // change the state
                data.changeState(State.Stopped, msg)
                // stop the service if nothing has bound to it
                if (restart) {
                    startRunner()
                } else {
                    stopSelf()
                }
            }
        }

        fun persistStats() {
            // TODO NEW save app stats?
        }

        // networks
        var upstreamInterfaceName: String?

        /**
         * Amier Jeda di WiFi: tunggu sebentar (hindari bolak-balik), baca ulang jaringan, lalu mulai ulang
         * VPN di thread utama bila jenis jaringannya berbeda dengan config yang sedang berjalan.
         */
        fun amierCheckWifiPause() {
            if (!DataStore.amierWifiPause) return
            // Kabar jaringan datang terus-menerus; menunda ulang tiap kali bisa membuat jeda tidak pernah mulai.
            if (amierWifiJob?.isActive == true) return
            amierWifiJob = runOnMainDispatcher {
                delay(1_000)
                val w = io.nekohasekai.sagernet.amier.settings.WifiPause
                val now = w.wifiState(SagerNet.underlyingNetwork)
                if (data.state == State.Connected && w.shouldRestart(DataStore.amierWifiPause, w.builtForWifi, now)) {
                    Logs.d("Jeda WiFi: jaringan berubah (wifi=$now), memulai ulang VPN")
                    w.builtForWifi = now
                    data.restartService()
                }
            }
        }

        suspend fun preInit() {
            DefaultNetworkListener.start(this) {
                SagerNet.connectivity.getLinkProperties(it)?.also { link ->
                    SagerNet.underlyingNetwork = it
                    DataStore.vpnService?.updateUnderlyingNetwork()
                    // Amier: Jeda di WiFi — bangun ulang config saat pindah WiFi <-> data seluler.
                    amierCheckWifiPause()
                    //
                    val oldName = upstreamInterfaceName
                    if (oldName != link.interfaceName) {
                        upstreamInterfaceName = link.interfaceName
                    }
                    if (oldName != null && upstreamInterfaceName != null && oldName != upstreamInterfaceName) {
                        Logs.d("Network changed: $oldName -> $upstreamInterfaceName")
                        if (DataStore.networkChangeResetConnections) {
                            Libcore.resetAllConnections(true)
                        }
                    }
                }
            }
        }

        var wakeLock: PowerManager.WakeLock?
        fun acquireWakeLock()

        suspend fun lateInit() {
            wakeLock?.apply {
                release()
                wakeLock = null
            }

            if (DataStore.acquireWakeLock) {
                acquireWakeLock()
                data.notification?.postNotificationWakeLockStatus(true)
            } else {
                data.notification?.postNotificationWakeLockStatus(false)
            }
        }

        fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
            DataStore.baseService = this

            val data = data
            if (data.state != State.Stopped) return Service.START_NOT_STICKY
            val profile = SagerDatabase.proxyDao.getById(DataStore.selectedProxy)
            this as Context
            if (profile == null) { // gracefully shutdown: https://stackoverflow.com/q/47337857/2245107
                data.notification = createNotification("")
                stopRunner(false, getString(R.string.profile_empty))
                return Service.START_NOT_STICKY
            }

            val proxy = ProxyInstance(profile, this)
            data.proxy = proxy
            BootReceiver.enabled = DataStore.persistAcrossReboot
            if (!data.closeReceiverRegistered) {
                val filter = IntentFilter().apply {
                    addAction(Action.RELOAD)
                    addAction(Intent.ACTION_SHUTDOWN)
                    addAction(Action.CLOSE)
                    // addAction(Action.SWITCH_WAKE_LOCK)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        addAction(PowerManager.ACTION_DEVICE_IDLE_MODE_CHANGED)
                    }
                    addAction(Action.RESET_UPSTREAM_CONNECTIONS)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    registerReceiver(
                        data.receiver,
                        filter,
                        "$packageName.SERVICE",
                        null,
                        Context.RECEIVER_EXPORTED,
                    )
                } else {
                    registerReceiver(
                        data.receiver,
                        filter,
                        "$packageName.SERVICE",
                        null,
                    )
                }
                data.closeReceiverRegistered = true
            }

            data.changeState(State.Connecting)
            data.connectingJob = runOnMainDispatcher {
                try {
                    data.notification = createNotification(ServiceNotification.genTitle(profile))

                    Executable.killAll() // clean up old processes
                    preInit()
                    proxy.init()
                    DataStore.currentProfile = profile.id

                    proxy.processes = GuardedProcessPool {
                        Logs.w(it)
                        stopRunner(false, it.readableMessage)
                    }

                    startProcesses()
                    data.changeState(State.Connected)
                    // Amier: jaringan bisa berubah saat menyambung — cek ulang.
                    amierCheckWifiPause()

                    lateInit()
                    if (proxy.config.wifiPaused) data.notification?.postWifiPaused()
                } catch (_: CancellationException) { // if the job was cancelled, it is canceller's responsibility to call stopRunner
                } catch (_: UnknownHostException) {
                    stopRunner(false, getString(R.string.invalid_server))
                } catch (e: PluginManager.PluginNotFoundException) {
                    Toast.makeText(this@Interface, e.readableMessage, Toast.LENGTH_SHORT).show()
                    Logs.w(e)
                    data.binder.missingPlugin(e.plugin)
                    stopRunner(false, null)
                } catch (exc: Throwable) {
                    if (exc.javaClass.name.endsWith("proxyerror")) {
                        // error from golang
                        Logs.w(exc.readableMessage)
                    } else {
                        Logs.w(exc)
                    }
                    stopRunner(
                        false,
                        "${getString(R.string.service_failed)}: ${exc.readableMessage}",
                    )
                } finally {
                    data.connectingJob = null
                }
            }
            return Service.START_NOT_STICKY
        }
    }
}
