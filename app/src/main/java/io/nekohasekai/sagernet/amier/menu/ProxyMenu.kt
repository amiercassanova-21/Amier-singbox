package io.nekohasekai.sagernet.amier.menu

/**
 * Semua aksi layar Proxy (menu ⋮ dan tekan-lama kartu). id = nama string resource
 * lama MeowBox, supaya bisa dicek tidak ada yang hilang.
 */
object ProxyMenu {
    /** Menu ⋮ di kepala layar Proxy. */
    val headerActions = listOf(
        "action_import", "action_import_file", "add_profile_methods_scan_qr_code", "add_profile_methods_manual_settings",
        "connection_test_url_test", "connection_test_tcp_ping", "connection_test_icmp_ping",
        "connection_test_clear_results", "connection_test_delete_unavailable", "remove_duplicate",
        "update_current_subscription", "update_all_subscription", "clear_traffic_statistics",
        "group_order", "amier_account_layout", "search", "global_mode", "menu_group",
    )

    /** Menu tekan-lama kartu akun. */
    val cardActions = listOf("select_profile", "edit", "share_qr_nfc", "action_export_clipboard", "duplicate", "delete")

    val actions: List<String> = headerActions + cardActions
}
