package io.nekohasekai.sagernet.amier.hotspot

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.SystemClock
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import moe.matsuri.nb4a.SingBoxOptions.Rule
import moe.matsuri.nb4a.SingBoxOptions.Rule_DefaultOptions
import java.net.Inet4Address
import java.net.NetworkInterface

/**
 * Bagikan via Hotspot (pola Amier VPN `TetherManager`): saat aktif dan tersambung, sing-box
 * membuka proxy tanpa login (SOCKS5 & HTTP) khusus perangkat di jaringan hotspot HP ini, dan mengumumkannya lewat NSD
 * agar aplikasi Amier Hotspot di HP lain menemukannya sendiri.
 */
object AmierHotspot {
    const val DEFAULT_SOCKS_PORT = 9050
    // 9091, bukan 9090: 9090 dipakai Clash API (dasbor MetaCubeXD).
    const val DEFAULT_HTTP_PORT = 9091
    /** Inbound mixed milik inti Amier yang menanyakan [isSourceAllowed] sebelum meneruskan koneksi. */
    const val INBOUND_TYPE = "amier-hotspot"
    const val TAG_SOCKS = "amier-hotspot-socks"
    const val TAG_HTTP = "amier-hotspot-http"

    /** Jenis layanan NSD yang dicari Amier Hotspot (sama dengan Amier VPN). */
    const val NSD_SERVICE_TYPE = "_amiertether._tcp."

    /** NET_CAPABILITY_LOCAL_NETWORK (Android 16): jaringan hotspot HP ini sendiri. Nilai asing dijawab false di versi lama. */
    private const val CAPABILITY_LOCAL_NETWORK = 36
    private const val SNAPSHOT_MS = 5_000L

    private var nsdListener: NsdManager.RegistrationListener? = null

    fun isEnabled(): Boolean = DataStore.amierHotspotEnabled

    fun socksPort(): Int = parsePort(DataStore.amierHotspotSocksPort.toString(), DEFAULT_SOCKS_PORT)

    fun httpPort(): Int = parsePort(DataStore.amierHotspotHttpPort.toString(), DEFAULT_HTTP_PORT)

    /** Inbound yang ditambahkan ke konfigurasi sing-box saat aktif (kosong bila mati). */
    fun activeInbounds(): List<Pair<String, Int>> =
        if (isEnabled()) inbounds(socksPort(), httpPort(), usedPorts()) else emptyList()

    /** Port yang sudah dipakai inbound/layanan lain di konfigurasi (dilewati agar sing-box tetap bisa mulai). */
    private fun usedPorts(): Set<Int> = buildSet {
        add(DataStore.mixedPort)
        DataStore.localDnsPort.takeIf { it in 1..65535 }?.let { add(it) }
        if (DataStore.enableClashAPI) add(9090)
    }

    /** Alamat HP ini di jaringan hotspot (atau tethering USB/Bluetooth), bila ada. */
    fun detectAddress(): String? = try {
        val candidates = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .filter { it.isUp && !it.isLoopback }
            .let { list -> upstreamInterfaces().let { up -> list.filter { it.name !in up } } }
            .flatMap { nif -> nif.inetAddresses.toList().filterIsInstance<Inet4Address>().map { nif.name to (it.hostAddress ?: "") } }
        pickAddress(candidates)
    } catch (_: Exception) {
        null
    }

    /** Antarmuka yang dipakai HP ini untuk ke internet (WiFi, seluler, VPN): bukan jaringan hotspot. */
    private fun upstreamInterfaces(): Set<String> {
        val cm = SagerNet.connectivity
        @Suppress("DEPRECATION")
        return cm.allNetworks.filter { cm.getNetworkCapabilities(it)?.hasCapability(CAPABILITY_LOCAL_NETWORK) != true }
            .mapNotNull { cm.getLinkProperties(it)?.interfaceName }.toSet()
    }

    @Volatile
    private var snapshot: Triple<Long, List<LocalAddress>, Set<String>>? = null

