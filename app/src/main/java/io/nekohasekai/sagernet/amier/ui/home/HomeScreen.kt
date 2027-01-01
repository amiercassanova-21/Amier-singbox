package io.nekohasekai.sagernet.amier.ui.home

import androidx.compose.material.icons.rounded.Speed
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.format.formatRate
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.raised
import io.nekohasekai.sagernet.amier.ui.theme.raisedClick
import io.nekohasekai.sagernet.amier.usage.QuotaLevel
import io.nekohasekai.sagernet.amier.usage.quotaLevel
import io.nekohasekai.sagernet.amier.usage.quotaPercent
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset

/** Data Beranda. `rateHistory` = pasangan (unduh, unggah) byte/detik, terlama dulu. */
data class HomeUiState(
    val connected: Boolean,
    val todayBytes: Long,
    val monthBytes: Long,
    val rxRate: Long,
    val txRate: Long,
    val rateHistory: List<Pair<Long, Long>>,
    val modeLabel: String,
    val exitIp: String?,
    val ipDetecting: Boolean = false,
    val dnsLabel: String,
    val profileLabel: String,
    /** Batas kuota (byte, 0 = tanpa batas); `todayBytes`/`monthBytes` sudah setelah reset. */
    val dailyLimit: Long = 0L,
    val monthlyLimit: Long = 0L,
    /** Label kolom kanan; null = "Bulan ini". */
    val periodLabel: String? = null,
    /** Teks kaki kartu (mis. tanggal reset berikutnya); null = catatan bawaan. */
    val quotaFooter: String? = null,
    /** Jeda di WiFi: internet langsung, jadi kecepatan & kuota tidak dihitung. */
    val wifiPaused: Boolean = false,
    /** WiFi ini memblokir DNS pilihan; DNS WiFi yang dipakai. */
    val dnsBlocked: Boolean = false,
    /** Server "DNS Pribadi" Android yang melewati DNS pilihan; null = tidak ada. */
    val privateDns: String? = null,
)

@Composable
fun HomeScreen(
    state: HomeUiState,
    onCellular: () -> Unit,
    onOpenKokpit: () -> Unit,
    onOpenQuota: () -> Unit = {},
    onModeClick: () -> Unit = {},
    onIpClick: () -> Unit = {},
    onDnsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onPrivateDnsClick: () -> Unit = {},
) {
    val palette = LocalAmierPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Header()
        if (state.connected && state.privateDns != null) {
            Notice(stringResource(R.string.amier_private_dns_title), stringResource(R.string.amier_private_dns_desc, state.privateDns), onPrivateDnsClick)
        }
        if (state.connected && state.dnsBlocked) {
            Notice(stringResource(R.string.amier_dns_blocked_title), stringResource(R.string.amier_dns_blocked_desc))
        }
        UsageCard(state, onOpenQuota)
        SpeedCard(state)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoTile(stringResource(R.string.amier_select_mode), state.modeLabel, Modifier.weight(1f), onModeClick)
            InfoTile(
                stringResource(R.string.amier_exit_ip),
                if (state.connected) state.exitIp ?: (if (state.ipDetecting) "…" else "—") else "—",
                Modifier.weight(1f),
                onIpClick.takeIf { state.connected },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoTile(stringResource(R.string.amier_dns), state.dnsLabel, Modifier.weight(1f), onDnsClick)
            InfoTile(stringResource(R.string.amier_profile), state.profileLabel, Modifier.weight(1f), onProfileClick)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Shortcut(
                Icons.Rounded.Speed,
                stringResource(R.string.amier_kokpit),
                stringResource(R.string.amier_kokpit_desc),
                Modifier.weight(1f),
                onOpenKokpit,
            )
            Shortcut(
                Icons.Rounded.SignalCellularAlt,
                stringResource(R.string.cellular_network_title),
                stringResource(R.string.amier_cellular_desc),
                Modifier.weight(1f),
                onCellular,
            )
        }
    }
}

@Composable
private fun Header() {
    val palette = LocalAmierPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.amier_logo),
            contentDescription = null,
            modifier = Modifier.size(34.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.amier_brand),
            color = palette.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun Card(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.raisedClick(onClick = onClick) else Modifier.raised())
            .padding(16.dp),
    ) { content() }
}

