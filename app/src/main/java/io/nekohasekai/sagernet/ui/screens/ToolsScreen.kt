package io.nekohasekai.sagernet.ui.screens

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import io.nekohasekai.sagernet.ui.settings.OptionDialog
import io.nekohasekai.sagernet.amier.backup.AutoBackup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.rounded.Schedule
import android.text.format.DateUtils
import android.content.Context
import android.app.Activity
import android.content.Intent
import android.text.format.Formatter
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Rule
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.widget.AmierWidget
import io.nekohasekai.sagernet.database.BackupManager
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.WebDAVSettingsActivity
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.animateItemExpressive
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.hapticBooleanChange
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.BlurContentBox
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.contentTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.PrefSwitchRow
import io.nekohasekai.sagernet.ui.tools.CellularNetworkActivity
import io.nekohasekai.sagernet.ui.tools.NetworkInterfacesActivity
import io.nekohasekai.sagernet.ui.tools.RuleSetMatchActivity
import io.nekohasekai.sagernet.ui.tools.SpeedTestActivity
import io.nekohasekai.sagernet.ui.tools.StunActivity
import io.nekohasekai.sagernet.utils.AppLocale
import java.io.File

private enum class WebDAVListMode {
    RESTORE,
    DELETE,
}

private fun autoBackupLabel(days: Int): Int = when (days) {
    1 -> R.string.amier_auto_backup_daily
    7 -> R.string.amier_auto_backup_weekly
    else -> R.string.amier_auto_backup_off
}

private fun autoBackupSummary(context: Context, days: Int, last: AutoBackup.Last?): String {
    if (days == 0) return context.getString(R.string.amier_auto_backup_desc)
    if (last == null) return context.getString(R.string.amier_auto_backup_waiting)
    val time = DateUtils.formatDateTime(
        context,
        last.time,
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
    )
    return if (last.error == null) {
        context.getString(R.string.amier_auto_backup_ok, time)
    } else {
        context.getString(R.string.amier_auto_backup_failed, time, last.error)
    }
}

