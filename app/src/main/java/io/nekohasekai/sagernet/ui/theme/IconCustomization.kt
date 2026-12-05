package io.nekohasekai.sagernet.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import io.nekohasekai.sagernet.R

enum class IconBadgeShape(
    @StringRes val labelRes: Int,
) {
    CIRCLE(R.string.ui_icon_shape_circle),
    SQUARE(R.string.ui_icon_shape_square),
    SLANTED(R.string.ui_icon_shape_slanted),
    ARCH(R.string.ui_icon_shape_arch),
    FAN(R.string.ui_icon_shape_fan),
    ARROW(R.string.ui_icon_shape_arrow),
    SEMI_CIRCLE(R.string.ui_icon_shape_semi_circle),
    OVAL(R.string.ui_icon_shape_oval),
    PILL(R.string.ui_icon_shape_pill),
    TRIANGLE(R.string.ui_icon_shape_triangle),
    DIAMOND(R.string.ui_icon_shape_diamond),
    CLAM_SHELL(R.string.ui_icon_shape_clam_shell),
    PENTAGON(R.string.ui_icon_shape_pentagon),
    GEM(R.string.ui_icon_shape_gem),
    SUNNY(R.string.ui_icon_shape_sunny),
    VERY_SUNNY(R.string.ui_icon_shape_very_sunny),
    COOKIE_4_SIDED(R.string.ui_icon_shape_cookie_4),
    COOKIE_6_SIDED(R.string.ui_icon_shape_cookie_6),
    COOKIE_7_SIDED(R.string.ui_icon_shape_cookie_7),
    COOKIE_9_SIDED(R.string.ui_icon_shape_cookie_9),
    COOKIE_12_SIDED(R.string.ui_icon_shape_cookie_12),
    GHOSTISH(R.string.ui_icon_shape_ghostish),
    CLOVER_4_LEAF(R.string.ui_icon_shape_clover_4),
    CLOVER_8_LEAF(R.string.ui_icon_shape_clover_8),
    BURST(R.string.ui_icon_shape_burst),
    SOFT_BURST(R.string.ui_icon_shape_soft_burst),
    BOOM(R.string.ui_icon_shape_boom),
    SOFT_BOOM(R.string.ui_icon_shape_soft_boom),
    FLOWER(R.string.ui_icon_shape_flower),
    PUFFY(R.string.ui_icon_shape_puffy),
    PUFFY_DIAMOND(R.string.ui_icon_shape_puffy_diamond),
    PIXEL_CIRCLE(R.string.ui_icon_shape_pixel_circle),
    PIXEL_TRIANGLE(R.string.ui_icon_shape_pixel_triangle),
    BUN(R.string.ui_icon_shape_bun),
    HEART(R.string.ui_icon_shape_heart),
    NONE(R.string.ui_icon_shape_none),
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IconBadgeShape.toComposeShape(): Shape? = when (this) {
    IconBadgeShape.CIRCLE -> MaterialShapes.Circle.toShape()
    IconBadgeShape.SQUARE -> MaterialShapes.Square.toShape()
    IconBadgeShape.SLANTED -> MaterialShapes.Slanted.toShape()
    IconBadgeShape.ARCH -> MaterialShapes.Arch.toShape()
    IconBadgeShape.FAN -> MaterialShapes.Fan.toShape()
    IconBadgeShape.ARROW -> MaterialShapes.Arrow.toShape()
    IconBadgeShape.SEMI_CIRCLE -> MaterialShapes.SemiCircle.toShape()
    IconBadgeShape.OVAL -> MaterialShapes.Oval.toShape()
    IconBadgeShape.PILL -> MaterialShapes.Pill.toShape()
    IconBadgeShape.TRIANGLE -> MaterialShapes.Triangle.toShape()
    IconBadgeShape.DIAMOND -> MaterialShapes.Diamond.toShape()
    IconBadgeShape.CLAM_SHELL -> MaterialShapes.ClamShell.toShape()
    IconBadgeShape.PENTAGON -> MaterialShapes.Pentagon.toShape()
    IconBadgeShape.GEM -> MaterialShapes.Gem.toShape()
    IconBadgeShape.SUNNY -> MaterialShapes.Sunny.toShape()
    IconBadgeShape.VERY_SUNNY -> MaterialShapes.VerySunny.toShape()
    IconBadgeShape.COOKIE_4_SIDED -> MaterialShapes.Cookie4Sided.toShape()
    IconBadgeShape.COOKIE_6_SIDED -> MaterialShapes.Cookie6Sided.toShape()
    IconBadgeShape.COOKIE_7_SIDED -> MaterialShapes.Cookie7Sided.toShape()
    IconBadgeShape.COOKIE_9_SIDED -> MaterialShapes.Cookie9Sided.toShape()
    IconBadgeShape.COOKIE_12_SIDED -> MaterialShapes.Cookie12Sided.toShape()
    IconBadgeShape.GHOSTISH -> MaterialShapes.Ghostish.toShape()
    IconBadgeShape.CLOVER_4_LEAF -> MaterialShapes.Clover4Leaf.toShape()
    IconBadgeShape.CLOVER_8_LEAF -> MaterialShapes.Clover8Leaf.toShape()
    IconBadgeShape.BURST -> MaterialShapes.Burst.toShape()
    IconBadgeShape.SOFT_BURST -> MaterialShapes.SoftBurst.toShape()
    IconBadgeShape.BOOM -> MaterialShapes.Boom.toShape()
    IconBadgeShape.SOFT_BOOM -> MaterialShapes.SoftBoom.toShape()
    IconBadgeShape.FLOWER -> MaterialShapes.Flower.toShape()
    IconBadgeShape.PUFFY -> MaterialShapes.Puffy.toShape()
    IconBadgeShape.PUFFY_DIAMOND -> MaterialShapes.PuffyDiamond.toShape()
    IconBadgeShape.PIXEL_CIRCLE -> MaterialShapes.PixelCircle.toShape()
    IconBadgeShape.PIXEL_TRIANGLE -> MaterialShapes.PixelTriangle.toShape()
    IconBadgeShape.BUN -> MaterialShapes.Bun.toShape()
    IconBadgeShape.HEART -> MaterialShapes.Heart.toShape()
    IconBadgeShape.NONE -> null
}

enum class ArrowIconStyle(
    @StringRes val labelRes: Int,
) {
    CHEVRON(R.string.ui_arrow_icon_chevron),
    ARROW(R.string.ui_arrow_icon_arrow),
    DOUBLE_ARROW(R.string.ui_arrow_icon_double_arrow),
    CARET(R.string.ui_arrow_icon_caret),
    TRENDING(R.string.ui_arrow_icon_trending),
    PLAY(R.string.ui_arrow_icon_play),
    NONE(R.string.ui_arrow_icon_none),
}

fun ArrowIconStyle.toImageVector(): ImageVector? = when (this) {
    ArrowIconStyle.CHEVRON -> Icons.Rounded.ChevronRight
    ArrowIconStyle.ARROW -> Icons.AutoMirrored.Rounded.ArrowForward
    ArrowIconStyle.DOUBLE_ARROW -> Icons.Rounded.KeyboardDoubleArrowRight
    ArrowIconStyle.CARET -> Icons.AutoMirrored.Rounded.ArrowRight
    ArrowIconStyle.TRENDING -> Icons.AutoMirrored.Rounded.TrendingFlat
    ArrowIconStyle.PLAY -> Icons.Rounded.PlayArrow
    ArrowIconStyle.NONE -> null
}

val LocalIconBadgeShape = compositionLocalOf { IconBadgeShape.CLOVER_4_LEAF }
val LocalArrowBadgeShape = compositionLocalOf { IconBadgeShape.COOKIE_9_SIDED }
val LocalArrowIconStyle = compositionLocalOf { ArrowIconStyle.CHEVRON }