@Composable
private fun Notice(title: String, text: String, onClick: (() -> Unit)? = null) {
    val palette = LocalAmierPalette.current
    Card(onClick) {
        Row {
            Icon(Icons.Rounded.WarningAmber, null, tint = palette.warning, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(text, color = palette.muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun UsageCard(state: HomeUiState, onOpen: () -> Unit) {
    val palette = LocalAmierPalette.current
    Card(onOpen) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.amier_data_usage),
                    color = palette.muted,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(state.connected)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.amier_today), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                    val (num, unit) = formatAmount(state.todayBytes)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(num, color = palette.text, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            unit,
                            color = palette.muted,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(state.periodLabel ?: stringResource(R.string.amier_this_month), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = palette.muted,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    val (num, unit) = formatAmount(state.monthBytes)
                    Text(
                        "$num $unit",
                        color = palette.text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            if (state.dailyLimit > 0L) {
                QuotaBar(stringResource(R.string.amier_quota_daily_bar), state.todayBytes, state.dailyLimit)
            }
            if (state.monthlyLimit > 0L) {
                QuotaBar(stringResource(R.string.amier_quota_monthly_bar), state.monthBytes, state.monthlyLimit)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                state.quotaFooter ?: stringResource(R.string.amier_usage_note),
                color = palette.muted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun QuotaBar(label: String, used: Long, limit: Long) {
    val palette = LocalAmierPalette.current
    val color = when (quotaLevel(used, limit)) {
        QuotaLevel.FULL -> palette.danger
        QuotaLevel.WARN -> palette.warning
        else -> palette.accent
    }
    val (u, uu) = formatAmount(used)
    val (l, lu) = formatAmount(limit)
    val pct = quotaPercent(used, limit)
    Spacer(Modifier.height(10.dp))
    Row {
        Text(label, color = palette.muted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
        Text(
            "$u $uu / $l $lu · $pct%",
            color = if (pct >= 80) color else palette.muted,
            style = MaterialTheme.typography.labelSmall,
        )
    }
    Spacer(Modifier.height(4.dp))
    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(palette.border)) {
        Box(
            Modifier
                .fillMaxWidth((used.toFloat() / limit).coerceIn(0f, 1f))
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(color),
        )
    }
}

@Composable
private fun StatusBadge(connected: Boolean) {
    val palette = LocalAmierPalette.current
    val color = if (connected) palette.success else palette.muted
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(
            stringResource(if (connected) R.string.amier_state_connected else R.string.amier_inactive),
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun SpeedCard(state: HomeUiState) {
    val palette = LocalAmierPalette.current
    Card {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.amier_speed),
                    color = palette.muted,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                if (state.connected && !state.wifiPaused) {
                    RateLabel("↓ " + formatRate(state.rxRate), palette.chartDown)
                    Spacer(Modifier.width(10.dp))
                    RateLabel("↑ " + formatRate(state.txRate), palette.chartUp)
                }
            }
            Spacer(Modifier.height(10.dp))
            if (state.connected && !state.wifiPaused) {
                SpeedChart(state.rateHistory, palette.chartDown, palette.chartUp)
            } else {
                Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(if (state.connected) R.string.amier_speed_paused else R.string.amier_speed_idle),
                        color = palette.muted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun RateLabel(text: String, dot: Color) {
    val palette = LocalAmierPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(5.dp))
        Text(text, color = palette.text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

/** Dua gelombang halus (unduh & unggah) dengan isian tipis, skala bersama; titik terbaru di kanan. */
@Composable
private fun SpeedChart(history: List<Pair<Long, Long>>, down: Color, up: Color) {
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        if (history.size < 2) return@Canvas
        val downRates = smoothRates(history.map { it.first })
        val upRates = smoothRates(history.map { it.second })
        val top = chartTop(maxOf(downRates.max(), upRates.max()))
        val stepX = size.width / (SPEED_POINTS - 1)
        val line = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val base = size.height - 1.dp.toPx()
        fun wave(rates: List<Float>, color: Color) {
            val y = rates.map { base - it / top * base }
            val slope = monotoneSlopes(y)
            val startX = size.width - (y.size - 1) * stepX
            val path = Path().apply {
                moveTo(startX, y[0])
                for (i in 0 until y.size - 1) {
                    val x = startX + i * stepX
                    cubicTo(x + stepX / 3f, y[i] + slope[i] / 3f, x + stepX * 2f / 3f, y[i + 1] - slope[i + 1] / 3f, x + stepX, y[i + 1])
                }
            }
            val area = Path().apply {
                addPath(path)
                lineTo(size.width, base)
                lineTo(startX, base)
                close()
            }
            drawPath(area, color.copy(alpha = 0.16f))
            drawPath(path, color, style = line)
        }
        wave(upRates, up)
        wave(downRates, down)
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val palette = LocalAmierPalette.current
    Column(
        modifier = modifier
            .then(if (onClick != null) Modifier.raisedClick(onClick = onClick) else Modifier.raised())
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = palette.muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
            // Panah kecil: tanda kartu ini bisa diketuk.
            if (onClick != null) {
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.muted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            color = palette.text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Shortcut(
    icon: ImageVector,
    title: String,
    desc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    Column(
        modifier = modifier
            .raisedClick(onClick = onClick)
            .padding(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            title,
            color = palette.text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(desc, color = palette.muted, style = MaterialTheme.typography.labelSmall, maxLines = 2, minLines = 2)
    }
}
