package io.nekohasekai.sagernet.amier.hotspot

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import java.net.Inet4Address
import java.net.NetworkInterface

/**
 * Bagikan via Hotspot (pola Amier VPN `TetherManager`): saat aktif dan tersambung, sing-box
 * membuka proxy tanpa login di semua antarmuka (SOCKS5 & HTTP), dan mengumumkannya lewat NSD
 * agar aplikasi Amier Hotspot di HP lain menemukannya sendiri.
 */
object AmierHotspot {
    const val DEFAULT_SOCKS_PORT = 9050
    const val DEFAULT_HTTP_PORT = 9090
    const val TAG_SOCKS = "amier-hotspot-socks"
    const val TAG_HTTP = "amier-hotspot-http"

    /** Jenis layanan NSD yang dicari Amier Hotspot (sama dengan Amier VPN). */
    const val NSD_SERVICE_TYPE = "_amiertether._tcp."

    private var nsdListener: NsdManager.RegistrationListener? = null

    fun isEnabled(): Boolean = DataStore.amierHotspotEnabled

    fun socksPort(): Int = parsePort(DataStore.amierHotspotSocksPort.toString(), DEFAULT_SOCKS_PORT)

    fun httpPort(): Int = parsePort(DataStore.amierHotspotHttpPort.toString(), DEFAULT_HTTP_PORT)

    /** Inbound yang ditambahkan ke konfigurasi sing-box saat aktif (kosong bila mati). */
    fun activeInbounds(): List<Pair<String, Int>> =
        if (isEnabled()) inbounds(socksPort(), httpPort(), setOf(DataStore.mixedPort)) else emptyList()

    /** Alamat HP ini di jaringan hotspot (atau tethering USB/Bluetooth), bila ada. */
    fun detectAddress(): String? = try {
        val candidates = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { nif -> nif.inetAddresses.toList().filterIsInstance<Inet4Address>().map { nif.name to (it.hostAddress ?: "") } }
        pickAddress(candidates)
    } catch (_: Exception) {
        null
    }

    /** Umumkan proxy lewat NSD (proses VPN, saat tersambung). Tidak apa-apa bila mati / sudah diumumkan. */
    @Synchronized
    fun advertise(context: Context) {
        if (!isEnabled() || nsdListener != null) return
        val nsd = context.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return
        val info = NsdServiceInfo().apply {
            serviceName = "Amier Singbox"
            serviceType = NSD_SERVICE_TYPE
            port = socksPort()
            setAttribute("http", httpPort().toString())
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(serviceInfo: NsdServiceInfo) {}
            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                Logs.w("Hotspot NSD: registrasi gagal ($errorCode)")
            }
            override fun onServiceUnregistered(serviceInfo: NsdServiceInfo) {}
            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
        }
        try {
            nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
            nsdListener = listener
        } catch (e: Exception) {
            Logs.w(e)
        }
    }

    /** Hentikan pengumuman saat VPN berhenti. */
    @Synchronized
    fun stopAdvertising(context: Context) {
        val listener = nsdListener ?: return
        nsdListener = null
        val nsd = context.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return
        try {
            nsd.unregisterService(listener)
        } catch (e: Exception) {
            Logs.w(e)
        }
    }

    // ---------- fungsi murni (diuji) ----------

    fun parsePort(value: String?, default: Int): Int =
        value?.trim()?.toIntOrNull()?.takeIf { it in 1..65535 } ?: default

    /** Inbound (tag, port) tanpa bentrok dengan port mixed bawaan maupun satu sama lain. */
    fun inbounds(socksPort: Int, httpPort: Int, usedPorts: Set<Int>): List<Pair<String, Int>> {
        val list = mutableListOf<Pair<String, Int>>()
        if (socksPort !in usedPorts) list += TAG_SOCKS to socksPort
        if (httpPort !in usedPorts && httpPort != socksPort) list += TAG_HTTP to httpPort
        return list
    }

    fun isPortAllowed(port: Int): Boolean = true

    fun guardRules(tags: List<String>): List<moe.matsuri.nb4a.SingBoxOptions.Rule> = emptyList()

    private val tetherNames = listOf("ap", "swlan", "softap", "wlan", "rndis", "usb", "bt-pan", "ncm")
    private val upstreamNames = listOf("rmnet", "ccmni", "pdp", "seth", "v4-", "tun", "dummy", "lo")

    /** Alamat privat di antarmuka tethering (ap0, swlan0, wlan1, rndis0…), bukan data seluler/VPN. */
    fun pickAddress(candidates: List<Pair<String, String>>): String? {
        val usable = candidates.filter { (name, ip) ->
            ip.isNotEmpty() && isPrivate(ip) && upstreamNames.none { name.startsWith(it) }
        }
        fun rank(name: String): Int = when {
            name.startsWith("ap") || name.startsWith("swlan") || name.startsWith("softap") -> 0
            name.startsWith("wlan") && name != "wlan0" -> 1
            name.startsWith("rndis") || name.startsWith("usb") || name.startsWith("ncm") -> 2
            name.startsWith("bt-pan") -> 3
            name == "wlan0" -> 4
            tetherNames.any { name.startsWith(it) } -> 5
            else -> 6
        }
        return usable.minByOrNull { rank(it.first) }?.second
    }

    fun isPrivate(ip: String): Boolean {
        val p = ip.split('.').mapNotNull { it.toIntOrNull() }
        if (p.size != 4) return false
        return p[0] == 10 || (p[0] == 172 && p[1] in 16..31) || (p[0] == 192 && p[1] == 168)
    }

    /** Isian proxy untuk HP lain, plus tautan yang bisa diimpor aplikasi seperti NetMod. */
    fun guide(ip: String, socksPort: Int, httpPort: Int): List<String> =
        listOf("SOCKS5: $ip:$socksPort", "HTTP: $ip:$httpPort", "socks://$ip:$socksPort")
}
