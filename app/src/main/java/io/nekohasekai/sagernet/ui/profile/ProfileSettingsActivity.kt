package io.nekohasekai.sagernet.ui.profile

import android.widget.Toast
import io.nekohasekai.sagernet.amier.lock.AmierLock
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.QuickToggleShortcut
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.GroupManager
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyGroup
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.database.preference.OnPreferenceDataStoreChangeListener
import io.nekohasekai.sagernet.database.preference.PreferenceDataStore
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.buildConfig
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import io.nekohasekai.sagernet.fmt.xray.XrayConfigBuilder
import io.nekohasekai.sagernet.utils.CertSha256Fetcher
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.ThemedActivity
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.QrCodeDialog
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogDestructiveButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogOptionRow
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassMenu
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassMenuItem
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.LocalEditorContentPadding
import io.nekohasekai.sagernet.ui.components.navigation.LocalEditorListState
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.navigation.rememberFabExpanded
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceComposeScreen
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore
import kotlin.properties.Delegates
import libcore.Libcore
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import androidx.compose.material3.IconButtonDefaults

@Suppress("UNCHECKED_CAST")
abstract class ProfileSettingsActivity<T : AbstractBean> : ThemedActivity() {

    companion object {
        const val EXTRA_PROFILE_ID = "id"
        const val EXTRA_IS_SUBSCRIPTION = "sub"
    }

    abstract fun createEntity(): T
    abstract fun T.init()
    abstract fun T.serialize()

    open val preferenceSchema: List<PrefSectionSpec> = emptyList()
    open val showDialerSection: Boolean = true
    open val passwordKeys: Set<String> = emptySet()

    open fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean = true
    open fun isPreferenceEnabled(key: String, store: ComposePreferenceStore): Boolean = true
    open fun resolvePreferenceTitleRes(key: String, store: ComposePreferenceStore): Int? = null
    open fun resolvePreferenceListOptions(key: String, store: ComposePreferenceStore): Pair<List<String>, List<String>>? = null
    open fun onPreferenceAction(key: String, store: ComposePreferenceStore) {}

    val proxyEntity by lazy { SagerDatabase.proxyDao.getById(DataStore.editingId) }
    protected var isSubscription by Delegates.notNull<Boolean>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val editingId = intent.getLongExtra(EXTRA_PROFILE_ID, 0L)
        isSubscription = intent.getBooleanExtra(EXTRA_IS_SUBSCRIPTION, false)
        DataStore.editingId = editingId

