package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.menu.ProxyMenu
import org.junit.Assert.assertEquals
import org.junit.Test

class ProxyMenuTest {
    private val legacyProxyActions = setOf(
        "action_import", "action_import_file", "add_profile_methods_scan_qr_code", "add_profile_methods_manual_settings",
        "connection_test_url_test", "connection_test_tcp_ping", "connection_test_icmp_ping", "connection_test_clear_results",
        "connection_test_delete_unavailable", "remove_duplicate", "update_current_subscription", "update_all_subscription",
        "action_export_clipboard", "clear_traffic_statistics", "select_profile", "edit", "share_qr_nfc", "delete", "menu_group",
    )

    @Test fun semuaAksiProxyLamaAda() = assertEquals(emptySet<String>(), legacyProxyActions - ProxyMenu.actions.toSet())
}
