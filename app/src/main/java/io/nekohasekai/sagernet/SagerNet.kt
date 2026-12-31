package io.nekohasekai.sagernet

import android.annotation.SuppressLint
import android.app.*
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.PowerManager
import android.os.StrictMode
import android.os.UserManager
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.work.Configuration as WorkConfiguration
import go.Seq
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.ProxyService
import io.nekohasekai.sagernet.bg.SagerConnection
import io.nekohasekai.sagernet.bg.ServiceNotification
import io.nekohasekai.sagernet.bg.VpnService
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.isOss
import io.nekohasekai.sagernet.ktx.isPreview
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.MainActivity
import io.nekohasekai.sagernet.ui.onboarding.Onboarding
import io.nekohasekai.sagernet.ui.theme.Appearance
import io.nekohasekai.sagernet.utils.*
import io.nekohasekai.sagernet.utils.network.*
import java.io.File
import kotlinx.coroutines.DEBUG_PROPERTY_NAME
import kotlinx.coroutines.DEBUG_PROPERTY_VALUE_ON
import libcore.Libcore
import moe.matsuri.nb4a.NativeInterface
import moe.matsuri.nb4a.net.LocalResolverImpl
import moe.matsuri.nb4a.utils.JavaUtil
import moe.matsuri.nb4a.utils.removeOldDashboard

