package io.nekohasekai.sagernet.amier.ui.settings

import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.proxy.AutoPick
import io.nekohasekai.sagernet.amier.widget.AmierWidget
import io.nekohasekai.sagernet.utils.AppLocale
import io.nekohasekai.sagernet.ui.settings.OptionDialog
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Public
import io.nekohasekai.sagernet.amier.settings.NetSettings
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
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
import io.nekohasekai.sagernet.amier.proxy.StablePing
import io.nekohasekai.sagernet.amier.settings.DnsCategory
import io.nekohasekai.sagernet.amier.settings.DnsPreset
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import io.nekohasekai.sagernet.amier.settings.dnsPresetOf
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.RaisedGroup
import io.nekohasekai.sagernet.amier.ui.theme.ScreenHeader
import io.nekohasekai.sagernet.amier.ui.theme.SectionLabel
import io.nekohasekai.sagernet.amier.ui.theme.amierSwitchColors
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.utils.AppUpdateManager

@Composable
private fun presetLabel(p: DnsPreset): String =
    if (p == DnsPreset.CUSTOM) stringResource(R.string.amier_dns_custom) else p.brand

/** Keterangan singkat (untuk pemula) tiap pilihan DNS. */
internal fun dnsDescRes(p: DnsPreset): Int = when (p) {
    DnsPreset.CLOUDFLARE -> R.string.amier_dns_info_cloudflare
    DnsPreset.GOOGLE -> R.string.amier_dns_info_google
    DnsPreset.OPENDNS -> R.string.amier_dns_info_opendns
    DnsPreset.NEXTDNS -> R.string.amier_dns_info_nextdns
    DnsPreset.CONTROLD -> R.string.amier_dns_info_controld
    DnsPreset.ALIDNS -> R.string.amier_dns_info_alidns
    DnsPreset.QUAD9 -> R.string.amier_dns_info_quad9
    DnsPreset.CLOUDFLARE_SECURITY -> R.string.amier_dns_info_cloudflare_security
    DnsPreset.CONTROLD_MALWARE -> R.string.amier_dns_info_controld_malware
    DnsPreset.ADGUARD -> R.string.amier_dns_info_adguard
    DnsPreset.CONTROLD_ADS -> R.string.amier_dns_info_controld_ads
    DnsPreset.ADGUARD_FAMILY -> R.string.amier_dns_info_adguard_family
    DnsPreset.CLOUDFLARE_FAMILY -> R.string.amier_dns_info_cloudflare_family
    DnsPreset.CLEANBROWSING_FAMILY -> R.string.amier_dns_info_cleanbrowsing_family
    DnsPreset.OPENDNS_FAMILY -> R.string.amier_dns_info_opendns_family
    DnsPreset.CUSTOM -> R.string.amier_dns_info_custom
}

@Composable
private fun categoryLabel(c: DnsCategory): String = stringResource(
    when (c) {
        DnsCategory.PLAIN -> R.string.amier_dns_cat_plain
        DnsCategory.MALWARE -> R.string.amier_dns_cat_malware
        DnsCategory.ADS -> R.string.amier_dns_cat_ads
        DnsCategory.FAMILY -> R.string.amier_dns_cat_family
        DnsCategory.CUSTOM -> R.string.amier_dns_custom
    },
)

