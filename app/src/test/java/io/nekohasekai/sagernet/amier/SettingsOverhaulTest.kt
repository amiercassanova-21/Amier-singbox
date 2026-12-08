package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.IPv6Mode
import io.nekohasekai.sagernet.amier.menu.AmierMenu
import io.nekohasekai.sagernet.amier.settings.NetSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsOverhaulTest {
    private val expertOnly = setOf("stun_test", "ruleset_match_title", "network_interfaces_title", "settings", "menu_route", "menu_configuration")

    @Test fun alatTeknisTersembunyiTanpaModeAhli() {
        val ids = AmierMenu.visible(expert = false).map { it.id }
        assertTrue(ids.none { it in expertOnly })
        assertTrue("speed_test" in ids && "cellular_network_title" in ids && "menu_log" in ids)
    }

    @Test fun modeAhliMenampilkanSemua() = assertEquals(AmierMenu.entries, AmierMenu.visible(expert = true))

    @Test fun ipv6() {
        assertFalse(NetSettings.ipv6On(IPv6Mode.DISABLE))
        assertTrue(NetSettings.ipv6On(IPv6Mode.PREFER))
        assertEquals(IPv6Mode.ENABLE, NetSettings.ipv6ModeFor(true))
        assertEquals(IPv6Mode.DISABLE, NetSettings.ipv6ModeFor(false))
    }

    @Test fun mtuDibatasi() {
        assertEquals(1280, NetSettings.clampMtu(500))
        assertEquals(9000, NetSettings.clampMtu(20000))
        assertEquals(1500, NetSettings.clampMtu(1500))
    }
}