@Composable
fun ToolsScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    initialTab: Int = 0,
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var backupGroups by remember { mutableStateOf(true) }
    var backupRules by remember { mutableStateOf(true) }
    var backupSettings by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    var pendingRestore by remember { mutableStateOf<BackupManager.BackupPayload?>(null) }
    var restoreGroups by remember { mutableStateOf(true) }
    var restoreRules by remember { mutableStateOf(true) }
    var restoreSettings by remember { mutableStateOf(true) }

    var webDavListMode by remember { mutableStateOf<WebDAVListMode?>(null) }
    var webDavEntries by remember { mutableStateOf<List<BackupManager.WebDAVEntry>>(emptyList()) }

    var autoBackupDays by remember { mutableIntStateOf(AutoBackup.validInterval(DataStore.amierAutoBackupDays)) }
    var autoBackupLast by remember { mutableStateOf(AutoBackup.parseLast(DataStore.amierAutoBackupLast)) }
    var showAutoBackup by remember { mutableStateOf(false) }
    // Cadangan berjalan di proses lain; segarkan hasilnya selagi layar terbuka.
    LaunchedEffect(autoBackupDays) {
        while (autoBackupDays > 0) {
            delay(2000)
            autoBackupLast = withContext(Dispatchers.IO) { AutoBackup.parseLast(DataStore.amierAutoBackupLast) }
        }
    }

    val hasExportSelection = backupGroups || backupRules || backupSettings

    fun openRestorePrompt(payload: BackupManager.BackupPayload) {
        restoreGroups = payload.hasGroupsAndConfig
        restoreRules = payload.hasRules
        restoreSettings = payload.hasSettings
        pendingRestore = payload
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            busy = true
            runOnDefaultDispatcher {
                try {
                    val json = BackupManager.exportBackup(
                        backupGroupsAndConfig = backupGroups,
                        backupRules = backupRules,
                        backupSettings = backupSettings,
                    )
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(json)
                    } ?: error("Failed to open output stream")
                    onMainDispatcher {
                        busy = false
                        onShowMessage(context.getString(R.string.action_export_msg))
                    }
                } catch (e: Exception) {
                    onMainDispatcher {
                        busy = false
                        onShowMessage(e.readableMessage)
                    }
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            busy = true
            runOnDefaultDispatcher {
                try {
                    val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                        it.readText()
                    } ?: error("Failed to read backup file")
                    val payload = BackupManager.parseBackup(content)
                    onMainDispatcher {
                        busy = false
                        openRestorePrompt(payload)
                    }
                } catch (e: Exception) {
                    onMainDispatcher {
                        busy = false
                        onShowMessage(e.readableMessage)
                    }
                }
            }
        }
    }

    fun shareBackupFile() {
        if (!hasExportSelection) return
        busy = true
        runOnDefaultDispatcher {
            try {
                val json = BackupManager.exportBackup(backupGroups, backupRules, backupSettings)
                val outFile = File(context.cacheDir, BackupManager.defaultBackupFileName())
                outFile.writeText(json)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${BuildConfig.APPLICATION_ID}.cache",
                    outFile,
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                onMainDispatcher {
                    busy = false
                    context.startActivity(Intent.createChooser(intent, outFile.name))
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    busy = false
                    onShowMessage(e.readableMessage)
                }
            }
        }
    }

    fun resolveWebDavConfig(): Triple<String, String, String>? = BackupManager.webDavConfig()
        ?: null.also { onShowMessage(context.getString(R.string.webdav_server_empty)) }

    fun uploadToWebDav() {
        if (!hasExportSelection) return
        val cfg = resolveWebDavConfig() ?: return
        val (dirUrl, user, pass) = cfg
        busy = true
        runOnDefaultDispatcher {
            try {
                val json = BackupManager.exportBackup(backupGroups, backupRules, backupSettings)
                val fileName = BackupManager.defaultBackupFileName()
                BackupManager.webDavUpload(dirUrl, user, pass, fileName, json)
                onMainDispatcher {
                    busy = false
                    onShowMessage(context.getString(R.string.action_export_msg))
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    busy = false
                    onShowMessage(e.readableMessage)
                }
            }
        }
    }

    fun loadWebDavBackups(mode: WebDAVListMode) {
        val cfg = resolveWebDavConfig() ?: return
        val (dirUrl, user, pass) = cfg
        busy = true
        runOnDefaultDispatcher {
            try {
                val entries = BackupManager.webDavListBackups(dirUrl, user, pass)
                onMainDispatcher {
                    busy = false
                    if (entries.isEmpty()) {
                        onShowMessage(context.getString(R.string.invalid_backup_file))
                    } else {
                        webDavEntries = entries
                        webDavListMode = mode
                    }
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    busy = false
                    onShowMessage(e.readableMessage)
                }
            }
        }
    }

    fun restoreWebDavEntry(entry: BackupManager.WebDAVEntry) {
        val cfg = resolveWebDavConfig() ?: return
        val (dirUrl, user, pass) = cfg
        webDavListMode = null
        busy = true
        runOnDefaultDispatcher {
            try {
                val body = BackupManager.webDavDownload(dirUrl, user, pass, entry.name)
                val payload = BackupManager.parseBackup(body)
                onMainDispatcher {
                    busy = false
                    openRestorePrompt(payload)
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    busy = false
                    onShowMessage(e.readableMessage)
                }
            }
        }
    }

    fun deleteWebDavEntry(entry: BackupManager.WebDAVEntry) {
        val cfg = resolveWebDavConfig() ?: return
        val (dirUrl, user, pass) = cfg
        busy = true
        runOnDefaultDispatcher {
            try {
                BackupManager.webDavDelete(dirUrl, user, pass, entry.name)
                val remaining = BackupManager.webDavListBackups(dirUrl, user, pass)
                onMainDispatcher {
                    busy = false
                    webDavEntries = remaining
                    if (remaining.isEmpty()) webDavListMode = null
                    onShowMessage(context.getString(R.string.delete))
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    busy = false
                    onShowMessage(e.readableMessage)
                }
            }
        }
    }

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FloatingTopBar(
                backdrop = topBackdrop,
                title = stringResource(R.string.menu_tools),
                onBack = onBack,
            )
        },
    ) { pad ->
        BlurContentBox(
            pad = pad,
            backdrop = topBackdrop,
            overrideBottomInset = parentBottomInset,
        ) {
            val bottomInset = LocalBottomInset.current
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = contentTopPadding()),
            ) {
                val tabs = listOf(
                    stringResource(R.string.tools_network),
                    stringResource(R.string.backup),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    tabs.forEachIndexed { index, label ->
                        val selected = selectedTab == index
                        val shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            tabs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        }
                        ToggleButton(
                            checked = selected,
                            onCheckedChange = hapticBooleanChange { selectedTab = index },
                            modifier = Modifier.weight(1f),
                            shapes = shapes,
                            colors = ToggleButtonDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        ) {
                            Text(
                                text = label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { AppMotion.fadeThrough() },
                    label = "toolsTabTransition",
                    modifier = Modifier.weight(1f),
                ) { currentTab ->
                    if (currentTab == 0) {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 6.dp, bottom = bottomInset + 8.dp),
                        ) {
                            item {
                                PrefCategory(titleRes = R.string.tools_network) {
                                    // Amier: alat teknis hanya tampil di Mode ahli.
                                    val expert = DataStore.amierExpert
                                    if (expert) PrefActionRow(
                                        title = stringResource(R.string.stun_test),
                                        summary = stringResource(R.string.stun_test_summary),
                                        icon = Icons.Rounded.NetworkPing,
                                        position = ExpressiveGroupPosition.TOP,
                                        onClick = {
                                            context.startActivity(Intent(context, StunActivity::class.java))
                                        },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.speed_test),
                                        summary = stringResource(R.string.speed_test_summary),
                                        icon = Icons.Rounded.Speed,
                                        position = if (expert) ExpressiveGroupPosition.MIDDLE else ExpressiveGroupPosition.TOP,
                                        onClick = {
                                            context.startActivity(Intent(context, SpeedTestActivity::class.java))
                                        },
                                    )
                                    if (expert) PrefActionRow(
                                        title = stringResource(R.string.ruleset_match_title),
                                        summary = stringResource(R.string.ruleset_match_summary),
                                        icon = Icons.AutoMirrored.Rounded.Rule,
                                        onClick = {
                                            context.startActivity(Intent(context, RuleSetMatchActivity::class.java))
                                        },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.cellular_network_title),
                                        summary = stringResource(R.string.cellular_network_summary),
                                        icon = Icons.Rounded.SignalCellularAlt,
                                        position = if (expert) ExpressiveGroupPosition.MIDDLE else ExpressiveGroupPosition.BOTTOM,
                                        onClick = {
                                            context.startActivity(Intent(context, CellularNetworkActivity::class.java))
                                        },
                                    )
                                    if (expert) PrefActionRow(
                                        title = stringResource(R.string.network_interfaces_title),
                                        summary = stringResource(R.string.network_interfaces_summary),
                                        icon = Icons.Rounded.Lan,
                                        position = ExpressiveGroupPosition.BOTTOM,
                                        onClick = {
                                            context.startActivity(Intent(context, NetworkInterfacesActivity::class.java))
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 6.dp, bottom = bottomInset + 8.dp),
                        ) {
                            item {
                                PrefCategory(titleRes = R.string.backup_local) {
                                    PrefSwitchRow(
                                        title = stringResource(R.string.backup_groups_and_configurations),
                                        checked = backupGroups,
                                        onCheckedChange = { backupGroups = it },
                                        position = ExpressiveGroupPosition.TOP,
                                    )
                                    PrefSwitchRow(
                                        title = stringResource(R.string.backup_rules),
                                        checked = backupRules,
                                        onCheckedChange = { backupRules = it },
                                    )
                                    PrefSwitchRow(
                                        title = stringResource(R.string.backup_settings),
                                        checked = backupSettings,
                                        onCheckedChange = { backupSettings = it },
                                        position = ExpressiveGroupPosition.BOTTOM,
                                    )
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = hapticClick {
                                            exportBackupLauncher.launch(BackupManager.defaultBackupFileName())
                                        },
                                        enabled = !busy && hasExportSelection,
                                        modifier = Modifier.weight(1f),
                                        shapes = ButtonDefaults.shapes(),
                                    ) {
                                        Icon(Icons.Rounded.Upload, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.action_export_file), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    FilledTonalButton(
                                        onClick = hapticClick { shareBackupFile() },
                                        enabled = !busy && hasExportSelection,
                                        shapes = ButtonDefaults.shapes(),
                                    ) {
                                        Icon(Icons.Rounded.Share, null)
                                    }
                                }
                            }

                            item {
                                FilledTonalButton(
                                    onClick = hapticClick {
                                        importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                                    },
                                    enabled = !busy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Icon(Icons.Rounded.Download, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.action_import_file))
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                PrefCategory(titleRes = R.string.backup_webdav) {
                                    PrefActionRow(
                                        title = stringResource(R.string.webdav_settings),
                                        summary = DataStore.configurationStore.getString(Key.WEBDAV_SERVER, "")
                                            ?.ifBlank { stringResource(R.string.not_set) },
                                        icon = Icons.Rounded.CloudSync,
                                        position = ExpressiveGroupPosition.TOP,
                                        onClick = {
                                            context.startActivity(Intent(context, WebDAVSettingsActivity::class.java))
                                        },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.backup_to_webdav),
                                        icon = Icons.Rounded.CloudUpload,
                                        enabled = !busy && hasExportSelection,
                                        onClick = { uploadToWebDav() },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.amier_auto_backup) +
                                            " · " + stringResource(autoBackupLabel(autoBackupDays)),
                                        summary = autoBackupSummary(context, autoBackupDays, autoBackupLast),
                                        icon = Icons.Rounded.Schedule,
                                        onClick = { showAutoBackup = true },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.restore_from_webdav),
                                        icon = Icons.Rounded.CloudDownload,
                                        enabled = !busy,
                                        onClick = { loadWebDavBackups(WebDAVListMode.RESTORE) },
                                    )
                                    PrefActionRow(
                                        title = stringResource(R.string.delete),
                                        icon = Icons.Rounded.DeleteOutline,
                                        enabled = !busy,
                                        position = ExpressiveGroupPosition.BOTTOM,
                                        onClick = { loadWebDavBackups(WebDAVListMode.DELETE) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAutoBackup) {
        OptionDialog(
            icon = Icons.Rounded.Schedule,
            title = stringResource(R.string.amier_auto_backup),
            options = AutoBackup.INTERVALS,
            selected = autoBackupDays,
            label = { context.getString(autoBackupLabel(it)) },
            onSelect = { autoBackupDays = it },
            // Dialog memanggil onSelect di setiap ketukan; jadwal hanya dipasang ulang bila pilihan akhirnya berubah.
            onDismiss = {
                showAutoBackup = false
                val saved = AutoBackup.validInterval(DataStore.amierAutoBackupDays)
                if (autoBackupDays != saved) {
                    if (autoBackupDays == 0 || resolveWebDavConfig() != null) {
                        DataStore.amierAutoBackupDays = autoBackupDays
                        AutoBackup.reschedule()
                    } else {
                        autoBackupDays = saved
                    }
                }
            },
        )
    }

    webDavListMode?.let { mode ->
        val isDelete = mode == WebDAVListMode.DELETE
        AppDialog(
            icon = if (isDelete) Icons.Rounded.Delete else Icons.Rounded.CloudDownload,
            title = stringResource(if (isDelete) R.string.delete else R.string.restore_from_webdav),
            onDismiss = { webDavListMode = null },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(webDavEntries, key = { _, e -> e.name }) { idx, entry ->
                        val pos = when {
                            webDavEntries.size == 1 -> ExpressiveGroupPosition.SINGLE
                            idx == 0 -> ExpressiveGroupPosition.TOP
                            idx == webDavEntries.lastIndex -> ExpressiveGroupPosition.BOTTOM
                            else -> ExpressiveGroupPosition.MIDDLE
                        }
                        ExpressiveSurfaceItem(
                            position = pos,
                            modifier = animateItemExpressive(),
                            onClick = {
                                if (isDelete) deleteWebDavEntry(entry) else restoreWebDavEntry(entry)
                            },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val meta = buildList {
                                    if (entry.size >= 0L) add(Formatter.formatFileSize(context, entry.size))
                                    if (entry.lastModified.isNotBlank()) add(entry.lastModified)
                                }.joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                DialogCancelButton(
                    label = stringResource(android.R.string.cancel),
                    onClick = { webDavListMode = null },
                )
            },
        )
    }

    pendingRestore?.let { payload ->
        AppDialog(
            icon = Icons.Rounded.Restore,
            title = stringResource(R.string.backup_import),
            onDismiss = { pendingRestore = null },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.backup_import_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (payload.hasGroupsAndConfig) {
                        val gCount = payload.groups?.size ?: 0
                        val pCount = payload.profiles?.size ?: 0
                        RestoreOptionRow(
                            label = "${stringResource(R.string.backup_groups_and_configurations)} ($gCount / $pCount)",
                            checked = restoreGroups,
                            onCheckedChange = { restoreGroups = it },
                        )
                    }
                    if (payload.hasRules) {
                        RestoreOptionRow(
                            label = "${stringResource(R.string.backup_rules)} (${payload.rules?.size ?: 0})",
                            checked = restoreRules,
                            onCheckedChange = { restoreRules = it },
                        )
                    }
                    if (payload.hasSettings) {
                        RestoreOptionRow(
                            label = "${stringResource(R.string.backup_settings)} (${payload.settings?.size ?: 0})",
                            checked = restoreSettings,
                            onCheckedChange = { restoreSettings = it },
                        )
                    }
                }
            },
            confirmButton = {
                DialogConfirmButton(
                    label = stringResource(R.string.backup_import),
                    enabled = !busy && (restoreGroups || restoreRules || restoreSettings),
                    onClick = {
                        val target = payload
                        val doGroups = restoreGroups
                        val doRules = restoreRules
                        val doSettings = restoreSettings
                        pendingRestore = null
                        busy = true
                        runOnDefaultDispatcher {
                            try {
                                BackupManager.restoreBackup(
                                    payload = target,
                                    restoreGroupsAndConfig = doGroups,
                                    restoreRules = doRules,
                                    restoreSettings = doSettings,
                                )
                                onMainDispatcher {
                                    busy = false
                                    if (doSettings) {
                                        AppLocale.apply(
                                            DataStore.configurationStore.getString(Key.APP_LANGUAGE, "").orEmpty(),
                                        )
                                        AmierWidget.refresh(context)
                                    }
                                    Toast.makeText(context, R.string.action_import_msg, Toast.LENGTH_SHORT).show()
                                    (context as? Activity)?.recreate()
                                }
                            } catch (e: Exception) {
                                onMainDispatcher {
                                    busy = false
                                    onShowMessage(e.readableMessage)
                                }
                            }
                        }
                    },
                )
            },
            dismissButton = {
                DialogCancelButton(
                    label = stringResource(android.R.string.cancel),
                    onClick = { pendingRestore = null },
                )
            },
        )
    }
}

@Composable
private fun RestoreOptionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = hapticClick { onCheckedChange(!checked) })
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
