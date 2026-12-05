package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.menu.AmierMenu
import org.junit.Assert.assertEquals
import org.junit.Test

class AmierMenuTest {
    private val legacy = setOf(
        "stun_test", "speed_test", "ruleset_match_title", "cellular_network_title", "network_interfaces_title",
        "backup_groups_and_configurations", "backup_rules", "backup_settings", "webdav_settings",
        "backup_to_webdav", "restore_from_webdav", "backup_import",
        "menu_dashboard", "menu_route", "settings", "menu_log", "menu_about", "ui_customization", "menu_group",
    )

    @Test fun semuaFiturLamaTerjangkau() = assertEquals(emptySet<String>(), legacy - AmierMenu.entries.map { it.id }.toSet())

    @Test fun itemSegera() = assertEquals(
        setOf("amier_hotspot", "amier_host_to_ip", "amier_quota_reset"),
        AmierMenu.entries.filter { it.comingSoon }.map { it.id }.toSet(),
    )
}
