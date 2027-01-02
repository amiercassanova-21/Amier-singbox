package io.nekohasekai.sagernet.amier.ui.quota

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.raised
import io.nekohasekai.sagernet.amier.usage.DayUsage
import io.nekohasekai.sagernet.amier.usage.activeDays
import io.nekohasekai.sagernet.amier.usage.barAt
import io.nekohasekai.sagernet.amier.usage.rememberUsageTick
import io.nekohasekai.sagernet.amier.usage.usageSeries
import io.nekohasekai.sagernet.database.SagerDatabase
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

private fun amount(bytes: Long) = formatAmount(bytes).let { "${it.first} ${it.second}" }

/** Tanggal hari ini; berganti sendiri lewat tengah malam selama layar terbuka. */
@Composable
private fun rememberToday(): LocalDate {
    val zone = ZoneId.systemDefault()
    var today by remember { mutableStateOf(LocalDate.now(zone)) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(Unit) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val now = LocalDateTime.now(zone)
                today = now.toLocalDate()
                delay(Duration.between(now, today.plusDays(1).atStartOfDay()).toMillis() + 1_000)
            }
        }
    }
    return today
}

/** Grafik batang pemakaian data 7 / 30 hari terakhir. Ketuk atau geser untuk melihat kuota satu hari. */
@Composable
fun UsageHistoryCard() {
    val palette = LocalAmierPalette.current
    var days by remember { mutableIntStateOf(7) }
    val today = rememberToday()
    // null = hari ini (ikut berganti lewat tengah malam).
    var picked by remember { mutableStateOf<LocalDate?>(null) }
    val start = today.minusDays(29).toString()
    val usageTick = rememberUsageTick()
    val rows by remember(start, usageTick) { SagerDatabase.dailyUsageDao.observeRange(start) }.collectAsState(initial = emptyList())
    val series = usageSeries(rows, today, days)
    val total = series.sumOf { it.total }
    val max = series.maxOf { it.total }.coerceAtLeast(1L)
    val fmt = remember { DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()) }
    val selected = series.indexOfFirst { it.date == picked }.takeIf { it >= 0 } ?: series.lastIndex

    Column(Modifier.fillMaxWidth().raised().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.amier_history_title),
                color = palette.text,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            listOf(7, 30).forEach { d ->
                val on = d == days
                Text(
                    stringResource(R.string.amier_history_days, d),
                    color = if (on) palette.background else palette.muted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (on) palette.accent else palette.background)
                        .clickable { days = d }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.amier_history_summary, amount(total), amount(total / activeDays(series))),
            color = palette.muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(12.dp))
        DayBox(series[selected], isToday = selected == series.lastIndex)
        Spacer(Modifier.height(12.dp))
        val bar = palette.accent
        val empty = palette.border
        val outline = palette.text
        val hint = stringResource(R.string.amier_history_hint)
        fun pick(x: Float, width: Int) {
            picked = series[barAt(x, width.toFloat(), series.size)].date.takeIf { it != today }
        }
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .semantics { contentDescription = hint }
                .pointerInput(days, today) { detectTapGestures { pick(it.x, size.width) } }
                .pointerInput(days, today) {
                    detectHorizontalDragGestures(onDragStart = { pick(it.x, size.width) }) { change, _ -> pick(change.position.x, size.width) }
                },
        ) {
            // Ruang 2 dp di atas untuk garis tepi batang tertinggi.
            val room = 2.dp.toPx()
            val slot = size.width / series.size
            val gap = minOf(if (days > 7) 3.dp.toPx() else 8.dp.toPx(), slot / 3)
            val w = slot - gap
            series.forEachIndexed { i, day ->
                val h = if (day.total == 0L) 2.dp.toPx() else ((size.height - room) * day.total / max).coerceAtLeast(3.dp.toPx())
                val at = Offset(i * slot + gap / 2, size.height - h)
                val radius = CornerRadius(3.dp.toPx())
                val on = i == selected
                drawRoundRect(if (day.total == 0L) empty else if (on) bar else bar.copy(alpha = 0.55f), at, Size(w, h), radius)
                if (on) drawRoundRect(outline, at, Size(w, h), radius, style = Stroke(1.5.dp.toPx()))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(series.first().date.format(fmt), color = palette.muted, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.amier_history_today), color = palette.muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Kuota satu hari yang dipilih di grafik. */
@Composable
private fun DayBox(day: DayUsage, isToday: Boolean) {
    val palette = LocalAmierPalette.current
    val fmt = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()) }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(palette.background).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                if (isToday) stringResource(R.string.amier_history_today_date, day.date.format(fmt)) else day.date.format(fmt),
                color = palette.muted,
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                if (day.total > 0L) amount(day.total) else stringResource(R.string.amier_history_none),
                color = palette.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        // Tetap dua baris walau kosong supaya grafik di bawahnya tidak bergeser.
        Column(horizontalAlignment = Alignment.End) {
            Text("↓ " + amount(day.rx), color = palette.accent, style = MaterialTheme.typography.labelMedium)
            Text("↑ " + amount(day.tx), color = palette.success, style = MaterialTheme.typography.labelMedium)
        }
    }
}
