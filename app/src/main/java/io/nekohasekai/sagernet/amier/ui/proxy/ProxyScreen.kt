package io.nekohasekai.sagernet.amier.ui.proxy

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import io.nekohasekai.sagernet.ui.components.dialogs.AppModalBottomSheet
import io.nekohasekai.sagernet.amier.proxy.PingRow
import io.nekohasekai.sagernet.amier.proxy.PingLabel
import io.nekohasekai.sagernet.amier.proxy.AutoPick
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.nekohasekai.sagernet.GroupOrder
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.aidl.TrafficData
import io.nekohasekai.sagernet.amier.lock.AmierLock
import io.nekohasekai.sagernet.amier.lock.LockedLink
import io.nekohasekai.sagernet.amier.proxy.AccountLayout
import io.nekohasekai.sagernet.amier.proxy.AmierAutoGroup
import io.nekohasekai.sagernet.amier.proxy.PingGrade
import io.nekohasekai.sagernet.amier.proxy.PluginNeed
import io.nekohasekai.sagernet.amier.proxy.ProfileTestMode
import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.proxy.pingBarTop
import io.nekohasekai.sagernet.amier.proxy.pingGrade
import io.nekohasekai.sagernet.amier.proxy.pingSortKey
import io.nekohasekai.sagernet.amier.proxy.recentPings
import io.nekohasekai.sagernet.amier.proxy.shownPing
import io.nekohasekai.sagernet.amier.proxy.reconcileMode
import io.nekohasekai.sagernet.amier.proxy.testProfiles
import io.nekohasekai.sagernet.amier.proxy.transportLabel
import io.nekohasekai.sagernet.amier.ui.theme.AmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.HeaderButton
import io.nekohasekai.sagernet.amier.ui.theme.RaisedGroup
import io.nekohasekai.sagernet.amier.ui.theme.raisedClick
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.GroupManager
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.ProxyGroup
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import io.nekohasekai.sagernet.fmt.v2ray.isTLS
import io.nekohasekai.sagernet.group.GroupUpdater
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.parseProxies
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.ScannerActivity
import io.nekohasekai.sagernet.ui.components.QrCodeDialog
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogDestructiveButton
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Akun yang butuh plugin yang belum terpasang; mode otomatis melewatinya. */
private fun missingPlugins(list: List<ProxyEntity>): Set<Long> {
    val plugins = PluginNeed.Checker()
    return list.filterNot(plugins::ready).mapTo(HashSet()) { it.id }
}

private fun sortByOrder(list: List<ProxyEntity>, order: Int, histories: Map<Long, String>): List<ProxyEntity> = when (order) {
    GroupOrder.BY_NAME -> list.sortedBy { it.displayName().lowercase() }
    GroupOrder.BY_DELAY -> list.sortedBy { pingSortKey(shownPing(it.status, it.ping, histories[it.id].orEmpty(), historyAtTest[it.id])) }
    else -> list.sortedBy { it.userOrder }
}

/**
 * Layar Proxy Amier: mode pemilihan + filter profil, akun sesuai [AccountLayout], menu ⋮ dan
 * tekan-lama kartu berisi semua aksi layar profil MeowBox (lihat [io.nekohasekai.sagernet.amier.menu.ProxyMenu]).
 */
