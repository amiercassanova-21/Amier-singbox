package io.nekohasekai.sagernet.ui.tools

import io.nekohasekai.sagernet.amier.ui.kokpit.Speedo
import io.nekohasekai.sagernet.amier.ui.kokpit.mbps
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import io.nekohasekai.sagernet.amier.ui.theme.raised
import androidx.compose.ui.graphics.Color
import io.nekohasekai.sagernet.amier.ui.theme.PrimaryButton
import android.text.format.Formatter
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.aidl.SpeedTestData
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import androidx.compose.material3.LinearWavyProgressIndicator
import io.nekohasekai.sagernet.ui.components.WavyLinearProgress
import io.nekohasekai.sagernet.ui.components.ExpressiveToggleChip
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import androidx.compose.material3.IconButtonDefaults
import io.nekohasekai.sagernet.ui.components.navigation.RollingNumberText

@Composable
internal fun SpeedTestScreen(
    status: SpeedTestData,
    actionEnabled: Boolean,
    settings: SpeedTestSettings?,
    showMeteredConfirmation: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onShowSettings: () -> Unit,
    onDismissSettings: () -> Unit,
    onSaveSettings: (SpeedTestSettings) -> Unit,
    onAction: () -> Unit,
    onDismissMeteredConfirmation: () -> Unit,
    onConfirmMetered: () -> Unit,
) {
    val context = LocalContext.current
    val backdrop = rememberBlurBackdrop()
    val topSpace = floatingTopBarSpace()

    Scaffold(
        containerColor = screenContainerColor(),
        snackbarHost = { FloatingBulletinHost(snackbarHostState, backdrop = backdrop) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .blurBackdropSource(backdrop),
                contentPadding = PaddingValues(
                    top = topSpace + 16.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "status_card") {
                    Surface(
                        modifier = Modifier.fillMaxWidth().raised(),
                        color = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = speedTestPhaseLabel(status.phase),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (status.phase != SpeedTestData.PHASE_IDLE) {
                                    Text(
                                        text = stringResource(
                                            if (status.usingProxy) {
                                                R.string.speed_test_route_proxy
                                            } else {
                                                R.string.speed_test_route_direct
                                            },
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                    )
                                }
                            }

                            if (status.isRunning) {
                                if (status.phase == SpeedTestData.PHASE_FINDING_SERVER) {
                                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                                } else {
                                    WavyLinearProgress(
                                        progress = { (status.progress.coerceIn(0, 100)) / 100f },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }

                            if (status.serverName.isNotBlank()) {
                                val serverLine = if (status.serverCountry.isNotBlank()) {
                                    "${status.serverName} (${status.serverCountry})"
                                } else {
                                    status.serverName
                                }
                                Text(
                                    text = serverLine,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            if (status.latencyMilliseconds > 0) {
                                RollingNumberText(
                                    text = stringResource(R.string.speed_test_latency_value, status.latencyMilliseconds),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }

                item(key = "speedo") {
                    val upload = status.phase == SpeedTestData.PHASE_UPLOAD
                    val rate = mbps(if (upload) status.uploadRate else status.downloadRate)
                    Box(Modifier.fillMaxWidth().raised().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        // Selesai: jarum tetap di hasil unduh. Puncak hanya untuk arah yang sedang diukur.
                        val peak = remember(status.runId, upload) { mutableFloatStateOf(0f) }
                        LaunchedEffect(rate, peak) { peak.floatValue = maxOf(peak.floatValue, rate) }
                        Speedo(rate, peak.floatValue)
                    }
                }

                item(key = "metrics_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SpeedMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.ArrowDownward,
                            label = stringResource(R.string.speed_test_download),
                            speed = formatSpeedBits(status.downloadRate),
                            transferred = if (status.downloadedBytes > 0) {
                                Formatter.formatShortFileSize(context, status.downloadedBytes)
                            } else {
                                "—"
                            },
                        )
                        SpeedMetricCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Rounded.ArrowUpward,
                            label = stringResource(R.string.speed_test_upload),
                            speed = formatSpeedBits(status.uploadRate),
                            transferred = if (status.uploadedBytes > 0) {
                                Formatter.formatShortFileSize(context, status.uploadedBytes)
                            } else {
                                "—"
                            },
                        )
                    }
                }

                if (status.phase == SpeedTestData.PHASE_ERROR) {
                    item(key = "error_card") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = speedTestErrorLabel(status.errorCode),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                if (status.errorMessage.isNotBlank()) {
                                    Text(
                                        text = status.errorMessage,
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "action_btn") {
                    PrimaryButton(
                        onClick = hapticClick { onAction() },
                        enabled = actionEnabled,
                        danger = status.isRunning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Icon(
                            imageVector = if (status.isRunning) Icons.Rounded.Close else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (status.isRunning) android.R.string.cancel else R.string.start,
                            ),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            FloatingTopBar(
                title = stringResource(R.string.speed_test),
                onBack = onBack,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                actions = {
                    IconButton(
                        onClick = hapticClick { onShowSettings() },
                        enabled = !status.isRunning,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
            )
        }
    }

    if (showMeteredConfirmation) {
        AppDialog(
            icon = Icons.Rounded.Warning,
            title = stringResource(R.string.speed_test_metered_title),
            onDismiss = onDismissMeteredConfirmation,
            text = {
                Text(
                    text = stringResource(R.string.speed_test_metered_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                DialogConfirmButton(
                    label = stringResource(R.string.start),
                    onClick = onConfirmMetered,
                )
            },
            dismissButton = {
                DialogCancelButton(
                    label = stringResource(android.R.string.cancel),
                    onClick = onDismissMeteredConfirmation,
                )
            },
        )
    }

    if (settings != null) {
        SpeedTestSettingsDialog(
            initial = settings,
            onDismiss = onDismissSettings,
            onSave = onSaveSettings,
        )
    }
}

@Composable
private fun SpeedMetricCard(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    speed: String,
    transferred: String,
) {
    Surface(
        modifier = modifier.raised(),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RollingNumberText(
                text = speed,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            RollingNumberText(
                text = transferred,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SpeedTestSettingsDialog(
    initial: SpeedTestSettings,
    onDismiss: () -> Unit,
    onSave: (SpeedTestSettings) -> Unit,
) {
    val durationState = rememberTextFieldState(initialText = (initial.durationMillis / 1000).toString())
    val connectionsState = rememberTextFieldState(initialText = initial.connections.toString())
    var serverMode by remember(initial) { mutableIntStateOf(initial.serverMode) }
    val serverValueState = rememberTextFieldState(initialText = initial.serverValue)
    var finalResult by remember(initial) { mutableIntStateOf(initial.finalResult) }

    val digitsOnly = remember {
        InputTransformation {
            if (asCharSequence().any { !it.isDigit() }) {
                revertAllChanges()
            }
        }
    }

    val candidate = SpeedTestSettings(
        durationMillis = (durationState.text.toString().toIntOrNull() ?: -1) * 1000,
        connections = connectionsState.text.toString().toIntOrNull() ?: -1,
        serverMode = serverMode,
        serverValue = serverValueState.text.toString().trim(),
        finalResult = finalResult,
    )
    val isValid = validateSpeedTestSettings(candidate)

    AppDialog(
        icon = Icons.Rounded.Speed,
        title = stringResource(R.string.speed_test_settings),
        onDismiss = onDismiss,
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    state = durationState,
                    inputTransformation = digitsOnly,
                    label = { Text(stringResource(R.string.speed_test_duration_seconds)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    state = connectionsState,
                    inputTransformation = digitsOnly,
                    label = { Text(stringResource(R.string.speed_test_connections)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.speed_test_server_mode),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        SPEED_TEST_SERVER_AUTO to R.string.speed_test_server_auto,
                        SPEED_TEST_SERVER_ID to R.string.speed_test_server_id,
                    ).forEach { (mode, labelRes) ->
                        ExpressiveToggleChip(
                            selected = serverMode == mode,
                            onClick = { serverMode = mode },
                            label = stringResource(labelRes),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        SPEED_TEST_SERVER_SEARCH to R.string.speed_test_server_search,
                        SPEED_TEST_SERVER_CUSTOM to R.string.speed_test_server_custom,
                    ).forEach { (mode, labelRes) ->
                        ExpressiveToggleChip(
                            selected = serverMode == mode,
                            onClick = { serverMode = mode },
                            label = stringResource(labelRes),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (serverMode != SPEED_TEST_SERVER_AUTO) {
                    OutlinedTextField(
                        state = serverValueState,
                        label = {
                            Text(
                                stringResource(
                                    when (serverMode) {
                                        SPEED_TEST_SERVER_ID -> R.string.speed_test_server_id
                                        SPEED_TEST_SERVER_SEARCH -> R.string.speed_test_server_search
                                        else -> R.string.speed_test_server_custom
                                    },
                                ),
                            )
                        },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = stringResource(R.string.speed_test_final_result),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        SPEED_TEST_FINAL_AVERAGE to R.string.speed_test_final_average,
                        SPEED_TEST_FINAL_LAST to R.string.speed_test_final_last,
                    ).forEach { (mode, labelRes) ->
                        ExpressiveToggleChip(
                            selected = finalResult == mode,
                            onClick = { finalResult = mode },
                            label = stringResource(labelRes),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        SPEED_TEST_FINAL_MINIMUM to R.string.speed_test_final_minimum,
                        SPEED_TEST_FINAL_MAXIMUM to R.string.speed_test_final_maximum,
                    ).forEach { (mode, labelRes) ->
                        ExpressiveToggleChip(
                            selected = finalResult == mode,
                            onClick = { finalResult = mode },
                            label = stringResource(labelRes),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
        confirmButton = {
            DialogConfirmButton(
                label = stringResource(R.string.apply),
                enabled = isValid,
                onClick = { onSave(candidate) },
            )
        },
        dismissButton = {
            DialogCancelButton(
                label = stringResource(android.R.string.cancel),
                onClick = onDismiss,
            )
        },
    )
}

@Composable
private fun speedTestPhaseLabel(phase: Int): String = stringResource(
    when (phase) {
        SpeedTestData.PHASE_FINDING_SERVER -> R.string.speed_test_phase_finding_server
        SpeedTestData.PHASE_DOWNLOAD -> R.string.speed_test_phase_download
        SpeedTestData.PHASE_UPLOAD -> R.string.speed_test_phase_upload
        SpeedTestData.PHASE_COMPLETE -> R.string.speed_test_phase_complete
        SpeedTestData.PHASE_ERROR -> R.string.speed_test_phase_error
        SpeedTestData.PHASE_CANCELLED -> R.string.speed_test_phase_cancelled
        else -> R.string.speed_test_phase_idle
    },
)

@Composable
private fun speedTestErrorLabel(code: String): String = stringResource(
    when (code) {
        "invalid_configuration" -> R.string.speed_test_invalid_settings
        "no_server" -> R.string.speed_test_error_no_server
        "no_reachable_server" -> R.string.speed_test_error_no_reachable_server
        "server_list_failed" -> R.string.speed_test_error_server_list
        "server_list_timeout" -> R.string.speed_test_error_server_timeout
        "latency_failed" -> R.string.speed_test_error_latency
        "download_failed" -> R.string.speed_test_error_download
        "upload_failed" -> R.string.speed_test_error_upload
        "service_unavailable" -> R.string.speed_test_service_unavailable
        else -> R.string.speed_test_phase_error
    },
)
