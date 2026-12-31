package io.nekohasekai.sagernet.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.PluginEntry
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.ApprovedCustomPluginsDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.dialogs.InstalledPluginOption
import io.nekohasekai.sagernet.ui.components.dialogs.loadCachedInstalledPluginOptions
import io.nekohasekai.sagernet.ui.components.dialogs.loadInstalledPluginOptions
import io.nekohasekai.sagernet.ui.components.dialogs.parseApprovedPluginIds
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBarHeight
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassButton
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.utils.PackageCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PluginManagerActivity : ThemedActivity() {

    private var installedPluginsState = mutableStateOf<List<InstalledPluginOption>>(emptyList())
    private var hasPaused = false

    private fun refreshPluginsAsync(forceReload: Boolean) {
        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                if (forceReload) {
                    PackageCache.reload()
                }
                loadInstalledPluginOptions()
            }
            installedPluginsState.value = loaded
        }
    }

    override fun onPause() {
        super.onPause()
        hasPaused = true
    }

    override fun onResume() {
        super.onResume()
        if (hasPaused) {
            hasPaused = false
            refreshPluginsAsync(forceReload = true)
        } else if (PackageCache.isLoaded()) {
            installedPluginsState.value = loadCachedInstalledPluginOptions()
        } else {
            refreshPluginsAsync(forceReload = false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val installedPlugins by installedPluginsState

            var showApprovedDialog by remember { mutableStateOf(false) }
            var showPrefixDialog by remember { mutableStateOf(false) }
            var approvedSummaryTick by remember { mutableStateOf(0) }
            var prefixText by remember { mutableStateOf(DataStore.customPluginPrefix) }

            LaunchedEffect(Unit) {
                if (PackageCache.isLoaded()) {
                    installedPluginsState.value = loadCachedInstalledPluginOptions()
                } else {
                    refreshPluginsAsync(forceReload = false)
                }
            }
            val notInstalledPlugins = remember(installedPlugins) {
                val installedIds = installedPlugins.mapTo(HashSet()) { it.pluginId }
                PluginEntry.values().filter { it.pluginId !in installedIds }
            }
            val approvedIds = remember(approvedSummaryTick) {
                parseApprovedPluginIds(DataStore.approvedCustomPluginIds).sorted()
            }

            fun openUrl(url: String) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenContainerColor()),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop),
                    contentPadding = PaddingValues(
                        top = topSpace + 6.dp,
                        bottom = navBottom + 8.dp,
                    ),
                ) {
                    item(key = "sec_installed") {
                        PrefCategory(titleRes = R.string.about_section_plugins) {
                            if (installedPlugins.isEmpty()) {
                                PrefActionRow(
                                    title = stringResource(R.string.no_plugin_found),
                                    icon = Icons.Rounded.Extension,
                                    enabled = false,
                                    showChevron = false,
                                    position = ExpressiveGroupPosition.SINGLE,
                                    onClick = {},
                                )
                            } else {
                                installedPlugins.forEachIndexed { index, plugin ->
                                    val entry = PluginEntry.find(plugin.pluginId)
                                    PrefActionRow(
                                        title = "${plugin.pluginId} (${plugin.provider})",
                                        summary = "v${plugin.version}",
                                        icon = Icons.Rounded.Extension,
                                        position = pluginRowPosition(index, installedPlugins.size),
                                        onClick = {
                                            runCatching {
                                                context.startActivity(
                                                    Intent(
                                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                        Uri.fromParts("package", plugin.packageName, null),
                                                    ),
                                                )
                                            }
                                        },
                                        onLongClick = entry?.let { e -> { openUrl(e.downloadSource.downloadLink) } },
                                    )
                                }
                            }
                        }
                    }

                    if (notInstalledPlugins.isNotEmpty()) {
                        item(key = "sec_available") {
                            PrefCategory(titleRes = R.string.plugin_not_installed) {
                                notInstalledPlugins.forEachIndexed { index, entry ->
                                    PrefActionRow(
                                        title = entry.displayName,
                                        summary = stringResource(R.string.plugin_not_installed_summary),
                                        icon = Icons.Rounded.Download,
                                        position = pluginRowPosition(index, notInstalledPlugins.size),
                                        onClick = { openUrl(entry.downloadSource.downloadLink) },
                                    )
                                }
                            }
                        }
                    }

                    item(key = "sec_settings") {
                        PrefCategory(titleRes = R.string.settings) {
                            PrefActionRow(
                                title = stringResource(R.string.custom_plugin_approved_ids),
                                summary = if (approvedIds.isEmpty()) {
                                    stringResource(R.string.custom_plugin_approved_ids_summary)
                                } else {
                                    approvedIds.joinToString(", ")
                                },
                                icon = Icons.Rounded.Security,
                                position = ExpressiveGroupPosition.TOP,
                                onClick = { showApprovedDialog = true },
                            )
                            PrefActionRow(
                                title = stringResource(R.string.custom_plugin_prefix),
                                summary = prefixText.trim().ifEmpty {
                                    stringResource(R.string.custom_plugin_prefix_summary)
                                },
                                icon = Icons.Rounded.Code,
                                position = ExpressiveGroupPosition.BOTTOM,
                                onClick = { showPrefixDialog = true },
                            )
                        }
                    }
                }

                FloatingTopBar(
                    title = stringResource(R.string.plugin),
                    onBack = { finish() },
                    backdrop = backdrop,
                    trailingButton = {
                        FloatingGlassButton(
                            contentDescription = stringResource(R.string.amier_refresh),
                            onClick = { refreshPluginsAsync(forceReload = true) },
                            backdrop = backdrop,
                            size = FloatingBarHeight,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    },
                )
            }

            if (showApprovedDialog) {
                ApprovedCustomPluginsDialog(
                    onDismiss = {
                        showApprovedDialog = false
                        approvedSummaryTick++
                    },
                )
            }

            if (showPrefixDialog) {
                val inputState = rememberTextFieldState(initialText = prefixText)
                AppDialog(
                    icon = Icons.Rounded.Code,
                    title = stringResource(R.string.custom_plugin_prefix),
                    onDismiss = { showPrefixDialog = false },
                    dismissButton = {
                        DialogCancelButton(
                            label = stringResource(android.R.string.cancel),
                            onClick = { showPrefixDialog = false },
                        )
                    },
                    confirmButton = {
                        DialogConfirmButton(
                            label = stringResource(android.R.string.ok),
                            onClick = {
                                val next = inputState.text.toString()
                                DataStore.customPluginPrefix = next
                                prefixText = next
                                refreshPluginsAsync(forceReload = true)
                                showPrefixDialog = false
                            },
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.custom_plugin_prefix_summary),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            OutlinedTextField(
                                state = inputState,
                                modifier = Modifier.fillMaxWidth(),
                                lineLimits = TextFieldLineLimits.MultiLine(
                                    minHeightInLines = 4,
                                    maxHeightInLines = 8,
                                ),
                                shape = RoundedCornerShape(16.dp),
                            )
                        }
                    },
                )
            }
        }
    }
}

private fun pluginRowPosition(index: Int, total: Int): ExpressiveGroupPosition = when {
    total <= 1 -> ExpressiveGroupPosition.SINGLE
    index == 0 -> ExpressiveGroupPosition.TOP
    index == total - 1 -> ExpressiveGroupPosition.BOTTOM
    else -> ExpressiveGroupPosition.MIDDLE
}