@Composable
fun ProxyScreen(
    refreshSignal: Int,
    onShowMessage: (String) -> Unit,
    onOpenGroups: () -> Unit,
    openPicker: ProxyPicker? = null,
    onPickerHandled: () -> Unit = {},
    onTested: (Map<Long, Int>) -> Unit = {},
    wifiPaused: Boolean = false,
    onResetTraffic: (LongArray) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalAmierPalette.current

    var mode by remember { mutableStateOf(SelectMode.entries.getOrElse(DataStore.amierSelectMode) { SelectMode.MANUAL }) }
    var filter by remember { mutableLongStateOf(DataStore.amierProfileFilter) }
    var groups by remember { mutableStateOf<List<ProxyGroup>>(emptyList()) }
    // Kesamaan akun mengabaikan nama, jadi hasil ganti nama harus selalu dianggap baru.
    var profiles by remember { mutableStateOf<List<ProxyEntity>>(emptyList(), referentialEqualityPolicy()) }
    var selectedId by remember { mutableLongStateOf(DataStore.selectedProxy) }
    var testing by remember { mutableStateOf(false) }
    var searchActive by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var globalMode by remember { mutableStateOf(DataStore.globalMode) }
    var showMore by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    var layout by remember { mutableStateOf(AccountLayout.from(DataStore.amierAccountLayout)) }
    var showLayout by remember { mutableStateOf(false) }
    var showManual by remember { mutableStateOf(false) }
    var qrData by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteTarget by remember { mutableStateOf<ProxyEntity?>(null) }
    var lockedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var pluginMissing by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var pingRows by remember { mutableStateOf<Map<Long, PingRow>>(emptyMap()) }
    var activeIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    var reloadJob by remember { mutableStateOf<Job?>(null) }
    var explicitJob by remember { mutableStateOf<Job?>(null) }

    /**
     * Muat ulang daftar. [explicit] = pengguna baru memilih mode/profil: grup otomatis
     * langsung diterapkan. Selain itu (event database) muat ulang digabung (jeda singkat)
     * dan mode disesuaikan dulu dengan akun yang benar-benar terpilih.
     */
    fun reload(explicit: Boolean = false) {
        // Muat ulang pasif boleh dibatalkan & digabung; muat ulang eksplisit tidak pernah dibatalkan.
        reloadJob?.cancel()
        val pendingExplicit = explicitJob
        val m0 = mode
        val f0 = filter
        val job = scope.launch {
            if (!explicit) {
                pendingExplicit?.join()
                delay(250)
            }
            val result = withContext(Dispatchers.IO) {
                AmierAutoGroup.migrateStablePing()
                val auto = AmierAutoGroup.entity()
                val autoGroup = auto?.groupId
                val all = SagerDatabase.groupDao.allGroups().filter { it.id != autoGroup }
                val f = if (f0 == -1L || all.any { it.id == f0 }) f0 else -1L
                val histories = SagerDatabase.pingRowDao.all().associate { it.profileId to it.history }
                val items = if (f == -1L) {
                    all.flatMap { g -> sortByOrder(SagerDatabase.proxyDao.getByGroup(g.id), g.order, histories) }
                } else {
                    sortByOrder(SagerDatabase.proxyDao.getByGroup(f), all.first { it.id == f }.order, histories)
                }
                val m = if (explicit) m0 else reconcileMode(m0, DataStore.selectedProxy, auto?.id)
                if (m != m0) DataStore.amierSelectMode = m.ordinal
                if (m != SelectMode.MANUAL) {
                    withContext(NonCancellable) { AmierAutoGroup.apply(m, f, items.map { it.id }) }
                }
                listOf(all, items, f, m, AmierLock.lockedIds(), missingPlugins(items))
            }
            @Suppress("UNCHECKED_CAST")
            groups = result[0] as List<ProxyGroup>
            @Suppress("UNCHECKED_CAST")
            profiles = result[1] as List<ProxyEntity>
            val fixedFilter = result[2] as Long
            mode = result[3] as SelectMode
            @Suppress("UNCHECKED_CAST")
            lockedIds = result[4] as Set<Long>
            @Suppress("UNCHECKED_CAST")
            pluginMissing = result[5] as Set<Long>
            if (fixedFilter != filter) {
                filter = fixedFilter
                DataStore.amierProfileFilter = fixedFilter
            }
            selectedId = DataStore.selectedProxy
        }
        if (explicit) explicitJob = job else reloadJob = job
    }

    fun applyMode(newMode: SelectMode, newFilter: Long) {
        mode = newMode
        filter = newFilter
        DataStore.amierSelectMode = newMode.ordinal
        DataStore.amierProfileFilter = newFilter
        val ids = profiles.map { it.id }
        runOnDefaultDispatcher {
            // Daftar anggota untuk filter baru dihitung ulang di reload(); di sini cukup Manual.
            if (newMode == SelectMode.MANUAL) {
                AmierAutoGroup.apply(newMode, newFilter, ids)
            }
            onMainDispatcher { reload(explicit = true) }
        }
    }

    fun select(entity: ProxyEntity) {
        val wasAuto = mode != SelectMode.MANUAL
        if (wasAuto) {
            mode = SelectMode.MANUAL
            DataStore.amierSelectMode = SelectMode.MANUAL.ordinal
        }
        val old = DataStore.selectedProxy
        DataStore.selectedProxy = entity.id
        selectedId = entity.id
        if (DataStore.serviceState.canStop && old != entity.id) SagerNet.reloadService()
    }

    fun runTest(testMode: ProfileTestMode) {
        if (testing || profiles.isEmpty()) return
        testing = true
        // Config terkunci: isinya tersegel di proses layar, jadi tes URL diganti tes TCP.
        val snapshot = profiles.toList()
        val locked = lockedIds
        runOnDefaultDispatcher {
            val pings = testProfiles(context, snapshot, testMode, onEach = { updated ->
                onMainDispatcher {
                    historyAtTest[updated.id] = pingRows[updated.id]?.history.orEmpty()
                    profiles = profiles.map { if (it.id == updated.id) updated else it }
                }
            }, lockedIds = locked)
            onTested(pings)
            onMainDispatcher {
                testing = false
                reload()
                onShowMessage(context.getString(R.string.connection_test_finished))
            }
        }
    }

    fun addAccount(intent: Intent) {
        runOnDefaultDispatcher {
            AmierAutoGroup.useImportGroup()
            onMainDispatcher { context.startActivity(intent) }
        }
    }

    fun importText(text: String) {
        if (text.isBlank()) {
            onShowMessage(context.getString(R.string.action_import_err))
            return
        }
        runOnDefaultDispatcher {
            try {
                // Baris cslock:// (config terkunci) ditangani parseProxies + createProfile.
                if (text.lines().any { LockedLink.isLocked(it) } && !AmierLock.isAvailable) {
                    onMainDispatcher { onShowMessage(context.getString(R.string.amier_locked_unavailable)) }
                }
                val parsed = parseProxies(text)
                val target = if (parsed.isEmpty()) null else AmierAutoGroup.useImportGroup()
                parsed.forEach { ProfileManager.createProfile(target!!.id, it) }
                val total = parsed.size
                onMainDispatcher {
                    if (total == 0) {
                        onShowMessage(context.getString(R.string.no_proxies_found))
                    } else {
                        onShowMessage(context.getString(R.string.amier_added_to, total, target!!.displayName()))
                    }
                }
            } catch (e: Exception) {
                onMainDispatcher { onShowMessage(e.readableMessage) }
            }
        }
    }

    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runOnDefaultDispatcher {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                onMainDispatcher { importText(text.orEmpty()) }
            }
        }
    }

    LaunchedEffect(refreshSignal) { reload() }
    // Label kestabilan, dan akun yang sedang dipakai mode otomatis (ditulis proses VPN).
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(mode, testing, wifiPaused) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Plugin bisa baru dipasang di luar aplikasi.
            val current = profiles
            val missing = withContext(Dispatchers.IO) { missingPlugins(current) }
            if (profiles === current) pluginMissing = missing
            while (true) {
                pingRows = withContext(Dispatchers.IO) { SagerDatabase.pingRowDao.all().associateBy { it.profileId } }
                activeIds = if (mode != SelectMode.MANUAL && DataStore.serviceState.connected && !wifiPaused) AutoPick.activeIds(DataStore.amierAutoActive) else emptySet()
                delay(5_000)
            }
        }
    }
    DisposableEffect(Unit) {
        val profileListener = object : ProfileManager.Listener {
            override suspend fun onAdd(profile: ProxyEntity) = onMainDispatcher { reload() }
            override suspend fun onUpdated(data: List<TrafficData>) = Unit
            override suspend fun onUpdated(profile: ProxyEntity, noTraffic: Boolean) = onMainDispatcher {
                // Langsung tampil; reload() menyusul untuk urutan dan grup otomatis.
                profiles = profiles.map { if (it.id == profile.id) profile else it }
                reload()
            }
            override suspend fun onRemoved(groupId: Long, profileId: Long) = onMainDispatcher { reload() }
        }
        val groupListener = object : GroupManager.Listener {
            override suspend fun groupAdd(group: ProxyGroup) = onMainDispatcher { reload() }
            override suspend fun groupUpdated(group: ProxyGroup) = onMainDispatcher { reload() }
            override suspend fun groupRemoved(groupId: Long) = onMainDispatcher { reload() }
            override suspend fun groupUpdated(groupId: Long) = onMainDispatcher { reload() }
        }
        ProfileManager.addListener(profileListener)
        GroupManager.addListener(groupListener)
        onDispose {
            ProfileManager.removeListener(profileListener)
            GroupManager.removeListener(groupListener)
        }
    }

    val shown = if (query.isBlank()) {
        profiles
    } else {
        profiles.filter {
            it.displayName().contains(query, true) || it.displayType().contains(query, true) ||
                it.displayAddress().contains(query, true)
        }
    }
    val currentGroup = groups.firstOrNull { it.id == filter }
    val blurAddress = DataStore.configurationStore.getBoolean(Key.BLURRED_ADDRESS, false)
    val groupNames = groups.associate { it.id to it.displayName() }

    val nameLines = layout.nameLines(shown.map { it.displayName() })

    LazyVerticalGrid(
        columns = GridCells.Fixed(layout.columns),
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 12.dp),
        horizontalArrangement = Arrangement.spacedBy(if (layout.columns > 2) 8.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (layout.columns > 2) 8.dp else 12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.amier_tab_proxy),
                        color = palette.text,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    HeaderButton(onClick = { showAdd = true }) {
                        Icon(Icons.Rounded.Add, stringResource(R.string.amier_add_account), tint = palette.accent)
                    }
                    Spacer(Modifier.width(8.dp))
                    HeaderButton(onClick = { runTest(ProfileTestMode.URL) }) {
                        if (testing) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = palette.accent, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Bolt, stringResource(R.string.amier_test_all), tint = palette.accent)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box {
                        HeaderButton(onClick = { showMore = true }) {
                            Icon(Icons.Rounded.MoreVert, null, tint = palette.text)
                        }
                        DropdownMenu(expanded = showMore, onDismissRequest = { showMore = false }) {
                            MenuItem(stringResource(R.string.connection_test_url_test), enabled = !testing) {
                                showMore = false; runTest(ProfileTestMode.URL)
                            }
                            MenuItem(stringResource(R.string.connection_test_tcp_ping), enabled = !testing) {
                                showMore = false; runTest(ProfileTestMode.TCP)
                            }
                            MenuItem(stringResource(R.string.connection_test_icmp_ping), enabled = !testing) {
                                showMore = false; runTest(ProfileTestMode.ICMP)
                            }
                            MenuItem(stringResource(R.string.connection_test_clear_results)) {
                                showMore = false
                                val cleared = profiles.map { it.copy(status = 0, ping = 0, error = null) }
                                profiles = cleared
                                pingRows = pingRows - cleared.map { it.id }.toSet()
                                runOnDefaultDispatcher {
                                    SagerDatabase.proxyDao.updateProxy(cleared)
                                    cleared.forEach { SagerDatabase.pingRowDao.delete(it.id) }
                                }
                            }
                            MenuItem(stringResource(R.string.connection_test_delete_unavailable)) {
                                showMore = false
                                val unavailable = profiles.filter { (it.status == 2 || it.status == 3) && it.id !in lockedIds }
                                runOnDefaultDispatcher {
                                    unavailable.forEach { ProfileManager.deleteProfile(it.groupId, it.id) }
                                    onMainDispatcher { onShowMessage(context.getString(R.string.removed, unavailable.size)) }
                                }
                            }
                            MenuItem(stringResource(R.string.remove_duplicate), enabled = profiles.size > 1) {
                                showMore = false
                                val snapshot = profiles.filter { it.id !in lockedIds }
                                runOnDefaultDispatcher {
                                    val seen = HashSet<String>()
                                    val duplicates = snapshot.filter { e ->
                                        val key = "${e.type}:${e.requireBean().displayAddress()}:${e.requireBean().name}:${e.toStdLink()}"
                                        !seen.add(key)
                                    }
                                    duplicates.forEach { ProfileManager.deleteProfile(it.groupId, it.id) }
                                    onMainDispatcher { onShowMessage(context.getString(R.string.removed, duplicates.size)) }
                                }
                            }
                            HorizontalDivider()
                            if (currentGroup?.type == GroupType.SUBSCRIPTION) {
                                MenuItem(stringResource(R.string.update_current_subscription)) {
                                    showMore = false
                                    GroupUpdater.startUpdate(currentGroup, true)
                                }
                            }
                            MenuItem(stringResource(R.string.update_all_subscription)) {
                                showMore = false
                                runOnDefaultDispatcher {
                                    SagerDatabase.groupDao.allGroups()
                                        .filter { it.type == GroupType.SUBSCRIPTION }
                                        .forEach { GroupUpdater.startUpdate(it, true) }
                                }
                            }
                            MenuItem(stringResource(R.string.clear_traffic_statistics)) {
                                showMore = false
                                val ids = profiles.map { it.id }.toLongArray()
                                profiles = profiles.map { it.copy(tx = 0L, rx = 0L) }
                                runOnDefaultDispatcher {
                                    ProfileManager.resetTraffic(ids)
                                    // Proses VPN menyimpan angkanya sendiri dan menulisnya lagi bila tidak ikut dinolkan.
                                    onResetTraffic(ids)
                                }
                            }
                            HorizontalDivider()
                            MenuItem(stringResource(R.string.group_order), enabled = currentGroup != null) {
                                showMore = false; showSort = true
                            }
                            MenuItem(stringResource(R.string.amier_account_layout)) { showMore = false; showLayout = true }
                            MenuItem(stringResource(R.string.search)) { showMore = false; searchActive = true }
                            MenuItem(stringResource(R.string.global_mode), checked = globalMode) {
                                showMore = false
                                globalMode = !globalMode
                                DataStore.globalMode = globalMode
                                if (DataStore.serviceState.started) SagerNet.reloadService()
                            }
                            MenuItem(stringResource(R.string.menu_group)) { showMore = false; onOpenGroups() }
                        }
                        DropdownMenu(expanded = showSort, onDismissRequest = { showSort = false }) {
                            listOf(
                                GroupOrder.ORIGIN to R.string.group_order_origin,
                                GroupOrder.BY_NAME to R.string.group_order_by_name,
                                GroupOrder.BY_DELAY to R.string.group_order_by_delay,
                            ).forEach { (order, label) ->
                                MenuItem(stringResource(label), checked = currentGroup?.order == order) {
                                    showSort = false
                                    currentGroup?.let { g ->
                                        runOnDefaultDispatcher {
                                            g.order = order
                                            GroupManager.updateGroup(g)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    var modeOpen by remember { mutableStateOf(false) }
                    var profileOpen by remember { mutableStateOf(false) }
                    // Dibuka dari pintasan Beranda.
                    LaunchedEffect(openPicker) {
                        when (openPicker) {
                            ProxyPicker.MODE -> modeOpen = true
                            ProxyPicker.PROFILE -> profileOpen = true
                            null -> return@LaunchedEffect
                        }
                        onPickerHandled()
                    }
                    Box(Modifier.weight(1f)) {
                        Picker(palette, stringResource(R.string.amier_select_mode), modeLabel(mode)) { modeOpen = true }
                        if (modeOpen) {
                            ModeSheet(mode, onDismiss = { modeOpen = false }) { m ->
                                modeOpen = false
                                if (m != mode) applyMode(m, filter)
                            }
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        Picker(
                            palette,
                            stringResource(R.string.amier_profile_count, stringResource(R.string.amier_profile), profiles.size),
                            currentGroup?.displayName() ?: stringResource(R.string.amier_all_profiles),
                        ) { profileOpen = true }
                        DropdownMenu(expanded = profileOpen, onDismissRequest = { profileOpen = false }) {
                            MenuItem(stringResource(R.string.amier_all_profiles), checked = filter == -1L) {
                                profileOpen = false
                                if (filter != -1L) applyMode(mode, -1L)
                            }
                            groups.forEach { g ->
                                MenuItem(g.displayName(), checked = filter == g.id) {
                                    profileOpen = false
                                    if (filter != g.id) applyMode(mode, g.id)
                                }
                            }
                        }
                    }
                }

                if (searchActive) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.search)) },
                        trailingIcon = {
                            Icon(
                                Icons.Rounded.Close,
                                null,
                                modifier = Modifier.clickable {
                                    query = ""
                                    searchActive = false
                                },
                            )
                        },
                    )
                }

                if (shown.isEmpty()) {
                    Text(
                        stringResource(R.string.amier_no_accounts),
                        color = palette.muted,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
        }
        items(shown, key = { it.id }) { entity ->
            AccountCard(
                layout = layout,
                nameLines = nameLines,
                entity = entity,
                selected = entity.id == selectedId || entity.id in activeIds,
                label = PingLabel.from(pingRows[entity.id]?.label),
                ping = shownPing(entity.status, entity.ping, pingRows[entity.id]?.history.orEmpty(), historyAtTest[entity.id]),
                pings = recentPings(AutoPick.startHistory(pingRows[entity.id]?.history, if (entity.status == 1) entity.ping else null), PING_BARS),
                locked = entity.id in lockedIds,
                needsPlugin = entity.id in pluginMissing,
                subtitle = if (blurAddress) groupNames[entity.groupId].orEmpty() else entity.displayAddress(),
                onSelect = { select(entity) },
                onEdit = { context.startActivity(entity.settingIntent(context, false)) },
                onShareQr = { qrData = entity.displayName() to entity.toStdLink() },
                onCopyLink = {
                    SagerNet.trySetPrimaryClip(entity.toStdLink())
                    onShowMessage(context.getString(R.string.copy_success))
                },
                onDuplicate = { runOnDefaultDispatcher { ProfileManager.createProfile(entity.groupId, entity.requireBean()) } },
                onCopyLocked = {
                    val link = AmierLock.lockLink(entity.toStdLink())
                    if (link == null) {
                        onShowMessage(context.getString(R.string.amier_locked_unavailable))
                    } else {
                        SagerNet.trySetPrimaryClip(link)
                        onShowMessage(context.getString(R.string.copy_success))
                    }
                },
                onResetUsage = {
                    val ids = longArrayOf(entity.id)
                    profiles = profiles.map { if (it.id == entity.id) it.copy(tx = 0L, rx = 0L) else it }
                    runOnDefaultDispatcher {
                        ProfileManager.resetTraffic(ids)
                        onResetTraffic(ids)
                    }
                    onShowMessage(context.getString(R.string.amier_reset_usage_done, entity.displayName()))
                },
                onDelete = { deleteTarget = entity },
            )
        }
    }

    if (showAdd) {
        AddAccountSheet(
            onDismiss = { showAdd = false },
            onClipboard = {
                showAdd = false
                importText(SagerNet.getClipboardText())
            },
            onScan = {
                showAdd = false
                addAccount(Intent(context, ScannerActivity::class.java))
            },
            onFile = {
                showAdd = false
                importFile.launch("*/*")
            },
            onManual = {
                showAdd = false
                showManual = true
            },
        )
    }

    if (showLayout) {
        LayoutSheet(layout, onDismiss = { showLayout = false }) {
            showLayout = false
            layout = it
            DataStore.amierAccountLayout = it.ordinal
        }
    }

    if (showManual) {
        AppDialog(
            title = stringResource(R.string.add_profile_methods_manual_settings),
            onDismiss = { showManual = false },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(manualProtocols) { p ->
                        Text(
                            text = p.label ?: stringResource(p.labelRes!!),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showManual = false
                                    addAccount(p.intent(context))
                                }
                                .padding(vertical = 12.dp),
                        )
                    }
                }
            },
            confirmButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) { showManual = false }
            },
        )
    }

    qrData?.let { (title, link) ->
        QrCodeDialog(
            title = title,
            content = link,
            onCopy = {
                SagerNet.trySetPrimaryClip(link)
                onShowMessage(context.getString(R.string.copy_success))
                qrData = null
            },
            onDismiss = { qrData = null },
        )
    }

    deleteTarget?.let { entity ->
        AppDialog(
            icon = Icons.Rounded.Delete,
            title = stringResource(R.string.delete_confirm_prompt),
            onDismiss = { deleteTarget = null },
            text = { Text(entity.displayName()) },
            confirmButton = {
                DialogDestructiveButton(label = stringResource(R.string.yes)) {
                    deleteTarget = null
                    runOnDefaultDispatcher { ProfileManager.deleteProfile(entity.groupId, entity.id) }
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(R.string.no)) { deleteTarget = null }
            },
        )
    }
}

