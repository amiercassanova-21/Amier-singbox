@file:Suppress("DEPRECATION")

package io.nekohasekai.sagernet.ui.components.preferences

import android.content.Intent
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AvTimer
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CallMade
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.DeviceHub
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Domain
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Https
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShortText
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material.icons.rounded.Subject
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.WorkspacePremium
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.CustomPluginPlaceholderReferenceDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.LocalEditorContentPadding
import io.nekohasekai.sagernet.ui.components.navigation.LocalEditorListState
import io.nekohasekai.sagernet.ui.profile.ConfigEditActivity
import androidx.compose.material3.ButtonDefaults

sealed interface PrefText {
    data class Res(@StringRes val id: Int) : PrefText
    data class Literal(val value: String) : PrefText

    @Composable
    fun resolve(): String = when (this) {
        is Res -> stringResource(id)
        is Literal -> value
    }
}

enum class PrefFieldType {
    SWITCH,
    EDIT_TEXT,
    LIST,
    CONFIG,
    ACTION,
}

data class PrefFieldSpec(
    val type: PrefFieldType,
    val key: String,
    val title: PrefText,
    val icon: ImageVector = Icons.Rounded.Tune,
    val summary: PrefText? = null,
    val defaultValue: String = "",
    @ArrayRes val entriesRes: Int? = null,
    @ArrayRes val entryValuesRes: Int? = null,
    val dependency: String? = null,
    val dialogMessage: PrefText? = null,
    val showPluginPlaceholders: Boolean = false,
)

data class PrefSectionSpec(
    val key: String? = null,
    val title: PrefText? = null,
    val items: List<PrefFieldSpec>,
)

