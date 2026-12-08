package io.nekohasekai.sagernet.amier.ui.quota

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.usage.activeDays
import io.nekohasekai.sagernet.amier.usage.usageSeries
import io.nekohasekai.sagernet.database.SagerDatabase
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun amount(bytes: Long) = formatAmount(bytes).let { "${it.first} ${it.second}" }

/** Grafik batang pemakaian data 7 / 30 hari terakhir (dari catatan harian kuota). */
@Composable
fun UsageHistoryCard() {
    val palette = LocalAmierPalette.current
    var days by remember { mutableIntStateOf(7) }
    val today = remember { LocalDate.now(ZoneId.systemDefault()) }
    val start = today.minusDays(29).toString()
    val rows by remember(start) { SagerDatabase.dailyUsageDao.observeRange(start) }.collectAsState(initial = emptyList())
    val series = usageSeries(rows, today, days)
    val total = series.sumOf { it.second }
    val max = series.maxOf { it.second }.coerceAtLeast(1L)
    val fmt = remember { DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()) }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(palette.card)
            .padding(16.dp),
    ) {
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
                        .padding(horizontal = 10.dp, vertical = 4.dp),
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
        val bar = palette.accent
        val empty = palette.border
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val gap = minOf(if (days > 7) 3.dp.toPx() else 8.dp.toPx(), size.width / (series.size * 3))
            val w = ((size.width - gap * (series.size - 1)) / series.size).coerceAtLeast(1f)
            series.forEachIndexed { i, (_, v) ->
                val h = if (v == 0L) 2.dp.toPx() else (size.height * v / max).coerceAtLeast(3.dp.toPx())
                drawRoundRect(
                    color = if (v == 0L) empty else bar,
                    topLeft = Offset(i * (w + gap), size.height - h),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(series.first().first.format(fmt), color = palette.muted, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.amier_history_today), color = palette.muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}
