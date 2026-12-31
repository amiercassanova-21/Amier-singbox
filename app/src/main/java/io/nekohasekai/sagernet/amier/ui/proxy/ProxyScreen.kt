package io.nekohasekai.sagernet.amier.ui.proxy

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
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.GroupOrder
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.aidl.TrafficData
import io.nekohasekai.sagernet.amier.lock.AmierLock
import io.nekohasekai.sagernet.amier.lock.LockedLink
import io.nekohasekai.sagernet.amier.proxy.AmierAutoGroup
import io.nekohasekai.sagernet.amier.proxy.PingGrade
import io.nekohasekai.sagernet.amier.proxy.ProfileTestMode
import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.proxy.pingGrade
import io.nekohasekai.sagernet.amier.proxy.recentPings
import io.nekohasekai.sagernet.amier.proxy.shownPing
import io.nekohasekai.sagernet.amier.proxy.reconcileMode
import io.nekohasekai.sagernet.amier.proxy.testProfiles
import io.nekohasekai.sagernet.amier.ui.theme.AmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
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

private fun sortByOrder(list: List<ProxyEntity>, order: Int): List<ProxyEntity> = when (order) {
    GroupOrder.BY_NAME -> list.sortedBy { it.displayName().lowercase() }
    GroupOrder.BY_DELAY -> list.sortedBy { if (it.status == 1) it.ping else Int.MAX_VALUE }
    else -> list.sortedBy { it.userOrder }
}

/**
 * Layar Proxy Amier: mode pemilihan + filter profil, grid akun 2 kolom, menu ⋮ dan
 * tekan-lama kartu berisi semua aksi layar profil MeowBox (lihat [io.nekohasekai.sagernet.amier.menu.ProxyMenu]).
 */
@Composable
fun ProxyScreen(
    refreshSignal: Int,
    onShowMessage: (String) -> Unit,
    onOpenGroups: () -> Unit,
    openPicker: ProxyPicker? = null,
    onPickerHandled: () -> Unit = {},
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
    var showManual by remember { mutableStateOf(false) }
    var qrData by remember { mutableStateOf<Pair<String, String>?>(null) }
    var deleteTarget by remember { mutableStateOf<ProxyEntity?>(null) }
    var lockedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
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
                val items = if (f == -1L) {
                    all.flatMap { g -> sortByOrder(SagerDatabase.proxyDao.getByGroup(g.id), g.order) }
                } else {
                    sortByOrder(SagerDatabase.proxyDao.getByGroup(f), all.first { it.id == f }.order)
                }
                val m = if (explicit) m0 else reconcileMode(m0, DataStore.selectedProxy, auto?.id)
                if (m != m0) DataStore.amierSelectMode = m.ordinal
                if (m != SelectMode.MANUAL) {
                    withContext(NonCancellable) { AmierAutoGroup.apply(m, f, items.map { it.id }) }
                }
                listOf(all, items, f, m, AmierLock.lockedIds())
            }
            @Suppress("UNCHECKED_CAST")
            groups = result[0] as List<ProxyGroup>
            @Suppress("UNCHECKED_CAST")
            profiles = result[1] as List<ProxyEntity>
            val fixedFilter = result[2] as Long
            mode = result[3] as SelectMode
            @Suppress("UNCHECKED_CAST")
            lockedIds = result[4] as Set<Long>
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
            testProfiles(context, snapshot, testMode, onEach = { updated ->
                onMainDispatcher {
                    historyAtTest[updated.id] = pingRows[updated.id]?.history.orEmpty()
                    profiles = profiles.map { if (it.id == updated.id) updated else it }
                }
            }, lockedIds = locked)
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
    LaunchedEffect(mode, testing) {
        while (true) {
            pingRows = withContext(Dispatchers.IO) { SagerDatabase.pingRowDao.all().associateBy { it.profileId } }
            activeIds = if (mode != SelectMode.MANUAL && DataStore.serviceState.connected) AutoPick.activeIds(DataStore.amierAutoActive) else emptySet()
            delay(5_000)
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

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.amier_tab_proxy),
                        color = palette.text,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    HeaderButton(palette, onClick = { runTest(ProfileTestMode.URL) }) {
                        if (testing) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = palette.accent, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Bolt, stringResource(R.string.amier_test_all), tint = palette.accent)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box {
                        HeaderButton(palette, onClick = { showMore = true }) {
                            Icon(Icons.Rounded.MoreVert, null, tint = palette.text)
                        }
                        DropdownMenu(expanded = showMore, onDismissRequest = { showMore = false }) {
                            MenuItem(stringResource(R.string.amier_add_account)) { showMore = false; showAdd = true }
                            HorizontalDivider()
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
                                runOnDefaultDispatcher { ProfileManager.resetTraffic(ids) }
                            }
                            HorizontalDivider()
                            MenuItem(stringResource(R.string.group_order), enabled = currentGroup != null) {
                                showMore = false; showSort = true
                            }
                            MenuItem(stringResource(R.string.search)) { showMore = false; searchActive = true }
                            MenuItem(stringResource(R.string.global_mode), checked = globalMode) {
                                showMore = false
                                globalMode = !globalMode
                                DataStore.globalMode = globalMode
                                if (DataStore.serviceState.started) SagerNet.reloadService()
                            }
                            MenuItem(stringResource(R.string.menu_group)) { showMore = false; onOpenGroups() }
                        }
                        DropdownMenu(expanded = showAdd, onDismissRequest = { showAdd = false }) {
                            MenuItem(stringResource(R.string.add_profile_methods_scan_qr_code)) {
                                showAdd = false
                                addAccount(Intent(context, ScannerActivity::class.java))
                            }
                            MenuItem(stringResource(R.string.action_import)) {
                                showAdd = false
                                importText(SagerNet.getClipboardText())
                            }
                            MenuItem(stringResource(R.string.action_import_file)) {
                                showAdd = false
                                importFile.launch("*/*")
                            }
                            MenuItem(stringResource(R.string.add_profile_methods_manual_settings)) {
                                showAdd = false; showManual = true
                            }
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

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        DropdownMenu(expanded = modeOpen, onDismissRequest = { modeOpen = false }) {
                            SelectMode.entries.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(modeLabel(m)) },
                                    trailingIcon = when {
                                        m == mode -> ({ Icon(Icons.Rounded.Check, null) })
                                        else -> null
                                    },
                                    onClick = {
                                        modeOpen = false
                                        if (m != mode) applyMode(m, filter)
                                    },
                                )
                            }
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        Picker(
                            palette,
                            stringResource(R.string.amier_profile),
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

                Text(modeDescription(mode), color = palette.muted, style = MaterialTheme.typography.bodySmall)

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

                Text(
                    stringResource(R.string.amier_account_count, shown.size),
                    color = palette.muted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.align(Alignment.End),
                )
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
                entity = entity,
                selected = entity.id == selectedId || entity.id in activeIds,
                label = PingLabel.from(pingRows[entity.id]?.label),
                ping = shownPing(entity.status, entity.ping, pingRows[entity.id]?.history.orEmpty(), historyAtTest[entity.id]),
                pings = recentPings(AutoPick.startHistory(pingRows[entity.id]?.history, if (entity.status == 1) entity.ping else null), PING_BARS),
                locked = entity.id in lockedIds,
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
                onDelete = { deleteTarget = entity },
            )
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

