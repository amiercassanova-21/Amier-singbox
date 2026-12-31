package io.nekohasekai.sagernet.amier.ui.kokpit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.format.formatRate
import io.nekohasekai.sagernet.amier.proxy.AmierAutoGroup
import io.nekohasekai.sagernet.amier.proxy.PingLabel
import io.nekohasekai.sagernet.amier.proxy.recentPings
import io.nekohasekai.sagernet.amier.ui.theme.AmierInter
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.ScreenHeader
import io.nekohasekai.sagernet.amier.ui.theme.raised
import io.nekohasekai.sagernet.amier.ui.theme.raisedClick
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Skor kestabilan satu akun; [score] null = belum cukup data. */
private data class Tower(val id: Long, val name: String, val score: Int?, val ping: Int?)

/**
 * Layar Kokpit. [status] = mode · lama tersambung (null bila terputus), [rates] = (unduh, unggah) byte/detik terlama dulu,
 * [pingHistory] = riwayat ping akun aktif, [connectionCount] ditanya berkala selama layar terbuka.
 */
@Composable
fun KokpitScreen(
    connected: Boolean,
    status: String?,
    rates: List<Pair<Long, Long>>,
    pingMs: Int?,
    pingHistory: String?,
    activeIds: Set<Long>,
    connectionCount: () -> Int?,
    onBack: () -> Unit,
    onOpenConnections: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var counts by remember { mutableStateOf<List<Float>>(emptyList()) }
    var towers by remember { mutableStateOf<List<Tower>>(emptyList()) }
    var peak by remember { mutableFloatStateOf(0f) }
    var picked by remember { mutableStateOf<Long?>(null) }
    val down = if (connected) rates.lastOrNull()?.first ?: 0L else 0L
    val up = if (connected) rates.lastOrNull()?.second ?: 0L else 0L

    LaunchedEffect(rates, connected) {
        peak = if (connected) maxOf(peak, mbps(rates.maxOfOrNull { it.first } ?: 0L)) else 0f
    }
    LaunchedEffect(connected) {
        counts = emptyList()
        if (!connected) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                withContext(Dispatchers.IO) { connectionCount() }?.let { counts = (counts + it.toFloat()).takeLast(30) }
                delay(2_000)
            }
        }
    }
    LaunchedEffect(Unit) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                towers = withContext(Dispatchers.IO) { loadTowers() }
                delay(5_000)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader(stringResource(R.string.amier_kokpit), onBack) {
            Text(
                status ?: stringResource(R.string.amier_inactive),
                color = if (connected) palette.success else palette.muted,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
            )
        }
        Box(Modifier.fillMaxWidth().raised().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
            Speedo(mbps(down), peak)
        }
        val none = "—"
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(stringResource(R.string.amier_download), if (connected) formatRate(down) else none, rates.map { it.first.toFloat() }, palette.accent, Modifier.weight(1f))
            StatCard(stringResource(R.string.amier_upload), if (connected) formatRate(up) else none, rates.map { it.second.toFloat() }, palette.success, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                stringResource(R.string.amier_ping),
                if (connected && pingMs != null) "$pingMs ms" else none,
                if (connected) recentPings(pingHistory.orEmpty(), 30).filter { it > 0 }.map { it.toFloat() } else emptyList(),
                palette.pingFair,
                Modifier.weight(1f),
            )
            StatCard(
                stringResource(R.string.amier_connections),
                counts.lastOrNull()?.toInt()?.toString() ?: none,
                counts,
                palette.pingBad,
                Modifier.weight(1f),
            )
        }
        val chosen = towers.firstOrNull { it.id == picked } ?: towers.firstOrNull { it.id in activeIds } ?: towers.firstOrNull()
        Column(Modifier.fillMaxWidth().raised().padding(vertical = 14.dp)) {
            Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.amier_kokpit_towers),
                    color = palette.text,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    chosen?.let { "${it.name} · ${it.ping?.let { ms -> if (ms > 0) "$ms ms" else "×" } ?: none}" }.orEmpty(),
                    color = palette.muted,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                val width = maxOf(38.dp, maxWidth / towers.size.coerceAtLeast(1)).coerceAtMost(72.dp)
                LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    items(towers, key = { it.id }) { tower ->
                        TowerView(tower, selected = tower.id == chosen?.id, Modifier.width(width).height(178.dp)) { picked = tower.id }
                    }
                }
            }
            Text(
                stringResource(R.string.amier_kokpit_towers_desc),
                color = palette.muted,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
        }
        Row(
            Modifier.fillMaxWidth().raisedClick(onClick = onOpenConnections).padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.amier_kokpit_all_connections), color = palette.text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.ChevronRight, null, tint = palette.muted)
        }
    }
}

