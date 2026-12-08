package io.nekohasekai.sagernet.amier.settings

import android.net.Network
import android.net.NetworkCapabilities
import io.nekohasekai.sagernet.SagerNet
import moe.matsuri.nb4a.SingBoxOptions.DNSRule_DefaultOptions
import moe.matsuri.nb4a.SingBoxOptions.Rule_DefaultOptions

/**
 * "Jeda di WiFi": proses VPN memantau jaringan; saat HP memakai WiFi, config dibangun ulang dengan
 * semua lalu lintas & DNS langsung (tanpa server). Saat kembali ke data seluler, dibangun ulang lewat VPN.
 * (Rule `network_type` sing-box tidak dipakai karena core ini tidak mengenali jenis jaringan Android.)
 */
object WifiPause {
    /** Jenis jaringan saat config terakhir dibangun: true = WiFi, false = bukan, null = fitur tidak aktif. */
    @Volatile var builtForWifi: Boolean? = null

    /** true = WiFi, false = bukan WiFi, null = belum/tidak terbaca (jangan ambil keputusan). */
    fun wifiState(network: Network?): Boolean? = try {
        val n = network ?: SagerNet.connectivity.activeNetwork
        n?.let { SagerNet.connectivity.getNetworkCapabilities(it) }?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    } catch (e: Exception) {
        null
    }

    fun shouldRestart(enabled: Boolean, builtForWifi: Boolean?, nowWifi: Boolean?): Boolean =
        enabled && builtForWifi != null && nowWifi != null && builtForWifi != nowWifi

    /** Aturan "semua langsung" (route & DNS), disisipkan paling atas setelah pembajakan DNS. */
    fun allDirectRules(directTag: String, directDns: String): Pair<Rule_DefaultOptions, DNSRule_DefaultOptions> {
        val route = Rule_DefaultOptions().apply {
            // Tanpa syarat tujuan: cocok untuk IP, domain, maupun FakeIP.
            _hack_config_map["network"] = listOf("tcp", "udp")
            outbound = directTag
        }
        val dns = DNSRule_DefaultOptions().apply {
            _hack_config_map["domain_regex"] = listOf(".*")
            server = directDns
        }
        return route to dns
    }
}
