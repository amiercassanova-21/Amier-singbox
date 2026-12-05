@file:Suppress("DEPRECATION")

package io.nekohasekai.sagernet.ui.screens

import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.RuleFolder
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiTethering
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.xray.XrayConfigBuilder
import io.nekohasekai.sagernet.ktx.triggerFullRestart
import io.nekohasekai.sagernet.root.RootClient
import io.nekohasekai.sagernet.root.RootManager
import io.nekohasekai.sagernet.ui.apps.AppManagerActivity
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogDestructiveButton
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.BlurContentBox
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.LocalTopInset
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.MtuPickerDialog
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.StoreEditTextPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreListPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreSwitchPref
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore
import io.nekohasekai.sagernet.ui.profile.ConfigEditActivity
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material.icons.rounded.NewReleases
import io.nekohasekai.sagernet.utils.AppUpdateManager
import androidx.compose.material.icons.rounded.Notifications

@Composable
fun SettingsScreen(
    clashApiEnabled: Boolean,
    onOpenTools: () -> Unit,
    onOpenLogcat: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenAbout: () -> Unit,
    onClashApiChanged: (Boolean) -> Unit,
    onHideFromRecentAppsChanged: (Boolean) -> Unit,
    onShowMessage: (String, String?, (() -> Unit)?) -> Unit,
) {
    val context = LocalContext.current
    val rootScope = rememberCoroutineScope()
    val store = rememberComposePreferenceStore(DataStore.configurationStore)

    LaunchedEffect(Unit) { DataStore.initGlobal() }

    fun notifyNeedReload() {
        if (DataStore.serviceState.canStop) {
            onShowMessage(
                context.getString(R.string.need_reload),
                context.getString(R.string.apply),
                { SagerNet.reloadService() },
            )
        }
    }

    fun notifyXrayProviderSelected(selectedValue: String, xrayValue: String = "1") {
        if (selectedValue == xrayValue && !XrayConfigBuilder.isXrayPluginInstalled()) {
            onShowMessage(
                context.getString(R.string.xray_plugin_not_installed_bulletin),
                context.getString(R.string.plugin),
                {
                    context.startActivity(
                        android.content.Intent(context, io.nekohasekai.sagernet.ui.PluginManagerActivity::class.java),
                    )
                },
            )
        } else {
            notifyNeedReload()
        }
    }


    fun notifyNeedRestart() {
        onShowMessage(
            context.getString(R.string.need_restart),
            context.getString(R.string.apply),
            { triggerFullRestart(context) },
        )
    }

    var showMtuDialog by remember { mutableStateOf(false) }
    var showLocalProxyDialog by remember { mutableStateOf(false) }
    var showUrlTestDialog by remember { mutableStateOf(false) }
    var showLogBufDialog by remember { mutableStateOf(false) }
    var showAppendHttpConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showClearCacheConfirm by remember { mutableStateOf(false) }

    val enableHevTun = store.getBoolean(Key.ENABLE_HEV_TUN, false)
    val rulesProvider = store.getString(Key.RULES_PROVIDER, "0").toIntOrNull() ?: 0
    val appendHttpProxy = store.getBoolean(Key.APPEND_HTTP_PROXY, false)

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FloatingTopBar(
                backdrop = topBackdrop,
                title = null,
                actions = {
                    IconButton(onClick = hapticClick(block = onOpenTools), shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Build, contentDescription = stringResource(R.string.menu_tools))
                    }
                    IconButton(onClick = hapticClick(block = onOpenLogcat), shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Terminal, contentDescription = stringResource(R.string.menu_log))
                    }
                    if (clashApiEnabled) {
                        IconButton(onClick = hapticClick(block = onOpenDashboard), shapes = IconButtonDefaults.shapes()) {
                            Icon(Icons.Rounded.Dashboard, contentDescription = stringResource(R.string.menu_dashboard))
                        }
                    }
                    IconButton(onClick = hapticClick(block = onOpenAbout), shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Info, contentDescription = stringResource(R.string.menu_about))
                    }
                },
            )
        },
    ) { pad ->
        BlurContentBox(
            pad = pad,
            backdrop = topBackdrop,
            overrideBottomInset = parentBottomInset,
        ) {
            val topInset = LocalTopInset.current
            val bottomInset = LocalBottomInset.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = topInset + 6.dp, bottom = bottomInset + 8.dp),
            ) {
                // General Settings (App, Privacy & Updates)
                item {
                    PrefCategory(titleRes = R.string.general_settings) {
                        StoreSwitchPref(
                            store = store,
                            key = Key.PERSIST_ACROSS_REBOOT,
                            titleRes = R.string.auto_connect,
                            summaryRes = R.string.auto_connect_summary,
                            icon = Icons.Rounded.RestartAlt,
                            position = ExpressiveGroupPosition.TOP,
                        )
                        StoreListPref(
                            store = store,
                            key = Key.SPEED_INTERVAL,
                            titleRes = R.string.speed_interval,
                            entriesRes = R.array.notification_entry,
                            entryValuesRes = R.array.notification_value,
                            defaultValue = "1000",
                            icon = Icons.Rounded.Speed,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.SHOW_DIRECT_SPEED,
                            icon = Icons.Rounded.TrendingUp,
                            titleRes = R.string.show_direct_speed,
                            summaryRes = R.string.show_direct_speed_sum,
                            defaultValue = true,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.SHOW_GROUP_IN_NOTIFICATION,
                            icon = Icons.Rounded.Notifications,
                            titleRes = R.string.show_group_in_notification,
                            summaryRes = R.string.show_group_in_notification_summary,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.PRIVACY_MODE,
                            icon = Icons.Rounded.Shield,
                            titleRes = R.string.privacy_mode,
                            summaryRes = R.string.privacy_mode_summary,
                            onChanged = {
                                (context as? io.nekohasekai.sagernet.ui.ThemedActivity)?.applyPrivacyMode(it)
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.HIDE_FROM_RECENT_APPS,
                            icon = Icons.Rounded.VisibilityOff,
                            titleRes = R.string.hide_from_recent_apps,
                            summaryRes = R.string.hide_from_recent_apps_summary,
                            onChanged = {
                                onHideFromRecentAppsChanged(it)
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ACQUIRE_WAKE_LOCK,
                            icon = Icons.Rounded.BatteryChargingFull,
                            titleRes = R.string.acquire_wake_lock,
                            summaryRes = R.string.acquire_wake_lock_summary,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.SECURITY_ADVISORY,
                            icon = Icons.Rounded.Warning,
                            titleRes = R.string.security_advisory,
                            summaryRes = R.string.security_advisory_summary,
                            defaultValue = true,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = AppUpdateManager.KEY_AUTO_CHECK,
                            icon = Icons.Rounded.Update,
                            titleRes = R.string.app_update_auto_check,
                            summaryRes = R.string.app_update_auto_check_summary,
                            defaultValue = true,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = AppUpdateManager.KEY_INCLUDE_PREVIEW,
                            icon = Icons.Rounded.NewReleases,
                            titleRes = R.string.app_update_include_preview,
                            summaryRes = R.string.app_update_include_preview_summary,
                            defaultValue = AppUpdateManager.defaultIncludePreview,
                            position = ExpressiveGroupPosition.BOTTOM,
                        )
                    }
                }

                // Route Settings
                item {
                    PrefCategory(titleRes = R.string.cag_route) {
                        val proxyAppsEnabled = store.getBoolean(Key.PROXY_APPS, false)
                        StoreSwitchPref(
                            store = store,
                            key = Key.PROXY_APPS,
                            titleRes = R.string.proxied_apps,
                            summaryRes = R.string.proxied_apps_summary,
                            icon = Icons.Rounded.Apps,
                            position = ExpressiveGroupPosition.TOP,
                            onChanged = { _ ->
                                DataStore.dirty = true
                                notifyNeedReload()
                                true
                            },
                        )
                        if (proxyAppsEnabled) {
                            PrefActionRow(
                                title = stringResource(R.string.apps),
                                summary = stringResource(R.string.proxied_apps_summary),
                                icon = Icons.Rounded.Apps,
                                onClick = {
                                    context.startActivity(Intent(context, AppManagerActivity::class.java))
                                },
                            )
                        }
                        StoreSwitchPref(
                            store = store,
                            key = Key.BYPASS_LAN,
                            defaultValue = true,
                            icon = Icons.Rounded.Lan,
                            titleRes = R.string.route_opt_bypass_lan,
                            summaryRes = R.string.route_opt_bypass_lan_summary,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.BYPASS_LAN_IN_CORE,
                            icon = Icons.Rounded.Hub,
                            titleRes = R.string.bypass_lan_in_core,
                            summaryRes = R.string.bypass_lan_in_core_summary,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreListPref(
                            store = store,
                            key = Key.TRAFFIC_SNIFFING,
                            icon = Icons.Rounded.Radar,
                            titleRes = R.string.traffic_sniffing,
                            entriesRes = R.array.traffic_sniffing_values,
                            entryValuesRes = R.array.int_array_2,
                            defaultValue = "1",
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.RESOLVE_DESTINATION,
                            icon = Icons.Rounded.TravelExplore,
                            titleRes = R.string.resolve_destination,
                            summaryRes = R.string.resolve_destination_summary,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreListPref(
                            store = store,
                            key = Key.IPV6_MODE,
                            icon = Icons.Rounded.SwapHoriz,
                            titleRes = R.string.ipv6,
                            entriesRes = R.array.ipv6_mode,
                            entryValuesRes = R.array.int_array_4,
                            defaultValue = "0",
                            onChanged = { notifyNeedReload() },
                        )
                        StoreListPref(
                            store = store,
                            key = Key.RULES_PROVIDER,
                            titleRes = R.string.route_rules_provider,
                            entriesRes = R.array.rules_dat_provider,
                            entryValuesRes = R.array.int_array_5,
                            defaultValue = "0",
                            icon = Icons.Rounded.RuleFolder,
                        )
                        if (rulesProvider == 4) {
                            StoreEditTextPref(store = store, key = Key.RULES_GEOSITE_URL, titleRes = R.string.rules_geosite_url, icon = Icons.Rounded.Public)
                            StoreEditTextPref(store = store, key = Key.RULES_GEOIP_URL, titleRes = R.string.rules_geoip_url, icon = Icons.Rounded.LocationOn)
                        }
                        StoreEditTextPref(
                            store = store,
                            key = Key.RULES_UPDATE_INTERVAL,
                            icon = Icons.Rounded.Update,
                            titleRes = R.string.ruleset_update_interval,
                            defaultValue = "0",
                            isNumber = true,
                            position = ExpressiveGroupPosition.BOTTOM,
                        )
                    }
                }

                // TLS & Certificates Settings (per-profile TLS options like fragment, fingerprint & cert SHA-256 live in profile edit)
                item {
                    PrefCategory(titleRes = R.string.tls_settings) {
                        StoreListPref(
                            store = store,
                            key = Key.APP_TLS_VERSION,
                            titleRes = R.string.app_tls_version,
                            entriesRes = R.array.app_tls_version,
                            defaultValue = "1.2",
                            icon = Icons.Rounded.VerifiedUser,
                            position = ExpressiveGroupPosition.TOP,
                        )
                        StoreListPref(
                            store = store,
                            key = Key.CERT_PROVIDER,
                            titleRes = R.string.cert_provider,
                            entriesRes = R.array.cert_provider_entries,
                            entryValuesRes = R.array.cert_provider_values,
                            defaultValue = "mozilla",
                            icon = Icons.Rounded.VerifiedUser,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.GLOBAL_ALLOW_INSECURE,
                            titleRes = R.string.global_allow_insecure,
                            summaryRes = R.string.global_allow_insecure_summary,
                            icon = Icons.Rounded.LockOpen,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ALLOW_INSECURE_ON_REQUEST,
                            titleRes = R.string.allow_insecure_on_request_sum,
                            summaryRes = R.string.allow_insecure_on_request_summary,
                            icon = Icons.Rounded.Warning,
                            position = ExpressiveGroupPosition.BOTTOM,
                        )
                    }
                }

                // DNS Settings
                item {
                    val fakeDnsEnabled = store.getBoolean(Key.ENABLE_FAKEDNS, true)
                    val dnsCacheEnabled = store.getBoolean(Key.DNS_CACHE, true)
                    val dnsOptimisticEnabled = store.getBoolean(Key.DNS_OPTIMISTIC, false)
                    PrefCategory(titleRes = R.string.cag_dns) {
                        StoreEditTextPref(
                            store = store,
                            key = Key.REMOTE_DNS,
                            titleRes = R.string.remote_dns,
                            defaultValue = "https://dns.google/dns-query",
                            icon = Icons.Rounded.CloudQueue,
                            position = ExpressiveGroupPosition.TOP,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreListPref(store = store, key = "domain_strategy_for_remote", titleRes = R.string.domain_strategy_for_remote, entriesRes = R.array.dns_network_select, defaultValue = "auto", icon = Icons.Rounded.Cloud)
                        StoreEditTextPref(
                            store = store,
                            key = Key.DIRECT_DNS,
                            titleRes = R.string.direct_dns,
                            defaultValue = "https://223.5.5.5/dns-query",
                            icon = Icons.Rounded.Dns,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreListPref(store = store, key = "domain_strategy_for_direct", titleRes = R.string.domain_strategy_for_direct, entriesRes = R.array.dns_network_select, defaultValue = "auto", icon = Icons.AutoMirrored.Rounded.AltRoute, onChanged = { notifyNeedReload() })
                        StoreListPref(store = store, key = "domain_strategy_for_server", titleRes = R.string.domain_strategy_for_server, entriesRes = R.array.dns_network_select, defaultValue = "auto", icon = Icons.Rounded.Domain)
                        StoreEditTextPref(
                            store = store,
                            key = Key.BOOTSTRAP_DNS,
                            icon = Icons.Rounded.Dns,
                            titleRes = R.string.advanced_bootstrap,
                            dialogMessageRes = R.string.advanced_bootstrap_help,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ENABLE_DNS_ROUTING,
                            icon = Icons.Rounded.AccountTree,
                            titleRes = R.string.enable_dns_routing,
                            summaryRes = R.string.dns_routing_message,
                            defaultValue = true,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ENABLE_FAKEDNS,
                            titleRes = R.string.enable_fakedns,
                            summaryRes = R.string.fakedns_message,
                            defaultValue = true,
                            icon = Icons.Rounded.Policy,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        if (fakeDnsEnabled) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.FAKE_DNS_FOR_ALL,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.fakedns_for_all,
                                summaryRes = R.string.fakedns_for_all_help,
                                onChanged = {
                                    notifyNeedReload()
                                    true
                                },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.FAKE_DNS_RANGE_4,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.fakedns_range_4,
                                defaultValue = "198.18.0.0/15",
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.FAKE_DNS_RANGE_6,
                                icon = Icons.Rounded.Dns,
                                titleRes = R.string.fakedns_range_6,
                                defaultValue = "fc00::/18",
                                onChanged = { notifyNeedReload() },
                            )
                        }
                        StoreSwitchPref(
                            store = store,
                            key = Key.DNS_CACHE,
                            icon = Icons.Rounded.Cached,
                            titleRes = R.string.advanced_dns_cache,
                            summaryRes = R.string.advanced_dns_cache_summary,
                            defaultValue = true,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        if (dnsCacheEnabled) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.DNS_OPTIMISTIC,
                                icon = Icons.Rounded.Bolt,
                                titleRes = R.string.advanced_dns_optimistic,
                                summaryRes = R.string.advanced_dns_optimistic_help,
                                onChanged = {
                                    notifyNeedReload()
                                    true
                                },
                            )
                            if (dnsOptimisticEnabled) {
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.DNS_OPTIMISTIC_CACHE,
                                    icon = Icons.Rounded.Timer,
                                    titleRes = R.string.dns_optimistic_timeout,
                                    dialogMessageRes = R.string.dns_optimistic_timeout_help,
                                    defaultValue = "72h",
                                    onChanged = { notifyNeedReload() },
                                )
                            }
                            StoreEditTextPref(
                                store = store,
                                key = Key.DNS_CACHE_CAPACITY,
                                icon = Icons.Rounded.Storage,
                                titleRes = R.string.advanced_dns_capacity,
                                defaultValue = "4096",
                                isNumber = true,
                                onChanged = { notifyNeedReload() },
                            )
                        }
                        StoreEditTextPref(
                            store = store,
                            key = Key.DNS_QUERY_TIMEOUT,
                            icon = Icons.Rounded.Timer,
                            titleRes = R.string.advanced_dns_timeout,
                            defaultValue = "10",
                            isNumber = true,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.DNS_BLOCK_AAAA,
                            icon = Icons.Rounded.Block,
                            titleRes = R.string.advanced_dns_aaaa,
                            summaryRes = R.string.advanced_dns_aaaa_summary,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.DNS_BLOCK_HTTPS,
                            icon = Icons.Rounded.Block,
                            titleRes = R.string.advanced_dns_https,
                            summaryRes = R.string.advanced_dns_https_help,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.DNS_SYSTEM_HOSTS,
                            icon = Icons.Rounded.Dns,
                            titleRes = R.string.advanced_system_hosts,
                            summaryRes = R.string.advanced_system_hosts_summary,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.DNS_HOSTS,
                            icon = Icons.Rounded.Storage,
                            titleRes = R.string.dns_hosts,
                            dialogMessageRes = R.string.dns_hosts_dialog_message,
                            multiline = true,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.DNS_REVERSE_MAPPING,
                            icon = Icons.Rounded.SwapHoriz,
                            titleRes = R.string.dns_reverse_mapping,
                            summaryRes = R.string.dns_reverse_mapping_summary,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.DNS_CLIENT_SUBNET,
                            icon = Icons.Rounded.Public,
                            titleRes = R.string.dns_client_subnet,
                            dialogMessageRes = R.string.dns_client_subnet_help,
                            defaultValue = "",
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ENABLE_MDNS,
                            icon = Icons.Rounded.Router,
                            titleRes = R.string.enable_mdns,
                            summaryRes = R.string.enable_mdns_summary,
                            position = ExpressiveGroupPosition.BOTTOM,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                    }
                }

                // Inbound & VPN Settings
                item {
                    val allowAccess = store.getBoolean(Key.ALLOW_ACCESS, false)
                    val host = if (allowAccess) "0.0.0.0" else "127.0.0.1"
                    PrefCategory(titleRes = R.string.inbound_settings) {
                        StoreListPref(
                            store = store,
                            key = Key.SERVICE_MODE,
                            titleRes = R.string.service_mode,
                            entriesRes = R.array.service_modes,
                            entryValuesRes = R.array.service_mode_values,
                            defaultValue = Key.MODE_VPN,
                            icon = Icons.Rounded.Tune,
                            position = ExpressiveGroupPosition.TOP,
                            onChanged = { newMode ->
                                if (DataStore.serviceState.started) SagerNet.stopService()
                                if (newMode == Key.MODE_ROOT) {
                                    rootScope.launch {
                                        if (!RootManager.refresh()) {
                                            store.putString(Key.SERVICE_MODE, Key.MODE_VPN)
                                            Toast.makeText(context, R.string.toast_root_required, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ROOT_LAN_SHARING,
                            titleRes = R.string.title_root_lan_sharing,
                            summaryRes = R.string.summary_root_lan_sharing,
                            icon = Icons.Rounded.WifiTethering,
                            onChanged = { enabled ->
                                if (enabled) {
                                    rootScope.launch {
                                        if (!RootManager.refresh()) {
                                            store.putBoolean(Key.ROOT_LAN_SHARING, false)
                                            Toast.makeText(context, R.string.toast_root_required, Toast.LENGTH_SHORT).show()
                                        } else {
                                            notifyNeedReload()
                                        }
                                    }
                                } else {
                                    notifyNeedReload()
                                }
                                true
                            },
                        )
                        if (!enableHevTun) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.AUTO_REDIRECT,
                                titleRes = R.string.auto_redirect,
                                summaryRes = R.string.auto_redirect_summary,
                                icon = Icons.Rounded.AltRoute,
                                onChanged = { enabled ->
                                    if (enabled) {
                                        // Persist only once root is confirmed, so the switch never flickers on.
                                        rootScope.launch {
                                            val hasRoot = withContext(Dispatchers.IO) {
                                                RootClient.checkRootAvailable()
                                            }
                                            if (hasRoot) {
                                                store.putBoolean(Key.AUTO_REDIRECT, true)
                                                notifyNeedReload()
                                            } else {
                                                Toast.makeText(context, R.string.toast_root_required, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        false
                                    } else {
                                        notifyNeedReload()
                                        true
                                    }
                                },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.TUN_IMPLEMENTATION,
                                titleRes = R.string.tun_implementation,
                                entriesRes = R.array.tun_implementation,
                                entryValuesRes = R.array.int_array_4,
                                defaultValue = "3",
                                icon = Icons.Rounded.SettingsEthernet,
                                onChanged = { notifyNeedReload() },
                            )
                        }
                        StoreSwitchPref(
                            store = store,
                            key = Key.ENABLE_HEV_TUN,
                            titleRes = R.string.enable_hev_tun,
                            summaryRes = R.string.enable_hev_tun_summary,
                            icon = Icons.Rounded.Memory,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        PrefActionRow(
                            title = stringResource(R.string.mtu),
                            summary = store.getString(Key.MTU, "9000"),
                            icon = Icons.Rounded.Straighten,
                            onClick = { showMtuDialog = true },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.STRICT_ROUTE,
                            icon = Icons.Rounded.GppGood,
                            titleRes = R.string.strict_route,
                            summaryRes = R.string.strict_route_summary,
                            defaultValue = true,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreListPref(
                            store = store,
                            key = Key.TUN_DNS_MODE,
                            titleRes = R.string.tun_dns_mode,
                            entriesRes = R.array.tun_dns_mode_entries,
                            entryValuesRes = R.array.tun_dns_mode_values,
                            defaultValue = "",
                            icon = Icons.Rounded.Tune,
                            onChanged = { notifyNeedReload() },
                        )
                        if (!enableHevTun) {
                            StoreListPref(
                                store = store,
                                key = Key.TUN_UDP_MAPPING,
                                titleRes = R.string.tun_udp_mapping,
                                entriesRes = R.array.udp_nat_behavior_entries,
                                entryValuesRes = R.array.udp_nat_behavior_values,
                                defaultValue = "",
                                icon = Icons.Rounded.Tune,
                                onChanged = { notifyNeedReload() },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.TUN_UDP_FILTERING,
                                titleRes = R.string.tun_udp_filtering,
                                entriesRes = R.array.udp_nat_behavior_entries,
                                entryValuesRes = R.array.udp_nat_behavior_values,
                                defaultValue = "",
                                icon = Icons.Rounded.Tune,
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.TUN_UDP_NAT_MAX,
                                icon = Icons.Rounded.Numbers,
                                titleRes = R.string.tun_udp_nat_max,
                                dialogMessageRes = R.string.tun_udp_nat_max_help,
                                defaultValue = "0",
                                onChanged = { notifyNeedReload() },
                            )
                        }
                        StoreSwitchPref(
                            store = store,
                            key = Key.ALLOW_APPS_BYPASS_VPN,
                            icon = Icons.AutoMirrored.Rounded.AltRoute,
                            titleRes = R.string.allow_apps_bypass_vpn,
                            summaryRes = R.string.allow_apps_bypass_vpn_help,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.VPN_SESSION_NAME,
                            icon = Icons.Rounded.Badge,
                            titleRes = R.string.vpn_session_name,
                            defaultValue = "",
                            onChanged = { notifyNeedReload() },
                        )
                        if (Build.VERSION.SDK_INT >= 28) {
                            StoreSwitchPref(
                                store = store,
                                key = Key.METERED_NETWORK,
                                icon = Icons.Rounded.DataUsage,
                                titleRes = R.string.metered,
                                summaryRes = R.string.metered_summary,
                            )
                        }
                        PrefActionRow(
                            title = stringResource(R.string.local_proxy_settings),
                            summary = "$host:${store.getString(Key.MIXED_PORT, DataStore.mixedPort.toString()).ifBlank { DataStore.mixedPort.toString() }}",
                            icon = Icons.Rounded.Router,
                            onClick = { showLocalProxyDialog = true },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ALLOW_ACCESS,
                            icon = Icons.Rounded.Lan,
                            titleRes = R.string.allow_access,
                            summaryRes = R.string.allow_access_sum,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.APPEND_HTTP_PROXY,
                            icon = Icons.Rounded.Http,
                            titleRes = R.string.append_http_proxy,
                            summaryRes = R.string.append_http_proxy_sum,
                            onChanged = { newVal ->
                                if (newVal) {
                                    showAppendHttpConfirm = true
                                    false
                                } else {
                                    notifyNeedReload()
                                    true
                                }
                            },
                        )
                        if (appendHttpProxy) {
                            StoreEditTextPref(
                                store = store,
                                key = Key.HTTP_PROXY_BYPASS,
                                icon = Icons.Rounded.DoNotDisturbOn,
                                titleRes = R.string.http_proxy_bypass,
                                dialogMessageRes = R.string.http_proxy_bypass_dialog_message,
                                multiline = true,
                                onChanged = { notifyNeedReload() },
                            )
                        }
                        StoreEditTextPref(
                            store = store,
                            key = Key.LOCAL_DNS_PORT,
                            icon = Icons.Rounded.Dns,
                            titleRes = R.string.local_dns_port,
                            dialogMessageRes = R.string.local_dns_port_help,
                            defaultValue = "0",
                            isNumber = true,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.UDP_TIMEOUT,
                            icon = Icons.Rounded.Timer,
                            titleRes = R.string.udp_timeout_title,
                            dialogMessageRes = R.string.udp_timeout_help,
                            defaultValue = "0",
                            isNumber = true,
                            position = ExpressiveGroupPosition.BOTTOM,
                            onChanged = { notifyNeedReload() },
                        )
                    }
                }

                // Plugin
                item {
                    val installedPluginsSummary = remember {
                        val installed = io.nekohasekai.sagernet.ui.components.dialogs.loadCachedInstalledPluginOptions()
                        if (installed.isEmpty()) null else installed.joinToString(", ") { "${it.pluginId} (${it.provider})" }
                    } ?: stringResource(R.string.no_plugin_found)
                    PrefCategory(titleRes = R.string.plugin) {
                        PrefActionRow(
                            title = stringResource(R.string.installed_plugins),
                            summary = installedPluginsSummary,
                            icon = Icons.Rounded.Extension,
                            position = ExpressiveGroupPosition.TOP,
                            onClick = {
                                context.startActivity(android.content.Intent(context, io.nekohasekai.sagernet.ui.PluginManagerActivity::class.java))
                            },
                        )
                        PrefActionRow(
                            title = stringResource(R.string.protocol_providers),
                            summary = stringResource(R.string.protocol_providers_summary),
                            icon = Icons.Rounded.AccountTree,
                            onClick = {
                                context.startActivity(android.content.Intent(context, io.nekohasekai.sagernet.ui.ProtocolProviderActivity::class.java))
                            },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.UPLOAD_SPEED,
                            icon = Icons.Rounded.Upload,
                            titleRes = R.string.hysteria_upload_mbps,
                            defaultValue = "0",
                            isNumber = true,
                            onChanged = { notifyNeedReload() },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.DOWNLOAD_SPEED,
                            icon = Icons.Rounded.Download,
                            titleRes = R.string.hysteria_download_mbps,
                            defaultValue = "0",
                            isNumber = true,
                            position = ExpressiveGroupPosition.BOTTOM,
                            onChanged = { notifyNeedReload() },
                        )
                    }
                }

                // Connection & IP Test
                item {
                    PrefCategory(titleRes = R.string.cag_connection_test) {
                        val testUrlSummary = store.getString(Key.CONNECTION_TEST_URL, DataStore.connectionTestURL).ifBlank { DataStore.connectionTestURL }
                        val testConcSummary = store.getInt(Key.CONNECTION_TEST_CONCURRENT, DataStore.connectionTestConcurrent)
                        val testTimeoutSummary = store.getInt(Key.CONNECTION_TEST_TIMEOUT, DataStore.connectionTestTimeout)
                        PrefActionRow(
                            title = stringResource(R.string.connection_test_url),
                            summary = "$testUrlSummary (${testConcSummary}x, ${testTimeoutSummary}ms)",
                            icon = Icons.Rounded.NetworkCheck,
                            position = ExpressiveGroupPosition.TOP,
                            onClick = { showUrlTestDialog = true },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.CONNECTION_TEST_UNIFIED_DELAY,
                            icon = Icons.Rounded.NetworkCheck,
                            titleRes = R.string.connection_test_unified_delay,
                            summaryRes = R.string.connection_test_unified_delay_summary,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.CONNECTION_TEST_IGNORE_HANDSHAKE_TIME,
                            icon = Icons.Rounded.Timer,
                            titleRes = R.string.connection_test_ignore_handshake_time,
                            summaryRes = R.string.connection_test_ignore_handshake_time_summary,
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.IP_TEST_SERVERS,
                            icon = Icons.Rounded.Public,
                            titleRes = R.string.ip_test_servers,
                            dialogMessageRes = R.string.ip_test_servers_description,
                            defaultValue = "",
                            multiline = true,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.AUTO_DETECT_IP,
                            icon = Icons.Rounded.TravelExplore,
                            titleRes = R.string.auto_detect_ip,
                            summaryRes = R.string.auto_detect_ip_summary,
                            position = ExpressiveGroupPosition.BOTTOM,
                        )
                    }
                }

                // Core & Debug
                item {
                    val ntpEnabled = store.getBoolean(Key.NTP_ENABLE, false)
                    val coreCacheEnabled = store.getBoolean(Key.CORE_CACHE_FILE, false)
                    val oomKillerEnabled = store.getBoolean(Key.CORE_OOM_KILLER, false)
                    PrefCategory(titleRes = R.string.cag_core_debug) {
                        StoreListPref(
                            store = store,
                            key = Key.LOG_LEVEL,
                            titleRes = R.string.log_level,
                            entriesRes = R.array.log_level,
                            entryValuesRes = R.array.int_array_7,
                            defaultValue = "3",
                            icon = Icons.Rounded.BugReport,
                            position = ExpressiveGroupPosition.TOP,
                            onLongClick = { showLogBufDialog = true },
                            onChanged = { notifyNeedRestart() },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.LOG_MAX_LINE,
                            icon = Icons.Rounded.Storage,
                            titleRes = R.string.log_max_line,
                            defaultValue = "64",
                            isNumber = true,
                        )
                        PrefActionRow(
                            title = stringResource(R.string.custom_config),
                            summary = if (store.getString(Key.GLOBAL_CUSTOM_CONFIG).isBlank()) {
                                stringResource(R.string.not_set)
                            } else {
                                stringResource(R.string.lines, store.getString(Key.GLOBAL_CUSTOM_CONFIG).lines().size)
                            },
                            icon = Icons.Rounded.Layers,
                            onClick = {
                                context.startActivity(
                                    Intent(context, ConfigEditActivity::class.java).apply {
                                        putExtra("key", Key.GLOBAL_CUSTOM_CONFIG)
                                        putExtra("useConfigStore", true)
                                    },
                                )
                            },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.ENABLE_CLASH_API,
                            titleRes = R.string.enable_clash_api,
                            summaryRes = R.string.enable_clash_api_summary,
                            icon = Icons.Rounded.Construction,
                            onChanged = {
                                onClashApiChanged(it)
                                notifyNeedReload()
                                true
                            },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.DEBUG_LISTEN,
                            icon = Icons.Rounded.BugReport,
                            titleRes = R.string.debug_listen,
                            dialogMessageRes = R.string.debug_listen_help,
                            defaultValue = "",
                            onChanged = { notifyNeedReload() },
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.NETWORK_CHANGE_RESET_CONNECTIONS,
                            titleRes = R.string.network_change_reset_connections,
                            summaryRes = R.string.network_change_reset_connections_summary,
                            defaultValue = true,
                            icon = Icons.Rounded.Sync,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.WAKE_RESET_CONNECTIONS,
                            titleRes = R.string.wake_reset_connections,
                            summaryRes = R.string.wake_reset_connections_summary,
                            icon = Icons.Rounded.PowerSettingsNew,
                        )
                        StoreSwitchPref(
                            store = store,
                            key = Key.CORE_CACHE_FILE,
                            icon = Icons.Rounded.Cached,
                            titleRes = R.string.advanced_core_cache,
                            summaryRes = R.string.advanced_core_cache_help,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        if (coreCacheEnabled) {
                            StoreEditTextPref(
                                store = store,
                                key = Key.CORE_CACHE_BUFFER_SIZE,
                                icon = Icons.Rounded.Memory,
                                titleRes = R.string.advanced_core_cache_buffer_size,
                                dialogMessageRes = R.string.advanced_core_cache_buffer_size_help,
                                defaultValue = "1MB",
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.CORE_CACHE_FLUSH_INTERVAL,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.advanced_core_cache_flush_interval,
                                dialogMessageRes = R.string.advanced_core_cache_flush_interval_help,
                                defaultValue = "",
                                onChanged = { notifyNeedReload() },
                            )
                        }
                        StoreSwitchPref(
                            store = store,
                            key = Key.CORE_OOM_KILLER,
                            icon = Icons.Rounded.Memory,
                            titleRes = R.string.advanced_oom_killer,
                            summaryRes = R.string.advanced_oom_killer_help,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        if (oomKillerEnabled) {
                            StoreEditTextPref(
                                store = store,
                                key = Key.CORE_OOM_KILLER_MEMORY_LIMIT,
                                icon = Icons.Rounded.Memory,
                                titleRes = R.string.advanced_oom_killer_memory_limit,
                                dialogMessageRes = R.string.advanced_oom_killer_memory_limit_help,
                                defaultValue = "",
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.CORE_OOM_KILLER_SAFETY_MARGIN,
                                icon = Icons.Rounded.Memory,
                                titleRes = R.string.advanced_oom_killer_safety_margin,
                                dialogMessageRes = R.string.advanced_oom_killer_safety_margin_help,
                                defaultValue = "5MB",
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.CORE_OOM_KILLER_MIN_INTERVAL,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.advanced_oom_killer_min_interval,
                                dialogMessageRes = R.string.advanced_oom_killer_min_interval_help,
                                defaultValue = "100ms",
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.CORE_OOM_KILLER_MAX_INTERVAL,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.advanced_oom_killer_max_interval,
                                dialogMessageRes = R.string.advanced_oom_killer_max_interval_help,
                                defaultValue = "10s",
                                onChanged = { notifyNeedReload() },
                            )
                        }
                        StoreSwitchPref(
                            store = store,
                            key = Key.NTP_ENABLE,
                            icon = Icons.Rounded.Schedule,
                            titleRes = R.string.ntp_enable,
                            summaryRes = R.string.ntp_enable_help,
                            position = if (ntpEnabled) ExpressiveGroupPosition.MIDDLE else ExpressiveGroupPosition.BOTTOM,
                            onChanged = {
                                notifyNeedReload()
                                true
                            },
                        )
                        if (ntpEnabled) {
                            StoreEditTextPref(
                                store = store,
                                key = Key.NTP_ADDRESS,
                                icon = Icons.Rounded.Public,
                                titleRes = R.string.ntp_address,
                                defaultValue = "time.apple.com",
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.NTP_PORT,
                                icon = Icons.Rounded.SettingsInputComponent,
                                titleRes = R.string.ntp_port,
                                defaultValue = "123",
                                isNumber = true,
                                onChanged = { notifyNeedReload() },
                            )
                            StoreEditTextPref(
                                store = store,
                                key = Key.NTP_INTERVAL,
                                icon = Icons.Rounded.Timer,
                                titleRes = R.string.ntp_interval,
                                defaultValue = "30m",
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyNeedReload() },
                            )
                        }
                    }
                }

                // Maintenance
                item {
                    PrefCategory(titleRes = R.string.cag_maintenance) {
                        PrefActionRow(
                            title = stringResource(R.string.reset_settings),
                            summary = stringResource(R.string.reset_settings_summary),
                            icon = Icons.Rounded.Restore,
                            position = ExpressiveGroupPosition.TOP,
                            onClick = { showResetConfirm = true },
                        )
                        PrefActionRow(
                            title = stringResource(R.string.clear_cache),
                            summary = stringResource(R.string.clear_cache_summary),
                            icon = Icons.Rounded.CleaningServices,
                            position = ExpressiveGroupPosition.BOTTOM,
                            onClick = { showClearCacheConfirm = true },
                        )
                    }
                }
            }
        }
    }

    if (showMtuDialog) {
        MtuPickerDialog(
            currentMtu = store.getString(Key.MTU, "9000"),
            presets = stringArrayResource(R.array.mtu_select).toList(),
            onConfirm = { newMtu ->
                store.putString(Key.MTU, newMtu)
                notifyNeedReload()
            },
            onDismiss = { showMtuDialog = false },
        )
    }

    if (showLocalProxyDialog) {
        var portText by remember { mutableStateOf(DataStore.mixedPort.toString()) }
        var username by remember { mutableStateOf(DataStore.mixedUsername) }
        var password by remember { mutableStateOf(DataStore.mixedSecret) }

        AppDialog(
            icon = Icons.Rounded.Router,
            title = stringResource(R.string.local_proxy_settings),
            onDismiss = { showLocalProxyDialog = false },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.pref_help_local_proxy_settings),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = portText,
                        onValueChange = { portText = it.filter(Char::isDigit) },
                        label = { Text("Port") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text(stringResource(R.string.username)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.password)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(android.R.string.ok)) {
                    val p = portText.toIntOrNull()
                    if (p == null || p !in 1..65535) {
                        Toast.makeText(context, R.string.port_out_of_range, Toast.LENGTH_SHORT).show()
                    } else {
                        DataStore.mixedPort = p
                        DataStore.mixedUsername = username.trim()
                        DataStore.configurationStore.putString(Key.MIXED_SECRET, password)
                        showLocalProxyDialog = false
                        notifyNeedReload()
                    }
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) {
                    showLocalProxyDialog = false
                }
            },
        )
    }

    if (showUrlTestDialog) {
        var url by remember { mutableStateOf(DataStore.connectionTestURL) }
        var concurrent by remember { mutableStateOf(DataStore.connectionTestConcurrent.toString()) }
        var timeout by remember { mutableStateOf(DataStore.connectionTestTimeout.toString()) }

        AppDialog(
            icon = Icons.Rounded.NetworkCheck,
            title = stringResource(R.string.connection_test_url),
            onDismiss = { showUrlTestDialog = false },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.pref_help_connection_test_dialog),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL") }, singleLine = true, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = concurrent, onValueChange = { concurrent = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.test_concurrency)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = timeout, onValueChange = { timeout = it.filter(Char::isDigit) }, label = { Text(stringResource(R.string.connection_test_timeout)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(android.R.string.ok)) {
                    val cleanUrl = url.trim().ifBlank { "http://www.gstatic.com/generate_204" }
                    val cleanConc = (concurrent.toIntOrNull() ?: 5).coerceIn(1, 64)
                    val cleanTimeout = (timeout.toIntOrNull() ?: 3000).coerceIn(500, 30000)
                    store.putString(Key.CONNECTION_TEST_URL, cleanUrl)
                    store.putInt(Key.CONNECTION_TEST_CONCURRENT, cleanConc)
                    store.putInt(Key.CONNECTION_TEST_TIMEOUT, cleanTimeout)
                    showUrlTestDialog = false
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) {
                    showUrlTestDialog = false
                }
            },
        )
    }

    if (showLogBufDialog) {
        var buf by remember { mutableStateOf((DataStore.logBufSize.takeIf { it > 0 } ?: 50).toString()) }
        AppDialog(
            icon = Icons.Rounded.BugReport,
            title = "Log buffer size (KB)",
            onDismiss = { showLogBufDialog = false },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.pref_help_log_buf_size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(value = buf, onValueChange = { buf = it.filter(Char::isDigit) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(android.R.string.ok)) {
                    DataStore.logBufSize = (buf.toIntOrNull() ?: 50).coerceAtLeast(1)
                    showLogBufDialog = false
                    notifyNeedRestart()
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) {
                    showLogBufDialog = false
                }
            },
        )
    }

    if (showAppendHttpConfirm) {
        AppDialog(
            icon = Icons.Rounded.Warning,
            title = stringResource(R.string.append_http_proxy_security_title),
            onDismiss = { showAppendHttpConfirm = false },
            text = { Text(stringResource(R.string.append_http_proxy_security_message)) },
            confirmButton = {
                DialogDestructiveButton(label = stringResource(R.string.enable_anyway)) {
                    store.putBoolean(Key.APPEND_HTTP_PROXY, true)
                    showAppendHttpConfirm = false
                    notifyNeedReload()
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) {
                    showAppendHttpConfirm = false
                }
            },
        )
    }

    if (showResetConfirm) {
        AppDialog(
            icon = Icons.Rounded.RestartAlt,
            title = stringResource(R.string.confirm),
            onDismiss = { showResetConfirm = false },
            text = { Text(stringResource(R.string.reset_settings_message)) },
            confirmButton = {
                DialogDestructiveButton(label = stringResource(R.string.yes)) {
                    showResetConfirm = false
                    DataStore.configurationStore.reset()
                    triggerFullRestart(context)
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(R.string.no)) {
                    showResetConfirm = false
                }
            },
        )
    }

    if (showClearCacheConfirm) {
        AppDialog(
            icon = Icons.Rounded.CleaningServices,
            title = stringResource(R.string.clear_cache),
            onDismiss = { showClearCacheConfirm = false },
            text = { Text(stringResource(R.string.clear_cache_confirm)) },
            confirmButton = {
                DialogDestructiveButton(label = stringResource(android.R.string.ok)) {
                    showClearCacheConfirm = false
                    try {
                        clearDirFiles(SagerNet.application.cacheDir, setOf("neko.log"))
                        val rel = File(SagerNet.application.cacheDir.parentFile, "cache")
                        if (rel.exists() && rel.isDirectory) clearDirFiles(rel)
                        Toast.makeText(context, R.string.clear_cache_success, Toast.LENGTH_SHORT).show()
                        notifyNeedReload()
                    } catch (e: Exception) {
                        Toast.makeText(context, context.getString(R.string.clear_cache_failed, e.message), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) {
                    showClearCacheConfirm = false
                }
            },
        )
    }
}

private fun clearDirFiles(dir: File, skipFiles: Set<String> = emptySet()) {
    if (!dir.isDirectory) return
    dir.list()?.forEach { child ->
        val file = File(dir, child)
        if (child == "neko.log") {
            runCatching { file.writeText("") }
        } else if (child !in skipFiles) {
            if (file.isDirectory) clearDirFiles(file, skipFiles) else file.delete()
        }
    }
}
