package io.nekohasekai.sagernet.ui.screens

import io.nekohasekai.sagernet.amier.ui.theme.raised
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.aidl.ILogCallback
import io.nekohasekai.sagernet.aidl.ISagerNetService
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.SagerConnection
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ktx.runOnMainDispatcher
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.ExpressiveEmptyState
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.BlurContentBox
import io.nekohasekai.sagernet.ui.components.navigation.FloatingMorphTopBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingSearchBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.contentTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import libcore.Libcore
import moe.matsuri.nb4a.utils.SendLog
import androidx.compose.material3.IconButtonDefaults

private data class ParsedLogLine(
    val text: String,
    val level: Int,
)

private val LOG_LEVEL_REGEX = Regex(
    """(?:\[(Panic|Fatal|Error|Warning|Warn|Info|Debug|Trace)\]|\b(PANIC|FATAL|ERROR|WARN|WARNING|INFO|DEBUG|TRACE)(?:\[|\s|:))""",
    RegexOption.IGNORE_CASE,
)

private fun detectLogLevel(line: String): Int? {
    val m = LOG_LEVEL_REGEX.find(line) ?: return null
    val token = (m.groupValues[1].ifEmpty { m.groupValues[2] }).lowercase()
    return when (token) {
        "panic" -> 0
        "fatal" -> 1
        "error" -> 2
        "warn", "warning" -> 3
        "info" -> 4
        "debug" -> 5
        "trace" -> 6
        else -> null
    }
}

private fun parseFallbackLogLines(lines: List<String>): List<ParsedLogLine> {
    var currentLevel = 4
    return lines.map { line ->
        val detected = detectLogLevel(line)
        if (detected != null) {
            currentLevel = detected
        }
        ParsedLogLine(text = line, level = currentLevel)
    }
}