@Composable
private fun HeaderButton(palette: AmierPalette, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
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
            .clip(RoundedCornerShape(16.dp))
            .background(palette.card)
            .clickable(onClick = onClick)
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
    entity: ProxyEntity,
    selected: Boolean,
    label: PingLabel,
    ping: Int?,
    pings: List<Int>,
    locked: Boolean,
    subtitle: String,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onShareQr: () -> Unit,
    onCopyLink: () -> Unit,
    onDuplicate: () -> Unit,
    onCopyLocked: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    var menu by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    Box {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(if (selected) palette.accent.copy(alpha = 0.10f) else palette.card)
                .border(1.dp, if (selected) palette.accent.copy(alpha = 0.55f) else palette.card, shape)
                .combinedClickable(onClick = onSelect, onLongClick = { menu = true })
                .padding(12.dp),
        ) {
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
            Text(
                "${entity.displayType()} · $subtitle",
                color = palette.muted,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
            MenuItem(stringResource(R.string.delete)) { menu = false; onDelete() }
        }
    }
}

private const val PING_BARS = 12

/** Riwayat ping tiap akun saat tes manual terakhir (lihat [shownPing]). */
private val historyAtTest = mutableStateMapOf<Long, String>()

/** Riwayat ping sebagai batang selebar kartu, terbaru di kanan; ping gagal = batang penuh yang pudar. */
@Composable
private fun PingBars(pings: List<Int>) {
    val palette = LocalAmierPalette.current
    Canvas(Modifier.fillMaxWidth().height(10.dp)) {
        val gap = 2.dp.toPx()
        val width = (size.width - gap * (PING_BARS - 1)) / PING_BARS
        pings.forEachIndexed { i, ms ->
            val grade = pingGrade(ms)
            val color = when (grade) {
                PingGrade.GOOD -> palette.pingGood
                PingGrade.FAIR -> palette.pingFair
                PingGrade.BAD -> palette.pingBad
                PingGrade.FAILED -> palette.pingBad.copy(alpha = 0.35f)
            }
            val height = if (grade == PingGrade.FAILED) size.height else (ms / 1000f * size.height).coerceIn(2.dp.toPx(), size.height)
            drawRoundRect(
                color = color,
                topLeft = Offset((PING_BARS - pings.size + i) * (width + gap), size.height - height),
                size = Size(width, height),
                cornerRadius = CornerRadius(1.dp.toPx()),
            )
        }
    }
}
