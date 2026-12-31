@file:Suppress("DEPRECATION")

package io.nekohasekai.sagernet.ui.profile

import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilledTonalButton
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.ThemedActivity
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.dialogs.CustomPluginPlaceholderReferenceDialog
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import org.json.JSONArray
import org.json.JSONObject
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButtonDefaults

class ConfigEditActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val key = intent.getStringExtra("key") ?: Key.SERVER_CONFIG
        val useConfigStore = intent.getBooleanExtra("useConfigStore", false)
        val showPluginPlaceholders = intent.getBooleanExtra("showPluginPlaceholders", false)
        val customTitle = intent.getStringExtra("title")
        val store = if (useConfigStore) DataStore.configurationStore else DataStore.profileCacheStore

        setComposeContent {
            var content by remember { mutableStateOf(store.getString(key, "") ?: "") }
            var showPlaceholdersDialog by remember { mutableStateOf(false) }
            val quickSymbols = remember { listOf("{", "}", "[", "]", "\"", ":", ",", "  ") }

            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            Scaffold(
                containerColor = screenContainerColor(),
                snackbarHost = { FloatingBulletinHost(composeSnackbarHostState) },
            ) { padding ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .blurBackdropSource(backdrop)
                            .padding(top = topSpace + 16.dp, bottom = padding.calculateBottomPadding() + 16.dp)
                            .imePadding(),
                    ) {
                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                            ),
                            shape = RoundedCornerShape(16.dp),
                            placeholder = { Text("{ }") },
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(quickSymbols) { sym ->
                                FilledTonalButton(
                                    onClick = hapticClick { content += sym },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Text(
                                        text = if (sym == "  ") "TAB" else sym,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                    FloatingTopBar(
                        title = customTitle ?: stringResource(R.string.custom_config),
                        onBack = { finish() },
                        backdrop = backdrop,
                        actions = {
                            if (showPluginPlaceholders) {
                                IconButton(onClick = hapticClick { showPlaceholdersDialog = true }, shapes = IconButtonDefaults.shapes()) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = stringResource(R.string.custom_plugin_placeholder_reference),
                                    )
                                }
                            }
                            IconButton(
                                onClick = hapticClick {
                                    val trimmed = content.trim()
                                    try {
                                        content = when {
                                            trimmed.startsWith("{") -> JSONObject(trimmed).toString(2)
                                            trimmed.startsWith("[") -> JSONArray(trimmed).toString(2)
                                            else -> content
                                        }
                                    } catch (e: Exception) {
                                        showComposeSnackbar("Invalid JSON: ${e.message}")
                                    }
                                },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(Icons.Rounded.AutoFixHigh, contentDescription = stringResource(R.string.amier_format_json))
                            }
                            IconButton(
                                onClick = hapticClick {
                                    store.putString(key, content)
                                    DataStore.dirty = true
                                    setResult(RESULT_OK)
                                    finish()
                                },
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.apply))
                            }
                        },
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                }
            }
            if (showPlaceholdersDialog) {
                CustomPluginPlaceholderReferenceDialog(
                    includeConfigPlaceholder = false,
                    onDismiss = { showPlaceholdersDialog = false },
                    onInsert = { token ->
                        content += token
                        showPlaceholdersDialog = false
                    },
                )
            }
        }
    }
}
