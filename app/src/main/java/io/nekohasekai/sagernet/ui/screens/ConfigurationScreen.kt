@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.nekohasekai.sagernet.ui.screens

import io.nekohasekai.sagernet.amier.lock.AmierLock
import io.nekohasekai.sagernet.amier.proxy.legacyTestMode
import android.content.Intent
import android.os.SystemClock
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Https
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.nekohasekai.sagernet.GroupOrder
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.aidl.TrafficData
import io.nekohasekai.sagernet.bg.proto.TestInstance
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.GroupManager
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.ProxyGroup
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.group.GroupUpdater
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.parseProxies
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.ScannerActivity
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.DraggableItem
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressivePillBadge
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.QrCodeDialog
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogDestructiveButton
import io.nekohasekai.sagernet.ui.components.dragContainer
import io.nekohasekai.sagernet.ui.components.hapticBooleanChange
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.moveItem
import io.nekohasekai.sagernet.ui.components.navigation.BlurContentBox
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassMenu
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassMenuDivider
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassMenuItem
import io.nekohasekai.sagernet.ui.components.navigation.FloatingMorphTopBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingSearchBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.LocalTopInset
import io.nekohasekai.sagernet.ui.components.navigation.RollingNumberText
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.contentTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.rememberDragDropState
import io.nekohasekai.sagernet.ui.profile.*
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import moe.matsuri.nb4a.proxy.anytls.AnyTLSSettingsActivity
import moe.matsuri.nb4a.proxy.byedpi.ByeDPISettingsActivity
import moe.matsuri.nb4a.proxy.config.ConfigSettingActivity
import moe.matsuri.nb4a.proxy.shadowtls.ShadowTLSSettingsActivity
import androidx.compose.material3.IconButtonDefaults
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.ui.theme.Appearance
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed as staggeredItemsIndexed
import androidx.compose.ui.platform.LocalDensity
import io.nekohasekai.sagernet.ui.components.StaggeredDraggableItem
import io.nekohasekai.sagernet.ui.components.rememberStaggeredDragDropState
import io.nekohasekai.sagernet.ui.components.staggeredDragContainer
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore

