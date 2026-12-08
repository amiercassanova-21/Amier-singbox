package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.settings.WifiPause
import io.nekohasekai.sagernet.amier.widget.quotaRemaining
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetWifiTest {
    @Test fun sisaKuota() {
        assertNull(quotaRemaining(limit = 0, used = 500))
        assertEquals(700L, quotaRemaining(limit = 1000, used = 300))
        assertEquals(0L, quotaRemaining(limit = 1000, used = 1500))
    }

    @Test fun aturanJedaWifi() {
        val (route, dns) = WifiPause.rules(directTag = "direct", directDns = "dns-direct")
        assertEquals(listOf("wifi"), route._hack_config_map["network_type"])
        assertEquals("direct", route.outbound)
        assertEquals(listOf("wifi"), dns._hack_config_map["network_type"])
        assertEquals("dns-direct", dns.server)
    }
}
