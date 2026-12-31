package io.nekohasekai.sagernet.ui.apps

import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Deselect
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.ThemedActivity
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.animateItemExpressive
import io.nekohasekai.sagernet.ui.components.hapticBooleanChange
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.BlurContentBox
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassMenu
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassMenuItem
import io.nekohasekai.sagernet.ui.components.navigation.FloatingMorphTopBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingSearchBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.LocalTopInset
import io.nekohasekai.sagernet.ui.components.navigation.contentTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.rememberHeldPhase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.IconButtonDefaults

data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val iconBitmap: Bitmap?,
)

fun Drawable.toBitmapOrNull(size: Int = 96): Bitmap? {
    return try {
        if (this is BitmapDrawable && bitmap != null) return bitmap
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp
    } catch (_: Exception) {
        null
    }
}

class AppManagerActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            var bypassMode by remember { mutableStateOf(DataStore.bypass) }
            var selectedPackages by remember {
                mutableStateOf(
                    DataStore.individual.lines().map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
                )
            }
            var searchActive by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }
            var showSystemApps by remember { mutableStateOf(false) }
            var apps by remember { mutableStateOf<List<InstalledAppItem>>(emptyList()) }
            var loading by remember { mutableStateOf(true) }
            var menuOpen by remember { mutableStateOf(false) }

            fun persist(updated: Set<String>) {
                selectedPackages = updated
                DataStore.individual = updated.joinToString("\n")
                DataStore.dirty = true
            }

            LaunchedEffect(Unit) {
                loading = true
                apps = withContext(Dispatchers.IO) {
                    val pm = context.packageManager
                    pm.getInstalledApplications(0)
                        .asSequence()
                        .filter { it.packageName != context.packageName }
                        .map { info ->
                            val isSys = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                            InstalledAppItem(
                                packageName = info.packageName,
                                label = pm.getApplicationLabel(info).toString(),
                                isSystem = isSys,
                                iconBitmap = runCatching { pm.getApplicationIcon(info).toBitmapOrNull() }.getOrNull(),
                            )
                        }
                        .sortedWith(
                            compareByDescending<InstalledAppItem> { it.packageName in selectedPackages }
                                .thenBy { it.label.lowercase() },
                        )
                        .toList()
                }
                loading = false
            }

            val filtered = remember(apps, query, showSystemApps, selectedPackages) {
                apps.filter { app ->
                    (showSystemApps || !app.isSystem || app.packageName in selectedPackages) &&
                        (
                            query.isBlank() ||
                                app.label.contains(query, ignoreCase = true) ||
                                app.packageName.contains(query, ignoreCase = true)
                            )
                }
            }

            BackHandler(enabled = searchActive) {
                searchActive = false
                query = ""
            }

            val backdrop = rememberBlurBackdrop()
            Scaffold(
                containerColor = screenContainerColor(),
                topBar = {
                    FloatingMorphTopBar(
                        searchActive = searchActive,
                        searchQuery = query,
                        onSearchQueryChange = { query = it },
                        searchPlaceholder = stringResource(R.string.search),
                        onSearchClose = {
                            searchActive = false
                            query = ""
                        },
                        title = stringResource(R.string.proxied_apps),
                        onBack = { finish() },
                        backdrop = backdrop,
                        actions = {
                            IconButton(onClick = hapticClick { searchActive = true }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.search))
                            }
                            Box {
                                IconButton(onClick = hapticClick { menuOpen = true }, shapes = IconButtonDefaults.shapes()) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.amier_more_options))
                                }
                                FloatingGlassMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, backdrop = backdrop) {
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.action_invert_selections)) },
                                        leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null) },
                                        onClick = hapticClick {
                                            menuOpen = false
                                            val allVisible = filtered.map { it.packageName }.toSet()
                                            val next = (selectedPackages - allVisible) + (allVisible - selectedPackages)
                                            persist(next)
                                        },
                                    )
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.clear_selections)) },
                                        leadingIcon = { Icon(Icons.Rounded.Deselect, null) },
                                        onClick = hapticClick {
                                            menuOpen = false
                                            persist(emptySet())
                                        },
                                    )
                                    FloatingGlassMenuItem(
                                        text = { Text(stringResource(R.string.action_copy)) },
                                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                        onClick = hapticClick {
                                            menuOpen = false
                                            SagerNet.trySetPrimaryClip(selectedPackages.joinToString("\n"))
                                            showComposeSnackbar(getString(R.string.copy_success))
                                        },
                                    )
                                }
                            }
                        },
                    )
                },
            ) { pad ->
                BlurContentBox(pad = pad, backdrop = backdrop) {
                    val topInset = LocalTopInset.current
                    val bottomInset = LocalBottomInset.current
                    val phase = rememberHeldPhase(
                        target = if (loading) 0 else 1,
                        loadingPhase = 0,
                    )
                    AnimatedContent(
                        targetState = phase,
                        transitionSpec = { AppMotion.fadeThrough() },
                        label = "appManagerPhase",
                        modifier = Modifier.fillMaxSize(),
                    ) { currentPhase ->
                        if (currentPhase == 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = topInset, bottom = bottomInset),
                                contentAlignment = Alignment.Center,
                            ) {
                                LoadingIndicator()
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = contentTopPadding(),
                                    bottom = bottomInset + 16.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                item(key = "app-mode-selector") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(bottom = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(
                                                ButtonGroupDefaults.ConnectedSpaceBetween,
                                            ),
                                        ) {
                                            ToggleButton(
                                                checked = !bypassMode,
                                                onCheckedChange = hapticBooleanChange {
                                                    bypassMode = false
                                                    DataStore.bypass = false
                                                    DataStore.dirty = true
                                                },
                                                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                ),
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.route_proxy),
                                                    fontWeight = if (!bypassMode) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                )
                                            }
                                            ToggleButton(
                                                checked = bypassMode,
                                                onCheckedChange = hapticBooleanChange {
                                                    bypassMode = true
                                                    DataStore.bypass = true
                                                    DataStore.dirty = true
                                                },
                                                shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                ),
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.bypass_apps),
                                                    fontWeight = if (bypassMode) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                )
                                            }
                                        }

                                        ToggleButton(
                                            checked = showSystemApps,
                                            onCheckedChange = hapticBooleanChange { showSystemApps = it },
                                            colors = ToggleButtonDefaults.colors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                            ),
                                        ) {
                                            Text(
                                                text = "System",
                                                fontWeight = if (showSystemApps) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }

                                if (filtered.isEmpty()) {
                                    item(key = "empty-apps") {
                                        ExpressiveEmptyState(
                                            icon = Icons.Rounded.SearchOff,
                                            title = stringResource(R.string.search),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 24.dp),
                                        )
                                    }
                                } else {
                                    itemsIndexed(filtered, key = { _, item -> item.packageName }) { idx, item ->
                                        val checked = item.packageName in selectedPackages
                                        val pos = when {
                                            filtered.size == 1 -> ExpressiveGroupPosition.SINGLE
                                            idx == 0 -> ExpressiveGroupPosition.TOP
                                            idx == filtered.lastIndex -> ExpressiveGroupPosition.BOTTOM
                                            else -> ExpressiveGroupPosition.MIDDLE
                                        }
                                        ExpressiveSurfaceItem(
                                            position = pos,
                                            selected = checked,
                                            modifier = animateItemExpressive(),
                                            onClick = {
                                                val next = if (checked) {
                                                    selectedPackages - item.packageName
                                                } else {
                                                    selectedPackages + item.packageName
                                                }
                                                persist(next)
                                            },
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                if (item.iconBitmap != null) {
                                                    Image(
                                                        bitmap = item.iconBitmap.asImageBitmap(),
                                                        contentDescription = null,
                                                        modifier = Modifier.size(38.dp),
                                                    )
                                                    Spacer(Modifier.width(12.dp))
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.label,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = item.packageName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                                Checkbox(
                                                    checked = checked,
                                                    onCheckedChange = null,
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
        }
    }
}