private fun loadTowers(): List<Tower> {
    val rows = SagerDatabase.pingRowDao.all().associateBy { it.profileId }
    val autoGroup = AmierAutoGroup.entity()?.groupId
    return SagerDatabase.groupDao.allGroups().filter { it.id != autoGroup }
        .flatMap { SagerDatabase.proxyDao.getByGroup(it.id).sortedBy { e -> e.userOrder } }
        .map { entity ->
            val row = rows[entity.id]
            Tower(
                id = entity.id,
                name = entity.displayName(),
                score = row?.score?.takeIf { PingLabel.from(row.label) != PingLabel.UNKNOWN },
                ping = row?.history?.let { recentPings(it, 1).lastOrNull() } ?: entity.ping.takeIf { entity.status == 1 },
            )
        }
}

@Composable
private fun StatCard(title: String, value: String, values: List<Float>, color: Color, modifier: Modifier) {
    val palette = LocalAmierPalette.current
    Column(modifier.raised()) {
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp)) {
            Text(title, color = palette.muted, style = MaterialTheme.typography.labelMedium)
            Text(value, color = palette.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        Canvas(Modifier.fillMaxWidth().height(34.dp)) {
            val points = sparkline(values)
            if (points.isEmpty()) return@Canvas
            val line = 2.dp.toPx()
            val step = size.width / (points.size - 1)
            fun y(i: Int) = size.height - line - points[i] * (size.height - line * 3)
            val path = Path().apply {
                moveTo(0f, y(0))
                for (i in 1..points.lastIndex) {
                    val mid = step * (i - 0.5f)
                    cubicTo(mid, y(i - 1), mid, y(i), step * i, y(i))
                }
            }
            val area = Path().apply {
                addPath(path)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(area, color.copy(alpha = 0.18f))
            drawPath(path, color, style = Stroke(line, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun TowerView(tower: Tower, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    val grown by animateFloatAsState((tower.score ?: 0) / 100f, tween(600), label = "menara")
    val measurer = rememberTextMeasurer()
    val color = when (tower.score?.let(::scoreGrade)) {
        ScoreGrade.GOOD -> palette.pingGood
        ScoreGrade.FAIR -> palette.pingFair
        ScoreGrade.BAD -> palette.pingBad
        null -> palette.muted
    }
    val number = tower.score?.toString() ?: "—"
    Canvas(
        modifier
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .semantics { contentDescription = "${tower.name}, $number" },
    ) {
        val x = size.width / 2f
        val w = 12.dp.toPx().coerceAtMost(size.width * 0.32f)
        val k = w / 2f
        val base = size.height - 38.dp.toPx()
        val h = maxOf(4.dp.toPx(), (base - 34.dp.toPx()) * grown)
        // Lantai menyambung antarmenara.
        drawRect(Brush.verticalGradient(listOf(Color(0xFF141A33), Color(0xFF1E2649)), base - k * 2, base + k * 2.6f), Offset(0f, base - k * 2), Size(size.width, k * 4.6f))
        drawOval(Color.Black.copy(alpha = 0.35f), Offset(x + 4.dp.toPx() - w * 1.5f, base - k), Size(w * 3f, k * 2.6f))
        if (selected) drawOval(palette.accent, Offset(x - w * 1.6f, base - k * 1.4f), Size(w * 3.2f, k * 3.4f), style = Stroke(2.dp.toPx()))
        prism(x, base, w, k, h, color)
        label(measurer, number, Offset(x, base - h - k - 11.dp.toPx()), TextStyle(if (selected) Color.White else palette.text, 13.sp, FontWeight.SemiBold, fontFamily = AmierInter))
        label(measurer, shortName(tower.name), Offset(x, size.height - 10.dp.toPx()), TextStyle(if (selected) palette.accent else palette.muted, 11.sp, fontFamily = AmierInter))
    }
}

/** Balok tiga sisi: kiri terang, kanan gelap, atap paling terang. */
private fun DrawScope.prism(x: Float, base: Float, w: Float, k: Float, h: Float, color: Color) {
    val top = base - h
    val dark = Color(0xFF0D1120)
    fun face(a: Offset, b: Offset, c: Offset, d: Offset) = Path().apply {
        moveTo(a.x, a.y)
        listOf(b, c, d).forEach { lineTo(it.x, it.y) }
        close()
    }
    fun shade(a: Color, b: Color) = Brush.verticalGradient(listOf(a, b), top, base + k)
    drawPath(face(Offset(x - w, top), Offset(x, top + k), Offset(x, base + k), Offset(x - w, base)), shade(lerp(color, Color.White, 0.06f), lerp(color, dark, 0.42f)))
    drawPath(face(Offset(x + w, top), Offset(x, top + k), Offset(x, base + k), Offset(x + w, base)), shade(lerp(color, dark, 0.38f), lerp(color, dark, 0.68f)))
    drawPath(face(Offset(x, top - k), Offset(x + w, top), Offset(x, top + k), Offset(x - w, top)), lerp(color, Color.White, 0.42f))
}