@Composable
fun LogcatScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var logLines by remember { mutableStateOf<List<ParsedLogLine>>(emptyList()) }
    var activeLogLevel by remember { mutableIntStateOf(DataStore.logLevel.coerceIn(0, 6)) }
    var searchActive by remember { mutableStateOf(false) }
    var filterQuery by remember { mutableStateOf("") }
    var boundService by remember { mutableStateOf<ISagerNetService?>(null) }

    val logCallback = remember {
        object : ILogCallback.Stub() {
            override fun onLogs(reset: Boolean, levels: IntArray?, messages: Array<out String>?) {
                val lvls = levels ?: IntArray(0)
                val msgs = messages ?: emptyArray()
                val incoming = ArrayList<ParsedLogLine>(minOf(lvls.size, msgs.size))
                for (i in 0 until minOf(lvls.size, msgs.size)) {
                    val msg = msgs[i]
                    if (msg.isNotBlank()) {
                        incoming.add(ParsedLogLine(text = msg, level = lvls[i]))
                    }
                }
                val maxLines = DataStore.logMaxLine.coerceIn(64, 50000)
                runOnMainDispatcher {
                    logLines = if (reset) {
                        if (incoming.size > maxLines) incoming.takeLast(maxLines) else incoming
                    } else if (incoming.isEmpty()) {
                        logLines
                    } else {
                        val merged = ArrayList<ParsedLogLine>(logLines.size + incoming.size)
                        merged.addAll(logLines)
                        merged.addAll(incoming)
                        if (merged.size > maxLines) merged.takeLast(maxLines) else merged
                    }
                }
            }
        }
    }

    fun loadFallbackFileLogs() {
        scope.launch {
            val maxLines = DataStore.logMaxLine.coerceIn(64, 50000)
            val maxBytes = (maxLines * 256).coerceIn(50 * 1024, 2 * 1024 * 1024)
            val raw = withContext(Dispatchers.IO) {
                runCatching { String(SendLog.getNekoLog(maxBytes.toLong())) }.getOrDefault("")
            }
            val nonBlank = raw.lines().filter { it.isNotBlank() }
            val trimmed = if (nonBlank.size > maxLines) nonBlank.takeLast(maxLines) else nonBlank
            logLines = parseFallbackLogLines(trimmed)
        }
    }

    fun reloadLogs() {
        activeLogLevel = DataStore.logLevel.coerceIn(0, 6)
        val svc = boundService
        if (svc != null) {
            runCatching {
                svc.unregisterLogCallback(logCallback)
                svc.registerLogCallback(logCallback)
            }.onFailure {
                loadFallbackFileLogs()
            }
        } else {
            loadFallbackFileLogs()
        }
    }

    // Subscribe to live sing-box logRing stream via SagerConnection (falls back to neko.log when stopped)
    DisposableEffect(context) {
        val connection = SagerConnection(SagerConnection.CONNECTION_ID_LOGCAT, listenForDeath = false)
        connection.connect(
            context,
            object : SagerConnection.Callback {
                override fun stateChanged(state: BaseService.State, profileName: String?, msg: String?) {}

                override fun onServiceConnected(service: ISagerNetService) {
                    boundService = service
                    runCatching { service.registerLogCallback(logCallback) }
                        .onFailure { loadFallbackFileLogs() }
                }

                override fun onServiceDisconnected() {
                    boundService = null
                }
            },
        )
        onDispose {
            runCatching { boundService?.unregisterLogCallback(logCallback) }
            boundService = null
            connection.disconnect(context)
        }
    }

    val visibleLines = remember(logLines, activeLogLevel, filterQuery) {
        logLines.filter { entry ->
            entry.level <= activeLogLevel &&
                (filterQuery.isBlank() || entry.text.contains(filterQuery, ignoreCase = true))
        }
    }

    LaunchedEffect(visibleLines.size) {
        if (visibleLines.isNotEmpty()) {
            listState.scrollToItem(visibleLines.lastIndex)
        }
    }

    BackHandler(enabled = searchActive) {
        searchActive = false
        filterQuery = ""
    }

    val parentBottomInset = LocalBottomInset.current
    val topBackdrop = rememberBlurBackdrop()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            FloatingMorphTopBar(
                searchActive = searchActive,
                searchQuery = filterQuery,
                onSearchQueryChange = { filterQuery = it },
                searchPlaceholder = stringResource(R.string.search),
                onSearchClose = {
                    searchActive = false
                    filterQuery = ""
                },
                backdrop = topBackdrop,
                title = null,
                onBack = onBack,
                actions = {
                    IconButton(onClick = hapticClick { searchActive = true }, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.search))
                    }
                    IconButton(onClick = hapticClick { reloadLogs() }, shapes = IconButtonDefaults.shapes()) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.amier_refresh))
                    }
                    IconButton(
                        onClick = hapticClick {
                            runOnDefaultDispatcher {
                                SendLog.sendLog(context, "AmierSingbox")
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.amier_send_log))
                    }
                    IconButton(
                        onClick = hapticClick {
                            runOnDefaultDispatcher {
                                try {
                                    boundService?.clearLogs()
                                    Libcore.nekoLogClear()
                                    runCatching { Runtime.getRuntime().exec("/system/bin/logcat -c") }
                                    onMainDispatcher { logLines = emptyList() }
                                } catch (e: Exception) {
                                    onMainDispatcher { onShowMessage(e.readableMessage) }
                                }
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = stringResource(R.string.amier_clear))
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
            val bottomInset = LocalBottomInset.current
            AnimatedContent(
                targetState = visibleLines.isEmpty(),
                transitionSpec = { AppMotion.fadeThrough() },
                label = "logcatEmptyTransition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = contentTopPadding(), bottom = bottomInset + 16.dp),
            ) { isEmpty ->
                if (isEmpty) {
                    ExpressiveEmptyState(
                        icon = Icons.Rounded.Terminal,
                        title = stringResource(R.string.menu_log),
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .raised(),
                        color = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        SelectionContainer {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                items(visibleLines) { entry ->
                                    val lineColor = when (entry.level) {
                                        0, 1, 2 -> Color(0xFFEF5350)
                                        3 -> Color(0xFFFFA726)
                                        4 -> Color(0xFF66BB6A)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Text(
                                        text = entry.text,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp,
                                        color = lineColor,
                                        modifier = Modifier.fillMaxWidth(),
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
