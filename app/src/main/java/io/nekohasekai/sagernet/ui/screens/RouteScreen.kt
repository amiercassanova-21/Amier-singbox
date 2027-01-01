package io.nekohasekai.sagernet.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.RestartAlt
import io.nekohasekai.sagernet.amier.ui.theme.HeaderButton
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.ScreenTopBar
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.RuleEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.AssetsActivity
import io.nekohasekai.sagernet.ui.RouteSettingsActivity
import io.nekohasekai.sagernet.ui.components.DraggableItem
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressivePillBadge
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.ExpressiveSwitch
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogDestructiveButton
import io.nekohasekai.sagernet.ui.components.dragContainer
import io.nekohasekai.sagernet.ui.components.hapticBooleanChange
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.moveItem
import io.nekohasekai.sagernet.ui.components.navigation.BlurContentBox
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.LocalTopInset
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.contentTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.rememberDragDropState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.material3.IconButtonDefaults

@Composable
fun RouteScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var rules by remember { mutableStateOf(SagerDatabase.rulesDao.allRules()) }
    var showResetDialog by remember { mutableStateOf(false) }

    fun reload() {
        scope.launch {
            rules = withContext(Dispatchers.IO) { ProfileManager.getRules() }
        }
    }

    LaunchedEffect(Unit) { reload() }

    DisposableEffect(Unit) {
        val listener = object : ProfileManager.RuleListener {
            override suspend fun onAdd(rule: RuleEntity) = reload()
            override suspend fun onUpdated(rule: RuleEntity) = reload()
            override suspend fun onRemoved(ruleId: Long) = reload()
            override suspend fun onCleared() = reload()
        }
        ProfileManager.addListener(listener)
        onDispose { ProfileManager.removeListener(listener) }
    }

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            val accent = LocalAmierPalette.current.accent
            ScreenTopBar(stringResource(R.string.menu_route), onBack) {
                HeaderButton(onClick = { context.startActivity(Intent(context, AssetsActivity::class.java)) }) {
                    Icon(Icons.Rounded.FolderZip, stringResource(R.string.route_manage_assets), tint = accent)
                }
                HeaderButton(onClick = { showResetDialog = true }) {
                    Icon(Icons.Rounded.RestartAlt, stringResource(R.string.route_reset), tint = accent)
                }
                HeaderButton(onClick = { context.startActivity(Intent(context, RouteSettingsActivity::class.java)) }) {
                    Icon(Icons.Rounded.Add, stringResource(R.string.route_add), tint = accent)
                }
            }
        },
    ) { pad ->
        BlurContentBox(
            pad = pad,
            backdrop = topBackdrop,
            overrideBottomInset = parentBottomInset,
        ) {
            val topInset = LocalTopInset.current
            val bottomInset = LocalBottomInset.current
            if (rules.isEmpty()) {
                ExpressiveEmptyState(
                    icon = Icons.Rounded.AccountTree,
                    title = stringResource(R.string.menu_route),
                    actionLabel = stringResource(R.string.route_add),
                    onAction = { context.startActivity(Intent(context, RouteSettingsActivity::class.java)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = topInset, bottom = bottomInset),
                )
            } else {
                val listState = rememberLazyListState()
                val canReorderRules = rules.size > 1
                val dragDropState = rememberDragDropState(
                    listState = listState,
                    onMove = { fromIndex, toIndex ->
                        if (canReorderRules) {
                            rules = rules.moveItem(fromIndex, toIndex)
                        }
                    },
                    onDragEnd = {
                        if (canReorderRules) {
                            val reordered = rules.toList()
                            runOnDefaultDispatcher {
                                reordered.forEachIndexed { idx, rule ->
                                    rule.userOrder = (idx + 1).toLong()
                                }
                                SagerDatabase.rulesDao.updateRules(reordered)
                            }
                        }
                    },
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .dragContainer(dragDropState, enabled = canReorderRules),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = contentTopPadding(),
                        bottom = bottomInset + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(rules, key = { _, r -> r.id }) { idx, rule ->
                        val pos = when {
                            rules.size == 1 -> ExpressiveGroupPosition.SINGLE
                            idx == 0 -> ExpressiveGroupPosition.TOP
                            idx == rules.lastIndex -> ExpressiveGroupPosition.BOTTOM
                            else -> ExpressiveGroupPosition.MIDDLE
                        }
                        val outboundColor = when (rule.outbound) {
                            -2L -> Color(0xFFE53935)
                            -1L -> Color(0xFF43A047)
                            0L -> Color(0xFF1E88E5)
                            else -> Color(0xFF8E24AA)
                        }

                        DraggableItem(dragDropState = dragDropState, index = idx) { _ ->
                            ExpressiveSurfaceItem(
                                position = pos,
                                onClick = {
                                    context.startActivity(
                                        Intent(context, RouteSettingsActivity::class.java).apply {
                                            putExtra(RouteSettingsActivity.EXTRA_ROUTE_ID, rule.id)
                                        },
                                    )
                                },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rule.displayName(),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val summary = rule.mkSummary()
                                        if (summary.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        ExpressivePillBadge(
                                            text = rule.displayOutbound(),
                                            containerColor = outboundColor.copy(alpha = 0.14f),
                                            contentColor = outboundColor,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    ExpressiveSwitch(
                                        checked = rule.enabled,
                                        onCheckedChange = hapticBooleanChange { checked ->
                                            val updated = rule.copy(enabled = checked)
                                            rules = rules.map { if (it.id == rule.id) updated else it }
                                            runOnDefaultDispatcher {
                                                ProfileManager.updateRule(updated)
                                            }
                                        },
                                    )
                                    IconButton(
                                        onClick = hapticClick {
                                            runOnDefaultDispatcher {
                                                ProfileManager.deleteRule(rule.id)
                                            }
                                        },
                                        shapes = IconButtonDefaults.shapes(),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = stringResource(R.string.delete),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AppDialog(
            icon = Icons.Rounded.RestartAlt,
            title = stringResource(R.string.confirm),
            onDismiss = { showResetDialog = false },
            text = { Text(stringResource(R.string.clear_profiles_message)) },
            confirmButton = {
                DialogDestructiveButton(label = stringResource(R.string.yes)) {
                    showResetDialog = false
                    runOnDefaultDispatcher {
                        SagerDatabase.rulesDao.reset()
                        DataStore.rulesFirstCreate = false
                        reload()
                    }
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(R.string.no)) {
                    showResetDialog = false
                }
            },
        )
    }
}
