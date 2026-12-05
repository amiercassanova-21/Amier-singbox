package io.nekohasekai.sagernet.ui.components.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_CACHE_DIR
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_CA_CONTENT
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_CA_CONTENT_JSON
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_CA_PATH
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_CONFIG
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_FINAL_ADDR
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_FINAL_HOST
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_FINAL_PORT
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_LISTEN_ADDR
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_LISTEN_HOST
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_LISTEN_PORT
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_LOG_LEVEL
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_PROTECT_PATH
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_SERVER_HOST
import io.nekohasekai.sagernet.fmt.plugin.PLACEHOLDER_SERVER_PORT
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.hapticClick
import androidx.compose.material3.IconButtonDefaults

private data class CustomPluginPlaceholderDoc(
    val token: String,
    @StringRes val descriptionRes: Int,
    val availableInConfig: Boolean = true,
)

private val ALL_CUSTOM_PLUGIN_PLACEHOLDERS = listOf(
    CustomPluginPlaceholderDoc(PLACEHOLDER_LISTEN_HOST, R.string.custom_plugin_placeholder_listen_host),
    CustomPluginPlaceholderDoc(PLACEHOLDER_LISTEN_PORT, R.string.custom_plugin_placeholder_listen_port),
    CustomPluginPlaceholderDoc(PLACEHOLDER_LISTEN_ADDR, R.string.custom_plugin_placeholder_listen_addr),
    CustomPluginPlaceholderDoc(PLACEHOLDER_FINAL_HOST, R.string.custom_plugin_placeholder_final_host),
    CustomPluginPlaceholderDoc(PLACEHOLDER_FINAL_PORT, R.string.custom_plugin_placeholder_final_port),
    CustomPluginPlaceholderDoc(PLACEHOLDER_FINAL_ADDR, R.string.custom_plugin_placeholder_final_addr),
    CustomPluginPlaceholderDoc(PLACEHOLDER_SERVER_HOST, R.string.custom_plugin_placeholder_server_host),
    CustomPluginPlaceholderDoc(PLACEHOLDER_SERVER_PORT, R.string.custom_plugin_placeholder_server_port),
    CustomPluginPlaceholderDoc(
        PLACEHOLDER_CONFIG,
        R.string.custom_plugin_placeholder_config,
        availableInConfig = false,
    ),
    CustomPluginPlaceholderDoc(PLACEHOLDER_PROTECT_PATH, R.string.custom_plugin_placeholder_protect_path),
    CustomPluginPlaceholderDoc(PLACEHOLDER_CA_PATH, R.string.custom_plugin_placeholder_ca_path),
    CustomPluginPlaceholderDoc(PLACEHOLDER_CA_CONTENT, R.string.custom_plugin_placeholder_ca_content),
    CustomPluginPlaceholderDoc(PLACEHOLDER_CA_CONTENT_JSON, R.string.custom_plugin_placeholder_ca_content_json),
    CustomPluginPlaceholderDoc(PLACEHOLDER_LOG_LEVEL, R.string.custom_plugin_placeholder_log_level),
    CustomPluginPlaceholderDoc(PLACEHOLDER_CACHE_DIR, R.string.custom_plugin_placeholder_cache_dir),
)

private fun placeholderRowPosition(index: Int, total: Int): ExpressiveGroupPosition = when {
    total <= 1 -> ExpressiveGroupPosition.SINGLE
    index == 0 -> ExpressiveGroupPosition.TOP
    index == total - 1 -> ExpressiveGroupPosition.BOTTOM
    else -> ExpressiveGroupPosition.MIDDLE
}

@Composable
fun CustomPluginPlaceholderReferenceDialog(
    includeConfigPlaceholder: Boolean,
    onDismiss: () -> Unit,
    onInsert: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    var copiedToken by remember { mutableStateOf<String?>(null) }
    val placeholders = remember(includeConfigPlaceholder) {
        if (includeConfigPlaceholder) {
            ALL_CUSTOM_PLUGIN_PLACEHOLDERS
        } else {
            ALL_CUSTOM_PLUGIN_PLACEHOLDERS.filter { it.availableInConfig }
        }
    }

    fun copyToken(token: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(token, token))
        copiedToken = token
    }

    AppDialog(
        icon = Icons.Rounded.Code,
        title = stringResource(R.string.custom_plugin_placeholder_reference),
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
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                placeholders.forEachIndexed { index, item ->
                    ExpressiveSurfaceItem(
                        position = placeholderRowPosition(index, placeholders.size),
                        onClick = {
                            if (onInsert != null) {
                                onInsert(item.token)
                            } else {
                                copyToken(item.token)
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.token,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(item.descriptionRes),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            IconButton(onClick = hapticClick { copyToken(item.token) }, shapes = IconButtonDefaults.shapes()) {
                                Icon(
                                    imageVector = if (copiedToken == item.token) {
                                        Icons.Rounded.Check
                                    } else {
                                        Icons.Rounded.ContentCopy
                                    },
                                    contentDescription = stringResource(android.R.string.copy),
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}
