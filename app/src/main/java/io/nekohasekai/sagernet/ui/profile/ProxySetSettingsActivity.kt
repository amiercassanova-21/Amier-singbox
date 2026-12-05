package io.nekohasekai.sagernet.ui.profile

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.CONNECTION_TEST_URL
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.ProxyGroup
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.fmt.internal.ProxySetBean
import io.nekohasekai.sagernet.ui.ProfileSelectActivity
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressivePillBadge
import io.nekohasekai.sagernet.ui.components.ExpressiveSectionHeader
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogOptionRow
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.LocalEditorContentPadding
import io.nekohasekai.sagernet.ui.components.navigation.LocalEditorListState
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.StoreEditTextPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreListPref
import io.nekohasekai.sagernet.ui.components.preferences.StoreSwitchPref
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButtonDefaults

class ProxySetSettingsActivity : ProfileSettingsActivity<ProxySetBean>() {

    override val showDialerSection: Boolean = false

    override fun createEntity() = ProxySetBean()

    override fun ProxySetBean.init() {
        val c = DataStore.profileCacheStore
        DataStore.profileName = name
        c.putString("proxySetManagement", (management ?: ProxySetBean.MANAGEMENT_SELECTOR).toString())
        c.putString("proxySetType", (type ?: ProxySetBean.TYPE_LIST).toString())
        c.putString("proxySetProxies", proxies.orEmpty().joinToString(","))
        c.putLong("proxySetGroupId", groupId ?: 0L)
        c.putString("proxySetGroupFilter", groupFilterNotRegex.orEmpty())
        c.putBoolean("proxySetInterrupt", interruptExistConnections == true)
        c.putString("proxySetTestUrl", testURL.orEmpty().ifBlank { CONNECTION_TEST_URL })
        c.putString("proxySetInterval", interval.orEmpty().ifBlank { "3m" })
        c.putString("proxySetIdleTimeout", testIdleTimeout.orEmpty().ifBlank { "3m" })
        c.putString("proxySetTolerance", (testTolerance ?: 50).toString())
    }

    override fun ProxySetBean.serialize() {
        val c = DataStore.profileCacheStore
        name = DataStore.profileName
        management = c.getString("proxySetManagement")?.toIntOrNull() ?: ProxySetBean.MANAGEMENT_SELECTOR
        type = c.getString("proxySetType")?.toIntOrNull() ?: ProxySetBean.TYPE_LIST
        proxies = c.getString("proxySetProxies").orEmpty()
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
        groupId = c.getLong("proxySetGroupId", 0L)
        groupFilterNotRegex = c.getString("proxySetGroupFilter").orEmpty().trim()
        interruptExistConnections = c.getBoolean("proxySetInterrupt", false)
        testURL = c.getString("proxySetTestUrl").orEmpty().trim().ifEmpty { CONNECTION_TEST_URL }
        interval = c.getString("proxySetInterval").orEmpty().trim().ifEmpty { "3m" }
        testIdleTimeout = c.getString("proxySetIdleTimeout").orEmpty().trim().ifEmpty { "3m" }
        testTolerance = c.getString("proxySetTolerance")?.toIntOrNull() ?: 50
    }

    @Composable
    override fun ProfileSettingsContent(store: ComposePreferenceStore) {
        val context = LocalContext.current
        val management = store.getString(Key.PROXY_SET_MANAGEMENT, "0").toIntOrNull() ?: ProxySetBean.MANAGEMENT_SELECTOR
        val sourceType = store.getString(Key.PROXY_SET_TYPE, "0").toIntOrNull() ?: ProxySetBean.TYPE_LIST
        val isUrlTest = management == ProxySetBean.MANAGEMENT_URLTEST
        val isBalancer = management == ProxySetBean.MANAGEMENT_BALANCER
        val isGroupSource = sourceType == ProxySetBean.TYPE_GROUP

        var proxyIds by remember {
            mutableStateOf(
                store.getString(Key.PROXY_SET_PROXIES)
                    .split(",")
                    .mapNotNull { it.trim().toLongOrNull() },
            )
        }
        var entities by remember { mutableStateOf<List<ProxyEntity>>(emptyList()) }
        var allGroups by remember { mutableStateOf<List<ProxyGroup>>(emptyList()) }
        var selectedGroupId by remember {
            mutableLongStateOf(DataStore.profileCacheStore.getLong(Key.PROXY_SET_GROUP_ID, 0L))
        }
        var showGroupPicker by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            allGroups = withContext(Dispatchers.IO) { SagerDatabase.groupDao.allGroups() }
        }

