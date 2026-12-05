package io.nekohasekai.sagernet.ui.tools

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Rule
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButtonDefaults

@Composable
internal fun RuleSetMatchScreen(
    state: RuleSetMatchUiState,
    onClose: () -> Unit,
    onSearch: (String) -> Unit,
    onCopy: (String) -> Unit,
    onCopyAll: () -> Unit,
    errorMessage: String?,
    onDismissError: () -> Unit,
) {
    val keywordState = rememberTextFieldState()
    val keyboard = LocalSoftwareKeyboardController.current
    val backdrop = rememberBlurBackdrop()
    val topSpace = floatingTopBarSpace()

    fun submit() {
        val trimmed = keywordState.text.toString().trim()
        if (trimmed.isNotEmpty() && !state.isRunning) {
            keyboard?.hide()
            onSearch(trimmed)
        }
    }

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
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "input") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            state = keywordState,
                            enabled = !state.isRunning,
                            label = { Text(stringResource(R.string.ruleset_match_hint)) },
                            lineLimits = TextFieldLineLimits.SingleLine,
                            shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            onKeyboardAction = { submit() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = hapticClick { submit() },
                            enabled = !state.isRunning && keywordState.text.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            if (state.isRunning) {
                                LoadingIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Icon(Icons.Rounded.Search, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.start), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (state.results.isNotEmpty()) {
                    item(key = "results_header") {
                        Text(
                            text = stringResource(R.string.ruleset_match_results_count, state.results.size),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    itemsIndexed(state.results, key = { idx, item -> "${idx}_$item" }) { index, entry ->
                        val pos = when {
                            state.results.size == 1 -> ExpressiveGroupPosition.SINGLE
                            index == 0 -> ExpressiveGroupPosition.TOP
                            index == state.results.lastIndex -> ExpressiveGroupPosition.BOTTOM
                            else -> ExpressiveGroupPosition.MIDDLE
                        }
                        ExpressiveSurfaceItem(
                            position = pos,
                            onClick = { onCopy(entry) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = entry,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(android.R.string.copy),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            FloatingTopBar(
                title = stringResource(R.string.ruleset_match_title),
                onBack = onClose,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                actions = {
                    if (state.results.isNotEmpty()) {
                        IconButton(onClick = hapticClick { onCopyAll() }, shapes = IconButtonDefaults.shapes()) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.ruleset_match_copy_all),
                            )
                        }
                    }
                },
            )
        }
    }

    if (errorMessage != null) {
        AppDialog(
            icon = Icons.AutoMirrored.Rounded.Rule,
            title = stringResource(R.string.ruleset_match_title),
            onDismiss = onDismissError,
            text = {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                DialogConfirmButton(
                    label = stringResource(android.R.string.ok),
                    onClick = onDismissError,
                )
            },
        )
    }
}
