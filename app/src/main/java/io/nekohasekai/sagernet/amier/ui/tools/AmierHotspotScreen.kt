package io.nekohasekai.sagernet.amier.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.hotspot.AmierHotspot
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.root.RootManager
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset

/** Layar Bagikan via Hotspot: sakelar, port, alamat hotspot, panduan isian untuk HP lain. */
@Composable
fun AmierHotspotScreen(onShowMessage: (String) -> Unit) {
    val palette = LocalAmierPalette.current
    var enabled by remember { mutableStateOf(DataStore.amierHotspotEnabled) }
    var socksPort by remember { mutableStateOf(AmierHotspot.socksPort()) }
    var httpPort by remember { mutableStateOf(AmierHotspot.httpPort()) }
    var address by remember { mutableStateOf(AmierHotspot.detectAddress()) }
    // Alamat hotspot diperbarui otomatis selama layar terbuka (mis. hotspot baru dinyalakan).
    LaunchedEffect(Unit) {
        while (true) {
            delay(3_000)
            address = withContext(Dispatchers.IO) { AmierHotspot.detectAddress() }
        }
    }
    var editPort by remember { mutableStateOf<Boolean?>(null) } // true = SOCKS5, false = HTTP
    var rootShare by remember { mutableStateOf(DataStore.rootLanSharing) }
    val scope = rememberCoroutineScope()
    val rootRequired = stringResource(R.string.toast_root_required)
    val copied = stringResource(R.string.amier_copied)
    val reloadMsg = stringResource(R.string.amier_applied_reload)

    /** Konfigurasi baru butuh sambung ulang penuh (bukan sekadar ganti akun di grup selector). */
    fun applyChange() {
        if (!DataStore.serviceState.canStop) return
        onShowMessage(reloadMsg)
        runOnDefaultDispatcher {
            SagerNet.stopService()
            for (i in 0 until 50) {
                if (DataStore.serviceState == BaseService.State.Stopped) break
                delay(100)
            }
            SagerNet.startService()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
    ) {
        Text(stringResource(R.string.amier_hotspot_title), color = palette.text, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.amier_hotspot_intro), color = palette.muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(16.dp))

        Card {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        enabled = !enabled
                        DataStore.amierHotspotEnabled = enabled
                        applyChange()
                    }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.amier_hotspot_switch), color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.amier_hotspot_switch_desc), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                }
                Switch(checked = enabled, onCheckedChange = {
                    enabled = it
                    DataStore.amierHotspotEnabled = it
                    applyChange()
                })
            }
        }

        Label(stringResource(R.string.amier_hotspot_ports))
        Card {
            ValueRow(stringResource(R.string.amier_hotspot_socks_port), socksPort.toString()) { editPort = true }
            HorizontalDivider(color = palette.border)
            ValueRow(stringResource(R.string.amier_hotspot_http_port), httpPort.toString()) { editPort = false }
        }

        Label(stringResource(R.string.amier_hotspot_address))
        Card {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    address ?: stringResource(R.string.amier_hotspot_no_address),
                    color = if (address != null) palette.text else palette.warning,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = if (address != null) FontFamily.Monospace else null,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.amier_refresh),
                    color = palette.accent,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clickable { address = AmierHotspot.detectAddress() }.padding(4.dp),
                )
            }
        }

        address?.let { ip ->
            Label(stringResource(R.string.amier_hotspot_guide))
            Card {
                AmierHotspot.guide(ip, socksPort, httpPort).forEachIndexed { i, line ->
                    if (i > 0) HorizontalDivider(color = palette.border)
                    Text(
                        line,
                        color = palette.accent,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                SagerNet.trySetPrimaryClip(line.substringAfter(": "))
                                onShowMessage(copied)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.amier_hotspot_steps), color = palette.muted, style = MaterialTheme.typography.bodySmall)

        // Mode root (fitur MeowBox `rootLanSharing`): semua perangkat di hotspot otomatis lewat VPN.
        Label(stringResource(R.string.amier_hotspot_root_section))
        Card {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.title_root_lan_sharing), color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.amier_hotspot_root_desc), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                }
                Switch(checked = rootShare, onCheckedChange = { on ->
                    if (!on) {
                        rootShare = false
                        DataStore.rootLanSharing = false
                        applyChange()
                    } else {
                        scope.launch {
                            if (RootManager.refresh()) {
                                rootShare = true
                                DataStore.rootLanSharing = true
                                applyChange()
                            } else {
                                onShowMessage(rootRequired)
                            }
                        }
                    }
                })
            }
        }
    }

    editPort?.let { socks ->
        var text by remember(socks) { mutableStateOf((if (socks) socksPort else httpPort).toString()) }
        var error by remember(socks) { mutableStateOf(false) }
        AppDialog(
            title = stringResource(if (socks) R.string.amier_hotspot_socks_port else R.string.amier_hotspot_http_port),
            onDismiss = { editPort = null },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        error = false
                    },
                    singleLine = true,
                    isError = error,
                    supportingText = { if (error) Text(stringResource(R.string.amier_hotspot_port_invalid)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(R.string.amier_save)) {
                    val port = text.trim().toIntOrNull()?.takeIf { AmierHotspot.isPortAllowed(it) }
                    if (port == null) {
                        error = true
                    } else {
                        if (socks) {
                            socksPort = port
                            DataStore.amierHotspotSocksPort = port
                        } else {
                            httpPort = port
                            DataStore.amierHotspotHttpPort = port
                        }
                        editPort = null
                        if (enabled) applyChange()
                    }
                }
            },
            dismissButton = { DialogCancelButton(label = stringResource(android.R.string.cancel)) { editPort = null } },
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        color = LocalAmierPalette.current.muted,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp),
    )
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LocalAmierPalette.current.card),
    ) { content() }
}

@Composable
private fun ValueRow(title: String, value: String, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text("$value ›", color = palette.accent, style = MaterialTheme.typography.titleSmall)
    }
}