@Composable
fun ProtocolPreferenceComposeScreen(
    sections: List<PrefSectionSpec>,
    store: ComposePreferenceStore,
    passwordKeys: Set<String> = emptySet(),
    isKeyVisible: (String, ComposePreferenceStore) -> Boolean = { _, _ -> true },
    isKeyEnabled: (String, ComposePreferenceStore) -> Boolean = { _, _ -> true },
    resolveTitleRes: (String, ComposePreferenceStore) -> Int? = { _, _ -> null },
    resolveListOptions: (String, ComposePreferenceStore) -> Pair<List<String>, List<String>>? = { _, _ -> null },
    onAction: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    @Suppress("UNUSED_VARIABLE")
    val revision = store.revision

    val listState = LocalEditorListState.current ?: rememberLazyListState()
    val contentPadding = LocalEditorContentPadding.current ?: PaddingValues(vertical = 8.dp)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        sections.forEachIndexed { secIdx, section ->
            val sectionVisible = section.key == null || isKeyVisible(section.key, store)
            val visibleItems = if (sectionVisible) {
                section.items.filter { item ->
                    (item.key.isBlank() || isKeyVisible(item.key, store)) &&
                        (item.dependency.isNullOrBlank() || store.getBoolean(item.dependency, false)) &&
                        (item.key.isBlank() || isKeyEnabled(item.key, store))
                }
            } else {
                emptyList()
            }

            if (visibleItems.isNotEmpty()) {
                item(key = "${secIdx}_${section.key ?: visibleItems.first().key}") {
                    val headerTitle = section.title?.resolve() ?: stringResource(R.string.profile_config)
                    PrefCategory(title = headerTitle) {
                        visibleItems.forEachIndexed { idx, item ->
                            val pos = when {
                                visibleItems.size == 1 -> ExpressiveGroupPosition.SINGLE
                                idx == 0 -> ExpressiveGroupPosition.TOP
                                idx == visibleItems.lastIndex -> ExpressiveGroupPosition.BOTTOM
                                else -> ExpressiveGroupPosition.MIDDLE
                            }
                            val enabled = (item.dependency.isNullOrBlank() || store.getBoolean(item.dependency, false)) &&
                                (item.key.isBlank() || isKeyEnabled(item.key, store))
                            val overrideTitleRes = if (item.key.isBlank()) null else resolveTitleRes(item.key, store)
                            val titleStr = overrideTitleRes?.let { stringResource(it) } ?: item.title.resolve()
                            val summaryStr = item.summary?.resolve()

                            when (item.type) {
                                PrefFieldType.SWITCH -> {
                                    val def = item.defaultValue.equals("true", ignoreCase = true)
                                    PrefSwitchRow(
                                        title = titleStr,
                                        summary = summaryStr,
                                        icon = item.icon,
                                        checked = store.getBoolean(item.key, def),
                                        onCheckedChange = { store.putBoolean(item.key, it) },
                                        enabled = enabled,
                                        position = pos,
                                    )
                                }

                                PrefFieldType.ACTION -> {
                                    PrefActionRow(
                                        title = titleStr,
                                        summary = summaryStr,
                                        icon = item.icon,
                                        enabled = enabled,
                                        position = pos,
                                        onClick = { onAction(item.key) },
                                    )
                                }

                                PrefFieldType.CONFIG -> {
                                    val value = store.getString(item.key, item.defaultValue)
                                    PrefActionRow(
                                        title = titleStr,
                                        summary = if (value.isBlank()) {
                                            stringResource(R.string.not_set)
                                        } else if (value.trimStart().let { it.startsWith("{") || it.startsWith("[") }) {
                                            "JSON (${value.lines().size} lines)"
                                        } else {
                                            "${value.lines().size} lines"
                                        },
                                        icon = item.icon,
                                        enabled = enabled,
                                        position = pos,
                                        onClick = {
                                            context.startActivity(
                                                Intent(context, ConfigEditActivity::class.java).apply {
                                                    putExtra("key", item.key)
                                                    if (item.showPluginPlaceholders) {
                                                        putExtra("showPluginPlaceholders", true)
                                                        putExtra("title", titleStr)
                                                    }
                                                },
                                            )
                                        },
                                    )
                                }

                                PrefFieldType.LIST -> {
                                    val dynamicOptions = if (item.key.isBlank()) null else resolveListOptions(item.key, store)
                                    val entries = dynamicOptions?.first ?: item.entriesRes?.let { stringArrayResource(it).toList() } ?: emptyList()
                                    val values = dynamicOptions?.second ?: item.entryValuesRes?.let { stringArrayResource(it).toList() } ?: entries
                                    StoreListPrefRaw(
                                        store = store,
                                        key = item.key,
                                        title = titleStr,
                                        entries = entries,
                                        entryValues = values,
                                        defaultValue = item.defaultValue,
                                        icon = item.icon,
                                        enabled = enabled,
                                        position = pos,
                                        emptyMessage = item.dialogMessage?.resolve(),
                                    )
                                }

                                PrefFieldType.EDIT_TEXT -> {
                                    val isPassword = item.key in passwordKeys ||
                                        item.key.contains("Password", ignoreCase = true) ||
                                        item.key.contains("PrivateKey", ignoreCase = true)
                                    val isNumber = item.key.endsWith("Port", ignoreCase = true) ||
                                        item.key.endsWith("MTU", ignoreCase = true) ||
                                        item.key.contains("Mbps", ignoreCase = true) ||
                                        item.key.contains("Concurrency", ignoreCase = true)
                                    val isMultiline = item.key.contains("Certificate", ignoreCase = true) ||
                                        item.key.contains("Headers", ignoreCase = true) ||
                                        item.key.contains("PrivateKey", ignoreCase = true) ||
                                        item.key.contains("Config", ignoreCase = true) ||
                                        item.key.equals("commandArgs", ignoreCase = true) ||
                                        item.key.equals("environment", ignoreCase = true) ||
                                        item.key.equals("extraPaths", ignoreCase = true) ||
                                        item.key.equals("resolvers", ignoreCase = true) ||
                                        item.key.equals("domains", ignoreCase = true) ||
                                        item.key.equals("cliStrategy", ignoreCase = true)
                                    val dialogMsgStr = item.dialogMessage?.resolve()

                                    PureComposeEditTextRow(
                                        store = store,
                                        key = item.key,
                                        title = titleStr,
                                        dialogMessage = dialogMsgStr,
                                        defaultValue = item.defaultValue,
                                        icon = item.icon,
                                        isPassword = isPassword,
                                        isNumber = isNumber,
                                        multiline = isMultiline,
                                        enabled = enabled,
                                        position = pos,
                                        showPluginPlaceholders = item.showPluginPlaceholders,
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

@Composable
private fun PureComposeEditTextRow(
    store: ComposePreferenceStore,
    key: String,
    title: String,
    dialogMessage: String? = null,
    defaultValue: String,
    icon: ImageVector?,
    isPassword: Boolean,
    isNumber: Boolean,
    multiline: Boolean,
    enabled: Boolean,
    position: ExpressiveGroupPosition,
    showPluginPlaceholders: Boolean = false,
) {
    val currentValue = store.getString(key, defaultValue)
    var showDialog by remember { mutableStateOf(false) }

    val displaySummary = when {
        currentValue.isBlank() -> stringResource(R.string.not_set)
        isPassword -> "•".repeat(currentValue.length.coerceAtMost(16))
        else -> currentValue.lineSequence().firstOrNull { it.isNotBlank() } ?: currentValue
    }

    PrefActionRow(
        title = title,
        summary = displaySummary,
        icon = icon,
        enabled = enabled,
        position = position,
        onClick = { showDialog = true },
    )

    if (showDialog) {
        var draft by remember(currentValue) { mutableStateOf(currentValue) }
        var showPlaceholdersDialog by remember { mutableStateOf(false) }
        AppDialog(
            icon = icon ?: Icons.Rounded.Edit,
            title = title,
            onDismiss = { showDialog = false },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val resolvedDialogMessage = dialogMessage?.takeIf { it.isNotBlank() } ?: resolvePreferenceHelpText(key)
                    if (!resolvedDialogMessage.isNullOrBlank()) {
                        Text(
                            text = resolvedDialogMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = !multiline,
                        minLines = if (multiline) 4 else 1,
                        maxLines = if (multiline) 8 else 1,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = when {
                                isNumber -> KeyboardType.Number
                                isPassword -> KeyboardType.Password
                                else -> KeyboardType.Text
                            },
                        ),
                    )
                    if (showPluginPlaceholders) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = hapticClick { showPlaceholdersDialog = true }, shapes = ButtonDefaults.shapes()) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.custom_plugin_placeholder_reference))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(android.R.string.ok)) {
                    store.putString(key, draft)
                    showDialog = false
                }
            },
            dismissButton = {
                DialogCancelButton(label = stringResource(android.R.string.cancel)) {
                    showDialog = false
                }
            },
        )
        if (showPlaceholdersDialog) {
            CustomPluginPlaceholderReferenceDialog(
                includeConfigPlaceholder = true,
                onDismiss = { showPlaceholdersDialog = false },
                onInsert = { token ->
                    draft += token
                    showPlaceholdersDialog = false
                },
            )
        }
    }
}

object ProtocolPreferenceSchemas {
    val AnyTLS: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.IDLE_SESSION_CHECK_INTERVAL, title = PrefText.Literal("Idle Session Check Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.IDLE_SESSION_TIMEOUT, title = PrefText.Literal("Idle Session Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MIN_IDLE_SESSION, title = PrefText.Literal("Min Idle Session"), icon = Icons.Rounded.Stream, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_METADATA, title = PrefText.Literal("Client Metadata"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_SNI, title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERT, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERT_PUBLIC_KEY_SHA256, title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.VERIFY_PEER_CERT_BY_NAME, title = PrefText.Res(R.string.verify_peer_cert_by_name), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_SHA256, title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.ACTION_FETCH_CERT_SHA256, title = PrefText.Res(R.string.fetch_cert_sha256), icon = Icons.Rounded.Download, summary = PrefText.Res(R.string.fetch_cert_sha256_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.tls_camouflage_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UTLS_FINGERPRINT, title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_PUB_KEY, title = PrefText.Literal("Reality Public Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_SHORT_ID, title = PrefText.Literal("Reality ShortId"), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_SPIDER_X, title = PrefText.Res(R.string.reality_spider_x), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MLDSA65_VERIFY, title = PrefText.Res(R.string.mldsa65_verify), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_CONFIG, title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_QUERY_SERVER_NAME, title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_FRAGMENT, title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_FRAGMENT_FALLBACK_DELAY, title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = Key.TLS_FRAGMENT),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_RECORD_FRAGMENT, title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF, title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF_METHOD, title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Config: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.IS_OUTBOUND_ONLY, title = PrefText.Res(R.string.is_outbound_only), icon = Icons.Rounded.CallMade, summary = PrefText.Res(R.string.pref_sum_is_outbound_only), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.CONFIG, key = Key.SERVER_CONFIG, title = PrefText.Res(R.string.custom_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Hysteria: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.PROTOCOL_VERSION, title = PrefText.Res(R.string.protocol_version), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "2", entriesRes = R.array.hysteria_version, entryValuesRes = R.array.hysteria_version, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORTS, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.Dialpad, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.OBFS_TYPE, title = PrefText.Literal("Obfs Type (Hysteria2)"), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "salamander", entriesRes = R.array.hysteria_obfs_type_entries, entryValuesRes = R.array.hysteria_obfs_type_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_OBFS, title = PrefText.Res(R.string.hysteria_obfs), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.OBFS_MIN_PACKET_SIZE, title = PrefText.Literal("Gecko Min Packet Size"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.OBFS_MAX_PACKET_SIZE, title = PrefText.Literal("Gecko Max Packet Size"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.FINAL_MASK, title = PrefText.Res(R.string.final_mask), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_AUTH_TYPE, title = PrefText.Res(R.string.hysteria_auth_type), icon = Icons.Rounded.AdminPanelSettings, summary = null, defaultValue = "", entriesRes = R.array.hysteria_auth_type, entryValuesRes = R.array.int_array_3, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.hysteria_auth_payload), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_PROTOCOL, title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Http, summary = null, defaultValue = "https", entriesRes = R.array.hysteria_protocol, entryValuesRes = R.array.int_array_3, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SERVER_ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_UPLOAD_SPEED, title = PrefText.Res(R.string.hysteria_upload_mbps), icon = Icons.Rounded.Upload, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_DOWNLOAD_SPEED, title = PrefText.Res(R.string.hysteria_download_mbps), icon = Icons.Rounded.Download, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_STREAM_RECEIVE_WINDOW, title = PrefText.Res(R.string.hysteria_stream_receive_window), icon = Icons.Rounded.ViewStream, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_CONNECTION_RECEIVE_WINDOW, title = PrefText.Res(R.string.hysteria_connection_receive_window), icon = Icons.Rounded.SettingsEthernet, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SERVER_DISABLE_MTU_DISCOVERY, title = PrefText.Res(R.string.hysteria_disable_mtu_discovery), icon = Icons.Rounded.DoNotDisturbOn, summary = PrefText.Res(R.string.pref_sum_disable_mtu_discovery), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_HOP_INTERVAL, title = PrefText.Res(R.string.hop_interval), icon = Icons.Rounded.AvTimer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_SNI, title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.BBR_PROFILE, title = PrefText.Literal("BBR Profile"), icon = Icons.Rounded.Speed, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_bbr_profile)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERT, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_pem_cert)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_pem_key)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERT_PUBLIC_KEY_SHA256, title = PrefText.Literal("Public Key SHA-256"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_SHA256, title = PrefText.Literal("Certificate SHA-256"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.ACTION_FETCH_CERT_SHA256, title = PrefText.Res(R.string.fetch_cert_sha256), icon = Icons.Rounded.Download, summary = PrefText.Res(R.string.fetch_cert_sha256_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ENABLE_ECH, title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.EnhancedEncryption, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_CONFIG, title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = Key.ENABLE_ECH),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_QUERY_SERVER_NAME, title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = Key.ENABLE_ECH),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.IDLE_TIMEOUT, title = PrefText.Literal("QUIC Idle Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_quic_idle_timeout)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KEEP_ALIVE_PERIOD, title = PrefText.Literal("QUIC Keep-Alive Period"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.INITIAL_PACKET_SIZE, title = PrefText.Literal("QUIC Initial Packet Size"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MAX_CONCURRENT_STREAMS, title = PrefText.Literal("QUIC Max Concurrent Streams"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HOP_INTERVAL_MAX, title = PrefText.Literal("Port Hopping Max Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_quic_idle_timeout)),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_CHROME_PARROT, title = PrefText.Literal("Disable Chrome Parrot"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_hysteria_disable_chrome_parrot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("Hysteria2 Realm"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALM_SERVER_URL, title = PrefText.Literal("Realm Server URL"), icon = Icons.Rounded.Link, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALM_TOKEN, title = PrefText.Literal("Realm Token"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALM_ID, title = PrefText.Literal("Realm ID"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALM_STUN_SERVERS, title = PrefText.Literal("Realm STUN Servers"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.REALM_IP_VERSION, title = PrefText.Literal("Realm IP Version"), icon = Icons.Rounded.Language, summary = null, defaultValue = "0", entriesRes = R.array.hysteria_realm_ip_version_entries, entryValuesRes = R.array.hysteria_realm_ip_version_values, dependency = null),
            ),
        ),
    )

    val Juicity: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_USER_ID, title = PrefText.Res(R.string.uuid), icon = Icons.Rounded.Fingerprint, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PINNED_CERT_CHAIN_SHA256, title = PrefText.Res(R.string.pinned_certchain_sha256), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SERVER_ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Mieru: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_PROTOCOL, title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Http, summary = null, defaultValue = "TCP", entriesRes = R.array.mieru_protocol, entryValuesRes = R.array.mieru_protocol, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_USERNAME, title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_MTU, title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TRAFFIC_PATTERN, title = PrefText.Literal("Traffic Pattern"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Naive: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_USERNAME, title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_PROTOCOL, title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Http, summary = null, defaultValue = "https", entriesRes = R.array.naive_proto_entry, entryValuesRes = R.array.naive_proto_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_HEADERS, title = PrefText.Res(R.string.extra_headers), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_INSECURE_CONCURRENCY, title = PrefText.Res(R.string.naive_insecure_concurrency), icon = Icons.Rounded.Speed, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.NO_POST_QUANTUM, title = PrefText.Literal("Disable Post-Quantum"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_no_post_quantum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.IDLE_TIMEOUT, title = PrefText.Literal("Idle Timeout (s)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TUNNEL_TIMEOUT, title = PrefText.Literal("Tunnel Timeout (s)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("sing-box server"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.S_UO_T, title = PrefText.Literal("UDP over TCP"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_uot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.NAIVE_QUIC_CONGESTION_CONTROL, title = PrefText.Literal("QUIC Congestion Control"), icon = Icons.Rounded.Speed, summary = null, defaultValue = "", entriesRes = R.array.naive_quic_cc_entries, entryValuesRes = R.array.naive_quic_cc_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAIVE_STREAM_RECEIVE_WINDOW, title = PrefText.Literal("Stream Receive Window"), icon = Icons.Rounded.ViewStream, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAIVE_QUIC_SESSION_RECEIVE_WINDOW, title = PrefText.Literal("QUIC Session Receive Window"), icon = Icons.Rounded.SettingsEthernet, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Shadowsocks: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.METHOD, title = PrefText.Res(R.string.enc_method), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = R.array.ss_enc_method_value, entryValuesRes = R.array.ss_enc_method_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.plugin),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.PLUGIN_NAME, title = PrefText.Res(R.string.plugin), icon = Icons.Rounded.Extension, summary = null, defaultValue = "", entriesRes = R.array.box_shadowsocks_plugins, entryValuesRes = R.array.box_shadowsocks_plugins, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PLUGIN_CONFIG, title = PrefText.Res(R.string.plugin_configure), icon = Icons.Rounded.Build, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("sing-box server"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.S_UO_T, title = PrefText.Literal("UDP over TCP"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_uot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_MUX_CATEGORY,
            title = PrefText.Res(R.string.mux_preference),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ENABLE_MUX, title = PrefText.Res(R.string.enable_mux), icon = Icons.Rounded.CallSplit, summary = PrefText.Res(R.string.mux_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.MUX_TYPE, title = PrefText.Res(R.string.mux_type), icon = Icons.Rounded.Category, summary = null, defaultValue = "0", entriesRes = R.array.mux_type, entryValuesRes = R.array.int_array_3, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.MUX_MODE, title = PrefText.Res(R.string.mux_mode), icon = Icons.AutoMirrored.Rounded.AltRoute, summary = null, defaultValue = "0", entriesRes = R.array.mux_mode, entryValuesRes = R.array.int_array_2, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_CONCURRENCY, title = PrefText.Res(R.string.mux_concurrency), icon = Icons.Rounded.GridView, summary = null, defaultValue = "8", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_MAX_CONNECTIONS, title = PrefText.Res(R.string.mux_max_connections), icon = Icons.Rounded.DeviceHub, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_MIN_STREAMS, title = PrefText.Res(R.string.mux_min_streams), icon = Icons.Rounded.Stream, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.MUX_PADDING, title = PrefText.Res(R.string.padding), icon = Icons.Rounded.SpaceBar, summary = PrefText.Res(R.string.pref_sum_mux_padding), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.MUX_BRUTAL, title = PrefText.Res(R.string.mux_brutal), icon = Icons.Rounded.FlashOn, summary = PrefText.Res(R.string.pref_sum_mux_brutal), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_BRUTAL_UP_MBPS, title = PrefText.Res(R.string.mux_brutal_up_mbps), icon = Icons.Rounded.Upload, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_BRUTAL_DOWN_MBPS, title = PrefText.Res(R.string.mux_brutal_down_mbps), icon = Icons.Rounded.Download, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.network),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.TYPE, title = PrefText.Res(R.string.network), icon = Icons.Rounded.Hub, summary = null, defaultValue = "tcp", entriesRes = R.array.networks_value, entryValuesRes = R.array.networks_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.HEADER_TYPE, title = PrefText.Res(R.string.header_type), icon = Icons.Rounded.Tune, summary = null, defaultValue = "none", entriesRes = R.array.header_type_tcp_value, entryValuesRes = R.array.header_type_tcp_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HOST, title = PrefText.Res(R.string.http_host), icon = Icons.Rounded.Language, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PATH, title = PrefText.Res(R.string.http_path), icon = Icons.Rounded.Route, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.XHTTP_MODE, title = PrefText.Res(R.string.xhttp_mode), icon = Icons.Rounded.Tune, summary = null, defaultValue = "auto", entriesRes = R.array.xhttp_mode_value, entryValuesRes = R.array.xhttp_mode_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XHTTP_EXTRA, title = PrefText.Res(R.string.xhttp_extra), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KCP_MTU, title = PrefText.Res(R.string.kcp_mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KCP_TTI, title = PrefText.Res(R.string.kcp_tti), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.GRPC_MODE, title = PrefText.Res(R.string.grpc_mode), icon = Icons.Rounded.Tune, summary = null, defaultValue = "gun", entriesRes = R.array.grpc_mode_value, entryValuesRes = R.array.grpc_mode_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.XDRIVE_SERVICE, title = PrefText.Res(R.string.xdrive_service), icon = Icons.Rounded.Cloud, summary = null, defaultValue = "google-drive", entriesRes = R.array.xdrive_service_value, entryValuesRes = R.array.xdrive_service_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XDRIVE_SECRETS, title = PrefText.Res(R.string.xdrive_secrets), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XDRIVE_EXTRA, title = PrefText.Res(R.string.xdrive_extra), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.FINAL_MASK, title = PrefText.Res(R.string.final_mask), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SECURITY, title = PrefText.Res(R.string.security), icon = Icons.Rounded.Security, summary = null, defaultValue = "none", entriesRes = R.array.transport_layer_encryption_value, entryValuesRes = R.array.transport_layer_encryption_value, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_SECURITY_CATEGORY,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UTLS_FINGERPRINT, title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_CONFIG, title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.VERIFY_PEER_CERT_BY_NAME, title = PrefText.Res(R.string.verify_peer_cert_by_name), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_SHA256, title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.ACTION_FETCH_CERT_SHA256, title = PrefText.Res(R.string.fetch_cert_sha256), icon = Icons.Rounded.Download, summary = PrefText.Res(R.string.fetch_cert_sha256_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_PUB_KEY, title = PrefText.Literal("Reality Public Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_SHORT_ID, title = PrefText.Literal("Reality ShortId"), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_SPIDER_X, title = PrefText.Res(R.string.reality_spider_x), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MLDSA65_VERIFY, title = PrefText.Res(R.string.mldsa65_verify), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_FRAGMENT, title = PrefText.Res(R.string.xray_fragment_enable), icon = Icons.Rounded.Build, summary = PrefText.Res(R.string.xray_fragment_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.XRAY_FRAGMENT_PACKETS, title = PrefText.Res(R.string.xray_fragment_packets), icon = Icons.Rounded.Build, summary = null, defaultValue = "tlshello", entriesRes = R.array.xray_fragment_packets_entry, entryValuesRes = R.array.xray_fragment_packets_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XRAY_FRAGMENT_LENGTH, title = PrefText.Res(R.string.xray_fragment_length), icon = Icons.Rounded.Build, summary = null, defaultValue = "50-100", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XRAY_FRAGMENT_INTERVAL, title = PrefText.Res(R.string.xray_fragment_interval), icon = Icons.Rounded.Build, summary = null, defaultValue = "10-20", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XRAY_FRAGMENT_MAXSPLIT, title = PrefText.Res(R.string.xray_fragment_maxsplit), icon = Icons.Rounded.Build, summary = null, defaultValue = "10", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )
    val ShadowTLS: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.VERSION, title = PrefText.Res(R.string.protocol_version), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "", entriesRes = R.array.shadowtls_version_value, entryValuesRes = R.array.shadowtls_version_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_SECURITY_CATEGORY,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UTLS_FINGERPRINT, title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
            ),
        ),
    )

    val Snell: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PSK, title = PrefText.Res(R.string.snell_psk), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USER_KEY, title = PrefText.Res(R.string.snell_userkey), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.VERSION, title = PrefText.Res(R.string.snell_version), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "4", entriesRes = R.array.snell_versions_entry, entryValuesRes = R.array.snell_versions_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.NETWORK, title = PrefText.Res(R.string.snell_network), icon = Icons.Rounded.Lan, summary = null, defaultValue = "", entriesRes = R.array.snell_network_entry, entryValuesRes = R.array.snell_network_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.OBFS_MODE, title = PrefText.Res(R.string.snell_obfs_mode), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = R.array.snell_obfs_modes_entry, entryValuesRes = R.array.snell_obfs_modes_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.OBFS_HOST, title = PrefText.Res(R.string.snell_obfs_host), icon = Icons.Rounded.Domain, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.MODE, title = PrefText.Res(R.string.snell_mode), icon = Icons.Rounded.Tune, summary = null, defaultValue = "default", entriesRes = R.array.snell_v6_modes_entry, entryValuesRes = R.array.snell_v6_modes_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.REUSE, title = PrefText.Res(R.string.snell_reuse), icon = Icons.Rounded.Repeat, summary = PrefText.Res(R.string.snell_reuse_summary), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Socks: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_PROTOCOL, title = PrefText.Res(R.string.app_version), icon = Icons.Rounded.Http, summary = null, defaultValue = "2", entriesRes = R.array.socks_versions, entryValuesRes = R.array.int_array_3, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_USERNAME, title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("sing-box server"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.S_UO_T, title = PrefText.Literal("UDP over TCP"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_uot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val SSH: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_USERNAME, title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_AUTH_TYPE, title = PrefText.Res(R.string.hysteria_auth_type), icon = Icons.Rounded.AdminPanelSettings, summary = null, defaultValue = "", entriesRes = R.array.ssh_auth_type, entryValuesRes = R.array.int_array_3, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PRIVATE_KEY, title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD1, title = PrefText.Res(R.string.ssh_private_key_passphrase), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_CERTIFICATES, title = PrefText.Res(R.string.ssh_public_key), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SSH_CIPHER, title = PrefText.Literal("SSH Cipher"), icon = Icons.Rounded.Lock, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SSH_MAC, title = PrefText.Literal("SSH MAC"), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SSH_KEX_ALGORITHM, title = PrefText.Literal("SSH KEX Algorithm"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val StandardV2Ray: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USERNAME, title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HTTP_VERSION, title = PrefText.Literal("HTTP Version"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_http_version)),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_VERSION_FALLBACK, title = PrefText.Literal("Disable Version Fallback"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_disable_version_fallback), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.UUID, title = PrefText.Res(R.string.uuid), icon = Icons.Rounded.Fingerprint, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALTER_ID, title = PrefText.Res(R.string.alter_id), icon = Icons.Rounded.Tag, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.AUTHENTICATED_LENGTH, title = PrefText.Literal("Authenticated Length"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_authenticated_length), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.ENCRYPTION, title = PrefText.Res(R.string.encryption), icon = Icons.Rounded.EnhancedEncryption, summary = null, defaultValue = "", entriesRes = R.array.vmess_encryption_value, entryValuesRes = R.array.vmess_encryption_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.VLESS_ENCRYPTION, title = PrefText.Res(R.string.vless_encryption), icon = Icons.Rounded.EnhancedEncryption, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.PACKET_ENCODING, title = PrefText.Res(R.string.packet_encoding), icon = Icons.Rounded.Inventory2, summary = null, defaultValue = "", entriesRes = R.array.packet_encoding_entry, entryValuesRes = R.array.int_array_3, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.TYPE, title = PrefText.Res(R.string.network), icon = Icons.Rounded.Hub, summary = null, defaultValue = "", entriesRes = R.array.networks_value, entryValuesRes = R.array.networks_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HOST, title = PrefText.Res(R.string.http_host), icon = Icons.Rounded.Language, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PATH, title = PrefText.Res(R.string.http_path), icon = Icons.Rounded.Route, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.XHTTP_MODE, title = PrefText.Res(R.string.xhttp_mode), icon = Icons.Rounded.Tune, summary = null, defaultValue = "auto", entriesRes = R.array.xhttp_mode_value, entryValuesRes = R.array.xhttp_mode_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XHTTP_EXTRA, title = PrefText.Res(R.string.xhttp_extra), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.HEADER_TYPE, title = PrefText.Res(R.string.header_type), icon = Icons.Rounded.Tune, summary = null, defaultValue = "none", entriesRes = R.array.header_type_tcp_value, entryValuesRes = R.array.header_type_tcp_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KCP_MTU, title = PrefText.Res(R.string.kcp_mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KCP_TTI, title = PrefText.Res(R.string.kcp_tti), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.GRPC_MODE, title = PrefText.Res(R.string.grpc_mode), icon = Icons.Rounded.Tune, summary = null, defaultValue = "gun", entriesRes = R.array.grpc_mode_value, entryValuesRes = R.array.grpc_mode_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.XDRIVE_SERVICE, title = PrefText.Res(R.string.xdrive_service), icon = Icons.Rounded.Cloud, summary = null, defaultValue = "google-drive", entriesRes = R.array.xdrive_service_value, entryValuesRes = R.array.xdrive_service_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XDRIVE_SECRETS, title = PrefText.Res(R.string.xdrive_secrets), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XDRIVE_EXTRA, title = PrefText.Res(R.string.xdrive_extra), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.FINAL_MASK, title = PrefText.Res(R.string.final_mask), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SECURITY, title = PrefText.Res(R.string.security), icon = Icons.Rounded.Security, summary = null, defaultValue = "", entriesRes = R.array.transport_layer_encryption_value, entryValuesRes = R.array.transport_layer_encryption_value, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_WS_CATEGORY,
            title = PrefText.Res(R.string.cag_ws),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.WS_MAX_EARLY_DATA, title = PrefText.Res(R.string.ws_max_early_data), icon = Icons.Rounded.Bolt, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.EARLY_DATA_HEADER_NAME, title = PrefText.Res(R.string.early_data_header_name), icon = Icons.Rounded.Title, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_SECURITY_CATEGORY,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_SNI, title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERT, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERT_PUBLIC_KEY_SHA256, title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.VERIFY_PEER_CERT_BY_NAME, title = PrefText.Res(R.string.verify_peer_cert_by_name), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_SHA256, title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.ACTION_FETCH_CERT_SHA256, title = PrefText.Res(R.string.fetch_cert_sha256), icon = Icons.Rounded.Download, summary = PrefText.Res(R.string.fetch_cert_sha256_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_TLS_CAMOUFLAGE_CATEGORY,
            title = PrefText.Res(R.string.tls_camouflage_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UTLS_FINGERPRINT, title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_PUB_KEY, title = PrefText.Literal("Reality Public Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_SHORT_ID, title = PrefText.Literal("Reality ShortId"), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REALITY_SPIDER_X, title = PrefText.Res(R.string.reality_spider_x), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MLDSA65_VERIFY, title = PrefText.Res(R.string.mldsa65_verify), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_FRAGMENT, title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_FRAGMENT_FALLBACK_DELAY, title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.XRAY_FRAGMENT_PACKETS, title = PrefText.Res(R.string.xray_fragment_packets), icon = Icons.Rounded.Build, summary = null, defaultValue = "tlshello", entriesRes = R.array.xray_fragment_packets_entry, entryValuesRes = R.array.xray_fragment_packets_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XRAY_FRAGMENT_LENGTH, title = PrefText.Res(R.string.xray_fragment_length), icon = Icons.Rounded.Build, summary = null, defaultValue = "50-100", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XRAY_FRAGMENT_INTERVAL, title = PrefText.Res(R.string.xray_fragment_interval), icon = Icons.Rounded.Build, summary = null, defaultValue = "10-20", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XRAY_FRAGMENT_MAXSPLIT, title = PrefText.Res(R.string.xray_fragment_maxsplit), icon = Icons.Rounded.Build, summary = null, defaultValue = "10", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_RECORD_FRAGMENT, title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF, title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF_METHOD, title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_MUX_CATEGORY,
            title = PrefText.Res(R.string.mux_preference),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ENABLE_MUX, title = PrefText.Res(R.string.enable_mux), icon = Icons.Rounded.CallSplit, summary = PrefText.Res(R.string.mux_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.MUX_TYPE, title = PrefText.Res(R.string.mux_type), icon = Icons.Rounded.Category, summary = null, defaultValue = "0", entriesRes = R.array.mux_type, entryValuesRes = R.array.int_array_3, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.MUX_MODE, title = PrefText.Res(R.string.mux_mode), icon = Icons.AutoMirrored.Rounded.AltRoute, summary = null, defaultValue = "0", entriesRes = R.array.mux_mode, entryValuesRes = R.array.int_array_2, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_CONCURRENCY, title = PrefText.Res(R.string.mux_concurrency), icon = Icons.Rounded.GridView, summary = null, defaultValue = "8", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_MAX_CONNECTIONS, title = PrefText.Res(R.string.mux_max_connections), icon = Icons.Rounded.DeviceHub, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_MIN_STREAMS, title = PrefText.Res(R.string.mux_min_streams), icon = Icons.Rounded.Stream, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.MUX_PADDING, title = PrefText.Res(R.string.padding), icon = Icons.Rounded.SpaceBar, summary = PrefText.Res(R.string.pref_sum_mux_padding), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.MUX_BRUTAL, title = PrefText.Res(R.string.mux_brutal), icon = Icons.Rounded.FlashOn, summary = PrefText.Res(R.string.pref_sum_mux_brutal), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_BRUTAL_UP_MBPS, title = PrefText.Res(R.string.mux_brutal_up_mbps), icon = Icons.Rounded.Upload, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MUX_BRUTAL_DOWN_MBPS, title = PrefText.Res(R.string.mux_brutal_down_mbps), icon = Icons.Rounded.Download, summary = null, defaultValue = "100", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.XRAY_MUX_XUDP_CONCURRENCY, title = PrefText.Res(R.string.xray_mux_xudp_concurrency), icon = Icons.Rounded.Layers, summary = null, defaultValue = "8", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.XRAY_MUX_XUDP_QUIC, title = PrefText.Res(R.string.xray_mux_xudp_quic), icon = Icons.Rounded.Layers, summary = null, defaultValue = "skip", entriesRes = R.array.xray_mux_xudp_quic_entry, entryValuesRes = R.array.xray_mux_xudp_quic_value, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_ECH_CATEORY,
            title = PrefText.Literal("ECH"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ENABLE_ECH, title = PrefText.Res(R.string.enable), icon = Icons.Rounded.Https, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_CONFIG, title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_QUERY_SERVER_NAME, title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val TrojanGo: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SERVER_ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.allow_insecure_sum), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_NETWORK, title = PrefText.Res(R.string.network), icon = Icons.Rounded.Lan, summary = null, defaultValue = "none", entriesRes = R.array.trojan_go_networks_entry, entryValuesRes = R.array.trojan_go_networks_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_ENCRYPTION, title = PrefText.Res(R.string.encryption), icon = Icons.Rounded.EnhancedEncryption, summary = null, defaultValue = "", entriesRes = R.array.trojan_go_security_entry, entryValuesRes = R.array.trojan_go_security_value, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_WS_CATEGORY,
            title = PrefText.Res(R.string.cag_ws),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_HOST, title = PrefText.Res(R.string.ws_host), icon = Icons.Rounded.Language, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PATH, title = PrefText.Res(R.string.ws_path), icon = Icons.Rounded.Route, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = Key.SERVER_SS_CATEGORY,
            title = PrefText.Res(R.string.ss_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_METHOD, title = PrefText.Res(R.string.enc_method), icon = Icons.Rounded.Key, summary = null, defaultValue = "AES-128-GCM", entriesRes = R.array.trojan_go_methods, entryValuesRes = R.array.trojan_go_methods, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD1, title = PrefText.Res(R.string.password), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Tuic: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_USERNAME, title = PrefText.Res(R.string.uuid), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_UDP_RELAY_MODE, title = PrefText.Res(R.string.tuic_udp_relay_mode), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "native", entriesRes = R.array.tuic_udp_relay_mode_value, entryValuesRes = R.array.tuic_udp_relay_mode_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TUIC_UDP_OVER_STREAM, title = PrefText.Literal("UDP over Stream"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_uot), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TUIC_HEARTBEAT, title = PrefText.Literal("Heartbeat"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SERVER_CONGESTION_CONTROLLER, title = PrefText.Res(R.string.tuic_congestion_controller), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "cubic", entriesRes = R.array.tuic_congestion_controller_value, entryValuesRes = R.array.tuic_congestion_controller_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SERVER_DISABLE_SNI, title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SERVER_REDUCE_RTT, title = PrefText.Res(R.string.tuic_reduce_rtt), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_reduce_rtt), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SERVER_ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERT, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERT_PUBLIC_KEY_SHA256, title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_SHA256, title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.ACTION_FETCH_CERT_SHA256, title = PrefText.Res(R.string.fetch_cert_sha256), icon = Icons.Rounded.Download, summary = PrefText.Res(R.string.fetch_cert_sha256_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ENABLE_ECH, title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.Https, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_CONFIG, title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_QUERY_SERVER_NAME, title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_PATH_MTU_DISCOVERY, title = PrefText.Literal("Disable Path MTU Discovery"), icon = Icons.Rounded.Straighten, summary = PrefText.Res(R.string.pref_sum_disable_mtu_discovery), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.IDLE_TIMEOUT, title = PrefText.Literal("QUIC Idle Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KEEP_ALIVE_PERIOD, title = PrefText.Literal("QUIC Keep-Alive Period"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.INITIAL_PACKET_SIZE, title = PrefText.Literal("QUIC Initial Packet Size"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MAX_CONCURRENT_STREAMS, title = PrefText.Literal("QUIC Max Concurrent Streams"), icon = Icons.Rounded.Stream, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.STREAM_RECEIVE_WINDOW, title = PrefText.Literal("Stream Receive Window"), icon = Icons.Rounded.Speed, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONNECTION_RECEIVE_WINDOW, title = PrefText.Literal("Connection Receive Window"), icon = Icons.Rounded.Speed, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val WireGuard: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_ADDRESS, title = PrefText.Res(R.string.wireguard_local_address), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PRIVATE_KEY, title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PEER_PUBLIC_KEY, title = PrefText.Res(R.string.wireguard_public_key), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PEER_PRE_SHARED_KEY, title = PrefText.Res(R.string.wireguard_psk), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU, title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1420", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RESERVED, title = PrefText.Literal("Reserved"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LISTEN_PORT, title = PrefText.Literal("Listen Port"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PERSISTENT_KEEPALIVE_INTERVAL, title = PrefText.Literal("Persistent Keepalive Interval (s)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.UDP_TIMEOUT, title = PrefText.Literal("UDP Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_MAPPING, title = PrefText.Literal("UDP NAT Mapping"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_FILTERING, title = PrefText.Literal("UDP NAT Filtering"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.UDP_NAT_MAX, title = PrefText.Literal("UDP NAT Max"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ON_DEMAND, title = PrefText.Literal("On Demand"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_endpoint_on_demand), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REMOTE_DNS_PROFILE, title = PrefText.Res(R.string.remote_dns), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.FINAL_MASK, title = PrefText.Res(R.string.final_mask), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val AmneziaWG: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_ADDRESS, title = PrefText.Res(R.string.wireguard_local_address), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PRIVATE_KEY, title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PEER_PUBLIC_KEY, title = PrefText.Res(R.string.wireguard_public_key), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PEER_PRE_SHARED_KEY, title = PrefText.Res(R.string.wireguard_psk), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PEER_PERSISTENT_KEEPALIVE, title = PrefText.Res(R.string.wireguard_persistent_keepalive), icon = Icons.Rounded.Timer, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU, title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1280", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RESERVED, title = PrefText.Res(R.string.wireguard_reserved), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg10),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.JC, title = PrefText.Res(R.string.amneziawg_jc), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "3", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.JMIN, title = PrefText.Res(R.string.amneziawg_jmin), icon = Icons.Rounded.Tune, summary = null, defaultValue = "50", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.JMAX, title = PrefText.Res(R.string.amneziawg_jmax), icon = Icons.Rounded.Speed, summary = null, defaultValue = "1000", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.S1, title = PrefText.Res(R.string.amneziawg_s1), icon = Icons.Rounded.Layers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.S2, title = PrefText.Res(R.string.amneziawg_s2), icon = Icons.Rounded.SwapVert, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.H1, title = PrefText.Res(R.string.amneziawg_h1), icon = Icons.Rounded.Title, summary = null, defaultValue = "1", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.H2, title = PrefText.Res(R.string.amneziawg_h2), icon = Icons.Rounded.Code, summary = null, defaultValue = "2", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.H3, title = PrefText.Res(R.string.amneziawg_h3), icon = Icons.Rounded.Hub, summary = null, defaultValue = "3", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.H4, title = PrefText.Res(R.string.amneziawg_h4), icon = Icons.Rounded.CallSplit, summary = null, defaultValue = "4", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg15),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.I1, title = PrefText.Res(R.string.amneziawg_i1), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.I2, title = PrefText.Res(R.string.amneziawg_i2), icon = Icons.Rounded.Extension, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.I3, title = PrefText.Res(R.string.amneziawg_i3), icon = Icons.Rounded.Build, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.I4, title = PrefText.Res(R.string.amneziawg_i4), icon = Icons.Rounded.Bolt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.I5, title = PrefText.Res(R.string.amneziawg_i5), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg20),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.S3, title = PrefText.Res(R.string.amneziawg_s3), icon = Icons.Rounded.Security, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.S4, title = PrefText.Res(R.string.amneziawg_s4), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg30),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HEADER_PROTECTION_KEY, title = PrefText.Res(R.string.amneziawg_header_protection_key), icon = Icons.Rounded.AdminPanelSettings, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONTENT_PADDING_ADDITION, title = PrefText.Res(R.string.amneziawg_content_padding_addition), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REKEY_AFTER_TIME, title = PrefText.Res(R.string.amneziawg_rekey_after_time), icon = Icons.Rounded.AvTimer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REKEY_TIMEOUT, title = PrefText.Res(R.string.amneziawg_rekey_timeout), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REJECT_AFTER_TIME, title = PrefText.Res(R.string.amneziawg_reject_after_time), icon = Icons.Rounded.Lock, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KEEPALIVE_TIMEOUT, title = PrefText.Res(R.string.amneziawg_keepalive_timeout), icon = Icons.Rounded.LockOpen, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MAX_HANDSHAKE_ATTEMPTS, title = PrefText.Res(R.string.amneziawg_max_handshake_attempts), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.amneziawg_obfuscation_awg31),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.RANDOM_TRAILERS, title = PrefText.Res(R.string.amneziawg_random_trailers), icon = Icons.Rounded.BlurOn, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_COOKIES, title = PrefText.Res(R.string.amneziawg_disable_cookies), icon = Icons.Rounded.Security, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val MasterDnsVPN: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.PRESET, title = PrefText.Res(R.string.masterdnsvpn_preset), icon = Icons.Rounded.Tune),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DOMAINS, title = PrefText.Res(R.string.masterdnsvpn_domains), icon = Icons.Rounded.Public),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ENCRYPTION_KEY, title = PrefText.Res(R.string.masterdnsvpn_encryption_key), icon = Icons.Rounded.Key),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.DATA_ENCRYPTION_METHOD, title = PrefText.Res(R.string.masterdnsvpn_encryption_method), icon = Icons.Rounded.Security, defaultValue = "1", entriesRes = R.array.masterdnsvpn_encryption_method_entry, entryValuesRes = R.array.masterdnsvpn_encryption_method_value),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RESOLVERS, title = PrefText.Res(R.string.masterdnsvpn_dns_resolvers), icon = Icons.Rounded.Dns, summary = PrefText.Res(R.string.masterdnsvpn_dns_resolvers_summary)),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.IMPORT_RESOLVERS, title = PrefText.Res(R.string.masterdnsvpn_import_dns_resolvers), icon = Icons.Rounded.SyncAlt),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_dns_cache),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_DNS_CACHE_MAX_RECORDS, title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_max_records), icon = Icons.Rounded.Numbers, defaultValue = "10000"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_DNS_CACHE_TTL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_ttl_seconds), icon = Icons.Rounded.Timer, defaultValue = "14400.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_DNS_PENDING_TIMEOUT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_local_dns_pending_timeout_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "300.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DNS_RESPONSE_FRAGMENT_TIMEOUT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_dns_response_fragment_timeout_seconds), icon = Icons.Rounded.CallSplit, defaultValue = "60.0"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.LOCAL_DNS_CACHE_PERSIST_TO_FILE, title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_persist_to_file), icon = Icons.Rounded.Layers, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_DNS_CACHE_FLUSH_INTERVAL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_local_dns_cache_flush_interval_seconds), icon = Icons.Rounded.Bolt, defaultValue = "60.0"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_resolver_health),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.RESOLVER_BALANCING_STRATEGY, title = PrefText.Res(R.string.masterdnsvpn_resolver_balancing_strategy), icon = Icons.Rounded.Hub, defaultValue = "2", entriesRes = R.array.masterdnsvpn_resolver_balancing_entry, entryValuesRes = R.array.masterdnsvpn_resolver_balancing_value),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PACKET_DUPLICATION_COUNT, title = PrefText.Res(R.string.masterdnsvpn_packet_duplication_count), icon = Icons.Rounded.Numbers, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SETUP_PACKET_DUPLICATION_COUNT, title = PrefText.Res(R.string.masterdnsvpn_setup_packet_duplication_count), icon = Icons.Rounded.SettingsInputComponent, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.STREAM_RESOLVER_FAILOVER_RESEND_THRESHOLD, title = PrefText.Res(R.string.masterdnsvpn_stream_resolver_failover_resend_threshold), icon = Icons.Rounded.SwapVert, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.STREAM_RESOLVER_FAILOVER_COOLDOWN, title = PrefText.Res(R.string.masterdnsvpn_stream_resolver_failover_cooldown), icon = Icons.Rounded.Timer, defaultValue = "2.5"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.RECHECK_INACTIVE_SERVERS_ENABLED, title = PrefText.Res(R.string.masterdnsvpn_recheck_inactive_servers_enabled), icon = Icons.Rounded.VerifiedUser, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.AUTO_DISABLE_TIMEOUT_SERVERS, title = PrefText.Res(R.string.masterdnsvpn_auto_disable_timeout_servers), icon = Icons.Rounded.Lock, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.AUTO_DISABLE_TIMEOUT_WINDOW_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_auto_disable_timeout_window_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "30.0"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.BASE_ENCODE_DATA, title = PrefText.Res(R.string.masterdnsvpn_base_encode_data), icon = Icons.Rounded.Code, defaultValue = "false"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_compression),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UPLOAD_COMPRESSION_TYPE, title = PrefText.Res(R.string.masterdnsvpn_upload_compression_type), icon = Icons.Rounded.SwapVert, defaultValue = "0", entriesRes = R.array.masterdnsvpn_compression_entry, entryValuesRes = R.array.masterdnsvpn_compression_value),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.DOWNLOAD_COMPRESSION_TYPE, title = PrefText.Res(R.string.masterdnsvpn_download_compression_type), icon = Icons.Rounded.Layers, defaultValue = "0", entriesRes = R.array.masterdnsvpn_compression_entry, entryValuesRes = R.array.masterdnsvpn_compression_value),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.COMPRESSION_MIN_SIZE, title = PrefText.Res(R.string.masterdnsvpn_compression_min_size), icon = Icons.Rounded.Straighten, defaultValue = "120"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_mtu_discovery),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MIN_UPLOAD_MTU, title = PrefText.Res(R.string.masterdnsvpn_min_upload_mtu), icon = Icons.Rounded.Straighten, defaultValue = "38"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MIN_DOWNLOAD_MTU, title = PrefText.Res(R.string.masterdnsvpn_min_download_mtu), icon = Icons.Rounded.Speed, defaultValue = "100"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MAX_UPLOAD_MTU, title = PrefText.Res(R.string.masterdnsvpn_max_upload_mtu), icon = Icons.Rounded.Traffic, defaultValue = "150"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MAX_DOWNLOAD_MTU, title = PrefText.Res(R.string.masterdnsvpn_max_download_mtu), icon = Icons.Rounded.Bolt, defaultValue = "500"),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.AUTO_REMOVE_LOW_MTU_SERVERS, title = PrefText.Res(R.string.masterdnsvpn_auto_remove_low_mtu_servers), icon = Icons.Rounded.AdminPanelSettings, defaultValue = "true"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU_TEST_RETRIES, title = PrefText.Res(R.string.masterdnsvpn_mtu_test_retries), icon = Icons.Rounded.Numbers, defaultValue = "2"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU_TEST_TIMEOUT, title = PrefText.Res(R.string.masterdnsvpn_mtu_test_timeout), icon = Icons.Rounded.Timer, defaultValue = "2.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU_TEST_PARALLELISM, title = PrefText.Res(R.string.masterdnsvpn_mtu_test_parallelism), icon = Icons.Rounded.Hub, defaultValue = "16"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_runtime),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RX_TX_WORKERS, title = PrefText.Res(R.string.masterdnsvpn_rx_tx_workers), icon = Icons.Rounded.Build, defaultValue = "4"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TUNNEL_PROCESS_WORKERS, title = PrefText.Res(R.string.masterdnsvpn_tunnel_process_workers), icon = Icons.Rounded.Extension, defaultValue = "0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TUNNEL_PACKET_TIMEOUT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_tunnel_packet_timeout_seconds), icon = Icons.Rounded.Timer, defaultValue = "10.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DISPATCHER_IDLE_POLL_INTERVAL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_dispatcher_idle_poll_interval_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "0.02"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RX_CHANNEL_SIZE, title = PrefText.Res(R.string.masterdnsvpn_rx_channel_size), icon = Icons.Rounded.Numbers, defaultValue = "4096"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SOCKS_UDP_ASSOCIATE_READ_TIMEOUT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_socks_udp_associate_read_timeout_seconds), icon = Icons.Rounded.LockOpen, defaultValue = "30.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_TERMINAL_STREAM_RETENTION_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_client_terminal_stream_retention_seconds), icon = Icons.Rounded.BookmarkBorder, defaultValue = "45.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CANCELLED_SETUP_RETENTION_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_client_cancelled_setup_retention_seconds), icon = Icons.Rounded.Title, defaultValue = "120.0"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_session_ping),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SESSION_INIT_RETRY_BASE_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_base_seconds), icon = Icons.Rounded.Timer, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SESSION_INIT_RETRY_STEP_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_step_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SESSION_INIT_RETRY_LINEAR_AFTER, title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_linear_after), icon = Icons.Rounded.Numbers, defaultValue = "5"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SESSION_INIT_RETRY_MAX_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_session_init_retry_max_seconds), icon = Icons.Rounded.Speed, defaultValue = "60.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SESSION_INIT_BUSY_RETRY_INTERVAL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_session_init_busy_retry_interval_seconds), icon = Icons.Rounded.Tune, defaultValue = "60.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SESSION_INIT_RACING_COUNT, title = PrefText.Res(R.string.masterdnsvpn_session_init_racing_count), icon = Icons.Rounded.Bolt, defaultValue = "3"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PING_AGGRESSIVE_INTERVAL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_ping_aggressive_interval_seconds), icon = Icons.Rounded.Traffic, defaultValue = "0.1"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PING_LAZY_INTERVAL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_ping_lazy_interval_seconds), icon = Icons.Rounded.BlurOn, defaultValue = "0.75"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PING_COOLDOWN_INTERVAL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_ping_cooldown_interval_seconds), icon = Icons.Rounded.SwapVert, defaultValue = "2.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PING_COLD_INTERVAL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_ping_cold_interval_seconds), icon = Icons.Rounded.SyncAlt, defaultValue = "15.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PING_WARM_THRESHOLD_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_ping_warm_threshold_seconds), icon = Icons.Rounded.CallSplit, defaultValue = "8.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PING_COOL_THRESHOLD_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_ping_cool_threshold_seconds), icon = Icons.Rounded.Hub, defaultValue = "20.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PING_COLD_THRESHOLD_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_ping_cold_threshold_seconds), icon = Icons.Rounded.MyLocation, defaultValue = "30.0"),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.masterdnsvpn_arq),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MAX_PACKETS_PER_BATCH, title = PrefText.Res(R.string.masterdnsvpn_max_packets_per_batch), icon = Icons.Rounded.Layers, defaultValue = "8"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_WINDOW_SIZE, title = PrefText.Res(R.string.masterdnsvpn_arq_window_size), icon = Icons.Rounded.Straighten, defaultValue = "600"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_INITIAL_RTO_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_initial_rto_seconds), icon = Icons.Rounded.Timer, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_MAX_RTO_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_max_rto_seconds), icon = Icons.Rounded.AvTimer, defaultValue = "5.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_CONTROL_INITIAL_RTO_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_control_initial_rto_seconds), icon = Icons.Rounded.Tune, defaultValue = "0.5"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_CONTROL_MAX_RTO_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_control_max_rto_seconds), icon = Icons.Rounded.Speed, defaultValue = "3.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_MAX_CONTROL_RETRIES, title = PrefText.Res(R.string.masterdnsvpn_arq_max_control_retries), icon = Icons.Rounded.Numbers, defaultValue = "400"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_INACTIVITY_TIMEOUT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_inactivity_timeout_seconds), icon = Icons.Rounded.Lock, defaultValue = "1800.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_DATA_PACKET_TTL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_data_packet_ttl_seconds), icon = Icons.Rounded.Bolt, defaultValue = "2400.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_CONTROL_PACKET_TTL_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_control_packet_ttl_seconds), icon = Icons.Rounded.Security, defaultValue = "1200.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_MAX_DATA_RETRIES, title = PrefText.Res(R.string.masterdnsvpn_arq_max_data_retries), icon = Icons.Rounded.VerifiedUser, defaultValue = "1200"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_DATA_NACK_MAX_GAP, title = PrefText.Res(R.string.masterdnsvpn_arq_data_nack_max_gap), icon = Icons.Rounded.CallSplit, defaultValue = "16"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_DATA_NACK_INITIAL_DELAY_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_data_nack_initial_delay_seconds), icon = Icons.Rounded.BlurOn, defaultValue = "0.1"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_DATA_NACK_REPEAT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_data_nack_repeat_seconds), icon = Icons.Rounded.SyncAlt, defaultValue = "1.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_TERMINAL_DRAIN_TIMEOUT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_terminal_drain_timeout_seconds), icon = Icons.Rounded.LockOpen, defaultValue = "120.0"),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ARQ_TERMINAL_ACK_WAIT_TIMEOUT_SECONDS, title = PrefText.Res(R.string.masterdnsvpn_arq_terminal_ack_wait_timeout_seconds), icon = Icons.Rounded.Person, defaultValue = "90.0"),
            ),
        ),
    )

    val ByeDPI: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.action_byedpi),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLI_STRATEGY, title = PrefText.Res(R.string.byedpi_cli_strategy), icon = Icons.Rounded.Code),
            ),
        ),
    )

    val Direct: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Tailscale: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.AUTH_KEY, title = PrefText.Literal("Auth Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONTROL_URL, title = PrefText.Literal("Control URL"), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HOSTNAME, title = PrefText.Literal("Hostname"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.STATE_DIRECTORY, title = PrefText.Literal("State Directory"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.EPHEMERAL, title = PrefText.Literal("Ephemeral Node"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_ephemeral), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ACCEPT_ROUTES, title = PrefText.Literal("Accept Routes"), icon = Icons.Rounded.SyncAlt, summary = PrefText.Res(R.string.pref_sum_accept_routes), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.EXIT_NODE, title = PrefText.Literal("Exit Node"), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.EXIT_NODE_ALLOW_LAN_ACCESS, title = PrefText.Literal("Exit Node Allow LAN"), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_exit_node_lan), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ADVERTISE_ROUTES, title = PrefText.Literal("Advertise Routes"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ADVERTISE_EXIT_NODE, title = PrefText.Literal("Advertise Exit Node"), icon = Icons.Rounded.Public, summary = PrefText.Res(R.string.pref_sum_advertise_exit_node), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ADVERTISE_TAGS, title = PrefText.Literal("Advertise Tags"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LISTEN_PORT, title = PrefText.Literal("Listen Port"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TAILDROP_DIRECTORY, title = PrefText.Literal("Taildrop Directory"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SSH_SERVER, title = PrefText.Literal("SSH Server"), icon = Icons.Rounded.Code, summary = PrefText.Res(R.string.pref_sum_ssh_server), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RELAY_SERVER_PORT, title = PrefText.Literal("Relay Server Port"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RELAY_SERVER_STATIC_ENDPOINTS, title = PrefText.Literal("Relay Static Endpoints"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ON_DEMAND, title = PrefText.Literal("On Demand"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_endpoint_on_demand), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val Tailcat: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PRIVATE_KEY, title = PrefText.Res(R.string.ssh_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PUBLIC_KEY, title = PrefText.Literal("Server Public Key"), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_DISCO_KEY, title = PrefText.Literal("Server Disco Key"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PRE_SHARED_KEY, title = PrefText.Res(R.string.wireguard_psk), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DERP_MAP_URL, title = PrefText.Literal("DERP Map URL"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DERP_REGION, title = PrefText.Literal("DERP Region"), icon = Icons.Rounded.MyLocation, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DERP_SERVERS, title = PrefText.Literal("DERP Servers"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val MASQUE: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "443", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USERNAME, title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PATH, title = PrefText.Literal("Path"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HTTP_VERSION, title = PrefText.Literal("HTTP Version"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "3", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_http_version)),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_VERSION_FALLBACK, title = PrefText.Literal("Disable Version Fallback"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_disable_version_fallback), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU, title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1280", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HEADERS, title = PrefText.Res(R.string.extra_headers), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ENABLE_TLS, title = PrefText.Literal("TLS"), icon = Icons.Rounded.WorkspacePremium, summary = PrefText.Res(R.string.pref_sum_enable_tls), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.DISABLE_SNI, title = PrefText.Res(R.string.tuic_disable_sni), icon = Icons.Rounded.VisibilityOff, summary = PrefText.Res(R.string.pref_sum_disable_sni), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERT, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERT_PUBLIC_KEY_SHA256, title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.VERIFY_PEER_CERT_BY_NAME, title = PrefText.Res(R.string.verify_peer_cert_by_name), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_SHA256, title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.ACTION_FETCH_CERT_SHA256, title = PrefText.Res(R.string.fetch_cert_sha256), icon = Icons.Rounded.Download, summary = PrefText.Res(R.string.fetch_cert_sha256_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UTLS_FINGERPRINT, title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ENABLE_ECH, title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_CONFIG, title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_QUERY_SERVER_NAME, title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_FRAGMENT, title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_FRAGMENT_FALLBACK_DELAY, title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_RECORD_FRAGMENT, title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF, title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF_METHOD, title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("Endpoint Options"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_MAPPING, title = PrefText.Literal("UDP NAT Mapping"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_FILTERING, title = PrefText.Literal("UDP NAT Filtering"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.UDP_NAT_MAX, title = PrefText.Literal("UDP NAT Max"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ON_DEMAND, title = PrefText.Literal("On Demand"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_endpoint_on_demand), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REQUEST_HOST, title = PrefText.Res(R.string.masque_request_host), icon = Icons.Rounded.Language, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REMOTE_DNS_PROFILE, title = PrefText.Res(R.string.remote_dns), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_ADDRESS, title = PrefText.Res(R.string.wireguard_local_address), icon = Icons.Rounded.Lan, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.WARP_PRIVATE_KEY, title = PrefText.Res(R.string.masque_warp_private_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.WARP_PUBLIC_KEY, title = PrefText.Res(R.string.masque_warp_public_key), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.FINAL_MASK, title = PrefText.Res(R.string.final_mask), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val OpenVPN: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "1194", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NETWORK, title = PrefText.Literal("Network"), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "udp", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_network)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USERNAME, title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CIPHER, title = PrefText.Literal("Cipher"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DATA_CIPHERS, title = PrefText.Literal("Data Ciphers"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.AUTH, title = PrefText.Literal("Auth Digest"), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.COMPRESSION, title = PrefText.Literal("Compression"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.REDIRECT_GATEWAY, title = PrefText.Literal("Redirect Gateway"), icon = Icons.Rounded.Public, summary = PrefText.Res(R.string.pref_sum_redirect_gateway), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU, title = PrefText.Res(R.string.mtu), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1500", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_NAME, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_NAME_TYPE, title = PrefText.Literal("Server Name Type"), icon = Icons.Rounded.ShortText, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_server_name_type)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REMOTE_CERTIFICATE_KU, title = PrefText.Literal("Remote Certificate Key Usage"), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REMOTE_CERTIFICATE_EKU, title = PrefText.Literal("Remote Certificate Extended Key Usage"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE, title = PrefText.Literal("CA Certificate"), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERTIFICATE, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PEER_FINGERPRINT, title = PrefText.Literal("Peer Fingerprint"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONTROL_WRAP_TYPE, title = PrefText.Literal("Control Wrap"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_control_wrap)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONTROL_WRAP_KEY, title = PrefText.Literal("Control Wrap Key"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONTROL_WRAP_DIRECTION, title = PrefText.Literal("Control Wrap Direction"), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openvpn_control_wrap_direction)),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("Endpoint Options"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_MAPPING, title = PrefText.Literal("UDP NAT Mapping"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_FILTERING, title = PrefText.Literal("UDP NAT Filtering"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.UDP_NAT_MAX, title = PrefText.Literal("UDP NAT Max"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ON_DEMAND, title = PrefText.Literal("On Demand"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_endpoint_on_demand), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val OpenConnect: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER, title = PrefText.Literal("Server URL / Host"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.FLAVOR, title = PrefText.Literal("Protocol Flavor"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_openconnect_flavor)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USERNAME, title = PrefText.Res(R.string.username_opt), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password_opt), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.AUTH_GROUP, title = PrefText.Literal("Auth Group"), icon = Icons.Rounded.BookmarkBorder, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.REPORTED_OS, title = PrefText.Literal("Reported OS"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USER_AGENT, title = PrefText.Literal("User Agent"), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.LOCAL_HOSTNAME, title = PrefText.Literal("Local Hostname"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ALLOW_INSECURE_CRYPTO, title = PrefText.Literal("Allow Insecure Crypto"), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure_crypto), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SERVER_NAME, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_PEER_FINGERPRINT, title = PrefText.Literal("TLS Peer Fingerprint"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_AUTHORITY, title = PrefText.Literal("CA Certificate"), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERTIFICATE, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY_PASSWORD, title = PrefText.Literal("Client Key Password"), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MCA_CERTIFICATE, title = PrefText.Literal("MCA Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MCA_KEY, title = PrefText.Literal("MCA Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MCA_KEY_PASSWORD, title = PrefText.Literal("MCA Key Password"), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("Session, Token & Host Check"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.COOKIE, title = PrefText.Literal("Session Cookie"), icon = Icons.Rounded.VpnKey, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_VERSION, title = PrefText.Literal("Client Version"), icon = Icons.Rounded.Info, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.TOKEN_MODE, title = PrefText.Literal("Token Mode"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = R.array.openconnect_token_mode_entries, entryValuesRes = R.array.openconnect_token_mode_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TOKEN_SECRET, title = PrefText.Literal("Token Secret"), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TOKEN_PIN, title = PrefText.Literal("Token PIN"), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TOKEN_DEVICE_ID, title = PrefText.Literal("Token Device ID"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MOBILE_PLATFORM_VERSION, title = PrefText.Literal("Mobile Platform Version"), icon = Icons.Rounded.PhoneAndroid, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MOBILE_DEVICE_TYPE, title = PrefText.Literal("Mobile Device Type"), icon = Icons.Rounded.PhoneAndroid, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MOBILE_DEVICE_UNIQUE_ID, title = PrefText.Literal("Mobile Unique ID"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CSD_WRAPPER_PATH, title = PrefText.Literal("CSD Wrapper Path"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HIP_WRAPPER_PATH, title = PrefText.Literal("HIP Wrapper Path"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TNCC_WRAPPER_PATH, title = PrefText.Literal("TNCC Wrapper Path"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.FORTINET_HOST_CHECK, title = PrefText.Literal("Fortinet Host Check"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("Transport & Endpoint Tuning"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.NO_UDP, title = PrefText.Literal("Disable UDP (DTLS)"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DTLS_LOCAL_PORT, title = PrefText.Literal("DTLS Local Port"), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.COMPRESSION_DISABLED, title = PrefText.Literal("Disable Compression"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.COMPRESSION_MODE, title = PrefText.Literal("Compression Mode"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.openconnect_compression_mode_entries, entryValuesRes = R.array.openconnect_compression_mode_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.IPV6_DISABLED, title = PrefText.Literal("Disable IPv6"), icon = Icons.Rounded.Language, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.HTTP_KEEP_ALIVE_DISABLED, title = PrefText.Literal("Disable HTTP Keep-Alive"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.XML_POST_DISABLED, title = PrefText.Literal("Disable XML POST"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.EXTERNAL_AUTH_DISABLED, title = PrefText.Literal("Disable External Auth"), icon = Icons.Rounded.Lock, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.PASSWORD_AUTHENTICATION_DISABLED, title = PrefText.Literal("Disable Password Auth"), icon = Icons.Rounded.Lock, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TCP_KEEP_ALIVE_ENABLED, title = PrefText.Literal("Enable TCP Keep-Alive"), icon = Icons.Rounded.SyncAlt, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.PFS, title = PrefText.Literal("Require PFS"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MTU, title = PrefText.Literal("MTU"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.BASE_MTU, title = PrefText.Literal("Base MTU"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.DPD_INTERVAL, title = PrefText.Literal("DPD Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.RECONNECT_TIMEOUT, title = PrefText.Literal("Reconnect Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TROJAN_INTERVAL, title = PrefText.Literal("CSD/Trojan Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.QUEUE_LENGTH, title = PrefText.Literal("Queue Length"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.UDP_TIMEOUT, title = PrefText.Literal("UDP Timeout"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_MAPPING, title = PrefText.Literal("UDP NAT Mapping"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UDP_FILTERING, title = PrefText.Literal("UDP NAT Filtering"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = R.array.udp_nat_behavior_entries, entryValuesRes = R.array.udp_nat_behavior_values, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.UDP_NAT_MAX, title = PrefText.Literal("UDP NAT Max"), icon = Icons.Rounded.Numbers, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ON_DEMAND, title = PrefText.Literal("On Demand"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_endpoint_on_demand), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val TrustTunnel: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "443", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USERNAME, title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.HEALTH_CHECK, title = PrefText.Literal("Health Check"), icon = Icons.Rounded.Speed, summary = PrefText.Res(R.string.pref_sum_health_check), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.QUIC, title = PrefText.Literal("QUIC (HTTP/3)"), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_quic), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.QUIC_CONGESTION_CONTROL, title = PrefText.Literal("QUIC Congestion Control"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "bbr", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_trusttunnel_quic_cc)),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.security_settings),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_NAME, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ALLOW_INSECURE, title = PrefText.Res(R.string.allow_insecure), icon = Icons.Rounded.LockOpen, summary = PrefText.Res(R.string.pref_sum_allow_insecure), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATE_SHA256, title = PrefText.Literal("Certificate SHA-256 Pin"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.ACTION, key = Key.ACTION_FETCH_CERT_SHA256, title = PrefText.Res(R.string.fetch_cert_sha256), icon = Icons.Rounded.Download, summary = PrefText.Res(R.string.fetch_cert_sha256_summary), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERT_PUBLIC_KEY_SHA256, title = PrefText.Literal("Public Key SHA-256 Pin"), icon = Icons.Rounded.PushPin, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.UTLS_FINGERPRINT, title = PrefText.Res(R.string.utls_fingerprint), icon = Icons.Rounded.VerifiedUser, summary = null, defaultValue = "", entriesRes = R.array.utls_fingerprint_entry, entryValuesRes = R.array.utls_fingerprint_entry, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF, title = PrefText.Literal("TLS Spoof"), icon = Icons.Rounded.Shield, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_tls_spoof)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_SPOOF_METHOD, title = PrefText.Literal("TLS Spoof Method"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_FRAGMENT, title = PrefText.Literal("TLS Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.TLS_FRAGMENT_FALLBACK_DELAY, title = PrefText.Literal("TLS Fragment Fallback Delay"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.TLS_RECORD_FRAGMENT, title = PrefText.Literal("TLS Record Fragment"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_tls_record_fragment), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("ECH"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ECH, title = PrefText.Literal("Enable ECH"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_enable_ech), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_CONFIG, title = PrefText.Res(R.string.ech_config), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ECH_QUERY_SERVER_NAME, title = PrefText.Literal("ECH Query Server Name"), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Literal("Mutual TLS"),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_CERT, title = PrefText.Literal("Client Certificate"), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CLIENT_KEY, title = PrefText.Literal("Client Private Key"), icon = Icons.Rounded.Key, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val ShadowQUIC: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.proxy_cat),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.SUB_PROTOCOL, title = PrefText.Res(R.string.protocol), icon = Icons.Rounded.Layers, summary = null, defaultValue = "0", entriesRes = R.array.shadowquic_sub_protocol_entry, entryValuesRes = R.array.shadowquic_sub_protocol_value, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "443", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.USERNAME, title = PrefText.Res(R.string.username), icon = Icons.Rounded.Person, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PASSWORD, title = PrefText.Res(R.string.password), icon = Icons.Rounded.Password, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SNI, title = PrefText.Res(R.string.sni), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ALPN, title = PrefText.Res(R.string.alpn), icon = Icons.Rounded.Layers, summary = null, defaultValue = "h3", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.INITIAL_MTU, title = PrefText.Literal("Initial MTU"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1300", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MINIMUM_MTU, title = PrefText.Literal("Minimum MTU"), icon = Icons.Rounded.Straighten, summary = null, defaultValue = "1290", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONGESTION_CONTROL, title = PrefText.Literal("Congestion Control"), icon = Icons.Rounded.Traffic, summary = null, defaultValue = "bbr", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_shadowquic_cc)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.KEEP_ALIVE_INTERVAL, title = PrefText.Literal("Keep-Alive Interval (ms)"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.ZERO_RTT, title = PrefText.Res(R.string.tuic_reduce_rtt), icon = Icons.Rounded.Bolt, summary = PrefText.Res(R.string.pref_sum_reduce_rtt), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.UDP_OVER_STREAM, title = PrefText.Literal("UDP over Stream"), icon = Icons.Rounded.SwapVert, summary = PrefText.Res(R.string.pref_sum_udp_over_stream), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.GSO, title = PrefText.Literal("UDP GSO"), icon = Icons.Rounded.Speed, summary = PrefText.Res(R.string.pref_sum_gso), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.MTU_DISCOVERY, title = PrefText.Literal("MTU Discovery"), icon = Icons.Rounded.Tune, summary = PrefText.Res(R.string.pref_sum_mtu_discovery), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.BLACKHOLE_DETECTION, title = PrefText.Literal("Blackhole Detection"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_blackhole_detection), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_HOP_INTERVAL, title = PrefText.Literal("Port Hopping Interval"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.HOP_INTERVAL_JITTER, title = PrefText.Literal("Port Hopping Jitter"), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.EXTRA_PATHS, title = PrefText.Literal("Extra Paths"), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_sunnyquic_extra_paths)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.MAX_PATHS, title = PrefText.Literal("Max Paths"), icon = Icons.Rounded.Stream, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_sunnyquic_max_paths)),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CERTIFICATES, title = PrefText.Res(R.string.certificates), icon = Icons.Rounded.WorkspacePremium, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val CustomPlugin: List<PrefSectionSpec> = listOf(
        PrefSectionSpec(
            key = null,
            title = null,
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.NAME, title = PrefText.Res(R.string.profile_name), icon = Icons.Rounded.Badge, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.LIST, key = Key.PLUGIN_ID, title = PrefText.Literal("Plugin ID"), icon = Icons.Rounded.Layers, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.custom_plugin_approved_ids_empty)),
                PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.SUPPORT_PROTECT, title = PrefText.Literal("Support Protect Socket"), icon = Icons.Rounded.Shield, summary = PrefText.Res(R.string.pref_sum_custom_plugin_protect), defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.custom_plugin_launch_config),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.COMMAND_ARGS, title = PrefText.Literal("Command Arguments"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_custom_plugin_args), showPluginPlaceholders = true),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.CONFIG_FILE_NAME, title = PrefText.Literal("Config File Name"), icon = Icons.Rounded.ListAlt, summary = null, defaultValue = "config.json", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.CONFIG, key = Key.CONFIG, title = PrefText.Literal("Config Content"), icon = Icons.Rounded.Code, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, showPluginPlaceholders = true),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.ENVIRONMENT, title = PrefText.Literal("Environment Variables"), icon = Icons.Rounded.Tune, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.pref_hint_custom_plugin_env), showPluginPlaceholders = true),
            ),
        ),
        PrefSectionSpec(
            key = null,
            title = PrefText.Res(R.string.custom_plugin_server_mapping),
            items = listOf(
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_ADDRESS, title = PrefText.Res(R.string.server_address), icon = Icons.Rounded.Dns, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null),
                PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.SERVER_PORT, title = PrefText.Res(R.string.server_port), icon = Icons.Rounded.SettingsInputComponent, summary = null, defaultValue = "0", entriesRes = null, entryValuesRes = null, dependency = null),
            ),
        ),
    )

    val CommonDialer: PrefSectionSpec = PrefSectionSpec(
        key = null,
        title = PrefText.Literal("Dialer & Keep-Alive"),
        items = listOf(
            PrefFieldSpec(type = PrefFieldType.LIST, key = Key.PROFILE_DOMAIN_STRATEGY, title = PrefText.Res(R.string.domain_strategy_for_server), icon = Icons.Rounded.Public, summary = null, defaultValue = "", entriesRes = R.array.domain_strategy_direct_entries, entryValuesRes = R.array.domain_strategy_direct_values, dependency = null),
            PrefFieldSpec(type = PrefFieldType.SWITCH, key = Key.PROFILE_DISABLE_TCP_KEEP_ALIVE, title = PrefText.Res(R.string.disable_tcp_keep_alive), icon = Icons.Rounded.Speed, summary = PrefText.Res(R.string.disable_tcp_keep_alive_summary), defaultValue = "false", entriesRes = null, entryValuesRes = null, dependency = null),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_TCP_KEEP_ALIVE_IDLE, title = PrefText.Res(R.string.tcp_keep_alive_idle), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.tcp_keep_alive_help)),
            PrefFieldSpec(type = PrefFieldType.EDIT_TEXT, key = Key.PROFILE_TCP_KEEP_ALIVE_INTERVAL, title = PrefText.Res(R.string.tcp_keep_alive_interval), icon = Icons.Rounded.Timer, summary = null, defaultValue = "", entriesRes = null, entryValuesRes = null, dependency = null, dialogMessage = PrefText.Res(R.string.tcp_keep_alive_help)),
        ),
    )
}