@Composable
fun ConfigurationScreen(
    refreshSignal: Int,
    onShowMessage: (String) -> Unit,
    selectMode: Boolean = false,
    onBack: (() -> Unit)? = null,
    onProfileSelected: ((ProxyEntity) -> Unit)? = null,
    onSearchActiveChanged: (Boolean) -> Unit = {},
    onResetTraffic: (LongArray) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val initialSnapshot = remember {
        var all = SagerDatabase.groupDao.allGroups()
        if (all.isEmpty()) {
            SagerDatabase.groupDao.createGroup(ProxyGroup(ungrouped = true))
            all = SagerDatabase.groupDao.allGroups()
        }
        val active = all.firstOrNull { it.id == DataStore.selectedGroup } ?: all.firstOrNull()
        val activeId = active?.id ?: DataStore.selectedGroup
        if (active != null && DataStore.selectedGroup != active.id) {
            DataStore.selectedGroup = active.id
        }
        val initialList = if (active != null) {
            val list = SagerDatabase.proxyDao.getByGroup(active.id)
            when (active.order) {
                GroupOrder.BY_NAME -> list.sortedBy { it.displayName().lowercase() }
                GroupOrder.BY_DELAY -> list.sortedBy { if (it.status == 1) it.ping else Int.MAX_VALUE }
                else -> list.sortedBy { it.userOrder }
            }
        } else {
            emptyList()
        }
        Triple(all, activeId, initialList)
    }

    var groups by remember { mutableStateOf(initialSnapshot.first) }
    var groupCounts by remember {
        mutableStateOf(
            initialSnapshot.first.associate { it.id to SagerDatabase.proxyDao.countByGroup(it.id) },
        )
    }
    var selectedGroupId by remember { mutableLongStateOf(initialSnapshot.second) }
    var profiles by remember { mutableStateOf(initialSnapshot.third, referentialEqualityPolicy()) }
    var selectedProxyId by remember { mutableLongStateOf(DataStore.selectedProxy) }
    // Amier: id config terkunci (tidak bisa diuji URL/diduplikat/dibagikan dari proses UI).
    var lockedIds by remember { mutableStateOf(emptySet<Long>()) }

    var searchActive by remember { mutableStateOf(false) }
    LaunchedEffect(searchActive) { onSearchActiveChanged(searchActive) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddMenu by remember { mutableStateOf(false) }
    var showManualMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var isTestingAll by remember { mutableStateOf(false) }
    var globalMode by remember { mutableStateOf(DataStore.globalMode) }

    var qrDialogData by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteConfirmEntity by remember { mutableStateOf<ProxyEntity?>(null) }

    val liveTrafficById = remember { mutableMapOf<Long, Pair<Long, Long>>() }

    fun mergeLiveTraffic(list: List<ProxyEntity>): List<ProxyEntity> {
        if (liveTrafficById.isEmpty()) return list
        return list.map { entity ->
            val live = liveTrafficById[entity.id]
            if (live != null && (live.first > entity.tx || live.second > entity.rx)) {
                entity.copy(
                    tx = maxOf(entity.tx, live.first),
                    rx = maxOf(entity.rx, live.second),
                )
            } else {
                entity
            }
        }
    }

    fun reloadData() {
        scope.launch {
            val (loadedGroups, loadedCounts) = withContext(Dispatchers.IO) {
                var all = SagerDatabase.groupDao.allGroups()
                if (all.isEmpty()) {
                    SagerDatabase.groupDao.createGroup(ProxyGroup(ungrouped = true))
                    all = SagerDatabase.groupDao.allGroups()
                }
                val counts = all.associate { it.id to SagerDatabase.proxyDao.countByGroup(it.id) }
                all to counts
            }
            groups = loadedGroups
            groupCounts = loadedCounts
            val activeGroup = loadedGroups.firstOrNull { it.id == selectedGroupId }
                ?: loadedGroups.firstOrNull()
            if (activeGroup != null) {
                selectedGroupId = activeGroup.id
                DataStore.selectedGroup = activeGroup.id
                val loadedProfiles = withContext(Dispatchers.IO) {
                    val list = SagerDatabase.proxyDao.getByGroup(activeGroup.id)
                    when (activeGroup.order) {
                        GroupOrder.BY_NAME -> list.sortedBy { it.displayName().lowercase() }
                        GroupOrder.BY_DELAY -> list.sortedBy { if (it.status == 1) it.ping else Int.MAX_VALUE }
                        else -> list.sortedBy { it.userOrder }
                    }
                }
                // Muat id terkunci dulu agar baris baru tidak sempat tampil tanpa tanda kunci.
                lockedIds = withContext(Dispatchers.IO) { AmierLock.lockedIds() }
                profiles = mergeLiveTraffic(loadedProfiles)
            }
            selectedProxyId = DataStore.selectedProxy
        }
    }

    // mode: 0 = ICMPing, 1 = TCPing, 2 = URL Test
    fun resetUsage(entity: ProxyEntity) {
        val ids = longArrayOf(entity.id)
        liveTrafficById.remove(entity.id)
        profiles = profiles.map { if (it.id == entity.id) it.copy(tx = 0L, rx = 0L) else it }
        runOnDefaultDispatcher {
            ProfileManager.resetTraffic(ids)
            onResetTraffic(ids)
        }
        onShowMessage(context.getString(R.string.amier_reset_usage_done, entity.displayName()))
    }

    fun runConnectionTest(mode: Int) {
        if (isTestingAll || profiles.isEmpty()) return
        isTestingAll = true
        val snapshot = profiles.toList()
        val concurrency = DataStore.connectionTestConcurrent.coerceIn(1, 64)
        val timeoutMs = DataStore.connectionTestTimeout.coerceIn(500, 30000)
        val testUrl = DataStore.connectionTestURL.trim().ifBlank { "http://www.gstatic.com/generate_204" }
        runOnDefaultDispatcher {
            val locked = AmierLock.lockedIds()
            val sem = Semaphore(concurrency)
            coroutineScope {
                snapshot.map { entity ->
                    async {
                        sem.withPermit {
                            val bean = entity.requireBean()
                            var errMsg: String? = null
                            val rtt = when (legacyTestMode(mode, entity.id in locked)) {
                                0 -> {
                                    if (bean.serverAddress.isBlank() ||
                                        entity.type == ProxyEntity.TYPE_CHAIN ||
                                        entity.type == ProxyEntity.TYPE_PROXY_SET ||
                                        entity.type == ProxyEntity.TYPE_CONFIG
                                    ) {
                                        errMsg = context.getString(R.string.connection_test_icmp_ping_unavailable)
                                        -1
                                    } else {
                                        runCatching {
                                            val addr = InetAddress.getByName(bean.serverAddress)
                                            val hostIp = addr.hostAddress ?: bean.serverAddress
                                            val pingBin = if (addr is Inet6Address) "ping6" else "ping"
                                            val timeoutSec = ((timeoutMs + 999) / 1000).coerceAtLeast(1)
                                            val proc = ProcessBuilder(pingBin, "-c", "1", "-W", timeoutSec.toString(), hostIp)
                                                .redirectErrorStream(true)
                                                .start()
                                            val out = proc.inputStream.bufferedReader().use { it.readText() }
                                            val exitCode = proc.waitFor()
                                            if (exitCode == 0) {
                                                val m = Regex("time=([0-9.]+)").find(out)
                                                m?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.toInt()?.coerceAtLeast(1) ?: 1
                                            } else {
                                                errMsg = context.getString(R.string.connection_test_icmp_ping_unavailable)
                                                -1
                                            }
                                        }.getOrElse { e ->
                                            errMsg = e.readableMessage
                                            -1
                                        }
                                    }
                                }

                                1 -> {
                                    if (bean.serverAddress.isBlank() ||
                                        bean.serverPort <= 0 ||
                                        entity.type == ProxyEntity.TYPE_CHAIN ||
                                        entity.type == ProxyEntity.TYPE_PROXY_SET ||
                                        entity.type == ProxyEntity.TYPE_CONFIG
                                    ) {
                                        errMsg = context.getString(R.string.connection_test_tcp_ping_unavailable)
                                        -1
                                    } else {
                                        runCatching {
                                            val start = SystemClock.elapsedRealtime()
                                            Socket().use { sock ->
                                                sock.connect(InetSocketAddress(bean.serverAddress, bean.serverPort), timeoutMs)
                                            }
                                            (SystemClock.elapsedRealtime() - start).toInt().coerceAtLeast(1)
                                        }.getOrElse { e ->
                                            errMsg = e.readableMessage
                                            -1
                                        }
                                    }
                                }

                                else -> {
                                    runCatching {
                                        TestInstance(entity, testUrl, timeoutMs).doTest().coerceAtLeast(1)
                                    }.getOrElse { e ->
                                        errMsg = e.readableMessage
                                        -1
                                    }
                                }
                            }
                            val updated = if (rtt >= 0) {
                                entity.copy(status = 1, ping = rtt, error = null)
                            } else {
                                entity.copy(status = 2, ping = 0, error = errMsg ?: "timeout")
                            }
                            val currentLive = liveTrafficById[updated.id]
                            val toSave = if (currentLive != null && (currentLive.first > updated.tx || currentLive.second > updated.rx)) {
                                updated.copy(
                                    tx = maxOf(updated.tx, currentLive.first),
                                    rx = maxOf(updated.rx, currentLive.second),
                                )
                            } else {
                                updated
                            }
                            SagerDatabase.proxyDao.updateProxy(toSave)
                            onMainDispatcher {
                                profiles = profiles.map { if (it.id == toSave.id) toSave else it }
                            }
                        }
                    }
                }.awaitAll()
            }
            onMainDispatcher {
                isTestingAll = false
                reloadData()
                onShowMessage(context.getString(R.string.connection_test_finished))
            }
        }
    }

    LaunchedEffect(refreshSignal, selectedGroupId) { reloadData() }

    LaunchedEffect(selectedGroupId) {
        SagerDatabase.proxyDao.getByGroupFlow(selectedGroupId).collect { rawList ->
            val activeOrder = groups.firstOrNull { it.id == selectedGroupId }?.order ?: GroupOrder.ORIGIN
            val sorted = when (activeOrder) {
                GroupOrder.BY_NAME -> rawList.sortedBy { it.displayName().lowercase() }
                GroupOrder.BY_DELAY -> rawList.sortedBy { if (it.status == 1) it.ping else Int.MAX_VALUE }
                else -> rawList.sortedBy { it.userOrder }
            }
            lockedIds = withContext(Dispatchers.IO) { AmierLock.lockedIds() }
            profiles = mergeLiveTraffic(sorted.toList())
        }
    }

    DisposableEffect(Unit) {
        val profileListener = object : ProfileManager.Listener {
            override suspend fun onAdd(profile: ProxyEntity) = reloadData()
            override suspend fun onUpdated(data: List<TrafficData>) {
                if (data.isEmpty()) return
                val byId = data.associateBy { it.id }
                onMainDispatcher {
                    data.forEach { td ->
                        if (td.tx == 0L && td.rx == 0L) {
                            liveTrafficById.remove(td.id)
                        } else {
                            liveTrafficById[td.id] = td.tx to td.rx
                        }
                    }
                    profiles = profiles.map { entity ->
                        val td = byId[entity.id]
                        if (td != null) entity.copy(tx = td.tx, rx = td.rx) else entity
                    }
                }
            }
            override suspend fun onUpdated(profile: ProxyEntity, noTraffic: Boolean) {
                if (!noTraffic) {
                    reloadData()
                } else {
                    onMainDispatcher {
                        profiles = profiles.map { existing ->
                            if (existing.id == profile.id) {
                                val live = liveTrafficById[profile.id]
                                profile.copy(
                                    tx = maxOf(existing.tx, live?.first ?: 0L),
                                    rx = maxOf(existing.rx, live?.second ?: 0L),
                                )
                            } else {
                                existing
                            }
                        }
                    }
                }
            }
            override suspend fun onRemoved(groupId: Long, profileId: Long) = reloadData()
        }
        val groupListener = object : GroupManager.Listener {
            override suspend fun groupAdd(group: ProxyGroup) = reloadData()
            override suspend fun groupUpdated(group: ProxyGroup) = reloadData()
            override suspend fun groupRemoved(groupId: Long) = reloadData()
            override suspend fun groupUpdated(groupId: Long) = reloadData()
        }
        ProfileManager.addListener(profileListener)
        GroupManager.addListener(groupListener)
        onDispose {
            ProfileManager.removeListener(profileListener)
            GroupManager.removeListener(groupListener)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                reloadData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            runOnDefaultDispatcher {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: return@runOnDefaultDispatcher
                    val parsed = parseProxies(text)
                    if (parsed.isEmpty()) {
                        onMainDispatcher { onShowMessage(context.getString(R.string.no_proxies_found)) }
                    } else {
                        val targetGroup = DataStore.selectedGroupForImport()
                        parsed.forEach { ProfileManager.createProfile(targetGroup, it) }
                        onMainDispatcher {
                            onShowMessage(context.resources.getQuantityString(R.plurals.added, parsed.size, parsed.size))
                        }
                    }
                } catch (e: Exception) {
                    onMainDispatcher { onShowMessage(e.readableMessage) }
                }
            }
        }
    }

    val filteredProfiles = if (searchQuery.isBlank()) {
        profiles
    } else {
        profiles.filter {
            it.displayName().contains(searchQuery, ignoreCase = true) ||
                it.displayType().contains(searchQuery, ignoreCase = true) ||
                it.displayAddress().contains(searchQuery, ignoreCase = true)
        }
    }

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            BackHandler(enabled = searchActive) {
                searchActive = false
                searchQuery = ""
            }

            FloatingMorphTopBar(
                searchActive = searchActive,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                searchPlaceholder = stringResource(R.string.search),
                onSearchClose = {
                    searchActive = false
                    searchQuery = ""
                },
                backdrop = topBackdrop,
                title = if (selectMode) stringResource(R.string.select_profile) else null,
                onBack = if (selectMode) onBack else null,
                actions = {
                    IconButton(onClick = hapticClick { searchActive = true }, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.search))
                    }
                    if (!selectMode) {
                        Box {
                            IconButton(onClick = hapticClick { showAddMenu = true }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.add_profile))
                            }
                            FloatingGlassMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }, backdrop = topBackdrop) {
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.add_profile_methods_scan_qr_code)) },
                                    leadingIcon = { Icon(Icons.Rounded.QrCodeScanner, null) },
                                    onClick = hapticClick {
                                        showAddMenu = false
                                        context.startActivity(Intent(context, ScannerActivity::class.java))
                                    },
                                )
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.action_import)) },
                                    leadingIcon = { Icon(Icons.Rounded.ContentPaste, null) },
                                    onClick = hapticClick {
                                        showAddMenu = false
                                        val text = SagerNet.getClipboardText()
                                        if (text.isBlank()) {
                                            onShowMessage(context.getString(R.string.action_import_err))
                                        } else {
                                            runOnDefaultDispatcher {
                                                try {
                                                    val parsed = parseProxies(text)
                                                    if (parsed.isEmpty()) {
                                                        onMainDispatcher { onShowMessage(context.getString(R.string.no_proxies_found)) }
                                                    } else {
                                                        val target = DataStore.selectedGroupForImport()
                                                        parsed.forEach { ProfileManager.createProfile(target, it) }
                                                        onMainDispatcher {
                                                            onShowMessage(context.resources.getQuantityString(R.plurals.added, parsed.size, parsed.size))
                                                        }
                                                    }
                                                } catch (e: Exception) {
                                                    onMainDispatcher { onShowMessage(e.readableMessage) }
                                                }
                                            }
                                        }
                                    },
                                )
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.action_import_file)) },
                                    leadingIcon = { Icon(Icons.Rounded.FileOpen, null) },
                                    onClick = hapticClick {
                                        showAddMenu = false
                                        importFileLauncher.launch("*/*")
                                    },
                                )
                                FloatingGlassMenuDivider()
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.add_profile_methods_manual_settings)) },
                                    leadingIcon = { Icon(Icons.Rounded.Tune, null) },
                                    trailingIcon = { Icon(Icons.Rounded.ChevronRight, null) },
                                    onClick = hapticClick {
                                        showAddMenu = false
                                        showManualMenu = true
                                    },
                                )
                            }
                            FloatingGlassMenu(expanded = showManualMenu, onDismissRequest = { showManualMenu = false }, backdrop = topBackdrop) {
                                FloatingGlassMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.add_profile_methods_manual_settings),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null) },
                                    onClick = hapticClick {
                                        showManualMenu = false
                                        showAddMenu = true
                                    },
                                )
                                FloatingGlassMenuDivider()
                                val manualProtocols: List<Triple<String, androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>> = listOf(
                                    Triple(stringResource(R.string.action_socks), Icons.Rounded.Router) {
                                        context.startActivity(Intent(context, SocksSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_http), Icons.Rounded.Public) {
                                        context.startActivity(Intent(context, HttpSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_shadowsocks), Icons.Rounded.Shield) {
                                        context.startActivity(Intent(context, ShadowsocksSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_vmess), Icons.Rounded.Hub) {
                                        context.startActivity(Intent(context, VMessSettingsActivity::class.java))
                                    },
                                    Triple("VLESS", Icons.Rounded.Bolt) {
                                        context.startActivity(
                                            Intent(context, VMessSettingsActivity::class.java).apply {
                                                putExtra("vless", true)
                                            },
                                        )
                                    },
                                    Triple(stringResource(R.string.action_trojan), Icons.Rounded.VpnKey) {
                                        context.startActivity(Intent(context, TrojanSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_trojan_go), Icons.Rounded.EnhancedEncryption) {
                                        context.startActivity(Intent(context, TrojanGoSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_mieru), Icons.Rounded.Lan) {
                                        context.startActivity(Intent(context, MieruSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_naive), Icons.Rounded.VerifiedUser) {
                                        context.startActivity(Intent(context, NaiveSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_hysteria), Icons.Rounded.Speed) {
                                        context.startActivity(Intent(context, HysteriaSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_tuic), Icons.Rounded.RocketLaunch) {
                                        context.startActivity(Intent(context, TuicSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_juicity), Icons.Rounded.Stream) {
                                        context.startActivity(Intent(context, JuicitySettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_shadowtls), Icons.Rounded.Lock) {
                                        context.startActivity(Intent(context, ShadowTLSSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_anytls), Icons.Rounded.Https) {
                                        context.startActivity(Intent(context, AnyTLSSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_snell), Icons.Rounded.WifiTethering) {
                                        context.startActivity(Intent(context, SnellSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_ssh), Icons.Rounded.Terminal) {
                                        context.startActivity(Intent(context, SSHSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_wireguard), Icons.Rounded.VpnLock) {
                                        context.startActivity(Intent(context, WireGuardSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_amneziawg), Icons.Rounded.Shield) {
                                        context.startActivity(Intent(context, AmneziaWGSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.masterdnsvpn), Icons.Rounded.Public) {
                                        context.startActivity(Intent(context, MasterDnsVPNSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_byedpi), Icons.Rounded.Terminal) {
                                        context.startActivity(Intent(context, ByeDPISettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_direct), Icons.Rounded.Public) {
                                        context.startActivity(Intent(context, DirectSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_tailscale), Icons.Rounded.VpnLock) {
                                        context.startActivity(Intent(context, TailscaleSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_tailcat), Icons.Rounded.VpnLock) {
                                        context.startActivity(Intent(context, TailcatSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_masque), Icons.Rounded.Https) {
                                        context.startActivity(Intent(context, MASQUESettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_openvpn), Icons.Rounded.Lock) {
                                        context.startActivity(Intent(context, OpenVPNSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_openconnect), Icons.Rounded.Lock) {
                                        context.startActivity(Intent(context, OpenConnectSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_trusttunnel), Icons.Rounded.Shield) {
                                        context.startActivity(Intent(context, TrustTunnelSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_shadowquic), Icons.Rounded.Bolt) {
                                        context.startActivity(Intent(context, ShadowQUICSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.action_custom_plugin), Icons.Rounded.Extension) {
                                        context.startActivity(Intent(context, CustomPluginSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.proxy_set), Icons.Rounded.Layers) {
                                        context.startActivity(Intent(context, ProxySetSettingsActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.custom_config), Icons.Rounded.Code) {
                                        context.startActivity(Intent(context, ConfigSettingActivity::class.java))
                                    },
                                    Triple(stringResource(R.string.proxy_chain), Icons.Rounded.Link) {
                                        context.startActivity(Intent(context, ChainSettingsActivity::class.java))
                                    },
                                )
                                manualProtocols.forEach { (label, icon, action) ->
                                    FloatingGlassMenuItem(
                                        text = { Text(label) },
                                        leadingIcon = { Icon(icon, null) },
                                        onClick = hapticClick {
                                            showManualMenu = false
                                            action()
                                        },
                                    )
                                }
                            }
                        }
                        Box {
                            IconButton(onClick = hapticClick { showSortMenu = true }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = stringResource(R.string.group_order))
                            }
                            FloatingGlassMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }, backdrop = topBackdrop) {
                                val currentGroup = groups.firstOrNull { it.id == selectedGroupId }
                                listOf(
                                    Triple(GroupOrder.ORIGIN, R.string.group_order_origin, Icons.Rounded.FormatListNumbered),
                                    Triple(GroupOrder.BY_NAME, R.string.group_order_by_name, Icons.Rounded.SortByAlpha),
                                    Triple(GroupOrder.BY_DELAY, R.string.group_order_by_delay, Icons.Rounded.Speed),
                                ).forEach { (order, labelRes, orderIcon) ->
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(labelRes)) },
                                        leadingIcon = { Icon(orderIcon, null) },
                                        onClick = hapticClick {
                                            showSortMenu = false
                                            if (currentGroup != null) {
                                                runOnDefaultDispatcher {
                                                    currentGroup.order = order
                                                    GroupManager.updateGroup(currentGroup)
                                                    reloadData()
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                        Box {
                            IconButton(onClick = hapticClick { showMoreMenu = true }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.amier_more_options))
                            }
                            FloatingGlassMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }, backdrop = topBackdrop) {
                                if (profiles.isNotEmpty() && !isTestingAll) {
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.connection_test_icmp_ping)) },
                                        leadingIcon = { Icon(Icons.Rounded.NetworkPing, null) },
                                        onClick = hapticClick {
                                            showMoreMenu = false
                                            runConnectionTest(0)
                                        },
                                    )
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.connection_test_tcp_ping)) },
                                        leadingIcon = { Icon(Icons.Rounded.Speed, null) },
                                        onClick = hapticClick {
                                            showMoreMenu = false
                                            runConnectionTest(1)
                                        },
                                    )
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.connection_test_url_test)) },
                                        leadingIcon = { Icon(Icons.Rounded.NetworkCheck, null) },
                                        onClick = hapticClick {
                                            showMoreMenu = false
                                            runConnectionTest(2)
                                        },
                                    )
                                }
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.connection_test_clear_results)) },
                                    leadingIcon = { Icon(Icons.Rounded.ClearAll, null) },
                                    onClick = hapticClick {
                                        showMoreMenu = false
                                        val cleared = profiles.map { it.copy(status = 0, ping = 0, error = null) }
                                        profiles = cleared
                                        runOnDefaultDispatcher {
                                            SagerDatabase.proxyDao.updateProxy(cleared)
                                        }
                                    },
                                )
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.connection_test_delete_unavailable)) },
                                    leadingIcon = { Icon(Icons.Rounded.DeleteSweep, null) },
                                    onClick = hapticClick {
                                        showMoreMenu = false
                                        runOnDefaultDispatcher {
                                            val locked = AmierLock.lockedIds()
                                            val unavailable = profiles.filter { (it.status == 2 || it.status == 3) && it.id !in locked }
                                            unavailable.forEach { ProfileManager.deleteProfile(it.groupId, it.id) }
                                            onMainDispatcher {
                                                onShowMessage(context.getString(R.string.removed, unavailable.size))
                                            }
                                        }
                                    },
                                )
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.clear_traffic_statistics)) },
                                    leadingIcon = { Icon(Icons.Rounded.CleaningServices, null) },
                                    onClick = hapticClick {
                                        showMoreMenu = false
                                        val ids = profiles.map { it.id }.toLongArray()
                                        ids.forEach { liveTrafficById.remove(it) }
                                        profiles = profiles.map { it.copy(tx = 0L, rx = 0L) }
                                        runOnDefaultDispatcher {
                                            ProfileManager.resetTraffic(ids)
                                            onResetTraffic(ids)
                                        }
                                    },
                                )
                                val activeGroup = groups.firstOrNull { it.id == selectedGroupId }
                                if (activeGroup?.type == GroupType.SUBSCRIPTION) {
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.update_current_subscription)) },
                                        leadingIcon = { Icon(Icons.Rounded.CloudSync, null) },
                                        onClick = hapticClick {
                                            showMoreMenu = false
                                            GroupUpdater.startUpdate(activeGroup, true)
                                        },
                                    )
                                }
                                if (profiles.size > 1) {
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.remove_duplicate)) },
                                        leadingIcon = { Icon(Icons.Rounded.LayersClear, null) },
                                        onClick = hapticClick {
                                            showMoreMenu = false
                                            val snapshot = profiles.toList()
                                            runOnDefaultDispatcher {
                                                val seen = HashSet<String>()
                                                val locked = AmierLock.lockedIds()
                                                val duplicates = snapshot.filter { it.id !in locked }.filter { entity ->
                                                    val key = "${entity.type}:${entity.requireBean().displayAddress()}:${entity.requireBean().name}:${entity.toStdLink()}"
                                                    !seen.add(key)
                                                }
                                                duplicates.forEach { ProfileManager.deleteProfile(it.groupId, it.id) }
                                                onMainDispatcher {
                                                    onShowMessage(context.getString(R.string.removed, duplicates.size))
                                                }
                                            }
                                        },
                                    )
                                }
                                FloatingGlassMenuDivider()
                                FloatingGlassMenuItem(
                                    text = { Text(stringResource(R.string.global_mode)) },
                                    leadingIcon = { Icon(Icons.Rounded.Public, null) },
                                    trailingIcon = if (globalMode) {
                                        { Icon(Icons.Rounded.Check, null) }
                                    } else {
                                        null
                                    },
                                    onClick = hapticClick {
                                        showMoreMenu = false
                                        val next = !globalMode
                                        globalMode = next
                                        DataStore.globalMode = next
                                        if (DataStore.serviceState.started) {
                                            SagerNet.reloadService()
                                        }
                                    },
                                )
                            }
                        }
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
            if (filteredProfiles.isEmpty() && groups.size <= 1) {
                ExpressiveEmptyState(
                    icon = Icons.Rounded.Router,
                    title = stringResource(R.string.no_proxies_found),
                    actionLabel = if (!selectMode) stringResource(R.string.add_profile) else null,
                    onAction = if (!selectMode) {
                        { showAddMenu = true }
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topInset, bottom = bottomInset),
                )
            } else {
                val listState = rememberLazyListState()
                val staggeredState = rememberLazyStaggeredGridState()
                val appearance by Appearance.settings.collectAsStateWithLifecycle()
                val prefStore = rememberComposePreferenceStore(DataStore.configurationStore)
                val alwaysShowAddress = prefStore.getBoolean(Key.ALWAYS_SHOW_ADDRESS, false)
                val blurredAddress = prefStore.getBoolean(Key.BLURRED_ADDRESS, false)
                val showProfileTraffic = prefStore.getBoolean(Key.PROFILE_TRAFFIC_STATISTICS, true)
                val securityAdvisory = prefStore.getBoolean(Key.SECURITY_ADVISORY, true)
                val dualColumn = appearance.profileDualColumn
                val canReorderProfiles = !selectMode && searchQuery.isBlank() && filteredProfiles.size > 1
                val horizontalPaddingPx = with(LocalDensity.current) { 16.dp.roundToPx() }
                val onMoveProfile: (Int, Int) -> Unit = { fromIndex, toIndex ->
                    if (canReorderProfiles) {
                        profiles = profiles.moveItem(fromIndex, toIndex)
                    }
                }
                val onDragEndProfiles: () -> Unit = {
                    if (canReorderProfiles) {
                        val reordered = profiles.toList()
                        val activeGroup = groups.firstOrNull { it.id == selectedGroupId }
                        runOnDefaultDispatcher {
                            reordered.forEachIndexed { idx, entity ->
                                entity.userOrder = (idx + 1).toLong()
                            }
                            if (activeGroup != null && activeGroup.order != GroupOrder.ORIGIN) {
                                activeGroup.order = GroupOrder.ORIGIN
                                SagerDatabase.groupDao.updateGroup(activeGroup)
                            }
                            SagerDatabase.proxyDao.updateProxy(reordered)
                        }
                    }
                }
                val dragDropState = rememberDragDropState(
                    listState = listState,
                    headerCount = if (groups.size > 1) 1 else 0,
                    onMove = onMoveProfile,
                    onDragEnd = onDragEndProfiles,
                )
                val staggeredDragDropState = rememberStaggeredDragDropState(
                    gridState = staggeredState,
                    headerCount = if (groups.size > 1) 1 else 0,
                    horizontalContentPaddingPx = horizontalPaddingPx,
                    onMove = onMoveProfile,
                    onDragEnd = onDragEndProfiles,
                )
                val groupChipsContent: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    ) {
                        groups.forEachIndexed { index, group ->
                            val selected = group.id == selectedGroupId
                            val shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                groups.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            }
                            ToggleButton(
                                checked = selected,
                                onCheckedChange = hapticBooleanChange {
                                    selectedGroupId = group.id
                                    DataStore.selectedGroup = group.id
                                },
                                shapes = shapes,
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            ) {
                                val count = if (selected) profiles.size.toLong() else (groupCounts[group.id] ?: 0L)
                                Text(
                                    text = group.displayName(),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                ) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
                val emptyProfilesContent: @Composable () -> Unit = {
                    ExpressiveEmptyState(
                        icon = Icons.Rounded.Router,
                        title = stringResource(R.string.no_proxies_found),
                        actionLabel = if (!selectMode) stringResource(R.string.add_profile) else null,
                        onAction = if (!selectMode) {
                            { showAddMenu = true }
                        } else {
                            null
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    )
                }

                if (dualColumn) {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        state = staggeredState,
                        modifier = Modifier
                            .fillMaxSize()
                            .staggeredDragContainer(staggeredDragDropState, enabled = canReorderProfiles),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = contentTopPadding(),
                            bottom = bottomInset + 16.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalItemSpacing = 8.dp,
                    ) {
                        if (groups.size > 1) {
                            item(key = "group-chips", span = StaggeredGridItemSpan.FullLine) {
                                groupChipsContent()
                            }
                        }
                        if (filteredProfiles.isEmpty()) {
                            item(key = "empty-profiles", span = StaggeredGridItemSpan.FullLine) {
                                emptyProfilesContent()
                            }
                        } else {
                            staggeredItemsIndexed(filteredProfiles, key = { _, p -> p.id }) { index, entity ->
                                val isSelected = entity.id == selectedProxyId
                                StaggeredDraggableItem(dragDropState = staggeredDragDropState, index = index) { _ ->
                                    ProfileExpressiveCard(
                                    entity = entity,
                                    profileName = entity.displayName(),
                                    profileAddress = entity.displayAddress(),
                                    selected = isSelected,
                                    position = ExpressiveGroupPosition.SINGLE,
                                    selectMode = selectMode,
                                    showAddress = alwaysShowAddress,
                                    locked = entity.id in lockedIds,
                                    blurAddress = blurredAddress,
                                    showProfileTraffic = showProfileTraffic,
                                    securityAdvisory = securityAdvisory,
                                    compact = true,
                                    onSelect = {
                                        if (selectMode) {
                                            onProfileSelected?.invoke(entity)
                                        } else {
                                            val oldId = DataStore.selectedProxy
                                            DataStore.selectedProxy = entity.id
                                            selectedProxyId = entity.id
                                            if (DataStore.serviceState.canStop && oldId != entity.id) {
                                                SagerNet.reloadService()
                                            }
                                        }
                                    },
                                    onEdit = { context.startActivity(entity.settingIntent(context, false)) },
                                    onShareQr = { qrDialogData = entity.displayName() to entity.toStdLink() },
                                    onCopyLink = {
                                        SagerNet.trySetPrimaryClip(entity.toStdLink())
                                        onShowMessage(context.getString(R.string.copy_success))
                                    },
                                    onDuplicate = {
                                        runOnDefaultDispatcher {
                                            ProfileManager.createProfile(entity.groupId, entity.requireBean())
                                        }
                                    },
                                        onResetUsage = { resetUsage(entity) },
                                        onDelete = {
                                            deleteConfirmEntity = entity
                                        },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .dragContainer(dragDropState, enabled = canReorderProfiles),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = contentTopPadding(),
                            bottom = bottomInset + 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (groups.size > 1) {
                            item(key = "group-chips") {
                                groupChipsContent()
                            }
                        }
                        if (filteredProfiles.isEmpty()) {
                            item(key = "empty-profiles") {
                                emptyProfilesContent()
                            }
                        } else {
                            itemsIndexed(filteredProfiles, key = { _, p -> p.id }) { index, entity ->
                                val position = when {
                                    filteredProfiles.size == 1 -> ExpressiveGroupPosition.SINGLE
                                    index == 0 -> ExpressiveGroupPosition.TOP
                                    index == filteredProfiles.lastIndex -> ExpressiveGroupPosition.BOTTOM
                                    else -> ExpressiveGroupPosition.MIDDLE
                                }
                                val isSelected = entity.id == selectedProxyId
                                DraggableItem(dragDropState = dragDropState, index = index) { _ ->
                                    ProfileExpressiveCard(
                                        entity = entity,
                                        profileName = entity.displayName(),
                                        profileAddress = entity.displayAddress(),
                                        selected = isSelected,
                                        position = position,
                                        selectMode = selectMode,
                                        showAddress = alwaysShowAddress,
                                        locked = entity.id in lockedIds,
                                        blurAddress = blurredAddress,
                                        showProfileTraffic = showProfileTraffic,
                                        securityAdvisory = securityAdvisory,
                                        onSelect = {
                                            if (selectMode) {
                                                onProfileSelected?.invoke(entity)
                                            } else {
                                                val oldId = DataStore.selectedProxy
                                                DataStore.selectedProxy = entity.id
                                                selectedProxyId = entity.id
                                                if (DataStore.serviceState.canStop && oldId != entity.id) {
                                                    SagerNet.reloadService()
                                                }
                                            }
                                        },
                                        onEdit = { context.startActivity(entity.settingIntent(context, false)) },
                                        onShareQr = { qrDialogData = entity.displayName() to entity.toStdLink() },
                                        onCopyLink = {
                                            SagerNet.trySetPrimaryClip(entity.toStdLink())
                                            onShowMessage(context.getString(R.string.copy_success))
                                        },
                                        onDuplicate = {
                                            runOnDefaultDispatcher {
                                                ProfileManager.createProfile(entity.groupId, entity.requireBean())
                                            }
                                        },
                                        onResetUsage = { resetUsage(entity) },
                                        onDelete = {
                                            deleteConfirmEntity = entity
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    qrDialogData?.let { (title, link) ->
        QrCodeDialog(
            title = title,
            content = link,
            onCopy = {
                SagerNet.trySetPrimaryClip(link)
                onShowMessage(context.getString(R.string.copy_success))
                qrDialogData = null
            },
            onDismiss = { qrDialogData = null },
        )
    }

    deleteConfirmEntity?.let { entity ->
        AppDialog(
            icon = Icons.Rounded.Delete,
            title = stringResource(R.string.delete_confirm_prompt),
            onDismiss = { deleteConfirmEntity = null },
            text = { Text(entity.displayName()) },
            confirmButton = {
                DialogDestructiveButton(label = stringResource(R.string.yes)) {
                    deleteConfirmEntity = null
                    runOnDefaultDispatcher {
                        ProfileManager.deleteProfile(entity.groupId, entity.id)
                    }
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(R.string.no)) {
                    deleteConfirmEntity = null
                }
            },
        )
    }
}

@Composable
private fun ProfileExpressiveCard(
    entity: ProxyEntity,
    profileName: String,
    profileAddress: String,
    selected: Boolean,
    position: ExpressiveGroupPosition,
    selectMode: Boolean,
    showAddress: Boolean,
    blurAddress: Boolean,
    showProfileTraffic: Boolean,
    securityAdvisory: Boolean,
    compact: Boolean = false,
    locked: Boolean = false,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onShareQr: () -> Unit,
    onCopyLink: () -> Unit,
    onDuplicate: () -> Unit,
    onResetUsage: () -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    ExpressiveSurfaceItem(
        position = position,
        selected = selected,
        onClick = onSelect,
        modifier = modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
    ) {
        val rawBean = runCatching { entity.requireBean() }.getOrNull()
        val isInsecureProfile = if (!securityAdvisory || rawBean == null) false else isBeanInsecure(rawBean)
        val displayTitle = if (rawBean?.name.isNullOrBlank() && blurAddress) {
            blurProxyAddress(profileAddress)
        } else {
            profileName
        }
        val displayAddr = if (!showAddress) {
            null
        } else {
            if (blurAddress) blurProxyAddress(profileAddress) else profileAddress
        }

        val badgesContent: @Composable () -> Unit = {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ExpressivePillBadge(
                    text = entity.displayType(),
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )

                if (entity.status == 1 && entity.ping > 0) {
                    val pingColor = when {
                        entity.ping < 200 -> Color(0xFF2E7D32)
                        entity.ping < 500 -> Color(0xFFEF6C00)
                        else -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        shape = CircleShape,
                        color = pingColor.copy(alpha = 0.14f),
                    ) {
                        RollingNumberText(
                            text = "${entity.ping} ms",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = pingColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                } else if (entity.status == 2 || entity.status == 3) {
                    ExpressivePillBadge(
                        text = entity.error?.take(16) ?: "Error",
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }

                if (isInsecureProfile) {
                    ExpressivePillBadge(
                        text = stringResource(R.string.insecure),
                        containerColor = Color(0xFFEF6C00).copy(alpha = 0.16f),
                        contentColor = Color(0xFFEF6C00),
                    )
                }

                if (showProfileTraffic && (entity.tx > 0 || entity.rx > 0)) {
                    val txStr = Formatter.formatShortFileSize(context, entity.tx)
                    val rxStr = Formatter.formatShortFileSize(context, entity.rx)
                    Surface(
                        shape = CircleShape,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                    ) {
                        RollingNumberText(
                            text = "↑$txStr ↓$rxStr",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        val optionsMenuButton: @Composable () -> Unit = {
            Box {
                IconButton(
                    onClick = hapticClick { menuExpanded = true },
                    modifier = if (compact) Modifier.size(28.dp) else Modifier,
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.amier_more_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FloatingGlassMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    if (compact && !locked) {
                        FloatingGlassMenuItem(
                            text = { Text(stringResource(R.string.edit)) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                            onClick = hapticClick {
                                menuExpanded = false
                                onEdit()
                            },
                        )
                    }
                    if (!locked) {
                        FloatingGlassMenuItem(
                            text = { Text(stringResource(R.string.share_qr_nfc)) },
                            leadingIcon = { Icon(Icons.Rounded.QrCode2, null) },
                            onClick = hapticClick {
                                menuExpanded = false
                                onShareQr()
                            },
                        )
                        FloatingGlassMenuItem(
                            text = { Text(stringResource(R.string.action_export_clipboard)) },
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                            onClick = hapticClick {
                                menuExpanded = false
                                onCopyLink()
                            },
                        )
                        FloatingGlassMenuItem(
                            text = { Text(stringResource(R.string.duplicate)) },
                            leadingIcon = { Icon(Icons.Rounded.FileCopy, null) },
                            onClick = hapticClick {
                                menuExpanded = false
                                onDuplicate()
                            },
                        )
                    }
                    FloatingGlassMenuItem(
                        text = { Text(stringResource(R.string.amier_reset_usage)) },
                        leadingIcon = { Icon(Icons.Rounded.CleaningServices, null) },
                        onClick = hapticClick {
                            menuExpanded = false
                            onResetUsage()
                        },
                    )
                    FloatingGlassMenuItem(
                        text = { Text(stringResource(R.string.delete)) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                        isDestructive = true,
                        onClick = hapticClick {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
        }

        if (compact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!selectMode) {
                        Spacer(modifier = Modifier.width(4.dp))
                        optionsMenuButton()
                    }
                }
                if (!displayAddr.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = displayAddr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                badgesContent()
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!displayAddr.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = displayAddr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    badgesContent()
                }
                if (!selectMode) {
                    if (!locked) {
                        IconButton(onClick = hapticClick(block = onEdit), shapes = IconButtonDefaults.shapes()) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.edit),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    optionsMenuButton()
                }
            }
        }
    }
}

private fun blurProxyAddress(address: String): String {
    if (address.isBlank()) return address
    val lastColon = address.lastIndexOf(':')
    val hasPort = lastColon > 0 && (address.startsWith("[") && address.indexOf(']') < lastColon || address.indexOf(':') == lastColon)
    val host = if (hasPort) address.substring(0, lastColon) else address
    val port = if (hasPort) address.substring(lastColon + 1) else null
    val blurredHost = when {
        host.startsWith("[") && host.endsWith("]") -> {
            val inner = host.substring(1, host.length - 1)
            "[${inner.substringBefore(':')}:****]"
        }

        host.matches(Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+$")) -> "${host.substringBefore('.')}.*.*.*"

        host.contains('.') -> {
            val parts = host.split('.')
            parts.mapIndexed { idx, part ->
                if (idx == parts.lastIndex || part.length <= 1) part else "${part.first()}***"
            }.joinToString(".")
        }

        host.length > 1 -> "${host.first()}***"

        else -> host
    }
    return if (port != null) "$blurredHost:${if (port.length > 1) "${port.first()}***" else port}" else blurredHost
}

private fun isBeanInsecure(bean: io.nekohasekai.sagernet.fmt.AbstractBean): Boolean = when (bean) {
    is io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean -> {
        bean.allowInsecure ||
            (bean.security.isBlank() || bean.security == "none") &&
            (bean !is io.nekohasekai.sagernet.fmt.v2ray.VMessBean || bean.encryption == "none")
    }

    is io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean -> bean.allowInsecure

    is io.nekohasekai.sagernet.fmt.tuic.TuicBean -> bean.allowInsecure

    is io.nekohasekai.sagernet.fmt.juicity.JuicityBean -> bean.allowInsecure

    is moe.matsuri.nb4a.proxy.anytls.AnyTLSBean -> bean.allowInsecure

    is io.nekohasekai.sagernet.fmt.socks.SOCKSBean -> true

    is io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean -> {
        bean.method.equals("none", true) || bean.method.equals("plain", true) || bean.method.contains("rc4", true)
    }

    else -> false
}
