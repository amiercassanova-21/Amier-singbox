package io.nekohasekai.sagernet.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.Input
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.RuleFolder
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExtendedFloatingActionButton
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.RuleEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.apps.AppListActivity
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogDestructiveButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogOptionRow
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.navigation.rememberFabExpanded
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.StoreEditTextPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreListPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreSwitchPref
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore
import io.nekohasekai.sagernet.ui.profile.ConfigEditActivity
import androidx.compose.material3.IconButtonDefaults

class RouteSettingsActivity : ThemedActivity() {

    companion object {
        const val EXTRA_ROUTE_ID = "id"
        const val EXTRA_PACKAGE_NAME = "pkg"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val editingId = intent.getLongExtra(EXTRA_ROUTE_ID, 0L)
        val pkgName = intent.getStringExtra(EXTRA_PACKAGE_NAME)
        DataStore.editingId = editingId

        val initialEntity = if (editingId == 0L) {
            RuleEntity().apply {
                if (!pkgName.isNullOrBlank()) packages = setOf(pkgName)
            }
        } else {
            SagerDatabase.rulesDao.getById(editingId) ?: RuleEntity()
        }
        DataStore.routeName = initialEntity.name
        DataStore.routeDomain = initialEntity.domains
        DataStore.routeIP = initialEntity.ip
        DataStore.routePort = initialEntity.port
        DataStore.routeSourcePort = initialEntity.sourcePort
        DataStore.routeNetwork = initialEntity.network
        DataStore.routeSource = initialEntity.source
        DataStore.routeProtocol = initialEntity.protocol
        DataStore.routeRuleset = initialEntity.ruleset
        val initialOutboundMode = when (initialEntity.outbound) {
            0L -> 0
            -1L -> 1
            -2L -> 2
            else -> 3
        }
        DataStore.routeOutbound = initialOutboundMode
        DataStore.routeOutboundRule = initialEntity.outbound
        DataStore.routePackages = initialEntity.packages.joinToString("\n")
        DataStore.serverConfig = initialEntity.config
        val cache = DataStore.profileCacheStore
        cache.putString("routeAction", initialEntity.action.ifBlank { "route" })
        cache.putBoolean("routeInvert", initialEntity.invert)
        cache.putString("routeSsid", initialEntity.ssid)
        cache.putString("routeBssid", initialEntity.bssid)
        cache.putString("routeClashMode", initialEntity.clashMode)
        cache.putString("routeClientType", initialEntity.clientType)
        cache.putString("routePackageNameRegex", initialEntity.packageNameRegex)
        cache.putString("routeNetworkType", initialEntity.networkType)
        cache.putBoolean("routeNetworkIsExpensive", initialEntity.networkIsExpensive)
        cache.putString("routeNetworkInterfaceAddress", initialEntity.networkInterfaceAddress)
        cache.putString(Key.ROUTE_DNS_SERVER_ADDRESS, initialEntity.dnsServerAddress)
        cache.putString(Key.ROUTE_DNS_SEARCH_DOMAIN, initialEntity.dnsSearchDomain)
        cache.putBoolean("routeDnsOnly", initialEntity.dnsOnly)
        cache.putString("routeOverrideAddress", initialEntity.overrideAddress)
        cache.putString("routeOverridePort", if (initialEntity.overridePort > 0) initialEntity.overridePort.toString() else "")
        cache.putBoolean("routeTlsFragment", initialEntity.tlsFragment)
        cache.putString("routeTlsFragmentFallbackDelay", initialEntity.tlsFragmentFallbackDelay)
        cache.putBoolean("routeTlsRecordFragment", initialEntity.tlsRecordFragment)
        cache.putString("routeTlsSpoof", initialEntity.tlsSpoof)
        cache.putString("routeTlsSpoofMethod", initialEntity.tlsSpoofMethod)
        cache.putString("routeResolveStrategy", initialEntity.resolveStrategy)
        cache.putBoolean("routeResolveDisableCache", initialEntity.resolveDisableCache)
        cache.putString("routeResolveRewriteTTL", if (initialEntity.resolveRewriteTTL > 0) initialEntity.resolveRewriteTTL.toString() else "")
        cache.putString("routeResolveClientSubnet", initialEntity.resolveClientSubnet)
        cache.putString("routeSniffTimeout", initialEntity.sniffTimeout)
        cache.putString("routeSniffers", initialEntity.sniffers)
        cache.putString("routeCustomDnsConfig", initialEntity.customDnsConfig)
        DataStore.dirty = false

        setComposeContent {
            val context = LocalContext.current
            val store = rememberComposePreferenceStore(DataStore.profileCacheStore, markProfileDirty = true)

            var outboundMode by remember { mutableIntStateOf(initialOutboundMode) }
            var outboundProfileId by remember { mutableLongStateOf(initialEntity.outbound) }
            var showOutboundDialog by remember { mutableStateOf(false) }
            var showUnsavedDialog by remember { mutableStateOf(false) }
            var showDeleteDialog by remember { mutableStateOf(false) }

            val selectProfileLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val id = result.data?.getLongExtra(ProfileSelectActivity.EXTRA_PROFILE_ID, 0L) ?: 0L
                    if (id > 0L) {
                        outboundMode = 3
                        outboundProfileId = id
                        DataStore.routeOutbound = 3
                        DataStore.routeOutboundRule = id
                        DataStore.dirty = true
                    }
                }
            }

