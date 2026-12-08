package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.provider.OpenableColumns
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Refresh
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.AssetEntity
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.AppLoadingIndicator
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveIconBadge
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.animateItemExpressive
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipInputStream
import libcore.Libcore
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import androidx.compose.material3.IconButtonDefaults

class AssetsActivity : ThemedActivity() {

    private val builtInAssets = setOf("geoip", "geosite")

    private fun resolveProviderUrls(): Pair<String, String> = when (DataStore.rulesProvider) {
        1 ->
            "https://codeload.github.com/1715173329/sing-geoip/tar.gz/refs/heads/rule-set" to
                "https://codeload.github.com/1715173329/sing-geosite/tar.gz/refs/heads/rule-set"

        2 ->
            "https://codeload.github.com/Chocolate4U/Iran-sing-box-rules/tar.gz/refs/heads/rule-set" to
                "https://codeload.github.com/Chocolate4U/Iran-sing-box-rules/tar.gz/refs/heads/rule-set"

        3 ->
            "https://github.com/runetfreedom/russia-v2ray-rules-dat/releases/latest/download/sing-box.zip" to
                "https://github.com/runetfreedom/russia-v2ray-rules-dat/releases/latest/download/sing-box.zip"

        4 -> DataStore.rulesGeoipUrl.trim().ifEmpty {
            "https://codeload.github.com/SagerNet/sing-geoip/tar.gz/refs/heads/rule-set"
        } to DataStore.rulesGeositeUrl.trim().ifEmpty {
            "https://codeload.github.com/SagerNet/sing-geosite/tar.gz/refs/heads/rule-set"
        }

        else ->
            "https://codeload.github.com/SagerNet/sing-geoip/tar.gz/refs/heads/rule-set" to
                "https://codeload.github.com/SagerNet/sing-geosite/tar.gz/refs/heads/rule-set"
    }