/** Dialog pilihan DNS (dipakai Pengaturan & pintasan Beranda). `onSave` hanya dipanggil bila nilainya berubah. */
@Composable
internal fun DnsPickerDialog(current: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    val palette = LocalAmierPalette.current
    var selected by remember { mutableStateOf(dnsPresetOf(current)) }
    var custom by remember { mutableStateOf(if (dnsPresetOf(current) == DnsPreset.CUSTOM) current else "") }
    AppDialog(
        icon = Icons.Rounded.Dns,
        title = stringResource(R.string.amier_dns),
        onDismiss = onDismiss,
        text = {
            Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
                DnsPreset.entries.groupBy { it.category }.forEach { (cat, presets) ->
                    if (cat != DnsCategory.CUSTOM) {
                        Text(
                            categoryLabel(cat),
                            color = palette.muted,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                        )
                    }
                    presets.forEach { p ->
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
                                Text(stringResource(dnsDescRes(p)), style = MaterialTheme.typography.labelSmall, color = palette.muted)
                                if (p != DnsPreset.CUSTOM) {
                                    Text(
                                        p.address,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 11.sp,
                                        color = palette.muted,
                                    )
                                }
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
                onDismiss()
                if (value != current) onSave(value)
            }
        },
        dismissButton = { DialogCancelButton(label = stringResource(android.R.string.cancel), onClick = onDismiss) },
    )
}

/**
 * Pengaturan Amier: setelan yang sering dipakai. Semua setelan lain tetap di layar
 * Pengaturan MeowBox lewat "Semua setelan lanjutan".
 */
@Composable
fun AmierSettingsScreen(
    onShowMessage: (String) -> Unit,
    onOpenApps: () -> Unit,
    onOpenQuota: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAdvanced: () -> Unit,
    onBack: () -> Unit = {},
    onOpenBackup: () -> Unit = {},
    onOpenRules: () -> Unit = {},
) {
    val palette = LocalAmierPalette.current
    val reloadMsg = stringResource(R.string.amier_applied_reload)
    var autoConnect by remember { mutableStateOf(DataStore.persistAcrossReboot) }
    var remoteDns by remember { mutableStateOf(DataStore.remoteDns) }
    var autoUpdate by remember { mutableStateOf(AppUpdateManager.autoCheckEnabled) }
    var showDns by remember { mutableStateOf(false) }
    var showStable by remember { mutableStateOf(false) }
    var showBalance by remember { mutableStateOf(false) }
    var balanceMax by remember { mutableStateOf(DataStore.amierBalanceMax) }
    var balanceByScore by remember { mutableStateOf(DataStore.amierBalanceByScore) }
    val languageEntries = stringArrayResource(R.array.language_entries)
    val languageValues = stringArrayResource(R.array.language_values)
    var language by remember { mutableStateOf(AppLocale.supportedTag(DataStore.appLanguage)) }
    val languageLabel = languageValues.indexOf(language).takeIf { it in languageEntries.indices }?.let { languageEntries[it] } ?: language
    var showLanguage by remember { mutableStateOf(false) }
    var notifySpeed by remember { mutableStateOf(DataStore.amierNotifySpeed) }
    var notifyUsage by remember { mutableStateOf(DataStore.amierNotifyUsage) }
    var ipv6 by remember { mutableStateOf(NetSettings.ipv6On(DataStore.ipv6Mode)) }
    var bypassLan by remember { mutableStateOf(DataStore.bypassLan) }
    var mtu by remember { mutableStateOf(DataStore.mtu) }
    var showMtu by remember { mutableStateOf(false) }
    var expert by remember { mutableStateOf(DataStore.amierExpert) }
    var wifiPause by remember { mutableStateOf(DataStore.amierWifiPause) }
    var pingSaver by remember { mutableStateOf(DataStore.amierPingSaver.coerceIn(0, 2)) }
    var showPingSaver by remember { mutableStateOf(false) }
    val pingSaverLabels = listOf(
        stringResource(R.string.amier_ping_saver_normal) to stringResource(R.string.amier_ping_saver_normal_desc),
        stringResource(R.string.amier_ping_saver_on) to stringResource(R.string.amier_ping_saver_on_desc),
        stringResource(R.string.amier_ping_saver_extra) to stringResource(R.string.amier_ping_saver_extra_desc),
    )
    var stableInterval by remember { mutableStateOf(StablePing.clampIntervalMinutes(DataStore.amierStableInterval)) }
    var stableSwitch by remember { mutableStateOf(StablePing.clampSwitchPercent(DataStore.amierStableSwitch)) }
    var stableMax by remember { mutableStateOf(StablePing.clampMaxMembers(DataStore.amierStableMax)) }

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
        ScreenHeader(stringResource(R.string.amier_settings_title), onBack)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.amier_settings_intro), color = palette.muted, style = MaterialTheme.typography.bodySmall)

        Section(stringResource(R.string.amier_section_general)) {
            SwitchRow(Icons.Rounded.RestartAlt, stringResource(R.string.auto_connect), stringResource(R.string.auto_connect_summary), autoConnect) {
                autoConnect = it
                DataStore.configurationStore.putBoolean(Key.PERSIST_ACROSS_REBOOT, it)
            }
            Divider()
            NavRow(Icons.Rounded.Language, stringResource(R.string.language), stringResource(R.string.amier_language_desc), value = languageLabel) { showLanguage = true }
        }

        Section(stringResource(R.string.amier_section_notification)) {
            SwitchRow(Icons.Rounded.Speed, stringResource(R.string.amier_speed), stringResource(R.string.amier_notify_speed_desc), notifySpeed) {
                notifySpeed = it
                DataStore.amierNotifySpeed = it
            }
            Divider()
            SwitchRow(Icons.Rounded.BarChart, stringResource(R.string.amier_notify_usage), stringResource(R.string.amier_notify_usage_desc), notifyUsage) {
                notifyUsage = it
                DataStore.amierNotifyUsage = it
            }
        }

        Section(stringResource(R.string.amier_section_connection)) {
            NavRow(
                Icons.Rounded.Dns,
                stringResource(R.string.amier_dns),
                stringResource(R.string.amier_dns_desc),
                value = presetLabel(dnsPresetOf(remoteDns)),
            ) { showDns = true }
            Divider()
            NavRow(Icons.Rounded.AccountTree, stringResource(R.string.amier_rules), stringResource(R.string.amier_rules_desc), onClick = onOpenRules)
            Divider()
            NavRow(Icons.Rounded.Apps, stringResource(R.string.amier_apps_vpn), stringResource(R.string.amier_apps_vpn_settings_desc), onClick = onOpenApps)
            Divider()
            NavRow(Icons.Rounded.BarChart, stringResource(R.string.amier_quota_reset), stringResource(R.string.amier_quota_reset_desc), onClick = onOpenQuota)
            Divider()
            NavRow(
                Icons.Rounded.Speed,
                stringResource(R.string.amier_ping_saver),
                stringResource(R.string.amier_ping_saver_desc),
                value = pingSaverLabels[pingSaver].first.substringBefore(" ("),
            ) { showPingSaver = true }
            Divider()
            NavRow(
                Icons.Rounded.Speed,
                stringResource(R.string.amier_stable_settings),
                stringResource(R.string.amier_stable_settings_desc),
                value = stringResource(R.string.amier_stable_value, stableInterval, stableSwitch, stableMax),
            ) { showStable = true }
            Divider()
            NavRow(
                Icons.Rounded.Speed,
                stringResource(R.string.amier_balance_size),
                stringResource(R.string.amier_balance_size_desc),
                value = balanceMax.toString(),
            ) { showBalance = true }
            Divider()
            SwitchRow(Icons.Rounded.Speed, stringResource(R.string.amier_balance_by_score), stringResource(R.string.amier_balance_by_score_desc), balanceByScore) {
                balanceByScore = it
                DataStore.amierBalanceByScore = it
                if (DataStore.amierSelectMode == SelectMode.LOAD_BALANCE.ordinal) reloadIfRunning()
            }
            Divider()
            SwitchRow(Icons.Rounded.Wifi, stringResource(R.string.amier_wifi_pause), stringResource(R.string.amier_wifi_pause_desc), wifiPause) {
                wifiPause = it
                DataStore.amierWifiPause = it
                reloadIfRunning()
            }
            Divider()
            SwitchRow(Icons.Rounded.Public, stringResource(R.string.amier_ipv6), stringResource(R.string.amier_ipv6_desc), ipv6) {
                ipv6 = it
                DataStore.ipv6Mode = NetSettings.ipv6ModeFor(it)
                reloadIfRunning()
            }
            Divider()
            SwitchRow(Icons.Rounded.Router, stringResource(R.string.amier_bypass_lan), stringResource(R.string.amier_bypass_lan_desc), bypassLan) {
                bypassLan = it
                DataStore.bypassLan = it
                reloadIfRunning()
            }
            Divider()
            NavRow(Icons.Rounded.SettingsEthernet, stringResource(R.string.amier_mtu), stringResource(R.string.amier_mtu_desc), value = mtu.toString()) { showMtu = true }
        }

        Section(stringResource(R.string.amier_section_backup_app)) {
            NavRow(Icons.Rounded.Backup, stringResource(R.string.amier_backup_restore), stringResource(R.string.amier_backup_restore_desc), onClick = onOpenBackup)
        }

        Section(stringResource(R.string.amier_section_app)) {
            SwitchRow(Icons.Rounded.Update, stringResource(R.string.amier_auto_update), stringResource(R.string.amier_auto_update_desc), autoUpdate) {
                autoUpdate = it
                AppUpdateManager.autoCheckEnabled = it
            }
            Divider()
            NavRow(Icons.Rounded.Info, stringResource(R.string.amier_about_update), stringResource(R.string.amier_about_desc), onClick = onOpenAbout)
            Divider()
            SwitchRow(Icons.Rounded.Engineering, stringResource(R.string.amier_expert), stringResource(R.string.amier_expert_desc), expert) {
                expert = it
                DataStore.amierExpert = it
            }
            if (expert) {
                Divider()
                NavRow(Icons.Rounded.Tune, stringResource(R.string.amier_advanced_expert), stringResource(R.string.amier_advanced_expert_desc), onClick = onOpenAdvanced)
            }
        }
    }

    if (showLanguage) {
        OptionDialog(
            icon = Icons.Rounded.Language,
            title = stringResource(R.string.language),
            options = languageValues.toList(),
            selected = language,
            label = { v -> languageValues.indexOf(v).takeIf { it in languageEntries.indices }?.let { languageEntries[it] } ?: v },
            onSelect = { v ->
                language = v
                DataStore.configurationStore.putString(Key.APP_LANGUAGE, v)
                AppLocale.apply(v)
                AmierWidget.refresh(SagerNet.application)
            },
            onDismiss = { showLanguage = false },
        )
    }

    if (showMtu) {
        var text by remember { mutableStateOf(mtu.toString()) }
        AppDialog(
            icon = Icons.Rounded.SettingsEthernet,
            title = stringResource(R.string.amier_mtu),
            onDismiss = { showMtu = false },
            text = { NumberField(stringResource(R.string.amier_mtu_field), text) { text = it } },
            confirmButton = {
                DialogConfirmButton(label = stringResource(R.string.amier_save)) {
                    val v = NetSettings.clampMtu(text.trim().toIntOrNull() ?: mtu)
                    showMtu = false
                    if (v != mtu) {
                        mtu = v
                        DataStore.mtu = v
                        reloadIfRunning()
                    }
                }
            },
            dismissButton = { DialogCancelButton(label = stringResource(android.R.string.cancel)) { showMtu = false } },
        )
    }

    if (showStable) {
        var interval by remember { mutableStateOf(stableInterval.toString()) }
        var switch by remember { mutableStateOf(stableSwitch.toString()) }
        var max by remember { mutableStateOf(stableMax.toString()) }
        AppDialog(
            icon = Icons.Rounded.Speed,
            title = stringResource(R.string.amier_stable_settings),
            onDismiss = { showStable = false },
            text = {
                Column {
                    NumberField(stringResource(R.string.amier_stable_interval), interval) { interval = it }
                    NumberField(stringResource(R.string.amier_stable_switch), switch) { switch = it }
                    NumberField(stringResource(R.string.amier_stable_max), max) { max = it }
                }
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(R.string.amier_save)) {
                    // Nilai di luar batas disesuaikan otomatis ke batas terdekat.
                    stableInterval = StablePing.clampIntervalMinutes(interval.trim().toIntOrNull() ?: stableInterval)
                    stableSwitch = StablePing.clampSwitchPercent(switch.trim().toIntOrNull() ?: stableSwitch)
                    stableMax = StablePing.clampMaxMembers(max.trim().toIntOrNull() ?: stableMax)
                    DataStore.amierStableInterval = stableInterval
                    DataStore.amierStableSwitch = stableSwitch
                    DataStore.amierStableMax = stableMax
                    showStable = false
                    val mode = SelectMode.entries.getOrNull(DataStore.amierSelectMode)
                    if (mode == SelectMode.STABLE_PING || mode == SelectMode.BEST_PING) reloadIfRunning()
                }
            },
            dismissButton = { DialogCancelButton(label = stringResource(android.R.string.cancel)) { showStable = false } },
        )
    }

    if (showPingSaver) {
        OptionDialog(
            icon = Icons.Rounded.Speed,
            title = stringResource(R.string.amier_ping_saver),
            options = listOf(0, 1, 2),
            selected = pingSaver,
            label = { pingSaverLabels[it].let { (name, desc) -> "$name\n$desc" } },
            onSelect = { pingSaver = it },
            onDismiss = {
                showPingSaver = false
                if (pingSaver != DataStore.amierPingSaver) {
                    DataStore.amierPingSaver = pingSaver
                    if (DataStore.amierSelectMode != SelectMode.MANUAL.ordinal) reloadIfRunning()
                }
            },
        )
    }

    if (showBalance) {
        OptionDialog(
            icon = Icons.Rounded.Speed,
            title = stringResource(R.string.amier_balance_size),
            options = AutoPick.BALANCE_SIZES,
            selected = balanceMax,
            label = { it.toString() },
            onSelect = { balanceMax = it },
            onDismiss = {
                showBalance = false
                if (balanceMax != DataStore.amierBalanceMax) {
                    DataStore.amierBalanceMax = balanceMax
                    if (DataStore.amierSelectMode == SelectMode.LOAD_BALANCE.ordinal) reloadIfRunning()
                }
            },
        )
    }

    if (showDns) {
        DnsPickerDialog(remoteDns, onDismiss = { showDns = false }) { value ->
            DataStore.remoteDns = value
            remoteDns = value
            reloadIfRunning()
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    )
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    SectionLabel(title)
    RaisedGroup { content() }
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
        Switch(checked = checked, onCheckedChange = onChange, colors = amierSwitchColors())
    }
}