        val initialMoveGroups: List<ProxyGroup> = if (editingId == 0L) {
            DataStore.editingGroup = DataStore.selectedGroupForImport()
            createEntity().applyDefaultValues().apply {
                init()
                initCommonDialer(this)
            }
            emptyList()
        } else {
            val ent = proxyEntity
            if (ent == null) {
                finish()
                return
            }
            // Amier: config terkunci tidak bisa dibuka di editor.
            if (ent.id in AmierLock.lockedIds()) {
                Toast.makeText(this, R.string.amier_locked_no_edit, Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            DataStore.editingGroup = ent.groupId
            (ent.requireBean() as T).apply {
                init()
                initCommonDialer(this)
            }
            SagerDatabase.groupDao.allGroups()
                .filter { it.type == GroupType.BASIC && it.id != ent.groupId }
        }
        DataStore.dirty = false

        setComposeContent {
            var showUnsavedDialog by remember { mutableStateOf(false) }
            var showDeleteDialog by remember { mutableStateOf(false) }
            var showMoveDialog by remember { mutableStateOf(false) }
            val moveCandidateGroups = remember { initialMoveGroups }
            var moreMenuOpen by remember { mutableStateOf(false) }
            var qrDialogData by remember { mutableStateOf<Pair<String, String>?>(null) }
            var pendingExportConfig by remember { mutableStateOf<String?>(null) }
            val exportConfigLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/json"),
            ) { uri ->
                val cfg = pendingExportConfig
                pendingExportConfig = null
                if (uri != null && !cfg.isNullOrBlank()) {
                    runOnDefaultDispatcher {
                        try {
                            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(cfg) }
                            onMainDispatcher { showComposeSnackbar(getString(R.string.action_export_msg)) }
                        } catch (e: Exception) {
                            onMainDispatcher { showComposeSnackbar(e.readableMessage) }
                        }
                    }
                }
            }

            val store = rememberComposePreferenceStore(DataStore.profileCacheStore, markProfileDirty = true)

            DisposableEffect(Unit) {
                val xrayOnlyKeys = setOf(
                    Key.VLESS_ENCRYPTION,
                    Key.XHTTP_MODE,
                    Key.XHTTP_EXTRA,
                    Key.REALITY_SPIDER_X,
                    Key.MLDSA65_VERIFY,
                    Key.VERIFY_PEER_CERT_BY_NAME,
                    Key.HEADER_TYPE,
                    Key.KCP_MTU,
                    Key.KCP_TTI,
                    Key.GRPC_MODE,
                    Key.XDRIVE_SERVICE,
                    Key.XDRIVE_SECRETS,
                    Key.XDRIVE_EXTRA,
                    Key.FINAL_MASK,
                    Key.REMOTE_DNS_PROFILE,
                    Key.REQUEST_HOST,
                    Key.WARP_PRIVATE_KEY,
                    Key.WARP_PUBLIC_KEY,
                    Key.XRAY_MUX_XUDP_CONCURRENCY,
                    Key.XRAY_MUX_XUDP_QUIC,
                    Key.XRAY_FRAGMENT_PACKETS,
                    Key.XRAY_FRAGMENT_LENGTH,
                    Key.XRAY_FRAGMENT_INTERVAL,
                    Key.XRAY_FRAGMENT_MAXSPLIT,
                )
                val listener = object : OnPreferenceDataStoreChangeListener {
                    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
                    val bean = proxyEntity?.let { runCatching { it.requireBean() }.getOrNull() } ?: createEntity()
                    val isShadowsocks = bean is ShadowsocksBean
                    val raw = runCatching { store.getString(key, "") }.getOrNull().orEmpty().trim()
                    val isXrayFeatureActivated = when (key) {
                        Key.TYPE -> if (isShadowsocks) {
                            raw.isNotEmpty() && !raw.equals("tcp", ignoreCase = true)
                        } else {
                            raw.lowercase() in setOf("xhttp", "splithttp", "kcp", "xdrive")
                        }
                        Key.SECURITY -> isShadowsocks && raw.isNotEmpty() && !raw.equals("none", ignoreCase = true)
                        Key.ENCRYPTION -> raw.equals("xtls-rprx-vision-udp443", ignoreCase = true)
                        Key.HEADER_TYPE -> raw.isNotEmpty() && !raw.equals("none", ignoreCase = true)
                        Key.GRPC_MODE -> raw.equals("multi", ignoreCase = true)
                        Key.KCP_MTU, Key.KCP_TTI -> (raw.toIntOrNull() ?: 0) > 0
                        in xrayOnlyKeys -> raw.isNotEmpty()
                        else -> false
                    }
                    if (isXrayFeatureActivated) {
                        if (!XrayConfigBuilder.isXrayPluginInstalled()) {
                            showComposeSnackbar(getString(R.string.xray_plugin_not_installed_bulletin))
                        } else if (!XrayConfigBuilder.isBeanProtocolUsingXray(bean)) {
                            showComposeSnackbar(getString(R.string.xray_plugin_not_applied_bulletin))
                        }
                    }
                    }
                }
                DataStore.profileCacheStore.registerChangeListener(listener)
                onDispose {
                    DataStore.profileCacheStore.unregisterChangeListener(listener)
                }
            }

