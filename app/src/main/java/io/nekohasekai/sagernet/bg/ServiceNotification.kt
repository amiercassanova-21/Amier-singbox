package io.nekohasekai.sagernet.bg

import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED
import android.os.Build
import android.text.format.Formatter
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import io.nekohasekai.sagernet.Action
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import libcore.Libcore
import io.nekohasekai.sagernet.aidl.SpeedDisplayData
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.app
import io.nekohasekai.sagernet.ktx.getColorAttr
import io.nekohasekai.sagernet.ktx.runOnMainDispatcher
import io.nekohasekai.sagernet.ui.SwitchActivity
import io.nekohasekai.sagernet.ui.theme.Appearance
import io.nekohasekai.sagernet.ui.theme.resolveNotificationColors
import io.nekohasekai.sagernet.utils.Theme
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * User can customize visibility of notification since Android 8.
 * The default visibility:
 *
 * Android 8.x: always visible due to system limitations
 * VPN:         always invisible because of VPN notification/icon
 * Other:       always visible
 *
 * See also: https://github.com/aosp-mirror/platform_frameworks_base/commit/070d142993403cc2c42eca808ff3fafcee220ac4
 */
class ServiceNotification(
    private val service: BaseService.Interface,
    title: String,
    channel: String,
    visible: Boolean = false,
) : BroadcastReceiver() {
    companion object {
        const val notificationId = 1
        val flags =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0

        fun genTitle(ent: ProxyEntity): String {
            val groupName = if (DataStore.showGroupInNotification) {
                runCatching { SagerDatabase.groupDao.getById(ent.groupId)?.displayName() }.getOrNull()
            } else {
                null
            }
            return if (groupName.isNullOrBlank()) ent.displayName() else "[$groupName] ${ent.displayName()}"
        }
    }

    var listenPostSpeed = true

    private var lastTexts: List<String?>? = null

    suspend fun postNotificationSpeedUpdate(stats: SpeedDisplayData) {
        val context = service as Context
        fun rate(bytes: Long) = context.getString(R.string.speed, Formatter.formatFileSize(context, bytes))
        val showSpeed = DataStore.amierNotifySpeed
        val speed = if (showSpeed) {
            context.getString(R.string.traffic, rate(stats.rxRateProxy), rate(stats.txRateProxy))
        } else {
            context.getString(R.string.amier_state_connected)
        }
        // Rincian proxy dan langsung hanya tampil saat notifikasinya dibentangkan.
        val detail = if (showSpeed && showDirectSpeed) {
            context.getString(
                R.string.speed_detail,
                rate(stats.rxRateProxy),
                rate(stats.txRateProxy),
                rate(stats.rxRateDirect),
                rate(stats.txRateDirect),
            )
        } else {
            null
        }
        val usage = if (DataStore.amierNotifyUsage) {
            context.getString(R.string.traffic, Formatter.formatFileSize(context, stats.rxTotal), Formatter.formatFileSize(context, stats.txTotal))
        } else {
            null
        }
        val texts = listOf(speed, detail, usage)
        if (lastTexts == texts) return
        lastTexts = texts
        useBuilder {
            it.setStyle(detail?.let { text -> NotificationCompat.BigTextStyle().bigText(text) })
            it.setContentText(speed)
            it.setSubText(usage)
        }
        update()
    }

    /** Jeda di WiFi: tidak ada akun yang dipakai, jadi tidak ada kecepatan & pemakaian untuk ditampilkan. */
    suspend fun postWifiPaused() {
        val context = service as Context
        useBuilder {
            it.setContentTitle(context.getString(R.string.amier_wifi_paused))
            it.setContentText(context.getString(R.string.amier_notify_wifi_paused))
        }
        update()
    }

    suspend fun postNotificationTitle(newTitle: String) {
        useBuilder {
            it.setContentTitle(newTitle)
        }
        update()
    }

    suspend fun postNotificationWakeLockStatus(acquired: Boolean) {
        updateActions()
        useBuilder {
            it.priority =
                if (acquired) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_LOW
        }
        update()
    }

    private val showDirectSpeed = DataStore.showDirectSpeed

    private val builder = NotificationCompat.Builder(service as Context, channel)
        // Amier: diperbarui tiap detik. Waktu tetap dan tanpa "colorized" supaya posisinya tidak naik turun:
        // Android mengurutkan menurut waktu, dan yang berwarna satu bagian dengan notifikasi kecepatan aplikasi lain.
        .setWhen(System.currentTimeMillis())
        .setShowWhen(false)
        .setTicker(service.getString(R.string.forward_success))
        .setContentTitle(title)
        .setOnlyAlertOnce(true)
        .setContentIntent(SagerNet.configureIntent(service))
        .setSmallIcon(R.drawable.ic_service_active)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setPriority(if (visible) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_MIN)

    private val buildLock = Mutex()

    private suspend fun useBuilder(f: (NotificationCompat.Builder) -> Unit) {
        buildLock.withLock {
            f(builder)
        }
    }

    init {
        val context = service as Context

        Theme.apply(app)
        Theme.apply(context)
        val themeBgColor = DataStore.notificationBgColor.takeIf { it != 0 }
            ?: runCatching { resolveNotificationColors(context, Appearance.settings.value).first }.getOrNull()
            ?: context.getColorAttr(R.attr.colorPrimary)
        builder.setColor(themeBgColor)

        ContextCompat.registerReceiver(
            context,
            this,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Action.THEME_CHANGED)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        runOnMainDispatcher {
            updateActions()
            show()
        }
    }

    private suspend fun updateActions() {
        service as Context
        useBuilder {
            it.clearActions()

            val closeAction = NotificationCompat.Action.Builder(
                0,
                service.getText(R.string.stop),
                PendingIntent.getBroadcast(
                    service,
                    0,
                    Intent(Action.CLOSE).setPackage(service.packageName),
                    flags,
                ),
            ).setShowsUserInterface(false).build()
            it.addAction(closeAction)

            val switchAction = NotificationCompat.Action.Builder(
                0,
                service.getString(R.string.action_switch),
                PendingIntent.getActivity(
                    service,
                    0,
                    Intent(service, SwitchActivity::class.java),
                    flags,
                ),
            ).setShowsUserInterface(false).build()
            it.addAction(switchAction)

            val resetUpstreamAction = NotificationCompat.Action.Builder(
                0,
                service.getString(R.string.reset_connections),
                PendingIntent.getBroadcast(
                    service,
                    0,
                    Intent(Action.RESET_UPSTREAM_CONNECTIONS),
                    flags,
                ),
            ).setShowsUserInterface(false).build()
            it.addAction(resetUpstreamAction)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Action.THEME_CHANGED -> {
                val newColor = intent.getIntExtra(Action.EXTRA_NOTIFICATION_COLOR, 0)
                    .takeIf { it != 0 }
                    ?: DataStore.notificationBgColor.takeIf { it != 0 }
                    ?: return
                runOnMainDispatcher {
                    useBuilder {
                        it.setColor(newColor)
                    }
                    update()
                }
            }

            else -> {
                if (service.data.state == BaseService.State.Connected) {
                    listenPostSpeed = intent.action == Intent.ACTION_SCREEN_ON
                    if (listenPostSpeed) Libcore.testPingNow()
                }
            }
        }
    }

    private suspend fun show() = useBuilder {
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                (service as Service).startForeground(
                    notificationId,
                    it.build(),
                    // Amier: systemExempted hanya untuk aplikasi yang sudah diberi izin VPN; mode proxy/root tidak memintanya.
                    if (service is VpnService) FOREGROUND_SERVICE_TYPE_SYSTEM_EXEMPTED else FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                (service as Service).startForeground(notificationId, it.build())
            }
        } catch (e: Exception) {
            Toast.makeText(
                SagerNet.application,
                "startForeground: $e",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    private suspend fun update() = useBuilder {
        NotificationManagerCompat.from(service as Service).notify(notificationId, it.build())
    }

    fun destroy() {
        listenPostSpeed = false
        ServiceCompat.stopForeground(service as Service, ServiceCompat.STOP_FOREGROUND_REMOVE)
        service.unregisterReceiver(this)
    }
}