        LaunchedEffect(proxyIds) {
            entities = withContext(Dispatchers.IO) {
                val map = ProfileManager.getProfiles(proxyIds).associateBy { it.id }
                proxyIds.mapNotNull { map[it] }
            }
        }

        fun updateIds(newIds: List<Long>) {
            proxyIds = newIds
            store.putString(Key.PROXY_SET_PROXIES, newIds.joinToString(","))
        }

        val selectLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult(),
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val id = result.data?.getLongExtra(ProfileSelectActivity.EXTRA_PROFILE_ID, 0L) ?: 0L
                if (id != 0L && id != DataStore.editingId && id !in proxyIds) {
                    updateIds(proxyIds + id)
                }
            }
        }

        val listState = LocalEditorListState.current ?: rememberLazyListState()
        val contentPadding = LocalEditorContentPadding.current ?: PaddingValues(vertical = 8.dp)

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
        ) {
            item {
                PrefCategory(titleRes = R.string.proxy_set) {
                    StoreEditTextPref(
                        store = store,
                        key = Key.PROFILE_NAME,
                        titleRes = R.string.profile_name,
                        icon = Icons.Rounded.Title,
                        position = ExpressiveGroupPosition.TOP,
                    )
                    StoreListPref(
                        store = store,
                        key = Key.PROXY_SET_MANAGEMENT,
                        titleRes = R.string.proxy_set_management,
                        entriesRes = R.array.proxy_set_management_entries,
                        entryValuesRes = R.array.int_array_3,
                        defaultValue = "0",
                        icon = Icons.Rounded.Tune,
                    )
                    StoreListPref(
                        store = store,
                        key = Key.PROXY_SET_TYPE,
                        titleRes = R.string.proxy_set_type,
                        entriesRes = R.array.proxy_set_type_entries,
                        entryValuesRes = R.array.int_array_2,
                        defaultValue = "0",
                        icon = Icons.Rounded.Layers,
                    )
                    if (!isBalancer) {
                        StoreSwitchPref(
                            store = store,
                            key = Key.PROXY_SET_INTERRUPT,
                            titleRes = R.string.proxy_set_interrupt,
                            summaryRes = R.string.proxy_set_interrupt_summary,
                            icon = Icons.Rounded.PowerSettingsNew,
                            position = if (!isUrlTest && !isGroupSource) ExpressiveGroupPosition.BOTTOM else ExpressiveGroupPosition.MIDDLE,
                        )
                    }
                    if (isBalancer) {
                        StoreEditTextPref(
                            store = store,
                            key = Key.PROXY_SET_INTERVAL,
                            titleRes = R.string.proxy_set_rotate_interval,
                            defaultValue = "3m",
                            icon = Icons.Rounded.Timer,
                            position = if (!isGroupSource) ExpressiveGroupPosition.BOTTOM else ExpressiveGroupPosition.MIDDLE,
                        )
                    }
                    if (isUrlTest) {
                        StoreEditTextPref(
                            store = store,
                            key = Key.PROXY_SET_TEST_URL,
                            titleRes = R.string.connection_test_url,
                            defaultValue = CONNECTION_TEST_URL,
                            icon = Icons.Rounded.NetworkCheck,
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.PROXY_SET_INTERVAL,
                            titleRes = R.string.proxy_set_interval,
                            defaultValue = "3m",
                            icon = Icons.Rounded.Timer,
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.PROXY_SET_IDLE_TIMEOUT,
                            titleRes = R.string.proxy_set_idle_timeout,
                            defaultValue = "3m",
                            icon = Icons.Rounded.Timer,
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.PROXY_SET_TOLERANCE,
                            titleRes = R.string.proxy_set_tolerance,
                            defaultValue = "50",
                            isNumber = true,
                            icon = Icons.Rounded.Speed,
                            position = if (!isGroupSource) ExpressiveGroupPosition.BOTTOM else ExpressiveGroupPosition.MIDDLE,
                        )
                    }
                    if (isGroupSource) {
                        val grpName = allGroups.firstOrNull { it.id == selectedGroupId }?.displayName()
                            ?: stringResource(R.string.not_set)
                        PrefActionRow(
                            title = stringResource(R.string.proxy_set_group),
                            summary = grpName,
                            icon = Icons.Rounded.Folder,
                            onClick = { showGroupPicker = true },
                        )
                        StoreEditTextPref(
                            store = store,
                            key = Key.PROXY_SET_GROUP_FILTER,
                            titleRes = R.string.proxy_set_group_filter,
                            icon = Icons.Rounded.FilterAlt,
                            position = ExpressiveGroupPosition.BOTTOM,
                        )
                    }
                }
            }

            if (!isGroupSource) {
                item {
                    ExpressiveSectionHeader(title = stringResource(R.string.proxy_set_proxies))
                }
                item {
                    Button(
                        onClick = hapticClick {
                            selectLauncher.launch(Intent(context, ProfileSelectActivity::class.java))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.padding(horizontal = 4.dp))
                        Text(stringResource(R.string.add_profile))
                    }
                }

                itemsIndexed(entities, key = { idx, ent -> "${ent.id}_$idx" }) { idx, ent ->
                    val pos = when {
                        entities.size == 1 -> ExpressiveGroupPosition.SINGLE
                        idx == 0 -> ExpressiveGroupPosition.TOP
                        idx == entities.lastIndex -> ExpressiveGroupPosition.BOTTOM
                        else -> ExpressiveGroupPosition.MIDDLE
                    }
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
                        ExpressiveSurfaceItem(position = pos) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ent.displayName(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    ExpressivePillBadge(text = ent.displayType())
                                }
                                if (idx > 0) {
                                    IconButton(
                                        onClick = hapticClick {
                                            val m = proxyIds.toMutableList()
                                            val tmp = m[idx - 1]
                                            m[idx - 1] = m[idx]
                                            m[idx] = tmp
                                            updateIds(m)
                                        },
                                        shapes = IconButtonDefaults.shapes(),
                                    ) {
                                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up")
                                    }
                                }
                                if (idx < entities.lastIndex) {
                                    IconButton(
                                        onClick = hapticClick {
                                            val m = proxyIds.toMutableList()
                                            val tmp = m[idx + 1]
                                            m[idx + 1] = m[idx]
                                            m[idx] = tmp
                                            updateIds(m)
                                        },
                                        shapes = IconButtonDefaults.shapes(),
                                    ) {
                                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down")
                                    }
                                }
                                IconButton(
                                    onClick = hapticClick {
                                        val m = proxyIds.toMutableList()
                                        if (idx in m.indices) {
                                            m.removeAt(idx)
                                            updateIds(m)
                                        }
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = stringResource(R.string.delete),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showGroupPicker) {
            AppDialog(
                icon = Icons.Rounded.Folder,
                title = stringResource(R.string.proxy_set_group),
                onDismiss = { showGroupPicker = false },
                text = {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        itemsIndexed(allGroups, key = { _, g -> g.id }) { _, grp ->
                            DialogOptionRow(
                                label = grp.displayName(),
                                selected = grp.id == selectedGroupId,
                                onClick = {
                                    selectedGroupId = grp.id
                                    DataStore.profileCacheStore.putLong(Key.PROXY_SET_GROUP_ID, grp.id)
                                    DataStore.dirty = true
                                    showGroupPicker = false
                                },
                            )
                        }
                    }
                },
                confirmButton = {
                    DialogCancelButton(stringResource(android.R.string.cancel)) {
                        showGroupPicker = false
                    }
                },
            )
        }
    }
}
