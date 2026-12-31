package io.nekohasekai.sagernet.amier.menu

/** Bagian layar Alat, urut dari atas. */
enum class MenuSection { HOTSPOT, FEATURED, NETWORK, BACKUP, ADVANCED }

/** Satu entri layar Alat. id = nama string resource lama MeowBox (atau `amier_*` untuk fitur baru). */
data class MenuEntry(val id: String, val section: MenuSection, val comingSoon: Boolean = false)

/** Isi layar Alat — semua alat & layar lama MeowBox tetap terjangkau dari sini. */
object AmierMenu {
    val entries: List<MenuEntry> = listOf(
        MenuEntry("amier_hotspot", MenuSection.HOTSPOT),
        MenuEntry("amier_settings_title", MenuSection.FEATURED),
        MenuEntry("amier_host_to_ip", MenuSection.FEATURED),
        MenuEntry("amier_connections", MenuSection.FEATURED),
        MenuEntry("amier_rules", MenuSection.FEATURED),
        MenuEntry("amier_quota_reset", MenuSection.FEATURED),
        MenuEntry("speed_test", MenuSection.FEATURED),
        MenuEntry("amier_apps_vpn", MenuSection.FEATURED),
        MenuEntry("stun_test", MenuSection.NETWORK),
        MenuEntry("ruleset_match_title", MenuSection.NETWORK),
        MenuEntry("cellular_network_title", MenuSection.NETWORK),
        MenuEntry("network_interfaces_title", MenuSection.NETWORK),
        MenuEntry("backup_groups_and_configurations", MenuSection.BACKUP),
        MenuEntry("backup_rules", MenuSection.BACKUP),
        MenuEntry("backup_settings", MenuSection.BACKUP),
        MenuEntry("backup_import", MenuSection.BACKUP),
        MenuEntry("webdav_settings", MenuSection.BACKUP),
        MenuEntry("backup_to_webdav", MenuSection.BACKUP),
        MenuEntry("restore_from_webdav", MenuSection.BACKUP),
        MenuEntry("settings", MenuSection.ADVANCED),
        MenuEntry("menu_route", MenuSection.ADVANCED),
        MenuEntry("menu_group", MenuSection.ADVANCED),
        MenuEntry("menu_configuration", MenuSection.ADVANCED),
        MenuEntry("menu_log", MenuSection.ADVANCED),
        MenuEntry("menu_about", MenuSection.ADVANCED),
    )

    /** Alat & layar teknis — hanya tampil bila Mode ahli menyala. */
    val expertOnly = setOf("stun_test", "ruleset_match_title", "network_interfaces_title", "settings", "menu_route", "menu_configuration")

    fun visible(expert: Boolean): List<MenuEntry> = if (expert) entries else entries.filter { it.id !in expertOnly }
}
