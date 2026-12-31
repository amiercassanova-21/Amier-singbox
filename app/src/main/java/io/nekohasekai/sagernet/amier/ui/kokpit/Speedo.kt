package io.nekohasekai.sagernet.amier.ui.kokpit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nekohasekai.sagernet.amier.ui.theme.AmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.AmierInter
import io.nekohasekai.sagernet.amier.ui.theme.AmierSora
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private const val SEGMENTS = 45
private const val START = 135f
private const val SWEEP = 270f

/** Speedometer "1 Segmen": 45 ruas, garis skala, jarum ramping, dan tanda putih di [peak]. Angka dalam Mbps. */
@Composable
fun Speedo(value: Float, peak: Float, modifier: Modifier = Modifier) {
    val palette = LocalAmierPalette.current
    val scale = speedScale(maxOf(value, peak))
    val fraction by animateFloatAsState((value / scale).coerceIn(0f, 1f), tween(700), label = "speedo")
    val measurer = rememberTextMeasurer()
    val text = if (value < 10f) formatMbps(value) else value.roundToInt().toString()
    Canvas(
        modifier
            .widthIn(max = 300.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = "$text Mbps" },
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        // r = jari-jari tengah ruas; pelat luar masih muat di dalam kanvas.
        val r = min(size.width, size.height) / 2f - 20.dp.toPx()
        plate(center, r)
        ring(center, r, fraction, palette)
        if (peak > 0f) mark(center, r, (peak / scale).coerceIn(0f, 1f), palette.text)
        drawCircle(
            Brush.radialGradient(
                0f to Color(0xFF2C3664),
                0.6f to Color(0xFF151B38),
                1f to Color(0xFF0C1022),
                center = center - Offset(r * 0.25f, r * 0.4f),
                radius = r * 1.1f,
            ),
            r - 12.dp.toPx(),
            center,
        )
        ticks(center, r, fraction, scale, measurer, palette)
        needle(center, r, fraction)
        label(measurer, text, center + Offset(0f, r * 0.5f), TextStyle(Color.White, 32.sp, FontWeight.Bold, fontFamily = AmierSora))
        label(measurer, "Mbps", center + Offset(0f, r * 0.5f + 27.dp.toPx()), TextStyle(palette.muted, 12.sp, fontFamily = AmierInter))
    }
}

private fun formatMbps(value: Float) = String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f", value)

private fun direction(fraction: Float): Offset {
    val a = (START + SWEEP * fraction) * PI.toFloat() / 180f
    return Offset(cos(a), sin(a))
}

private fun DrawScope.plate(center: Offset, r: Float) {
    val outer = r + 14.dp.toPx()
    drawCircle(Color(0xFF070A15), outer, center + Offset(0f, 5.dp.toPx()))
    drawCircle(
        Brush.linearGradient(
            0f to Color(0xFF56639A),
            0.45f to Color(0xFF28315A),
            1f to Color(0xFF161C38),
            start = center - Offset(outer, outer),
            end = center + Offset(outer, outer),
        ),
        outer,
        center,
    )
    drawCircle(Color(0xFF10152B), outer - 2.5.dp.toPx(), center)
}

private fun DrawScope.arc(center: Offset, r: Float, start: Float, sweep: Float, width: Float, color: Color) =
    drawArc(color, start, sweep, false, center - Offset(r, r), Size(r * 2, r * 2), style = Stroke(width))

private fun DrawScope.ring(center: Offset, r: Float, fraction: Float, palette: AmierPalette) {
    val step = SWEEP / SEGMENTS
    val width = 13.dp.toPx()
    for (i in 0 until SEGMENTS) {
        val start = START + step * (i + 0.14f)
        val p = i / SEGMENTS.toFloat()
        if (p < fraction) {
            val color = when {
                p < 0.5f -> palette.pingGood
                p < 0.68f -> lerp(palette.pingGood, palette.pingFair, (p - 0.5f) / 0.18f)
                p < 0.82f -> palette.pingFair
                else -> lerp(palette.pingFair, palette.pingBad, ((p - 0.82f) / 0.12f).coerceAtMost(1f))
            }
            arc(center + Offset(0f, 2.dp.toPx()), r, start, step * 0.72f, width, Color(0xFF060913))
            arc(center, r, start, step * 0.72f, width, color)
            arc(center, r + 5.4.dp.toPx(), start, step * 0.72f, 2.dp.toPx(), lerp(color, Color.White, 0.45f))
        } else {
            arc(center, r, start, step * 0.72f, width, Color(0xFF1D2443))
        }
    }
}

private fun DrawScope.mark(center: Offset, r: Float, fraction: Float, color: Color) {
    val d = direction(fraction)
    drawLine(color, center + d * (r - 9.dp.toPx()), center + d * (r + 9.dp.toPx()), 2.5.dp.toPx())
}

private fun DrawScope.ticks(center: Offset, r: Float, fraction: Float, scale: Int, measurer: TextMeasurer, palette: AmierPalette) {
    val top = r - 17.dp.toPx()
    for (i in 0..50) {
        val d = direction(i / 50f)
        val big = i % 5 == 0
        drawLine(
            if (i / 50f <= fraction) Color(0xFFC9D2EA) else Color(0xFF46507A),
            center + d * top,
            center + d * (top - (if (big) 8 else 4).dp.toPx()),
            (if (big) 2 else 1).dp.toPx(),
        )
        if (i % 10 == 0) {
            label(measurer, (scale * i / 50).toString(), center + d * (top - 20.dp.toPx()), TextStyle(palette.muted, 11.sp, fontFamily = AmierInter))
        }
    }
}

private fun DrawScope.needle(center: Offset, r: Float, fraction: Float) {
    val d = direction(fraction)
    val side = Offset(-d.y, d.x)
    val tip = center + d * (r * 0.6f)
    val tail = center - d * 15.dp.toPx()
    fun shape(shift: Offset) = Path().apply {
        moveTo((tail + side * 4.5.dp.toPx() + shift).x, (tail + side * 4.5.dp.toPx() + shift).y)
        lineTo((tip + side * 0.9.dp.toPx() + shift).x, (tip + side * 0.9.dp.toPx() + shift).y)
        lineTo((tip - side * 0.9.dp.toPx() + shift).x, (tip - side * 0.9.dp.toPx() + shift).y)
        lineTo((tail - side * 4.5.dp.toPx() + shift).x, (tail - side * 4.5.dp.toPx() + shift).y)
        close()
    }
    drawPath(shape(Offset(0f, 4.dp.toPx())), Color.Black.copy(alpha = 0.4f))
    drawPath(shape(Offset.Zero), Brush.linearGradient(listOf(Color(0xFFE0592F), Color(0xFFFFB08A)), center, tip))
    drawCircle(Color(0xFF060913), 13.dp.toPx(), center + Offset(0f, 2.dp.toPx()))
    drawCircle(
        Brush.radialGradient(
            0f to Color.White,
            0.35f to Color(0xFFAEB8D8),
            1f to Color(0xFF3B466F),
            center = center - Offset(4.dp.toPx(), 5.dp.toPx()),
            radius = 15.dp.toPx(),
        ),
        11.dp.toPx(),
        center,
    )
}

/** Teks dengan titik tengah di [at]. */
internal fun DrawScope.label(measurer: TextMeasurer, text: String, at: Offset, style: TextStyle) {
    val layout = measurer.measure(text, style, maxLines = 1)
    drawText(layout, topLeft = at - Offset(layout.size.width / 2f, layout.size.height / 2f))
}