            val customConfigLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) {
                proxyEntity?.requireBean()?.customConfigJson = DataStore.serverCustom
            }
            val customOutboundLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) {
                proxyEntity?.requireBean()?.customOutboundJson = DataStore.serverCustomOutbound
            }

            BackHandler(enabled = DataStore.dirty) {
                showUnsavedDialog = true
            }

            val backdrop = rememberBlurBackdrop()
            val topInset = floatingTopBarSpace()
            val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val listState = rememberLazyListState()
            val fabExpanded = rememberFabExpanded(listState)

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
                    CompositionLocalProvider(
                        LocalEditorListState provides listState,
                        LocalEditorContentPadding provides PaddingValues(
                            top = topInset + 6.dp,
                            bottom = navBarInset + 80.dp,
                        ),
                    ) {
                        ProfileSettingsContent(store)
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.profile_config),
                    onBack = {
                        if (DataStore.dirty) showUnsavedDialog = true else finish()
                    },
                    actions = {
                        IconButton(
                            onClick = hapticClick {
                                if (DataStore.editingId == 0L) finish() else showDeleteDialog = true
                            },
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
                        }
                        Box {
                            IconButton(onClick = hapticClick { moreMenuOpen = true }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.amier_more_options))
                            }
                            FloatingGlassMenu(expanded = moreMenuOpen, onDismissRequest = { moreMenuOpen = false }, backdrop = backdrop) {
                                if (editingId != 0L && moveCandidateGroups.isNotEmpty()) {
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.move)) },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.DriveFileMove, null) },
                                        onClick = hapticClick {
                                            moreMenuOpen = false
                                            showMoveDialog = true
                                        },
                                    )
                                }
                                if (editingId != 0L) {
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.share_qr_nfc)) },
                                        leadingIcon = { Icon(Icons.Rounded.QrCode2, null) },
                                        onClick = hapticClick {
                                            moreMenuOpen = false
                                            proxyEntity?.let { ent ->
                                                qrDialogData = ent.displayName() to ent.toStdLink()
                                            }
                                        },
                                    )
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.action_export_clipboard)) },
                                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                        onClick = hapticClick {
                                            moreMenuOpen = false
                                            proxyEntity?.let { ent ->
                                                SagerNet.trySetPrimaryClip(ent.toStdLink())
                                                showComposeSnackbar(getString(R.string.copy_success))
                                            }
                                        },
                                    )
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.menu_configuration)) },
                                        leadingIcon = { Icon(Icons.Rounded.DataObject, null) },
                                        onClick = hapticClick {
                                            moreMenuOpen = false
                                            proxyEntity?.let { ent ->
                                                runOnDefaultDispatcher {
                                                    try {
                                                        val json = if (XrayConfigBuilder.shouldUseXrayPlugin(ent)) XrayConfigBuilder.exportV2rayNGConfig(ent) else Libcore.migrateConfig(buildConfig(ent, forExport = true).config)
                                                        onMainDispatcher {
                                                            SagerNet.trySetPrimaryClip(json)
                                                            showComposeSnackbar(getString(R.string.copy_success))
                                                        }
                                                    } catch (e: Exception) {
                                                        onMainDispatcher { showComposeSnackbar(e.readableMessage) }
                                                    }
                                                }
                                            }
                                        },
                                    )
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.action_export_file)) },
                                        leadingIcon = { Icon(Icons.Rounded.FileDownload, null) },
                                        onClick = hapticClick {
                                            moreMenuOpen = false
                                            proxyEntity?.let { ent ->
                                                runOnDefaultDispatcher {
                                                    try {
                                                        val json = if (XrayConfigBuilder.shouldUseXrayPlugin(ent)) XrayConfigBuilder.exportV2rayNGConfig(ent) else Libcore.migrateConfig(buildConfig(ent, forExport = true).config)
                                                        onMainDispatcher {
                                                            pendingExportConfig = json
                                                            exportConfigLauncher.launch("${ent.displayName()}.json")
                                                        }
                                                    } catch (e: Exception) {
                                                        onMainDispatcher { showComposeSnackbar(e.readableMessage) }
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                                if (Build.VERSION.SDK_INT >= 26 && editingId != 0L) {
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.create_shortcut)) },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, null) },
                                        onClick = hapticClick {
                                            moreMenuOpen = false
                                            proxyEntity?.let { ent ->
                                                val shortcut = ShortcutInfoCompat.Builder(
                                                    this@ProfileSettingsActivity,
                                                    "shortcut-profile-${ent.id}",
                                                )
                                                    .setShortLabel(ent.displayName())
                                                    .setLongLabel(ent.displayName())
                                                    .setIcon(IconCompat.createWithResource(this@ProfileSettingsActivity, R.drawable.ic_qu_shadowsocks_launcher))
                                                    .setIntent(
                                                        Intent(this@ProfileSettingsActivity, QuickToggleShortcut::class.java).apply {
                                                            action = Intent.ACTION_MAIN
                                                            putExtra("profile", ent.id)
                                                        },
                                                    )
                                                    .build()
                                                ShortcutManagerCompat.requestPinShortcut(this@ProfileSettingsActivity, shortcut, null)
                                            }
                                        },
                                    )
                                }
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.custom_outbound_json)) },
                                    leadingIcon = { Icon(Icons.Rounded.Code, null) },
                                    onClick = hapticClick {
                                        moreMenuOpen = false
                                        proxyEntity?.let { ent ->
                                            DataStore.serverCustomOutbound = ent.requireBean().customOutboundJson
                                            customOutboundLauncher.launch(
                                                Intent(this@ProfileSettingsActivity, ConfigEditActivity::class.java).apply {
                                                    putExtra("key", Key.SERVER_CUSTOM_OUTBOUND)
                                                },
                                            )
                                        }
                                    },
                                )
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.custom_config_json)) },
                                    leadingIcon = { Icon(Icons.Rounded.DataObject, null) },
                                    onClick = hapticClick {
                                        moreMenuOpen = false
                                        proxyEntity?.let { ent ->
                                            DataStore.serverCustom = ent.requireBean().customConfigJson
                                            customConfigLauncher.launch(
                                                Intent(this@ProfileSettingsActivity, ConfigEditActivity::class.java).apply {
                                                    putExtra("key", Key.SERVER_CUSTOM)
                                                },
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                ExtendedFloatingActionButton(
                    onClick = hapticClick { runOnDefaultDispatcher { saveAndExit() } },
                    expanded = fabExpanded,
                    shape = RoundedCornerShape(16.dp),
                    icon = { Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.apply)) },
                    text = { Text(stringResource(R.string.apply)) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp),
                )

                FloatingBulletinHost(
                    hostState = composeSnackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 84.dp),
                )
            }

            qrDialogData?.let { (title, link) ->
                QrCodeDialog(
                    title = title,
                    content = link,
                    onCopy = {
                        SagerNet.trySetPrimaryClip(link)
                        showComposeSnackbar(getString(R.string.copy_success))
                        qrDialogData = null
                    },
                    onDismiss = { qrDialogData = null },
                )
            }

            if (showUnsavedDialog) {
                AppDialog(
                    icon = Icons.Rounded.WarningAmber,
                    title = stringResource(R.string.unsaved_changes_prompt),
                    onDismiss = { showUnsavedDialog = false },
                    confirmButton = {
                        DialogConfirmButton(
                            label = stringResource(R.string.yes),
                            onClick = {
                                showUnsavedDialog = false
                                runOnDefaultDispatcher { saveAndExit() }
                            },
                        )
                    },
                    dismissButton = {
                        DialogCancelButton(
                            label = stringResource(R.string.no),
                            onClick = {
                                showUnsavedDialog = false
                                finish()
                            },
                        )
                    },
                )
            }

            if (showDeleteDialog) {
                AppDialog(
                    icon = Icons.Rounded.Delete,
                    title = stringResource(R.string.delete_confirm_prompt),
                    onDismiss = { showDeleteDialog = false },
                    confirmButton = {
                        DialogDestructiveButton(
                            label = stringResource(R.string.yes),
                            onClick = {
                                showDeleteDialog = false
                                runOnDefaultDispatcher {
                                    ProfileManager.deleteProfile(DataStore.editingGroup, DataStore.editingId)
                                    onMainDispatcher { finish() }
                                }
                            },
                        )
                    },
                    dismissButton = {
                        DialogCancelButton(
                            label = stringResource(R.string.no),
                            onClick = { showDeleteDialog = false },
                        )
                    },
                )
            }

            if (showMoveDialog) {
                AppDialog(
                    icon = Icons.AutoMirrored.Rounded.DriveFileMove,
                    title = stringResource(R.string.move),
                    onDismiss = { showMoveDialog = false },
                    text = {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            items(moveCandidateGroups, key = { it.id }) { grp ->
                                DialogOptionRow(
                                    label = grp.displayName(),
                                    selected = false,
                                    onClick = {
                                        showMoveDialog = false
                                        val ent = proxyEntity ?: return@DialogOptionRow
                                        runOnDefaultDispatcher {
                                            val oldGroup = ent.groupId
                                            ent.groupId = grp.id
                                            ProfileManager.updateProfile(ent)
                                            GroupManager.postUpdate(oldGroup)
                                            GroupManager.postUpdate(grp.id)
                                            DataStore.editingGroup = grp.id
                                            onMainDispatcher { finish() }
                                        }
                                    },
                                )
                            }
                        }
                    },
                    confirmButton = {
                        DialogCancelButton(
                            label = stringResource(android.R.string.cancel),
                            onClick = { showMoveDialog = false },
                        )
                    },
                )
            }
        }
    }

    private fun initCommonDialer(bean: AbstractBean) {
        val c = DataStore.profileCacheStore
        c.putBoolean(Key.PROFILE_DISABLE_TCP_KEEP_ALIVE, bean.disableTcpKeepAlive == true)
        c.putString(Key.PROFILE_TCP_KEEP_ALIVE_IDLE, bean.tcpKeepAlive.orEmpty())
        c.putString(Key.PROFILE_TCP_KEEP_ALIVE_INTERVAL, bean.tcpKeepAliveInterval.orEmpty())
        c.putString(Key.PROFILE_DOMAIN_STRATEGY, bean.serverDomainStrategy.orEmpty())
    }

    private fun serializeCommonDialer(bean: AbstractBean) {
        val c = DataStore.profileCacheStore
        bean.disableTcpKeepAlive = c.getBoolean(Key.PROFILE_DISABLE_TCP_KEEP_ALIVE, false)
        bean.tcpKeepAlive = c.getString(Key.PROFILE_TCP_KEEP_ALIVE_IDLE).orEmpty().trim()
        bean.tcpKeepAliveInterval = c.getString(Key.PROFILE_TCP_KEEP_ALIVE_INTERVAL).orEmpty().trim()
        bean.serverDomainStrategy = c.getString(Key.PROFILE_DOMAIN_STRATEGY).orEmpty().trim()
    }

    @Composable
    open fun ProfileSettingsContent(store: ComposePreferenceStore) {
        val sections = if (showDialerSection && preferenceSchema.isNotEmpty()) {
            preferenceSchema + ProtocolPreferenceSchemas.CommonDialer
        } else {
            preferenceSchema
        }
        ProtocolPreferenceComposeScreen(
            sections = sections,
            store = store,
            passwordKeys = passwordKeys,
            isKeyVisible = { key, s ->
                when (key) {
                    Key.PROFILE_TCP_KEEP_ALIVE_IDLE, Key.PROFILE_TCP_KEEP_ALIVE_INTERVAL ->
                        !s.getBoolean(Key.PROFILE_DISABLE_TCP_KEEP_ALIVE, false)

                    else -> isPreferenceVisible(key, s)
                }
            },
            isKeyEnabled = ::isPreferenceEnabled,
            resolveTitleRes = ::resolvePreferenceTitleRes,
            resolveListOptions = ::resolvePreferenceListOptions,
            onAction = { key ->
                if (key == Key.ACTION_FETCH_CERT_SHA256) {
                    fetchCertSha256(store)
                } else {
                    onPreferenceAction(key, store)
                }
            },
        )
    }


    private fun fetchCertSha256(store: ComposePreferenceStore) {
        val host = store.getString(Key.SERVER_ADDRESS, "").trim()
        val rawPort = store.getString(Key.SERVER_PORT, "").trim()
            .ifEmpty { store.getString(Key.SERVER_PORTS, "").trim().substringBefore(",").substringBefore("-").substringBefore(":") }
        val port = rawPort.toIntOrNull() ?: 443
        val sni = store.getString(Key.SNI, "").trim()
            .ifEmpty { store.getString(Key.SERVER_SNI, "").trim() }
        if (host.isEmpty()) {
            showComposeSnackbar(getString(R.string.fetch_cert_sha256_failed, "Server address is empty"))
            return
        }
        showComposeSnackbar(getString(R.string.fetch_cert_sha256_loading))
        runOnDefaultDispatcher {
            val res = CertSha256Fetcher.fetchTlsCertSha256(host, port, sni)
            onMainDispatcher {
                res.onSuccess { sha256 ->
                    store.putString(Key.CERTIFICATE_SHA256, sha256)
                    DataStore.dirty = true
                    showComposeSnackbar(getString(R.string.fetch_cert_sha256_success))
                }.onFailure { err ->
                    showComposeSnackbar(getString(R.string.fetch_cert_sha256_failed, err.readableMessage))
                }
            }
        }
    }

    open suspend fun saveAndExit() {
        val editingId = DataStore.editingId
        if (editingId == 0L) {
            val editingGroup = DataStore.editingGroup
            ProfileManager.createProfile(
                editingGroup,
                createEntity().apply {
                    serialize()
                    serializeCommonDialer(this)
                },
            )
        } else {
            val ent = proxyEntity
            if (ent == null) {
                onMainDispatcher { finish() }
                return
            }
            if (ent.id == DataStore.selectedProxy) {
                SagerNet.stopService()
            }
            ProfileManager.updateProfile(
                ent.apply {
                    (requireBean() as T).apply {
                        serialize()
                        serializeCommonDialer(this)
                    }
                },
            )
        }
        onMainDispatcher { finish() }
    }
}
