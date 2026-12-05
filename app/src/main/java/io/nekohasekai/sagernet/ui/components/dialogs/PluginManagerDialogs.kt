package io.nekohasekai.sagernet.ui.components.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.plugin.PluginManager.loadString
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveIconBadge
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.utils.PackageCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import moe.matsuri.nb4a.plugin.Plugins
import androidx.compose.material3.IconButtonDefaults

data class InstalledPluginOption(
    val pluginId: String,
    val packageName: String,
    val provider: String,
    val version: String,
)

fun loadCachedInstalledPluginOptions(): List<InstalledPluginOption> {
    if (!PackageCache.isLoaded()) return emptyList()
    return PackageCache.installedPluginPackages.mapNotNull { (packageName, pkg) ->
        runCatching {
            val id = pkg.providers?.firstOrNull()?.loadString(Plugins.METADATA_KEY_ID)
            if (id.isNullOrBlank()) {
                null
            } else {
                InstalledPluginOption(
                    pluginId = id,
                    packageName = packageName,
                    provider = Plugins.displayExeProvider(packageName),
                    version = pkg.versionName ?: "unknown",
                )
            }
        }.getOrNull()
    }.sortedBy { it.pluginId }
}

fun loadInstalledPluginOptions(): List<InstalledPluginOption> {
    PackageCache.awaitLoadSync()
    return loadCachedInstalledPluginOptions()
}

fun parseApprovedPluginIds(raw: String): Set<String> = raw.lines()
    .flatMap { it.split(",") }
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .toCollection(LinkedHashSet())

private fun positionForIndex(index: Int, total: Int): ExpressiveGroupPosition = when {
    total <= 1 -> ExpressiveGroupPosition.SINGLE
    index == 0 -> ExpressiveGroupPosition.TOP
    index == total - 1 -> ExpressiveGroupPosition.BOTTOM
    else -> ExpressiveGroupPosition.MIDDLE
}

@Composable
fun ApprovedCustomPluginsDialog(
    onDismiss: () -> Unit,
) {
    var approvedIds by remember { mutableStateOf(parseApprovedPluginIds(DataStore.approvedCustomPluginIds)) }
    val manualInputState = rememberTextFieldState()
    var installedPlugins by remember { mutableStateOf(loadCachedInstalledPluginOptions()) }
    LaunchedEffect(Unit) {
        if (!PackageCache.isLoaded()) {
            installedPlugins = withContext(Dispatchers.IO) { loadInstalledPluginOptions() }
        }
    }
    val installedIds = remember(installedPlugins) { installedPlugins.mapTo(HashSet()) { it.pluginId } }
    val manualIds = remember(approvedIds, installedIds) { approvedIds.filter { it !in installedIds }.sorted() }

    fun saveIds(next: Set<String>) {
        approvedIds = next
        DataStore.approvedCustomPluginIds = next.sorted().joinToString("\n")
    }

    AppDialog(
        icon = Icons.Rounded.Security,
        title = stringResource(R.string.custom_plugin_approved_ids),
        onDismiss = onDismiss,
        confirmButton = {
            DialogConfirmButton(
                label = stringResource(android.R.string.ok),
                onClick = onDismiss,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        state = manualInputState,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.custom_plugin_approved_ids_input_hint),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    FilledTonalIconButton(
                        enabled = manualInputState.text.isNotBlank(),
                        onClick = {
                            val trimmed = manualInputState.text.toString().trim()
                            if (trimmed.isNotEmpty()) {
                                saveIds(approvedIds + trimmed)
                                manualInputState.clearText()
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add))
                    }
                }

                if (installedPlugins.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.custom_plugin_approved_ids_installed),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        installedPlugins.forEachIndexed { index, plugin ->
                            val checked = plugin.pluginId in approvedIds
                            val toggle = {
                                saveIds(if (checked) approvedIds - plugin.pluginId else approvedIds + plugin.pluginId)
                            }
                            ExpressiveSurfaceItem(
                                position = positionForIndex(index, installedPlugins.size),
                                onClick = toggle,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Checkbox(checked = checked, onCheckedChange = { toggle() })
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = plugin.pluginId,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${plugin.packageName} (${plugin.provider}, v${plugin.version})",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (manualIds.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.custom_plugin_approved_ids_manual),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        manualIds.forEachIndexed { index, id ->
                            ExpressiveSurfaceItem(
                                position = positionForIndex(index, manualIds.size),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ExpressiveIconBadge(icon = Icons.Rounded.Security)
                                    Text(
                                        text = id,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    IconButton(onClick = { saveIds(approvedIds - id) }, shapes = IconButtonDefaults.shapes()) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}
