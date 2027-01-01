package io.nekohasekai.sagernet.amier.settings

import android.net.Network
import android.net.NetworkCapabilities
import io.nekohasekai.sagernet.SagerNet

/**
 * "Jeda di WiFi": proses VPN memantau jaringan; saat HP memakai WiFi, config dibangun ulang dengan
 * internet langsung tanpa akun; DNS pilihan & aturan tetap berlaku. Kembali ke data seluler, dibangun ulang lewat VPN.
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
}