class SagerNet :
    Application(),
    WorkConfiguration.Provider {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)

        application = this
    }

    private val nativeInterface = NativeInterface()

    val externalAssets: File by lazy { getExternalFilesDir(null) ?: filesDir }
    val process: String = JavaUtil.getProcessName()
    private val isMainProcess = process == BuildConfig.APPLICATION_ID
    val isBgProcess = process.endsWith(":bg")

    override fun onCreate() {
        super.onCreate()

        Thread.setDefaultUncaughtExceptionHandler(CrashHandler)

        if (isMainProcess || isBgProcess) {
            externalAssets.mkdirs()
            Seq.setContext(this)
            Libcore.initCore(
                process,
                cacheDir.absolutePath + "/",
                filesDir.absolutePath + "/",
                externalAssets.absolutePath + "/",
                DataStore.logBufSize,
                true,
                BuildConfig.DEBUG,
                nativeInterface, nativeInterface, LocalResolverImpl,
            )

            runOnDefaultDispatcher {
                PackageCache.register()
                removeOldDashboard()
            }
        }

        if (isMainProcess) {
            clearStaleServiceIfNeeded()
            // Amier: harus sebelum migrateStablePing, yang membaca mode.
            runCatching {
                val stored = DataStore.configurationStore.getInt(Key.AMIER_SELECT_MODE)
                val hasAccounts = stored == null && SagerDatabase.groupDao.allGroups().any { SagerDatabase.proxyDao.countByGroup(it.id) > 0 }
                io.nekohasekai.sagernet.amier.proxy.firstMode(stored, hasAccounts)?.let { DataStore.amierSelectMode = it.ordinal }
            }
            // Amier: pengingat masa aktif subscription.
            runOnDefaultDispatcher { io.nekohasekai.sagernet.amier.usage.ExpiryReminder.check() }
            runOnDefaultDispatcher { io.nekohasekai.sagernet.amier.proxy.AmierAutoGroup.migrateStablePing() }
            // Amier: sekali saja — pengguna lama WebDAV tetap memakai folder MeowBox.
            runCatching {
                val store = DataStore.configurationStore
                val migrated = store.getBoolean("amierWebdavMigrated") ?: false
                io.nekohasekai.sagernet.amier.WebDavFolder.legacyFolder(store.getString(Key.WEBDAV_PATH), store.getString(Key.WEBDAV_SERVER), migrated)
                    ?.let { store.putString(Key.WEBDAV_PATH, it) }
                if (!migrated) store.putBoolean("amierWebdavMigrated", true)
            }
            Appearance.init(this)
            Onboarding.init(this)
            Theme.apply(this)
            Theme.applyNightTheme()
            AppLocale.apply()
            runOnDefaultDispatcher {
                DefaultNetworkListener.start(this) {
                    underlyingNetwork = it
                }

                updateNotificationChannels()
            }
        }

        if (BuildConfig.DEBUG) {
            System.setProperty(DEBUG_PROPERTY_NAME, DEBUG_PROPERTY_VALUE_ON)
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectLeakedSqlLiteObjects()
                    .detectLeakedClosableObjects()
                    .detectLeakedRegistrationObjects()
                    .penaltyLog()
                    .build(),
            )
        }
    }

    private fun clearStaleServiceIfNeeded() {
        val activeState = DataStore.baseService?.data?.state
        if (activeState != null && activeState != BaseService.State.Stopped) return

        val hasStaleNotification = getSystemService<NotificationManager>()
            ?.activeNotifications
            ?.any { it.id == ServiceNotification.notificationId } == true
        if (!hasStaleNotification) return

        stopService(Intent(this, VpnService::class.java))
        stopService(Intent(this, ProxyService::class.java))
        NotificationManagerCompat.from(this).cancel(ServiceNotification.notificationId)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateNotificationChannels()
    }

    override val workManagerConfiguration: WorkConfiguration
        get() = WorkConfiguration.Builder()
            .setDefaultProcessName("${BuildConfig.APPLICATION_ID}:bg")
            .build()

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)

        Libcore.forceGc()
    }

    @SuppressLint("InlinedApi")
    companion object {

        lateinit var application: SagerNet

        val isTv by lazy {
            uiMode.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
        }

        val configureIntent: (Context) -> PendingIntent by lazy {
            {
                PendingIntent.getActivity(
                    it,
                    0,
                    Intent(
                        application,
                        MainActivity::class.java,
                    ).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0,
                )
            }
        }
        val activity by lazy { application.getSystemService<ActivityManager>()!! }
        val clipboard by lazy { application.getSystemService<ClipboardManager>()!! }
        val connectivity by lazy { application.getSystemService<ConnectivityManager>()!! }
        val notification by lazy { application.getSystemService<NotificationManager>()!! }
        val user by lazy { application.getSystemService<UserManager>()!! }
        val uiMode by lazy { application.getSystemService<UiModeManager>()!! }
        val power by lazy { application.getSystemService<PowerManager>()!! }

        fun getClipboardText(): String = clipboard.primaryClip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.text?.toString() ?: ""

        fun trySetPrimaryClip(clip: String) = try {
            clipboard.setPrimaryClip(ClipData.newPlainText(null, clip))
            true
        } catch (e: RuntimeException) {
            Logs.w(e)
            false
        }

        fun updateNotificationChannels() {
            if (Build.VERSION.SDK_INT >= 26) {
                notification.createNotificationChannels(
                    listOf(
                        NotificationChannel(
                            "service-vpn",
                            application.getText(R.string.service_vpn),
                            if (Build.VERSION.SDK_INT >= 28) {
                                NotificationManager.IMPORTANCE_MIN
                            } else {
                                NotificationManager.IMPORTANCE_LOW
                            },
                        ), // #1355
                        NotificationChannel(
                            "service-proxy",
                            application.getText(R.string.service_proxy),
                            NotificationManager.IMPORTANCE_LOW,
                        ),
                        NotificationChannel(
                            "service-subscription",
                            application.getText(R.string.service_subscription),
                            NotificationManager.IMPORTANCE_DEFAULT,
                        ),
                        NotificationChannel(
                            "connection-test",
                            application.getText(R.string.connection_test),
                            NotificationManager.IMPORTANCE_DEFAULT,
                        ),
                    ),
                )
            }
        }

        fun startService() = ContextCompat.startForegroundService(
            application,
            Intent(application, SagerConnection.serviceClass),
        )

        /** [full]: aturan berubah, jadi VPN dimulai ulang walau akunnya di grup selector. */
        fun reloadService(full: Boolean = false) = application.sendBroadcast(
            Intent(Action.RELOAD).setPackage(application.packageName).putExtra(Action.EXTRA_FULL_RELOAD, full),
        )

        fun stopService() = application.sendBroadcast(Intent(Action.CLOSE).setPackage(application.packageName))

        var underlyingNetwork: Network? = null

        var appVersionNameForDisplay = {
            var n = BuildConfig.VERSION_NAME
            if (isPreview) {
                n += " " + BuildConfig.PRE_VERSION_NAME
            } else if (!isOss) {
                n += " ${BuildConfig.FLAVOR}"
            }
            if (BuildConfig.DEBUG) {
                n += " DEBUG"
            }
            n
        }()
    }
}