/** Pemilih yang dibuka langsung dari kartu Beranda. */
enum class ProxyPicker { MODE, PROFILE }

@Composable
private fun modeLabel(mode: SelectMode): String = stringResource(
    when (mode) {
        SelectMode.MANUAL -> R.string.amier_mode_manual
        SelectMode.BEST_PING -> R.string.amier_mode_best_ping
        SelectMode.STABLE_PING -> R.string.amier_mode_stable_ping
        SelectMode.LOAD_BALANCE -> R.string.amier_mode_load_balance
    },
)

@Composable
private fun modeDescription(mode: SelectMode): String = stringResource(
    when (mode) {
        SelectMode.MANUAL -> R.string.amier_mode_manual_desc
        SelectMode.BEST_PING -> R.string.amier_mode_best_ping_desc
        SelectMode.STABLE_PING -> R.string.amier_mode_stable_ping_desc
        SelectMode.LOAD_BALANCE -> R.string.amier_mode_load_balance_desc
    },
)

/** Pilihan mode beserta penjelasannya. */
@Composable
private fun ModeSheet(current: SelectMode, onDismiss: () -> Unit, onSelect: (SelectMode) -> Unit) {
    val palette = LocalAmierPalette.current
    AppModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.amier_select_mode), color = palette.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            SelectMode.entries.forEach { m ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .raisedClick(outline = palette.accent.takeIf { m == current }, role = Role.RadioButton) { onSelect(m) }
                        .semantics { selected = m == current }
                        .padding(14.dp),
                ) {
                    Text(modeLabel(m), color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(modeDescription(m), color = palette.muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** Pilihan tampilan akun: berapa yang berjejer ke samping. */
@Composable
private fun LayoutSheet(current: AccountLayout, onDismiss: () -> Unit, onSelect: (AccountLayout) -> Unit) {
    val palette = LocalAmierPalette.current
    AppModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.amier_account_layout), color = palette.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            AccountLayout.entries.forEach { option ->
                val (name, description) = when (option) {
                    AccountLayout.LIST -> R.string.amier_layout_list to R.string.amier_layout_list_desc
                    AccountLayout.CARD -> R.string.amier_layout_card to R.string.amier_layout_card_desc
                    AccountLayout.COMPACT -> R.string.amier_layout_compact to R.string.amier_layout_compact_desc
                    AccountLayout.DENSE -> R.string.amier_layout_dense to R.string.amier_layout_dense_desc
                    AccountLayout.MINI -> R.string.amier_layout_mini to R.string.amier_layout_mini_desc
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .raisedClick(outline = palette.accent.takeIf { option == current }, role = Role.RadioButton) { onSelect(option) }
                        .semantics { selected = option == current }
                        .padding(14.dp),
                ) {
                    Text(stringResource(name), color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(description), color = palette.muted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun AddAccountSheet(onDismiss: () -> Unit, onClipboard: () -> Unit, onScan: () -> Unit, onFile: () -> Unit, onManual: () -> Unit) {
    val palette = LocalAmierPalette.current
    AppModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.amier_add_account), color = palette.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            RaisedGroup {
                listOf(
                    Triple(Icons.Rounded.ContentPaste, R.string.action_import, onClipboard),
                    Triple(Icons.Rounded.QrCodeScanner, R.string.add_profile_methods_scan_qr_code, onScan),
                    Triple(Icons.Rounded.UploadFile, R.string.action_import_file, onFile),
                    Triple(Icons.Rounded.Edit, R.string.add_profile_methods_manual_settings, onManual),
                ).forEachIndexed { i, (icon, label, onClick) ->
                    if (i > 0) HorizontalDivider(color = palette.border)
                    Row(
                        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(icon, null, tint = palette.accent)
                        Spacer(Modifier.width(14.dp))
                        Text(stringResource(label), color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuItem(text: String, enabled: Boolean = true, checked: Boolean = false, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text) },
        enabled = enabled,
        trailingIcon = if (checked) ({ Icon(Icons.Rounded.Check, null) }) else null,
        onClick = onClick,
    )
}

@Composable
private fun Picker(palette: AmierPalette, label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .raisedClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = palette.muted, style = MaterialTheme.typography.labelSmall)
            Text(
                value,
                color = palette.text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.Rounded.ExpandMore, null, tint = palette.muted)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AccountCard(
    layout: AccountLayout,
    nameLines: Int,
    entity: ProxyEntity,
    selected: Boolean,
    label: PingLabel,
    ping: Int?,
    pings: List<Int>,
    locked: Boolean,
    needsPlugin: Boolean,
    subtitle: String,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onShareQr: () -> Unit,
    onCopyLink: () -> Unit,
    onDuplicate: () -> Unit,
    onCopyLocked: () -> Unit,
    onResetUsage: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    var menu by remember { mutableStateOf(false) }
    Box {
        val card = Modifier
            .fillMaxWidth()
            .raisedClick(outline = palette.accent.takeIf { selected }, onLongClick = { menu = true }, onClick = onSelect)
        when (layout) {
            AccountLayout.LIST -> ListBody(card, entity, selected, ping, pings, locked, needsPlugin, subtitle)
            AccountLayout.CARD -> CardBody(card, entity, selected, label, ping, pings, locked, needsPlugin, subtitle)
            AccountLayout.COMPACT -> CompactBody(card, entity, ping, pings, locked, needsPlugin, nameLines)
            AccountLayout.DENSE, AccountLayout.MINI -> SmallBody(card, entity, ping, locked, needsPlugin, nameLines, mini = layout == AccountLayout.MINI)
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            MenuItem(stringResource(R.string.select_profile)) { menu = false; onSelect() }
            // Config terkunci: tidak bisa dilihat, diubah, dibagikan, atau disalin.
            if (!locked) {
                MenuItem(stringResource(R.string.edit)) { menu = false; onEdit() }
                MenuItem(stringResource(R.string.share_qr_nfc)) { menu = false; onShareQr() }
                MenuItem(stringResource(R.string.action_export_clipboard)) { menu = false; onCopyLink() }
                MenuItem(stringResource(R.string.duplicate)) { menu = false; onDuplicate() }
                if (AmierLock.isAvailable && entity.haveStandardLink() && !entity.toStdLink().startsWith("sn://")) {
                    MenuItem(stringResource(R.string.amier_locked_copy)) { menu = false; onCopyLocked() }
                }
            }
            MenuItem(stringResource(R.string.amier_reset_usage)) { menu = false; onResetUsage() }
            MenuItem(stringResource(R.string.delete)) { menu = false; onDelete() }
        }
    }
}

@Composable
private fun LockIcon() {
    Icon(Icons.Rounded.Lock, stringResource(R.string.amier_locked), tint = LocalAmierPalette.current.warning, modifier = Modifier.size(14.dp))
}

/** Transport VLESS, VMess, dan Trojan; protokol lain tidak punya pilihan transport. */
private fun ProxyEntity.transport(short: Boolean): String? = when (val bean = requireBean()) {
    is VMessBean, is TrojanBean -> (bean as StandardV2RayBean).let {
        transportLabel(it.type, it.isTLS(), !it.realityPubKey.isNullOrBlank(), short)
    }
    else -> null
}

/** Baris jenis akun; diganti peringatan bila pluginnya belum ada. */
@Composable
private fun TypeText(entity: ProxyEntity, needsPlugin: Boolean, detail: String?, style: TextStyle, short: Boolean = true) {
    val palette = LocalAmierPalette.current
    val type = entity.displayType()
    val full = listOfNotNull(type, entity.transport(short)).joinToString(" · ")
    Text(
        when {
            !needsPlugin -> if (detail == null) full else "$full · $detail"
            detail == null -> stringResource(R.string.amier_needs_plugin)
            else -> "$type · ${stringResource(R.string.amier_needs_plugin)}"
        },
        color = if (needsPlugin) palette.warning else palette.muted,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun AccountName(entity: ProxyEntity, modifier: Modifier = Modifier, lines: Int = 1) {
    Text(
        entity.displayName(),
        color = LocalAmierPalette.current.text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        minLines = lines,
        maxLines = lines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Ping berwarna menurut tingkatnya, untuk tampilan yang tidak menulis Stabil/Cukup/Goyang. */
@Composable
private fun PingText(ping: Int?, unit: Boolean, modifier: Modifier = Modifier) {
    val palette = LocalAmierPalette.current
    Text(
        when {
            ping == null -> "—"
            ping <= 0 -> "×"
            unit -> "$ping ms"
            else -> "$ping"
        },
        color = when {
            ping == null -> palette.muted
            ping <= 0 -> palette.pingBad
            else -> when (pingGrade(ping)) {
                PingGrade.GOOD -> palette.pingGood
                PingGrade.FAIR -> palette.pingFair
                PingGrade.BAD, PingGrade.FAILED -> palette.pingBad
            }
        },
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        textAlign = TextAlign.End,
        modifier = modifier,
    )
}

/** Daftar: satu akun per baris, alamat paling lengkap. */
@Composable
private fun ListBody(modifier: Modifier, entity: ProxyEntity, selected: Boolean, ping: Int?, pings: List<Int>, locked: Boolean, needsPlugin: Boolean, subtitle: String) {
    val palette = LocalAmierPalette.current
    Row(modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccountName(entity, Modifier.weight(1f, fill = false))
                if (locked) {
                    Spacer(Modifier.width(4.dp))
                    LockIcon()
                }
                if (selected) {
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(7.dp).clip(CircleShape).background(palette.accent))
                }
            }
            TypeText(entity, needsPlugin, subtitle, MaterialTheme.typography.labelMedium, short = false)
        }
        Spacer(Modifier.width(10.dp))
        PingBars(pings, modifier = Modifier.width(72.dp))
        PingText(ping, unit = true, Modifier.width(60.dp))
    }
}

/** Kartu: dua ke samping. */
@Composable
private fun CardBody(modifier: Modifier, entity: ProxyEntity, selected: Boolean, label: PingLabel, ping: Int?, pings: List<Int>, locked: Boolean, needsPlugin: Boolean, subtitle: String) {
    val palette = LocalAmierPalette.current
    Column(modifier.padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                entity.displayName(),
                color = palette.text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (locked) {
                Icon(Icons.Rounded.Lock, stringResource(R.string.amier_locked), tint = palette.warning, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
            }
            if (selected) Box(Modifier.size(7.dp).clip(CircleShape).background(palette.accent))
        }
        Spacer(Modifier.height(2.dp))
        TypeText(entity, needsPlugin, subtitle, MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val labelText = when (label) {
                PingLabel.STABLE -> stringResource(R.string.amier_ping_stable)
                PingLabel.FAIR -> stringResource(R.string.amier_ping_fair)
                PingLabel.SHAKY -> stringResource(R.string.amier_ping_shaky)
                PingLabel.UNKNOWN -> ""
            }
            Text(
                labelText,
                color = palette.muted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Text(
                when {
                    ping == null -> "—"
                    ping > 0 -> "$ping ms"
                    else -> "×"
                },
                color = palette.text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(5.dp))
        PingBars(pings)
    }
}

/** Ringkas: tiga ke samping, tanpa alamat. */
@Composable
private fun CompactBody(modifier: Modifier, entity: ProxyEntity, ping: Int?, pings: List<Int>, locked: Boolean, needsPlugin: Boolean, nameLines: Int) {
    Column(modifier.padding(9.dp)) {
        AccountName(entity, lines = nameLines)
        TypeText(entity, needsPlugin, null, MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PingBars(pings, count = 8, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            if (locked) LockIcon()
            PingText(ping, unit = false)
        }
    }
}

/** Padat (empat) dan Mini (lima ke samping): nama, protokol, dan ping saja. */
@Composable
private fun SmallBody(modifier: Modifier, entity: ProxyEntity, ping: Int?, locked: Boolean, needsPlugin: Boolean, nameLines: Int, mini: Boolean) {
    val palette = LocalAmierPalette.current
    val align = if (mini) TextAlign.Center else TextAlign.Start
    Column(
        modifier.padding(horizontal = if (mini) 5.dp else 8.dp, vertical = 8.dp),
        horizontalAlignment = if (mini) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            entity.displayName(),
            color = palette.text,
            style = if (mini) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            minLines = nameLines,
            maxLines = nameLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = align,
        )
        // Protokol dan transport tidak muat sebaris di sini.
        listOf(
            entity.displayType(),
            if (needsPlugin) stringResource(R.string.amier_needs_plugin) else entity.transport(short = true).orEmpty(),
        ).forEachIndexed { i, line ->
            Text(
                line,
                color = if (needsPlugin && i == 1) palette.warning else palette.muted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            PingText(ping, unit = !mini)
            if (locked) {
                Spacer(Modifier.width(3.dp))
                LockIcon()
            }
        }
    }
}

private const val PING_BARS = 12

/** Riwayat ping tiap akun saat tes manual terakhir (lihat [shownPing]). */
private val historyAtTest = mutableStateMapOf<Long, String>()

/** Riwayat ping sebagai batang selebar kartu, terbaru di kanan; ping gagal = batang penuh yang pudar. */
@Composable
private fun PingBars(allPings: List<Int>, count: Int = PING_BARS, modifier: Modifier = Modifier.fillMaxWidth()) {
    val pings = allPings.takeLast(count)
    val palette = LocalAmierPalette.current
    Canvas(modifier.height(10.dp)) {
        val gap = 2.dp.toPx()
        val width = (size.width - gap * (count - 1)) / count
        val top = pingBarTop(pings)
        pings.forEachIndexed { i, ms ->
            val grade = pingGrade(ms)
            val color = when (grade) {
                PingGrade.GOOD -> palette.pingGood
                PingGrade.FAIR -> palette.pingFair
                PingGrade.BAD -> palette.pingBad
                PingGrade.FAILED -> palette.pingBad.copy(alpha = 0.35f)
            }
            val height = if (grade == PingGrade.FAILED) size.height else (ms.toFloat() / top * size.height).coerceIn(2.dp.toPx(), size.height)
            drawRoundRect(
                color = color,
                topLeft = Offset((count - pings.size + i) * (width + gap), size.height - height),
                size = Size(width, height),
                cornerRadius = CornerRadius(1.dp.toPx()),
            )
        }
    }
}
