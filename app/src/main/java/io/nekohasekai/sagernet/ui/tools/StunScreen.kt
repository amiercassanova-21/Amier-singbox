package io.nekohasekai.sagernet.ui.tools

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.hapticBooleanChange
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop

internal data class StunServerPresentation(
    val name: String,
    val status: String,
    val details: String,
)

internal data class StunResultPresentation(
    val assessmentTitle: String,
    val assessmentImpact: String,
    val technicalSummary: String,
    val servers: List<StunServerPresentation>,
)

@Composable
internal fun StunScreen(
    selectedPreset: StunPreset,
    customServers: String,
    customServersError: String?,
    isRunning: Boolean,
    progressText: String,
    result: StunResultPresentation?,
    detailsExpanded: Boolean,
    onClose: () -> Unit,
    onPresetSelected: (StunPreset) -> Unit,
    onCustomServersChanged: (String) -> Unit,
    onAction: () -> Unit,
    onToggleDetails: () -> Unit,
) {
    val backdrop = rememberBlurBackdrop()
    val topSpace = floatingTopBarSpace()
    val presets = StunPreset.entries

    Scaffold(
        containerColor = screenContainerColor(),
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .blurBackdropSource(backdrop),
                contentPadding = PaddingValues(
                    top = topSpace + 16.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "preset_selector") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.stun_preset_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        ) {
                            presets.forEachIndexed { index, preset ->
                                val selected = preset == selectedPreset
                                val shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    presets.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                }
                                ToggleButton(
                                    checked = selected,
                                    onCheckedChange = hapticBooleanChange {
                                        if (!isRunning) onPresetSelected(preset)
                                    },
                                    enabled = !isRunning,
                                    shapes = shapes,
                                    colors = ToggleButtonDefaults.colors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                ) {
                                    Text(
                                        text = stringResource(preset.titleRes),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        Text(
                            text = stringResource(selectedPreset.descriptionRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }

                if (selectedPreset == StunPreset.CUSTOM) {
                    item(key = "custom_servers") {
                        val customServersState = rememberTextFieldState(initialText = customServers)
                        LaunchedEffect(customServers) {
                            if (customServersState.text.toString() != customServers) {
                                customServersState.setTextAndPlaceCursorAtEnd(customServers)
                            }
                        }
                        LaunchedEffect(customServersState) {
                            snapshotFlow { customServersState.text.toString() }.collect { current ->
                                if (current != customServers) {
                                    onCustomServersChanged(current)
                                }
                            }
                        }
                        OutlinedTextField(
                            state = customServersState,
                            enabled = !isRunning,
                            label = { Text(stringResource(R.string.stun_custom_servers_label)) },
                            placeholder = { Text("stun.cloudflare.com:3478\nstun.l.google.com:19302") },
                            supportingText = {
                                Text(
                                    text = customServersError ?: stringResource(R.string.stun_custom_servers_helper),
                                )
                            },
                            isError = customServersError != null,
                            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 8),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        )
                    }
                } else {
                    item(key = "preset_servers_preview") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.stun_preset_servers_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = selectedPreset.servers.joinToString("\n"),
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                item(key = "action_button") {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = hapticClick { onAction() },
                            colors = if (isRunning) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            if (isRunning) {
                                LoadingIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.Rounded.Close, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(android.R.string.cancel), fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Rounded.NetworkPing, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.stun_test), fontWeight = FontWeight.Bold)
                            }
                        }
                        if (isRunning && progressText.isNotBlank()) {
                            Text(
                                text = progressText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (result != null) {
                    item(key = "result_summary") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = result.assessmentTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = result.assessmentImpact,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                if (result.technicalSummary.isNotBlank()) {
                                    Text(
                                        text = result.technicalSummary,
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                                    )
                                }
                                if (result.servers.isNotEmpty()) {
                                    TextButton(
                                        onClick = hapticClick { onToggleDetails() },
                                        modifier = Modifier.align(Alignment.End),
                                        shapes = ButtonDefaults.shapes(),
                                    ) {
                                        Text(
                                            text = stringResource(
                                                if (detailsExpanded) R.string.stun_hide_details else R.string.stun_show_details,
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = if (detailsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (detailsExpanded) {
                        itemsIndexed(result.servers, key = { idx, item -> "${idx}_${item.name}" }) { index, server ->
                            val pos = when {
                                result.servers.size == 1 -> ExpressiveGroupPosition.SINGLE
                                index == 0 -> ExpressiveGroupPosition.TOP
                                index == result.servers.lastIndex -> ExpressiveGroupPosition.BOTTOM
                                else -> ExpressiveGroupPosition.MIDDLE
                            }
                            ExpressiveSurfaceItem(
                                position = pos,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = server.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = server.status,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    if (server.details.isNotBlank()) {
                                        Text(
                                            text = server.details,
                                            fontFamily = FontFamily.Monospace,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FloatingTopBar(
                title = stringResource(R.string.stun_test),
                onBack = onClose,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
