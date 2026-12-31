package io.nekohasekai.sagernet.amier.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.ui.components.dialogs.AppModalBottomSheet

/** Info IP keluar: IP besar, jalur HP → [account] → internet, lalu lokasi. [account] null = langsung (Jeda di WiFi). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IpInfoSheet(
    info: IpInfo?,
    detecting: Boolean,
    viaWifi: Boolean,
    account: String?,
    pingMs: Int?,
    onCopy: (String) -> Unit,
    onRecheck: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    val country = info?.country(LocalConfiguration.current.locales[0]).orEmpty()
    AppModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!info?.flag.isNullOrEmpty()) {
                    Text(info!!.flag, fontSize = 34.sp)
                    Spacer(Modifier.width(14.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        info?.ip ?: stringResource(if (detecting) R.string.amier_ip_checking else R.string.amier_ip_unknown),
                        color = palette.text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (info != null) {
                        Text(
                            listOf(country, if (':' in info.ip) "IPv6" else "IPv4").filter { it.isNotEmpty() }.joinToString(" · "),
                            color = palette.muted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.card)
                    .padding(16.dp),
            ) {
                PathStep(
                    palette.muted,
                    stringResource(R.string.amier_ip_your_phone),
                    stringResource(if (viaWifi) R.string.amier_ip_wifi else R.string.amier_ip_cellular),
                )
                PathStep(
                    palette.accent,
                    account ?: stringResource(R.string.amier_ip_direct),
                    if (account == null) {
                        stringResource(R.string.amier_ip_direct_desc)
                    } else {
                        listOfNotNull(stringResource(R.string.amier_ip_via_vpn), pingMs?.let { "$it ms" }).joinToString(" · ")
                    },
                )
                val seenAt = info?.city?.ifEmpty { country }.orEmpty()
                PathStep(
                    palette.pingGood,
                    if (seenAt.isEmpty()) stringResource(R.string.amier_ip_internet) else stringResource(R.string.amier_ip_seen_at, seenAt),
                    info?.network.orEmpty().ifEmpty { "—" },
                    last = true,
                )
            }
            if (info != null) {
                if (info.place.isNotEmpty()) InfoRow(stringResource(R.string.amier_ip_place), info.place)
                info.localTime()?.let { InfoRow(stringResource(R.string.amier_ip_local_time), it) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { info?.let { onCopy(it.ip) } }, enabled = info != null, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.amier_ip_copy), maxLines = 1)
                }
                Button(onClick = onRecheck, enabled = !detecting, modifier = Modifier.weight(1f)) {
                    Text(stringResource(if (detecting) R.string.amier_ip_checking else R.string.amier_ip_recheck), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PathStep(dot: Color, title: String, subtitle: String, last: Boolean = false) {
    val palette = LocalAmierPalette.current
    Row {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 5.dp)) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
            if (!last) Box(Modifier.padding(top = 4.dp).size(width = 2.dp, height = 30.dp).background(palette.border))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = palette.muted, style = MaterialTheme.typography.bodySmall)
            if (!last) Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = LocalAmierPalette.current
    Row {
        Text(label, color = palette.muted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.width(16.dp))
        Text(value, color = palette.text, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}
