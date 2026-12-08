package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.settings.WifiPause
import io.nekohasekai.sagernet.amier.widget.quotaRemaining
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetWifiTest {
    @Test fun sisaKuota() {
        assertNull(quotaRemaining(limit = 0, used = 500))
        assertEquals(700L, quotaRemaining(limit = 1000, used = 300))
        assertEquals(0L, quotaRemaining(limit = 1000, used = 1500))
    }

    @Test fun aturanSemuaLangsungTanpaNetworkType() {
        val (route, dns) = WifiPause.allDirectRules(directTag = "direct", directDns = "dns-direct")
        // Cocok untuk semua koneksi, termasuk tujuan berupa domain / FakeIP.
        assertEquals(listOf("tcp", "udp"), route._hack_config_map["network"])
        assertNull(route.ip_cidr)
        assertEquals("direct", route.outbound)
        assertFalse(route._hack_config_map.containsKey("network_type"))
        assertEquals("dns-direct", dns.server)
        assertFalse(dns._hack_config_map.containsKey("network_type"))
    }

    @Test fun mulaiUlangHanyaBilaJenisJaringanBerubah() {
        assertTrue(WifiPause.shouldRestart(enabled = true, builtForWifi = false, nowWifi = true))
        assertTrue(WifiPause.shouldRestart(enabled = true, builtForWifi = true, nowWifi = false))
        assertFalse(WifiPause.shouldRestart(enabled = true, builtForWifi = true, nowWifi = true))
        assertFalse(WifiPause.shouldRestart(enabled = false, builtForWifi = false, nowWifi = true))
        assertFalse(WifiPause.shouldRestart(enabled = true, builtForWifi = null, nowWifi = true))
        // Jenis jaringan tidak terbaca sesaat: jangan mulai ulang.
        assertFalse(WifiPause.shouldRestart(enabled = true, builtForWifi = true, nowWifi = null))
    }
}
