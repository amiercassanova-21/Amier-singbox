package io.nekohasekai.sagernet.amier.ui.theme

import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R

/** Tebal sisi bawah kotak timbul "3D Saya"; ikut menambah tinggi kotak. */
val RAISED_DEPTH = 5.dp

/** Warna satu kotak timbul: atas → bawah, garis cahaya di tepi atas, dan sisi bawahnya. */
data class RaisedLook(val top: Color, val bottom: Color, val light: Color, val base: Color) {
    companion object {
        val Card = RaisedLook(Color(0xFF20284C), Color(0xFF161C36), Color(0xFF35406B), Color(0xFF080B16))
        val Dock = RaisedLook(Color(0xFF28315C), Color(0xFF1A2142), Color(0xFF3D4A7C), Color(0xFF080B16))

        /** Tombol di atas [Dock]: sedikit lebih terang supaya tetap terlihat timbul. */
        val DockButton = RaisedLook(Color(0xFF313C6E), Color(0xFF212A52), Color(0xFF55639C), Color(0xFF080B16))
        val Primary = RaisedLook(Color(0xFF8FD6FF), Color(0xFF5BA9E6), Color(0xFFC4EAFF), Color(0xFF1E4B72))
    }
}

/** Gradien miring 165° (hampir lurus ke bawah), sama untuk kotak pendek dan tinggi. */
private class RaisedBrush(private val top: Color, private val bottom: Color) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val half = (size.width * SIN + size.height * COS) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val reach = Offset(SIN * half, COS * half)
        return LinearGradientShader(center - reach, center + reach, listOf(top, bottom))
    }

    override fun equals(other: Any?) = other is RaisedBrush && other.top == top && other.bottom == bottom
    override fun hashCode() = top.hashCode() * 31 + bottom.hashCode()

    private companion object {
        const val SIN = 0.2588f
        const val COS = 0.9659f
    }
}

fun raisedBrush(look: RaisedLook): Brush = RaisedBrush(look.top, look.bottom)

/**
 * Kotak timbul "3D Saya". Pasang sebelum `clickable`; [interaction] yang sama membuatnya turun saat ditekan.
 * [outline] = garis tepi (akun yang dipakai).
 */
@Composable
fun Modifier.raised(
    look: RaisedLook = RaisedLook.Card,
    corner: Dp = 16.dp,
    outline: Color? = null,
    interaction: InteractionSource? = null,
): Modifier {
    val pressed = interaction?.collectIsPressedAsState()?.value == true
    val down by animateDpAsState(if (pressed) RAISED_DEPTH - 1.dp else 0.dp, tween(80), label = "raised")
    val shape = RoundedCornerShape(corner)
    val brush = remember(look) { raisedBrush(look) }
    return this
        .padding(bottom = RAISED_DEPTH)
        .offset { IntOffset(0, down.roundToPx()) }
        .drawBehind {
            drawRoundRect(look.base, Offset(0f, (RAISED_DEPTH - down).toPx()), size, CornerRadius(corner.toPx()))
        }
        .clip(shape)
        .background(brush)
        .drawBehind {
            // Garis cahaya mengikuti lengkung tepi atas.
            val line = 1.dp.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(0f to look.light, 0.5f to Color.Transparent, endY = corner.toPx() * 1.2f),
                topLeft = Offset(line / 2, line / 2),
                size = Size(size.width - line, size.height),
                cornerRadius = CornerRadius(corner.toPx()),
                style = Stroke(line),
            )
        }
        .then(if (outline != null) Modifier.border(1.5.dp, outline, shape) else Modifier)
}

/** Sisi bawah kotak timbul, digambar di bawah batas komponen (untuk komponen yang sudah punya latar sendiri). */
fun Modifier.raisedBase(shape: Shape, look: RaisedLook = RaisedLook.Card): Modifier = drawBehind {
    translate(top = RAISED_DEPTH.toPx()) { drawOutline(shape.createOutline(size, layoutDirection, this), look.base) }
}

/** [raised] yang bisa ditekan. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.raisedClick(
    look: RaisedLook = RaisedLook.Card,
    corner: Dp = 16.dp,
    outline: Color? = null,
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val base = raised(look, corner, outline, interaction)
    return if (onLongClick == null) {
        base.clickable(interaction, ripple(), enabled, role = role, onClick = onClick)
    } else {
        base.combinedClickable(interaction, ripple(), enabled, role = role, onLongClick = onLongClick, onClick = onClick)
    }
}

/** Tombol utama biru timbul; [danger] = membatalkan sesuatu yang sedang berjalan. */
@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalAmierPalette.current
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .raisedClick(if (danger) RaisedLook.Card else RaisedLook.Primary, corner = 14.dp, enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides if (danger) palette.danger else palette.onAccent) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)) { content() }
        }
    }
}

/** Satu kotak timbul berisi beberapa baris (beri [androidx.compose.material3.HorizontalDivider] di antaranya). */
@Composable
fun RaisedGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().raised(), content = content)
}

/** Judul bagian di atas kotak. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = LocalAmierPalette.current.muted,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp),
    )
}

/** Tombol kotak kecil di kepala layar. */
@Composable
fun HeaderButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) {
    Box(
        modifier = modifier.size(width = 44.dp, height = 44.dp + RAISED_DEPTH).raisedClick(corner = 14.dp, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Kepala layar dengan tombol kembali. */
@Composable
fun ScreenHeader(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    val palette = LocalAmierPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        HeaderButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.amier_back), tint = palette.text) }
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            color = palette.text,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

/** Kepala layar tetap di atas daftar yang digulir; [actions] berisi [HeaderButton]. */
@Composable
fun ScreenTopBar(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HeaderButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.amier_back), tint = palette.text) }
        Text(
            title,
            color = palette.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        actions()
    }
}

/** Saklar mati tetap jelas terlihat di atas kotak gelap. */
@Composable
fun amierSwitchColors(): SwitchColors {
    val palette = LocalAmierPalette.current
    return SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = palette.pingGood,
        checkedBorderColor = palette.pingGood,
        checkedIconColor = palette.pingGood,
        uncheckedThumbColor = Color(0xFFC9D2EA),
        uncheckedTrackColor = Color(0xFF2F3860),
        uncheckedBorderColor = Color(0xFF55618F),
        uncheckedIconColor = Color(0xFF2F3860),
    )
}