    private fun unpackSrsZip(zipFile: File, geoDir: File) {
        geoDir.mkdirs()
        ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    val base = File(entry.name).name
                    if (base.endsWith(".srs", ignoreCase = true)) {
                        File(geoDir, base).outputStream().use { out -> zis.copyTo(out) }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
    }

    private fun downloadSrsPack(url: String, assetsDir: File, prefixesToClean: List<String>) {
        val geoDir = File(assetsDir, "geo").apply { mkdirs() }
        val tmp = File(assetsDir, "ruleset_download_${System.currentTimeMillis()}.tmp")
        val client = Libcore.newHttpClient().apply {
            if (DataStore.serviceState.started) {
                trySocks5(DataStore.mixedPort)
            }
            keepAlive()
            when (DataStore.appTLSVersion) {
                "1.3" -> restrictedTLS()
                "1.2" -> modernTLS()
            }
        }
        try {
            val req = client.newRequest().apply {
                setURL(url)
                setUserAgent("AmierSingbox")
            }
            val resp = req.execute()
            resp.writeTo(tmp.absolutePath)
            if (!tmp.exists() || tmp.length() == 0L) {
                error("Empty download response")
            }
            for (prefix in prefixesToClean) {
                geoDir.listFiles { f -> f.isFile && f.name.startsWith("$prefix-") && f.name.endsWith(".srs") }
                    ?.forEach { it.delete() }
            }
            val isZip = url.substringBefore('?').endsWith(".zip", ignoreCase = true) ||
                tmp.inputStream().use { ins -> ins.read() == 0x50 && ins.read() == 0x4B }
            if (isZip) {
                unpackSrsZip(tmp, geoDir)
            } else {
                Libcore.unpackSrsTarGz(tmp.absolutePath, geoDir.absolutePath)
            }
            val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            for (prefix in prefixesToClean) {
                File(assetsDir, "$prefix.version.txt").writeText(stamp)
                File(assetsDir, "$prefix.db").delete()
            }
        } finally {
            tmp.delete()
            client.close()
        }
    }

    private fun downloadToFile(url: String, dest: File) {
        val client = Libcore.newHttpClient().apply {
            if (DataStore.serviceState.started) {
                trySocks5(DataStore.mixedPort)
            }
            keepAlive()
            when (DataStore.appTLSVersion) {
                "1.3" -> restrictedTLS()
                "1.2" -> modernTLS()
            }
        }
        try {
            val req = client.newRequest().apply {
                setURL(url)
                setUserAgent("AmierSingbox")
            }
            val resp = req.execute()
            val tmp = File(dest.parentFile, "${dest.name}.tmp")
            resp.writeTo(tmp.absolutePath)
            if (tmp.exists() && tmp.length() > 0L) {
                if (dest.exists()) dest.delete()
                tmp.renameTo(dest)
                val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val versionDir = if (dest.parentFile?.name == "geo-custom") dest.parentFile?.parentFile else dest.parentFile
                File(versionDir, "${dest.nameWithoutExtension}.version.txt").writeText(stamp)
            } else {
                tmp.delete()
                error("Empty download response")
            }
        } finally {
            client.close()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val assetsDir = remember { getExternalFilesDir(null) ?: filesDir }
            val customGeoDir = remember { File(assetsDir, "geo-custom").apply { mkdirs() } }

            fun migrateLegacyCustomAssets() {
                assetsDir.listFiles()?.forEach { legacy ->
                    if (legacy.isFile &&
                        legacy.name !in builtInAssets &&
                        (legacy.name.endsWith(".srs", ignoreCase = true) || legacy.name.endsWith(".json", ignoreCase = true))
                    ) {
                        val target = File(customGeoDir, legacy.name)
                        if (!target.exists()) {
                            if (!legacy.renameTo(target)) {
                                legacy.copyTo(target, overwrite = false)
                                legacy.delete()
                            }
                        }
                    }
                }
            }

            fun loadAssets(): List<File> {
                migrateLegacyCustomAssets()
                val custom = customGeoDir.listFiles()
                    ?.filter {
                        it.isFile &&
                            (it.name.endsWith(".srs", ignoreCase = true) || it.name.endsWith(".json", ignoreCase = true))
                    }
                    ?.sortedBy { it.name }
                    ?: emptyList()
                return listOf(File(assetsDir, "geoip"), File(assetsDir, "geosite")) + custom
            }

            var files by remember { mutableStateOf(loadAssets()) }
            var updating by remember { mutableStateOf(false) }
            var showUrlDialog by remember { mutableStateOf(false) }

            fun reload() {
                files = loadAssets()
            }

            fun updateBuiltIn(targetName: String? = null) {
                if (updating) return
                updating = true
                showComposeSnackbar(context.getString(R.string.assets_updating))
                runOnDefaultDispatcher {
                    try {
                        val (geoipUrl, geositeUrl) = resolveProviderUrls()
                        if (geoipUrl == geositeUrl) {
                            downloadSrsPack(geoipUrl, assetsDir, listOf("geoip", "geosite"))
                        } else {
                            if (targetName == null || targetName == "geoip") {
                                downloadSrsPack(geoipUrl, assetsDir, listOf("geoip"))
                            }
                            if (targetName == null || targetName == "geosite") {
                                downloadSrsPack(geositeUrl, assetsDir, listOf("geosite"))
                            }
                        }
                        onMainDispatcher {
                            updating = false
                            reload()
                            showComposeSnackbar(context.getString(R.string.assets_updated))
                        }
                    } catch (e: Exception) {
                        onMainDispatcher {
                            updating = false
                            showComposeSnackbar(e.readableMessage)
                        }
                    }
                }
            }

            val importLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument(),
            ) { uri ->
                if (uri != null) {
                    runOnDefaultDispatcher {
                        try {
                            val displayName = contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
                            }?.takeIf { it.isNotBlank() }
                                ?: uri.lastPathSegment?.substringAfterLast('/')?.substringAfter(':')
                                ?: "custom_rule.srs"
                            val outFile = File(customGeoDir, displayName)
                            contentResolver.openInputStream(uri)?.use { input ->
                                outFile.outputStream().use { output -> input.copyTo(output) }
                            }
                            onMainDispatcher {
                                reload()
                                showComposeSnackbar("Imported $displayName")
                            }
                        } catch (e: Exception) {
                            onMainDispatcher { showComposeSnackbar(e.readableMessage) }
                        }
                    }
                }
            }

            val backdrop = rememberBlurBackdrop()
            val topInset = floatingTopBarSpace()
            val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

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
                    if (files.isEmpty()) {
                        ExpressiveEmptyState(
                            icon = Icons.Rounded.FolderZip,
                            title = stringResource(R.string.route_manage_assets),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = topInset, bottom = navBarInset),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = topInset + 16.dp,
                                bottom = navBarInset + 16.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            itemsIndexed(files, key = { _, f -> f.absolutePath }) { idx, file ->
                                val pos = when {
                                    files.size == 1 -> ExpressiveGroupPosition.SINGLE
                                    idx == 0 -> ExpressiveGroupPosition.TOP
                                    idx == files.lastIndex -> ExpressiveGroupPosition.BOTTOM
                                    else -> ExpressiveGroupPosition.MIDDLE
                                }
                                val isBuiltIn = file.name in builtInAssets
                                val geoDir = File(assetsDir, "geo")
                                val srsStats = remember(file.name, files, updating) {
                                    if (isBuiltIn) {
                                        val matched = geoDir.listFiles { f ->
                                            f.isFile && f.name.startsWith("${file.name}-") && f.name.endsWith(".srs")
                                        }.orEmpty()
                                        matched.size to matched.sumOf { it.length() }
                                    } else {
                                        0 to 0L
                                    }
                                }
                                val versionFile = File(assetsDir, "${file.nameWithoutExtension}.version.txt")
                                val versionText = remember(file.lastModified(), versionFile.lastModified(), updating) {
                                    if (versionFile.isFile) versionFile.readText().trim().takeIf { it.isNotBlank() } else null
                                }
                                val subtitle = if (isBuiltIn) {
                                    val (count, totalBytes) = srsStats
                                    when {
                                        count == 0 -> stringResource(R.string.not_set)
                                        versionText != null -> "$versionText • $count .srs • ${Formatter.formatFileSize(context, totalBytes)}"
                                        else -> "$count .srs • ${Formatter.formatFileSize(context, totalBytes)}"
                                    }
                                } else {
                                    when {
                                        !file.exists() -> stringResource(R.string.not_set)
                                        versionText != null -> "$versionText • ${Formatter.formatFileSize(context, file.length())}"
                                        else -> Formatter.formatFileSize(context, file.length())
                                    }
                                }
                                ExpressiveSurfaceItem(position = pos, modifier = animateItemExpressive()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        ExpressiveIconBadge(icon = Icons.Rounded.FolderZip)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = file.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        if (isBuiltIn) {
                                            IconButton(
                                                enabled = !updating,
                                                onClick = hapticClick { updateBuiltIn(file.name) },
                                                shapes = IconButtonDefaults.shapes(),
                                            ) {
                                                Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.assets_update_all))
                                            }
                                        } else {
                                            val savedAsset = remember(file.name, files) {
                                                SagerDatabase.assetDao.get(file.name)
                                            }
                                            if (savedAsset != null && savedAsset.url.isNotBlank()) {
                                                IconButton(
                                                    enabled = !updating,
                                                    onClick = hapticClick {
                                                        updating = true
                                                        runOnDefaultDispatcher {
                                                            try {
                                                                downloadToFile(savedAsset.url, file)
                                                                val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                                                SagerDatabase.assetDao.update(
                                                                    savedAsset.copy(
                                                                        version = stamp,
                                                                        lastUpdated = System.currentTimeMillis(),
                                                                    ),
                                                                )
                                                                onMainDispatcher {
                                                                    updating = false
                                                                    reload()
                                                                    showComposeSnackbar("Updated ${file.name}")
                                                                }
                                                            } catch (e: Exception) {
                                                                onMainDispatcher {
                                                                    updating = false
                                                                    showComposeSnackbar(e.readableMessage)
                                                                }
                                                            }
                                                        }
                                                    },
                                                    shapes = IconButtonDefaults.shapes(),
                                                ) {
                                                    Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.assets_update_all))
                                                }
                                            }
                                            if (file.exists()) {
                                                IconButton(
                                                    onClick = hapticClick {
                                                        file.delete()
                                                        File(assetsDir, "${file.nameWithoutExtension}.version.txt").delete()
                                                        runOnDefaultDispatcher {
                                                            SagerDatabase.assetDao.delete(file.name)
                                                            onMainDispatcher { reload() }
                                                        }
                                                    },
                                                    shapes = IconButtonDefaults.shapes(),
                                                ) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.delete))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.route_manage_assets),
                    onBack = { finish() },
                    actions = {
                        val motionScheme = MaterialTheme.motionScheme
                        AnimatedContent(
                            targetState = updating,
                            transitionSpec = { AppMotion.pop(motionScheme) },
                            label = "assetsUpdatingIcon",
                        ) { isUpdating ->
                            if (isUpdating) {
                                AppLoadingIndicator(
                                    modifier = Modifier.padding(horizontal = 12.dp).size(24.dp),
                                )
                            } else {
                                IconButton(onClick = hapticClick { updateBuiltIn(null) }, shapes = IconButtonDefaults.shapes()) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.assets_update_all))
                                }
                            }
                        }
                        IconButton(onClick = hapticClick { showUrlDialog = true }, shapes = IconButtonDefaults.shapes()) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = stringResource(R.string.assets_download_url))
                        }
                        IconButton(onClick = hapticClick { importLauncher.launch(arrayOf("*/*")) }, shapes = IconButtonDefaults.shapes()) {
                            Icon(Icons.Rounded.FileOpen, contentDescription = stringResource(R.string.action_import_file))
                        }
                    },
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                FloatingBulletinHost(
                    hostState = composeSnackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding(),
                )
            }

            if (showUrlDialog) {
                val nameState = rememberTextFieldState()
                val urlState = rememberTextFieldState()
                AppDialog(
                    icon = Icons.Rounded.CloudDownload,
                    title = stringResource(R.string.assets_download_url),
                    onDismiss = { showUrlDialog = false },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.pref_help_assets_download_url),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                state = nameState,
                                label = { Text(stringResource(R.string.assets_filename)) },
                                lineLimits = TextFieldLineLimits.SingleLine,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                state = urlState,
                                label = { Text(stringResource(R.string.assets_url)) },
                                lineLimits = TextFieldLineLimits.SingleLine,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                    confirmButton = {
                        DialogConfirmButton(stringResource(android.R.string.ok)) {
                            val rawUrl = urlState.text.toString().trim()
                            val rawName = nameState.text.toString().trim().ifEmpty {
                                rawUrl.substringAfterLast('/').substringBefore('?').ifBlank { "custom.srs" }
                            }
                            showUrlDialog = false
                            if (rawUrl.isNotBlank()) {
                                updating = true
                                runOnDefaultDispatcher {
                                    try {
                                        downloadToFile(rawUrl, File(customGeoDir, rawName))
                                        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                        SagerDatabase.assetDao.create(
                                            AssetEntity(
                                                url = rawUrl,
                                                name = rawName,
                                                version = stamp,
                                                lastUpdated = System.currentTimeMillis(),
                                            ),
                                        )
                                        onMainDispatcher {
                                            updating = false
                                            reload()
                                            showComposeSnackbar("Downloaded $rawName")
                                        }
                                    } catch (e: Exception) {
                                        onMainDispatcher {
                                            updating = false
                                            showComposeSnackbar(e.readableMessage)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    dismissButton = {
                        DialogCancelButton(stringResource(android.R.string.cancel)) {
                            showUrlDialog = false
                        }
                    },
                )
            }
        }
    }
}