            val outboundSummary = remember(outboundMode, outboundProfileId) {
                when (outboundMode) {
                    0 -> context.getString(R.string.route_proxy)

                    1 -> context.getString(R.string.route_bypass)

                    2 -> context.getString(R.string.route_block)

                    else -> ProfileManager.getProfile(outboundProfileId)?.displayName()
                        ?: context.getString(R.string.select_profile)
                }
            }

            val backdrop = rememberBlurBackdrop()
            val topInset = floatingTopBarSpace()
            val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val listState = rememberLazyListState()
            val fabExpanded = rememberFabExpanded(listState)

            fun saveRoute() {
                runOnDefaultDispatcher {
                    val entity = if (editingId == 0L) {
                        RuleEntity(enabled = true)
                    } else {
                        SagerDatabase.rulesDao.getById(editingId) ?: RuleEntity(enabled = true)
                    }
                    entity.name = DataStore.routeName
                    entity.domains = DataStore.routeDomain
                    entity.ip = DataStore.routeIP
                    entity.port = DataStore.routePort
                    entity.sourcePort = DataStore.routeSourcePort
                    entity.network = DataStore.routeNetwork
                    entity.source = DataStore.routeSource
                    entity.protocol = DataStore.routeProtocol
                    entity.ruleset = DataStore.routeRuleset
                    entity.packages = DataStore.routePackages.lineSequence()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .toSet()
                    entity.config = DataStore.serverConfig
                    val c = DataStore.profileCacheStore
                    val act = c.getString("routeAction").orEmpty()
                    entity.action = if (act == "route") "" else act
                    entity.invert = c.getBoolean("routeInvert", false)
                    entity.ssid = c.getString("routeSsid").orEmpty()
                    entity.bssid = c.getString("routeBssid").orEmpty()
                    entity.clashMode = c.getString("routeClashMode").orEmpty()
                    entity.clientType = c.getString("routeClientType").orEmpty()
                    entity.packageNameRegex = c.getString("routePackageNameRegex").orEmpty()
                    entity.networkType = c.getString("routeNetworkType").orEmpty()
                    entity.networkIsExpensive = c.getBoolean("routeNetworkIsExpensive", false)
                    entity.networkInterfaceAddress = c.getString("routeNetworkInterfaceAddress").orEmpty()
                    entity.dnsServerAddress = c.getString(Key.ROUTE_DNS_SERVER_ADDRESS).orEmpty()
                    entity.dnsSearchDomain = c.getString(Key.ROUTE_DNS_SEARCH_DOMAIN).orEmpty()
                    entity.dnsOnly = c.getBoolean("routeDnsOnly", false)
                    entity.overrideAddress = c.getString("routeOverrideAddress").orEmpty()
                    entity.overridePort = c.getString("routeOverridePort").orEmpty().toIntOrNull() ?: 0
                    entity.tlsFragment = c.getBoolean("routeTlsFragment", false)
                    entity.tlsFragmentFallbackDelay = c.getString("routeTlsFragmentFallbackDelay").orEmpty()
                    entity.tlsRecordFragment = c.getBoolean("routeTlsRecordFragment", false)
                    entity.tlsSpoof = c.getString("routeTlsSpoof").orEmpty()
                    entity.tlsSpoofMethod = c.getString("routeTlsSpoofMethod").orEmpty()
                    entity.resolveStrategy = c.getString("routeResolveStrategy").orEmpty()
                    entity.resolveDisableCache = c.getBoolean("routeResolveDisableCache", false)
                    entity.resolveRewriteTTL = c.getString("routeResolveRewriteTTL").orEmpty().toIntOrNull() ?: 0
                    entity.resolveClientSubnet = c.getString("routeResolveClientSubnet").orEmpty()
                    entity.sniffTimeout = c.getString("routeSniffTimeout").orEmpty()
                    entity.sniffers = c.getString("routeSniffers").orEmpty()
                    entity.customDnsConfig = c.getString("routeCustomDnsConfig").orEmpty()
                    entity.outbound = when (outboundMode) {
                        0 -> 0L
                        1 -> -1L
                        2 -> -2L
                        else -> outboundProfileId
                    }
                    if (editingId == 0L) {
                        ProfileManager.createRule(entity)
                    } else {
                        ProfileManager.updateRule(entity)
                    }
                    onMainDispatcher { finish() }
                }
            }