    /** Dipanggil inti untuk tiap koneksi ke proxy hotspot. Gagal memeriksa = ditolak. */
    fun isSourceAllowed(source: String): Boolean = try {
        val now = SystemClock.elapsedRealtime()
        val s = snapshot?.takeIf { now - it.first < SNAPSHOT_MS } ?: Triple(
            now,
            NetworkInterface.getNetworkInterfaces()?.toList().orEmpty().filter { it.isUp && !it.isLoopback }.flatMap { nif ->
                nif.interfaceAddresses.filter { it.address is Inet4Address }
                    .map { LocalAddress(nif.name, it.address.hostAddress.orEmpty(), it.networkPrefixLength.toInt()) }
            },
            upstreamInterfaces(),
        ).also { snapshot = it }
        isHotspotClient(source, s.second, s.third)
    } catch (e: Exception) {
        Logs.w(e)
        false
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
                // Lepas catatan agar sambungan berikutnya mencoba lagi.
                synchronized(this@AmierHotspot) { if (nsdListener === this) nsdListener = null }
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

    /** Alamat IPv4 HP ini di satu antarmuka, dengan panjang awalan jaringannya. */
    data class LocalAddress(val name: String, val ip: String, val prefix: Int)

    /**
     * true bila [source] berada di jaringan yang dibuat HP ini (hotspot / tethering), bukan di WiFi yang
     * ditumpangi, jaringan operator, atau HP ini sendiri. [upstream] = antarmuka ke internet.
     */
    fun isHotspotClient(source: String, local: List<LocalAddress>, upstream: Set<String>): Boolean {
        val src = ipv4(source) ?: return false
        if (local.any { it.ip == source }) return false
        val matches = local.filter { a ->
            val ip = ipv4(a.ip)
            ip != null && a.prefix in 1..32 && (ip xor src) ushr (32 - a.prefix) == 0L
        }
        val longest = matches.maxOfOrNull { it.prefix } ?: return false
        return matches.filter { it.prefix == longest }.none { it.name in upstream }
    }

    private fun ipv4(ip: String): Long? {
        val p = ip.split('.').map { it.toIntOrNull()?.takeIf { n -> n in 0..255 } ?: return null }
        return if (p.size == 4) p.fold(0L) { acc, n -> (acc shl 8) or n.toLong() } else null
    }

    fun parsePort(value: String?, default: Int): Int =
        value?.trim()?.toIntOrNull()?.takeIf { it in 1..65535 } ?: default

    /** Inbound (tag, port) tanpa bentrok dengan port mixed bawaan maupun satu sama lain. */
    fun inbounds(socksPort: Int, httpPort: Int, usedPorts: Set<Int>): List<Pair<String, Int>> {
        val list = mutableListOf<Pair<String, Int>>()
        if (socksPort !in usedPorts) list += TAG_SOCKS to socksPort
        if (httpPort !in usedPorts && httpPort != socksPort) list += TAG_HTTP to httpPort
        return list
    }

    /** Port < 1024 tidak bisa dibuka aplikasi biasa (sing-box gagal mulai). */
    fun isPortAllowed(port: Int): Boolean = port in 1024..65535

    /**
     * Aturan rute paling depan untuk inbound hotspot: tolak dari 127.0.0.0/8 (aplikasi di HP ini)
     * dan dari alamat publik (jaringan operator / internet). Hanya perangkat di jaringan lokal
     * (hotspot) yang boleh memakai proxy.
     */
    fun guardRules(tags: List<String>): List<Rule> = listOf(
        Rule_DefaultOptions().apply {
            inbound = tags
            source_ip_cidr = listOf("127.0.0.0/8")
            action = "reject"
        },
        Rule().apply {
            type = "logical"
            _hack_config_map["mode"] = "and"
            _hack_config_map["rules"] = listOf(
                mapOf("inbound" to tags),
                mapOf("source_ip_is_private" to true, "invert" to true),
            )
            _hack_config_map["action"] = "reject"
        },
    )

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
