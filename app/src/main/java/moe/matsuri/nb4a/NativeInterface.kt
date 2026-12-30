package moe.matsuri.nb4a

import io.nekohasekai.sagernet.amier.proxy.PingHistory
import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.proxy.AutoPick
import android.os.PowerManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.DeadObjectException
import android.os.IBinder
import android.os.ParcelFileDescriptor
import android.os.Process
import androidx.annotation.RequiresApi
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.hotspot.AmierHotspot
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.ServiceNotification
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.app
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.root.IAutoRedirectHandler
import io.nekohasekai.sagernet.root.IAutoRedirectSession
import io.nekohasekai.sagernet.root.RootClient
import io.nekohasekai.sagernet.utils.PackageCache
import java.net.InetSocketAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import libcore.AutoRedirectHandler
import libcore.AutoRedirectSession
import libcore.BoxPlatformInterface
import libcore.Libcore
import libcore.NB4AInterface

class NativeInterface :
    BoxPlatformInterface,
    NB4AInterface {

    //  libbox interface

    override fun autoDetectInterfaceControl(fd: Int) {
        DataStore.vpnService?.protect(fd)
    }

    override fun openTun(singTunOptionsJson: String, tunPlatformOptionsJson: String): Long {
        if (DataStore.vpnService == null) {
            throw Exception("no VpnService")
        }
        return DataStore.vpnService!!.startVpn(singTunOptionsJson, tunPlatformOptionsJson).toLong()
    }

    override fun useProcFS(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun findConnectionOwner(
        ipProto: Int,
        srcIp: String,
        srcPort: Int,
        destIp: String,
        destPort: Int,
    ): Int {
        val uid = SagerNet.connectivity.getConnectionOwnerUid(
            ipProto,
            InetSocketAddress(srcIp, srcPort),
            InetSocketAddress(destIp, destPort),
        )
        if (uid == Process.INVALID_UID) {
            error("android: connection owner not found")
        }
        return uid
    }

    override fun packageNameByUid(uid: Int): String {
        PackageCache.awaitLoadSync()

        if (uid <= 1000L) {
            return "android"
        }

        val packageNames = PackageCache.uidMap[uid]
        if (!packageNames.isNullOrEmpty()) {
            for (packageName in packageNames) {
                return packageName
            }
        }

        error("unknown uid $uid")
    }

    override fun uidByPackageName(packageName: String): Int {
        PackageCache.awaitLoadSync()
        return PackageCache[packageName] ?: 0
    }

    @Suppress("DEPRECATION")
    override fun wifiState(): String {
        val connectionInfo: WifiInfo? = run {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val activeNet = SagerNet.underlyingNetwork ?: SagerNet.connectivity.activeNetwork
                val caps = activeNet?.let { SagerNet.connectivity.getNetworkCapabilities(it) }
                (caps?.transportInfo as? WifiInfo)
            } else {
                null
            }
        } ?: run {
            val wifiManager =
                app.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            wifiManager?.connectionInfo
        }
        if (connectionInfo == null) return ","
        var ssid = connectionInfo.ssid.orEmpty()
        if (ssid == "<unknown ssid>") {
            return ","
        }
        if (ssid.startsWith("\"") && ssid.endsWith("\"") && ssid.length >= 2) {
            ssid = ssid.substring(1, ssid.length - 1)
        }
        val bssid = connectionInfo.bssid.orEmpty()
        return "$ssid,$bssid"
    }

    override fun usePlatformAutoRedirect(): Boolean = RootClient.rootAvailable.value ?: runBlocking(Dispatchers.IO) {
        RootClient.checkRootAvailable()
    }

    override fun createAutoRedirect(
        options: ByteArray?,
        handler: AutoRedirectHandler?,
    ): AutoRedirectSession {
        val encodedOptions = requireNotNull(options)
        val redirectHandler = requireNotNull(handler)
        val binderHandler = object : IAutoRedirectHandler.Stub() {
            override fun writeLog(level: Int, message: String?) {
                redirectHandler.writeLog(level, message)
            }

            // Binder only marshals a handful of exception types; a Go error escaping here
            // reaches the root service as a bare failure without the message, so it is
            // converted to IllegalStateException.
            override fun getJudgeFlow(): ParcelFileDescriptor = try {
                ParcelFileDescriptor.adoptFd(redirectHandler.judgeFlowFileDescriptor())
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }

            override fun getRedirectListener(): ParcelFileDescriptor = try {
                ParcelFileDescriptor.adoptFd(redirectHandler.redirectListenerFileDescriptor())
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }

            override fun getRouteAddressSet(): ParcelFileDescriptor = try {
                ParcelFileDescriptor.adoptFd(redirectHandler.routeAddressSetFileDescriptor())
            } catch (e: Exception) {
                throw IllegalStateException(e.message ?: e.toString())
            }
        }
        val session = runBlocking(Dispatchers.IO) {
            RootClient.startAutoRedirect(encodedOptions, binderHandler)
        }
        return RootAutoRedirectSessionWrapper(session)
    }

    // Without a bypass flag on the queue rules, a root process dying while the
    // VPN is up leaves every new flow of VPN apps dropped in the kernel, so the
    // service is stopped instead of running with a dead network.
    private class RootAutoRedirectSessionWrapper(
        private val session: IAutoRedirectSession,
    ) : AutoRedirectSession,
        IBinder.DeathRecipient {
        init {
            session.asBinder().linkToDeath(this, 0)
        }

        override fun binderDied() {
            Logs.e("NativeInterface: auto-redirect root service died, stopping service")
            SagerNet.stopService()
        }

        override fun close() {
            try {
                session.asBinder().unlinkToDeath(this, 0)
            } catch (_: NoSuchElementException) {
            }
            try {
                session.close()
            } catch (_: DeadObjectException) {
            }
        }

        override fun updateRouteAddressSet() {
            session.updateRouteAddressSet()
        }
    }

    // nb4a interface

    override fun useOfficialAssets(): Boolean = DataStore.rulesProvider == 0

    override fun hotspot_IsSourceAllowed(source: String): Boolean = AmierHotspot.isSourceAllowed(source)

    override fun pick_IsScreenOn(): Boolean = app.getSystemService(PowerManager::class.java)?.isInteractive != false

    // Galat basis data (mis. sedang dipakai proses layar) tidak boleh merembet ke inti dan mematikan VPN.
    override fun pick_OnPing(id: String, history: String, score: Int, label: String) {
        runCatching {
            val profileId = id.toLongOrNull() ?: return
            SagerDatabase.pingRowDao.put(profileId, history, score, label)
            val ms = PingHistory.last(history) ?: return
            SagerDatabase.proxyDao.updateTestResult(profileId, if (ms >= 0) 1 else 2, ms.coerceAtLeast(0), null)
        }.onFailure { Logs.w(it) }
    }

    override fun pick_OnActive(ids: String, reason: String) {
        runCatching { DataStore.amierAutoActive = ids }.onFailure { Logs.w(it) }
        // Best Ping / Ping Stabil: tampilkan akun yang benar-benar dipakai di notifikasi.
        if (DataStore.amierSelectMode == SelectMode.LOAD_BALANCE.ordinal) return
        val active = AutoPick.activeIds(ids).singleOrNull() ?: return
        DataStore.baseService?.apply {
            runOnDefaultDispatcher {
                val ent = SagerDatabase.proxyDao.getById(active) ?: return@runOnDefaultDispatcher
                data.proxy?.displayProfileName = ServiceNotification.genTitle(ent)
                data.notification?.postNotificationTitle(ServiceNotification.genTitle(ent))
            }
        }
    }

    override fun selector_OnProxySelected(selectorTag: String, tag: String) {
        if (selectorTag != "proxy") {
            Logs.d("other selector: $selectorTag")
            return
        }
        Libcore.resetAllConnections(true)
        DataStore.baseService?.apply {
            runOnDefaultDispatcher {
                val id = data.proxy!!.config.profileTagMap
                    .filterValues { it == tag }.keys.firstOrNull() ?: -1
                val ent = SagerDatabase.proxyDao.getById(id) ?: return@runOnDefaultDispatcher
                // traffic & title
                data.proxy?.apply {
                    looper?.selectMain(id)
                    displayProfileName = ServiceNotification.genTitle(ent)
                    data.notification?.postNotificationTitle(displayProfileName)
                }
                // post binder
                data.binder.broadcast { b ->
                    b.cbSelectorUpdate(id)
                }
            }
        }
    }

    override fun masterDnsVPN_OnResolverProgress(found: Int, total: Int, ready: Boolean) {
        DataStore.baseService?.apply {
            runOnDefaultDispatcher {
                if (data.state != BaseService.State.Connecting && data.state != BaseService.State.Connected) {
                    return@runOnDefaultDispatcher
                }
                val profileName = data.proxy?.displayProfileName.orEmpty()
                if (!ready) {
                    val progressTitle = app.getString(R.string.masterdnsvpn_checking_resolvers, found, total)
                    data.notification?.postNotificationTitle(progressTitle)
                } else if (profileName.isNotBlank()) {
                    data.notification?.postNotificationTitle(profileName)
                    Logs.i(app.getString(R.string.masterdnsvpn_profile_connected, profileName))
                }
            }
        }
    }

    override fun masterDnsVPN_OnFailure(noWorkingDNS: Boolean, message: String) {
        val errorText = if (noWorkingDNS || message.isBlank()) {
            app.getString(R.string.masterdnsvpn_no_working_dns)
        } else {
            message
        }
        Logs.w("MasterDnsVPN: $errorText")
        DataStore.baseService?.stopRunner(false, errorText)
    }
}