            BackHandler(enabled = DataStore.dirty) {
                showUnsavedDialog = true
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenContainerColor()),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop),
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = topInset + 6.dp,
                            bottom = navBarInset + 80.dp,
                        ),
                    ) {
                        item {
                            PrefCategory(titleRes = R.string.route_name) {
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_NAME,
                                    titleRes = R.string.route_name,
                                    icon = Icons.Rounded.Title,
                                    position = ExpressiveGroupPosition.TOP,
                                )
                                PrefActionRow(
                                    title = stringResource(R.string.custom_config),
                                    summary = store.getString(Key.SERVER_CONFIG, "").ifBlank { stringResource(R.string.not_set) },
                                    icon = Icons.Rounded.Layers,
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, ConfigEditActivity::class.java).apply {
                                                putExtra("key", Key.SERVER_CONFIG)
                                            },
                                        )
                                    },
                                )
                                PrefActionRow(
                                    title = stringResource(R.string.route_custom_dns_config),
                                    summary = store.getString(Key.ROUTE_CUSTOM_DNS_CONFIG, "").ifBlank { stringResource(R.string.not_set) },
                                    icon = Icons.Rounded.Dns,
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, ConfigEditActivity::class.java).apply {
                                                putExtra("key", "routeCustomDnsConfig")
                                            },
                                        )
                                    },
                                )
                            }
                        }

                        item {
                            PrefCategory(titleRes = R.string.cag_route) {
                                val pkgCount = store.getString(Key.ROUTE_PACKAGES, "")
                                    .lineSequence().count { it.isNotBlank() }
                                PrefActionRow(
                                    title = stringResource(R.string.apps),
                                    summary = if (pkgCount == 0) stringResource(R.string.not_set) else "$pkgCount selected",
                                    icon = Icons.Rounded.Apps,
                                    position = ExpressiveGroupPosition.TOP,
                                    onClick = {
                                        context.startActivity(Intent(context, AppListActivity::class.java))
                                    },
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_DOMAIN,
                                    titleRes = R.string.route_domain,
                                    icon = Icons.Rounded.Domain,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_IP,
                                    icon = Icons.Rounded.LocationOn,
                                    titleRes = R.string.route_ip,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_PORT,
                                    icon = Icons.Rounded.SettingsInputComponent,
                                    titleRes = R.string.route_port,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_SOURCE,
                                    icon = Icons.Rounded.MyLocation,
                                    titleRes = R.string.route_source,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_SOURCE_PORT,
                                    icon = Icons.AutoMirrored.Rounded.Input,
                                    titleRes = R.string.route_source_port,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_RULESET,
                                    titleRes = R.string.route_ruleset,
                                    icon = Icons.Rounded.RuleFolder,
                                    multiline = true,
                                )
                                StoreListPref(
                                    store = store,
                                    key = Key.ROUTE_NETWORK,
                                    icon = Icons.Rounded.Lan,
                                    titleRes = R.string.route_network,
                                    entriesRes = R.array.route_protocol_entry,
                                    entryValuesRes = R.array.route_protocol_value,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_PROTOCOL,
                                    icon = Icons.Rounded.Http,
                                    titleRes = R.string.route_protocol,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_SSID,
                                    icon = Icons.Rounded.Wifi,
                                    titleRes = R.string.route_ssid,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_BSSID,
                                    icon = Icons.Rounded.Wifi,
                                    titleRes = R.string.route_bssid,
                                )
                                // Mode Clash hanya bisa diganti lewat dasbor yang sudah dihapus: tampil untuk aturan lama yang memakainya.
                                if (initialEntity.clashMode.isNotBlank()) {
                                    StoreEditTextPref(
                                        store = store,
                                        key = Key.ROUTE_CLASH_MODE,
                                        icon = Icons.Rounded.Tune,
                                        titleRes = R.string.route_clash_mode,
                                    )
                                }
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_CLIENT_TYPE,
                                    icon = Icons.Rounded.Public,
                                    titleRes = R.string.route_client_type,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_PACKAGE_NAME_REGEX,
                                    icon = Icons.Rounded.Apps,
                                    titleRes = R.string.route_package_name_regex,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_NETWORK_TYPE,
                                    icon = Icons.Rounded.Lan,
                                    titleRes = R.string.route_network_type,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_NETWORK_INTERFACE_ADDRESS,
                                    icon = Icons.Rounded.Lan,
                                    titleRes = R.string.route_network_interface_address,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_DNS_SERVER_ADDRESS,
                                    icon = Icons.Rounded.Dns,
                                    titleRes = R.string.route_dns_server_address,
                                    multiline = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.ROUTE_DNS_SEARCH_DOMAIN,
                                    icon = Icons.Rounded.Dns,
                                    titleRes = R.string.route_dns_search_domain,
                                    multiline = true,
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.ROUTE_NETWORK_IS_EXPENSIVE,
                                    icon = Icons.Rounded.Wifi,
                                    titleRes = R.string.route_network_expensive,
                                    summaryRes = R.string.route_network_expensive_summary,
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.ROUTE_DNS_ONLY,
                                    icon = Icons.Rounded.Dns,
                                    titleRes = R.string.route_dns_only,
                                    summaryRes = R.string.route_dns_only_summary,
                                )
                                StoreSwitchPref(
                                    store = store,
                                    key = Key.ROUTE_INVERT,
                                    icon = Icons.AutoMirrored.Rounded.AltRoute,
                                    titleRes = R.string.route_invert,
                                    summaryRes = R.string.route_invert_summary,
                                )
                                val currentAction = store.getString(Key.ROUTE_ACTION, "route").ifBlank { "route" }
                                StoreListPref(
                                    store = store,
                                    key = Key.ROUTE_ACTION,
                                    icon = Icons.AutoMirrored.Rounded.AltRoute,
                                    titleRes = R.string.route_action,
                                    entriesRes = R.array.route_action_entries,
                                    entryValuesRes = R.array.route_action_values,
                                    defaultValue = "route",
                                    position = if (currentAction in setOf("hijack-dns", "reject")) ExpressiveGroupPosition.BOTTOM else ExpressiveGroupPosition.MIDDLE,
                                )
                                when (currentAction) {
                                    "route" -> {
                                        PrefActionRow(
                                            title = stringResource(R.string.route_outbound),
                                            summary = outboundSummary,
                                            icon = Icons.Rounded.Router,
                                            position = ExpressiveGroupPosition.BOTTOM,
                                            onClick = { showOutboundDialog = true },
                                        )
                                    }

                                    "route-options" -> {
                                        StoreEditTextPref(store = store, key = Key.ROUTE_OVERRIDE_ADDRESS, icon = Icons.Rounded.Public, titleRes = R.string.route_override_address)
                                        StoreEditTextPref(store = store, key = Key.ROUTE_OVERRIDE_PORT, icon = Icons.Rounded.SettingsInputComponent, titleRes = R.string.route_override_port, isNumber = true)
                                        StoreSwitchPref(store = store, key = Key.ROUTE_TLS_FRAGMENT, icon = Icons.Rounded.Tune, titleRes = R.string.route_tls_fragment, summaryRes = R.string.route_tls_fragment_summary)
                                        StoreEditTextPref(store = store, key = Key.ROUTE_TLS_FRAGMENT_FALLBACK_DELAY, icon = Icons.Rounded.Timer, titleRes = R.string.route_tls_fragment_delay)
                                        StoreSwitchPref(store = store, key = Key.ROUTE_TLS_RECORD_FRAGMENT, icon = Icons.Rounded.Tune, titleRes = R.string.route_tls_record_fragment, summaryRes = R.string.route_tls_record_fragment_summary)
                                        StoreEditTextPref(store = store, key = Key.ROUTE_TLS_SPOOF, icon = Icons.Rounded.Shield, titleRes = R.string.route_tls_spoof)
                                        StoreEditTextPref(store = store, key = Key.ROUTE_TLS_SPOOF_METHOD, icon = Icons.Rounded.Tune, titleRes = R.string.route_tls_spoof_method, position = ExpressiveGroupPosition.BOTTOM)
                                    }

                                    "resolve" -> {
                                        StoreListPref(
                                            store = store,
                                            key = Key.ROUTE_RESOLVE_STRATEGY,
                                            icon = Icons.Rounded.Dns,
                                            titleRes = R.string.route_resolve_strategy,
                                            entriesRes = R.array.domain_strategy_direct_entries,
                                            entryValuesRes = R.array.domain_strategy_direct_values,
                                            defaultValue = "",
                                        )
                                        StoreSwitchPref(store = store, key = Key.ROUTE_RESOLVE_DISABLE_CACHE, icon = Icons.Rounded.Dns, titleRes = R.string.route_resolve_disable_cache, summaryRes = R.string.route_resolve_disable_cache_summary)
                                        StoreEditTextPref(store = store, key = Key.ROUTE_RESOLVE_REWRITE_TTL, icon = Icons.Rounded.Timer, titleRes = R.string.route_resolve_rewrite_ttl, isNumber = true)
                                        StoreEditTextPref(store = store, key = Key.ROUTE_RESOLVE_CLIENT_SUBNET, icon = Icons.Rounded.Public, titleRes = R.string.route_resolve_client_subnet, position = ExpressiveGroupPosition.BOTTOM)
                                    }

                                    "sniff" -> {
                                        StoreEditTextPref(store = store, key = Key.ROUTE_SNIFF_TIMEOUT, icon = Icons.Rounded.Timer, titleRes = R.string.route_sniff_timeout)
                                        StoreEditTextPref(store = store, key = Key.ROUTE_SNIFFERS, icon = Icons.Rounded.Tune, titleRes = R.string.route_sniffers, position = ExpressiveGroupPosition.BOTTOM)
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.menu_route),
                    onBack = { if (DataStore.dirty) showUnsavedDialog = true else finish() },
                    actions = if (editingId != 0L) {
                        {
                            IconButton(onClick = hapticClick { showDeleteDialog = true }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
                            }
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                ExtendedFloatingActionButton(
                    onClick = hapticClick { saveRoute() },
                    expanded = fabExpanded,
                    shape = RoundedCornerShape(16.dp),
                    icon = { Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.apply)) },
                    text = { Text(stringResource(R.string.apply)) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp),
                )
            }

            if (showOutboundDialog) {
                AppDialog(
                    icon = Icons.Rounded.Router,
                    title = stringResource(R.string.route_outbound),
                    onDismiss = { showOutboundDialog = false },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            listOf(
                                0 to stringResource(R.string.route_proxy),
                                1 to stringResource(R.string.route_bypass),
                                2 to stringResource(R.string.route_block),
                            ).forEach { (mode, label) ->
                                DialogOptionRow(
                                    label = label,
                                    selected = outboundMode == mode,
                                    onClick = {
                                        outboundMode = mode
                                        DataStore.routeOutbound = mode
                                        DataStore.dirty = true
                                        showOutboundDialog = false
                                    },
                                )
                            }
                            DialogOptionRow(
                                label = stringResource(R.string.select_profile),
                                selected = outboundMode == 3,
                                onClick = {
                                    showOutboundDialog = false
                                    selectProfileLauncher.launch(Intent(context, ProfileSelectActivity::class.java))
                                },
                            )
                        }
                    },
                    confirmButton = {
                        DialogCancelButton(stringResource(android.R.string.cancel)) {
                            showOutboundDialog = false
                        }
                    },
                )
            }

            if (showUnsavedDialog) {
                AppDialog(
                    icon = Icons.Rounded.WarningAmber,
                    title = stringResource(R.string.unsaved_changes_prompt),
                    onDismiss = { showUnsavedDialog = false },
                    confirmButton = {
                        DialogConfirmButton(stringResource(R.string.yes)) {
                            showUnsavedDialog = false
                            saveRoute()
                        }
                    },
                    dismissButton = {
                        DialogCancelButton(stringResource(R.string.no)) {
                            showUnsavedDialog = false
                            finish()
                        }
                    },
                )
            }

            if (showDeleteDialog) {
                AppDialog(
                    icon = Icons.Rounded.Delete,
                    title = stringResource(R.string.delete_route_prompt),
                    onDismiss = { showDeleteDialog = false },
                    confirmButton = {
                        DialogDestructiveButton(stringResource(R.string.yes)) {
                            showDeleteDialog = false
                            runOnDefaultDispatcher {
                                ProfileManager.deleteRule(editingId)
                                onMainDispatcher { finish() }
                            }
                        }
                    },
                    dismissButton = {
                        DialogCancelButton(stringResource(R.string.no)) {
                            showDeleteDialog = false
                        }
                    },
                )
            }
        }
    }
}
