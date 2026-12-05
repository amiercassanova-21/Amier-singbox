package io.nekohasekai.sagernet.bg

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.os.PowerManager
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.root.RootProxyManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Foreground service for Root transparent proxy mode.
 */
class RootService :
    Service(),
    BaseService.Interface {
    override val data = BaseService.Data(this)
    override val tag: String get() = "SagerNetRootService"

    private val watchdogScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watchdogJob: Job? = null

    override fun createNotification(profileName: String): ServiceNotification = ServiceNotification(this, profileName, "service-proxy", true)

    override var wakeLock: PowerManager.WakeLock? = null
    override var upstreamInterfaceName: String? = null

    @SuppressLint("WakelockTimeout")
    override fun acquireWakeLock() {
        wakeLock = SagerNet.power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "sagernet:root")
            .apply { acquire() }
    }

    override suspend fun startProcesses() {
        super.startProcesses()
        val ok = withContext(Dispatchers.IO) {
            RootProxyManager.start(this@RootService)
        }
        if (!ok) {
            Logs.e("RootService: failed to install root routing rules")
            stopRunner(false, "Failed to start root mode (check root access and binary)")
            return
        }
        startWatchdog()
    }

    private fun startWatchdog() {
        watchdogJob?.cancel()
        watchdogJob = watchdogScope.launch {
            var failures = 0
            while (isActive) {
                delay(15_000L)
                if (data.state != BaseService.State.Connected) continue
                if (RootProxyManager.isHealthy(this@RootService)) {
                    failures = 0
                    continue
                }
                Logs.w("RootService: root tunnel unhealthy, attempting recovery (${failures + 1}/3)")
                val recovered = RootProxyManager.start(this@RootService)
                if (recovered) {
                    failures = 0
                    Logs.i("RootService: root tunnel recovered")
                } else {
                    failures++
                    if (failures >= 3) {
                        Logs.e("RootService: root tunnel recovery failed 3 times, stopping service")
                        stopRunner(false, "Root tunnel stopped unexpectedly")
                        break
                    }
                }
            }
        }
    }

    override fun killProcesses() {
        watchdogJob?.cancel()
        watchdogJob = null
        RootProxyManager.stop(this)
        super.killProcesses()
    }

    override fun onDestroy() {
        watchdogJob?.cancel()
        watchdogJob = null
        watchdogScope.cancel()
        RootProxyManager.stop(this)
        super.onDestroy()
    }

    override fun onBind(intent: Intent) = super.onBind(intent)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = super<BaseService.Interface>.onStartCommand(intent, flags, startId)
}
