package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.menu.AmierMenu
import org.junit.Assert.assertEquals
import org.junit.Test

class AmierMenuTest {
    private val legacy = setOf(
        "stun_test", "speed_test", "ruleset_match_title", "cellular_network_title", "network_interfaces_title",
        "backup_groups_and_configurations", "backup_rules", "backup_settings", "webdav_settings",
        "backup_to_webdav", "restore_from_webdav", "backup_import",
        "menu_route", "settings", "menu_log", "menu_about", "menu_group", // ui_customization sengaja dihapus (tampilan tetap Amier), juga dasbor MetaCubeXD
    )

    @Test fun semuaFiturLamaTerjangkau() = assertEquals(emptySet<String>(), legacy - AmierMenu.entries.map { it.id }.toSet())

    @Test fun itemSegera() = assertEquals(
        emptySet<String>(),
        AmierMenu.entries.filter { it.comingSoon }.map { it.id }.toSet(),
    )

    // Ikon gerigi di Beranda dihapus: Pengaturan harus selalu bisa dibuka dari Alat, juga tanpa Mode ahli.
    @Test fun pengaturanSelaluAdaDiAlat() = assertEquals(1, AmierMenu.visible(expert = false).count { it.id == "amier_settings_title" })
}
