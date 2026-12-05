package io.nekohasekai.sagernet.amier.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.settings.DnsPreset
import io.nekohasekai.sagernet.amier.settings.dnsPresetOf
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.utils.AppUpdateManager

@Composable
private fun presetLabel(p: DnsPreset): String = stringResource(
    when (p) {
        DnsPreset.GOOGLE -> R.string.amier_dns_google
        DnsPreset.CLOUDFLARE -> R.string.amier_dns_cloudflare
        DnsPreset.ADGUARD -> R.string.amier_dns_adguard
        DnsPreset.QUAD9 -> R.string.amier_dns_quad9
        DnsPreset.CUSTOM -> R.string.amier_dns_custom
    },
)

/**
 * Pengaturan Amier: setelan yang sering dipakai. Semua setelan lain tetap di layar
 * Pengaturan MeowBox lewat "Semua setelan lanjutan".
 */
@Composable
fun AmierSettingsScreen(
    onShowMessage: (String) -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenQuota: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAdvanced: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    val reloadMsg = stringResource(R.string.amier_applied_reload)
    var autoConnect by remember { mutableStateOf(DataStore.persistAcrossReboot) }
    var remoteDns by remember { mutableStateOf(DataStore.remoteDns) }
    var clashApi by remember { mutableStateOf(DataStore.enableClashAPI) }
    var autoUpdate by remember { mutableStateOf(AppUpdateManager.autoCheckEnabled) }
    var showDns by remember { mutableStateOf(false) }

    fun reloadIfRunning() {
        if (DataStore.serviceState.canStop) {
            SagerNet.reloadService()
            onShowMessage(reloadMsg)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
    ) {
        Text(
            stringResource(R.string.amier_settings_title),
            color = palette.text,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.amier_settings_intro), color = palette.muted, style = MaterialTheme.typography.bodySmall)

        Section(stringResource(R.string.amier_section_general)) {
            SwitchRow(Icons.Rounded.RestartAlt, stringResource(R.string.auto_connect), stringResource(R.string.auto_connect_summary), autoConnect) {
                autoConnect = it
                DataStore.configurationStore.putBoolean(Key.PERSIST_ACROSS_REBOOT, it)
            }
            Divider()
            NavRow(Icons.Rounded.Palette, stringResource(R.string.amier_appearance_lang), stringResource(R.string.amier_appearance_lang_desc), onClick = onOpenAppearance)
        }

        Section(stringResource(R.string.amier_section_connection)) {
            NavRow(
                Icons.Rounded.Dns,
                stringResource(R.string.amier_dns),
                stringResource(R.string.amier_dns_desc),
                value = presetLabel(dnsPresetOf(remoteDns)),
            ) { showDns = true }
            Divider()
            NavRow(Icons.Rounded.Apps, stringResource(R.string.amier_apps_vpn), stringResource(R.string.amier_apps_vpn_settings_desc), onClick = onOpenApps)
            Divider()
            NavRow(Icons.Rounded.BarChart, stringResource(R.string.amier_quota_reset), stringResource(R.string.amier_quota_reset_desc), onClick = onOpenQuota)
            Divider()
            SwitchRow(Icons.Rounded.Dashboard, stringResource(R.string.amier_clash_api), stringResource(R.string.amier_clash_api_desc), clashApi) {
                clashApi = it
                DataStore.enableClashAPI = it
                reloadIfRunning()
            }
        }

        Section(stringResource(R.string.amier_section_app)) {
            SwitchRow(Icons.Rounded.Update, stringResource(R.string.amier_auto_update), stringResource(R.string.amier_auto_update_desc), autoUpdate) {
                autoUpdate = it
                AppUpdateManager.autoCheckEnabled = it
            }
            Divider()
            NavRow(Icons.Rounded.Info, stringResource(R.string.amier_about_update), stringResource(R.string.amier_about_desc), onClick = onOpenAbout)
        }

        Spacer(Modifier.height(16.dp))
        Box(Modifier.clip(RoundedCornerShape(20.dp)).background(palette.card)) {
            NavRow(Icons.Rounded.Tune, stringResource(R.string.amier_advanced_all), stringResource(R.string.amier_advanced_all_desc), onClick = onOpenAdvanced)
        }
    }

    if (showDns) {
        var selected by remember { mutableStateOf(dnsPresetOf(remoteDns)) }
        var custom by remember { mutableStateOf(if (dnsPresetOf(remoteDns) == DnsPreset.CUSTOM) remoteDns else "") }
        AppDialog(
            icon = Icons.Rounded.Dns,
            title = stringResource(R.string.amier_dns),
            onDismiss = { showDns = false },
            text = {
                Column {
                    DnsPreset.entries.forEach { p ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { selected = p }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = selected == p, onClick = { selected = p })
                            Column {
                                Text(presetLabel(p))
                                if (p != DnsPreset.CUSTOM) {
                                    Text(p.address, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                                }
                            }
                        }
                    }
                    if (selected == DnsPreset.CUSTOM) {
                        OutlinedTextField(
                            value = custom,
                            onValueChange = { custom = it },
                            singleLine = true,
                            placeholder = { Text(stringResource(R.string.amier_dns_custom_hint)) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
            confirmButton = {
                DialogConfirmButton(
                    label = stringResource(R.string.amier_save),
                    enabled = selected != DnsPreset.CUSTOM || custom.isNotBlank(),
                ) {
                    val value = if (selected == DnsPreset.CUSTOM) custom.trim() else selected.address
                    showDns = false
                    if (value != DataStore.remoteDns) {
                        DataStore.remoteDns = value
                        remoteDns = value
                        reloadIfRunning()
                    }
                }
            },
            dismissButton = { DialogCancelButton(label = stringResource(android.R.string.cancel)) { showDns = false } },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    val palette = LocalAmierPalette.current
    Text(
        title,
        color = palette.muted,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp),
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.card),
    ) { content() }
}

@Composable
private fun Divider() = HorizontalDivider(color = LocalAmierPalette.current.border)

@Composable
private fun IconBox(icon: ImageVector) {
    val palette = LocalAmierPalette.current
    Box(
        Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.background),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = palette.accent, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun NavRow(icon: ImageVector, title: String, desc: String, value: String? = null, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBox(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(desc, color = palette.muted, style = MaterialTheme.typography.labelMedium)
        }
        if (value != null) {
            Spacer(Modifier.width(8.dp))
            Text(value, color = palette.accent, style = MaterialTheme.typography.labelLarge)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = palette.muted)
    }
}

@Composable
private fun SwitchRow(icon: ImageVector, title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBox(icon)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(desc, color = palette.muted, style = MaterialTheme.typography.labelMedium)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
