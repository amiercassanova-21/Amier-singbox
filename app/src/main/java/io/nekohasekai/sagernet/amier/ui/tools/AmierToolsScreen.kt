package io.nekohasekai.sagernet.amier.ui.tools

import io.nekohasekai.sagernet.database.DataStore
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsInputAntenna
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.menu.AmierMenu
import io.nekohasekai.sagernet.amier.menu.MenuEntry
import io.nekohasekai.sagernet.amier.menu.MenuSection
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset

/** Judul, penjelasan singkat, dan ikon tiap entri [AmierMenu]. */
private class EntryUi(val title: Int, val desc: Int, val icon: ImageVector)

private val entryUi: Map<String, EntryUi> = mapOf(
    "amier_hotspot" to EntryUi(R.string.amier_hotspot, R.string.amier_hotspot_desc, Icons.Rounded.WifiTethering),
    "amier_settings_title" to EntryUi(R.string.amier_settings_title, R.string.amier_settings_intro, Icons.Rounded.Settings),
    "amier_host_to_ip" to EntryUi(R.string.amier_host_to_ip, R.string.amier_host_to_ip_desc, Icons.Rounded.SwapHoriz),
    "menu_dashboard" to EntryUi(R.string.menu_dashboard, R.string.amier_dashboard_desc, Icons.Rounded.Dashboard),
    "amier_quota_reset" to EntryUi(R.string.amier_quota_reset, R.string.amier_quota_reset_desc, Icons.Rounded.BarChart),
    "speed_test" to EntryUi(R.string.speed_test, R.string.speed_test_summary, Icons.Rounded.Speed),
    "amier_apps_vpn" to EntryUi(R.string.amier_apps_vpn, R.string.amier_apps_vpn_desc, Icons.Rounded.Apps),
    "stun_test" to EntryUi(R.string.stun_test, R.string.stun_test_summary, Icons.Rounded.SettingsInputAntenna),
    "ruleset_match_title" to EntryUi(R.string.ruleset_match_title, R.string.ruleset_match_summary, Icons.Rounded.Rule),
    "cellular_network_title" to EntryUi(R.string.cellular_network_title, R.string.cellular_network_summary, Icons.Rounded.SignalCellularAlt),
    "network_interfaces_title" to EntryUi(R.string.network_interfaces_title, R.string.network_interfaces_summary, Icons.Rounded.Lan),
    "backup_groups_and_configurations" to EntryUi(R.string.backup_groups_and_configurations, R.string.amier_backup_groups_desc, Icons.Rounded.Backup),
    "backup_rules" to EntryUi(R.string.backup_rules, R.string.amier_backup_rules_desc, Icons.Rounded.Backup),
    "backup_settings" to EntryUi(R.string.backup_settings, R.string.amier_backup_settings_desc, Icons.Rounded.Backup),
    "backup_import" to EntryUi(R.string.backup_import, R.string.amier_backup_import_desc, Icons.Rounded.UploadFile),
    "webdav_settings" to EntryUi(R.string.webdav_settings, R.string.amier_webdav_settings_desc, Icons.Rounded.Storage),
    "backup_to_webdav" to EntryUi(R.string.backup_to_webdav, R.string.amier_backup_to_webdav_desc, Icons.Rounded.CloudUpload),
    "restore_from_webdav" to EntryUi(R.string.restore_from_webdav, R.string.amier_restore_webdav_desc, Icons.Rounded.CloudDownload),
    "settings" to EntryUi(R.string.amier_advanced_expert, R.string.amier_advanced_expert_desc, Icons.Rounded.Tune),
    "menu_route" to EntryUi(R.string.menu_route, R.string.amier_route_desc, Icons.Rounded.AccountTree),
    "menu_group" to EntryUi(R.string.menu_group, R.string.amier_group_desc, Icons.Rounded.FolderCopy),
    "menu_configuration" to EntryUi(R.string.menu_configuration, R.string.amier_configuration_desc, Icons.Rounded.Router),
    "menu_log" to EntryUi(R.string.menu_log, R.string.amier_log_desc, Icons.Rounded.Terminal),
    "menu_about" to EntryUi(R.string.menu_about, R.string.amier_about_desc, Icons.Rounded.Info),
)

/** Layar Alat Amier: kartu Hotspot, alat unggulan, lalu Jaringan, Cadangkan, Lanjutan. */
@Composable
fun AmierToolsScreen(onEntry: (MenuEntry) -> Unit) {
    val palette = LocalAmierPalette.current
    val bySection = AmierMenu.visible(DataStore.amierExpert).groupBy { it.section }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
    ) {
        item {
            Text(
                stringResource(R.string.amier_tab_tools),
                color = palette.text,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.amier_tools_intro), color = palette.muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(16.dp))
        }
        bySection[MenuSection.HOTSPOT].orEmpty().forEach { entry ->
            item { HotspotCard(entry, onEntry) }
        }
        listOf(
            MenuSection.FEATURED to null,
            MenuSection.NETWORK to R.string.amier_section_network,
            MenuSection.BACKUP to R.string.amier_section_backup,
            MenuSection.ADVANCED to R.string.amier_tools_advanced,
        ).forEach { (section, header) ->
            val entries = bySection[section].orEmpty()
            if (entries.isEmpty()) return@forEach
            item {
                if (header != null) {
                    Text(
                        stringResource(header),
                        color = palette.muted,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp),
                    )
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.card),
                ) {
                    entries.forEachIndexed { i, entry ->
                        if (i > 0) HorizontalDivider(color = palette.border)
                        EntryRow(entry, onEntry)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SoonChip() {
    val palette = LocalAmierPalette.current
    Text(
        stringResource(R.string.amier_soon),
        color = palette.warning,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(palette.warning.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun IconBox(icon: ImageVector, size: Int = 40) {
    val palette = LocalAmierPalette.current
    Box(
        Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = palette.accent, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun HotspotCard(entry: MenuEntry, onEntry: (MenuEntry) -> Unit) {
    val palette = LocalAmierPalette.current
    val ui = entryUi.getValue(entry.id)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.card)
            .clickable { onEntry(entry) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBox(ui.icon, 48)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(ui.title), color = palette.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(ui.desc), color = palette.muted, style = MaterialTheme.typography.bodySmall)
        }
        if (entry.comingSoon) {
            Spacer(Modifier.width(8.dp))
            SoonChip()
        }
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun EntryRow(entry: MenuEntry, onEntry: (MenuEntry) -> Unit) {
    val palette = LocalAmierPalette.current
    val ui = entryUi.getValue(entry.id)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEntry(entry) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBox(ui.icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(ui.title), color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(stringResource(ui.desc), color = palette.muted, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.width(8.dp))
        if (entry.comingSoon) {
            SoonChip()
        } else {
            Icon(Icons.Rounded.ChevronRight, null, tint = palette.muted)
        }
    }
}
