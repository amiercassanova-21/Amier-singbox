package io.nekohasekai.sagernet.ui.components.navigation

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.rememberHapticAction
import io.nekohasekai.sagernet.ui.liquid.liquidGlass
import io.nekohasekai.sagernet.ui.theme.Appearance
import io.nekohasekai.sagernet.ui.theme.BarEffect
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.shader.isRenderEffectSupported
import androidx.compose.material3.IconButtonDefaults

val FloatingBarHeight = 56.dp
val FloatingBarHorizontalPadding = 16.dp
val FloatingBarTopPadding = 8.dp
val FloatingTabBarHeight = 64.dp
val FloatingTabBarMargin = 12.dp

val LocalTopInset = compositionLocalOf { 0.dp }
val LocalBottomInset = compositionLocalOf { 0.dp }

/**
 * Exact AnimeX-style blur & inset container used inside `Scaffold(topBar = { FloatingTopBar(...) })`.
 * Because `Scaffold` measures `topBar` before laying out content in the same SubcomposeLayout pass,
 * `pad.calculateTopPadding()` is always exact on Frame 1 — preventing any blink behind the floating bar.
 */
@Composable
fun BlurContentBox(
    pad: PaddingValues,
    backdrop: LayerBackdrop?,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    overrideBottomInset: Dp? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val bottomInset = overrideBottomInset ?: pad.calculateBottomPadding()
    Box(
        modifier = modifier
            .fillMaxSize()
            .blurBackdropSource(backdrop),
        contentAlignment = contentAlignment,
    ) {
        CompositionLocalProvider(
            LocalTopInset provides pad.calculateTopPadding(),
            LocalBottomInset provides bottomInset,
        ) {
            content()
        }
    }
}

@Composable
fun contentTopPadding(): Dp {
    val inset = LocalTopInset.current
    return if (inset > 0.dp) inset + 16.dp else 8.dp
}

@Composable
fun contentBottomPadding(): Dp = LocalBottomInset.current + 16.dp
val LocalBlurBackdrop = compositionLocalOf<LayerBackdrop?> { null }
val LocalEditorListState = compositionLocalOf<LazyListState?> { null }
val LocalEditorContentPadding = compositionLocalOf<PaddingValues?> { null }

enum class GlassStyle { Flat, Blur, Liquid }

@Composable
fun resolveGlassStyle(
    backdrop: LayerBackdrop?,
    effect: BarEffect,
): GlassStyle = when {
    backdrop == null -> GlassStyle.Flat
    effect == BarEffect.LIQUID_GLASS && isRuntimeShaderSupported() -> GlassStyle.Liquid
    else -> GlassStyle.Blur
}

@Composable
fun rememberFabExpanded(listState: LazyListState): Boolean {
    var expanded by remember { mutableStateOf(true) }
    var previousIndex by remember(listState) { mutableIntStateOf(listState.firstVisibleItemIndex) }
    var previousOffset by remember(listState) { mutableIntStateOf(listState.firstVisibleItemScrollOffset) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                if (index == 0 && offset == 0) {
                    expanded = true
                } else if (index != previousIndex) {
                    expanded = index < previousIndex
                } else if (abs(offset - previousOffset) > 12) {
                    expanded = offset < previousOffset
                }
                previousIndex = index
                previousOffset = offset
            }
    }
    return expanded
}

@Composable
fun stableStatusBarTopPadding(): Dp {
    val density = LocalDensity.current
    val view = LocalView.current
    val composePx = WindowInsets.statusBarsIgnoringVisibility.getTop(density)
    val resolvedPx = if (composePx > 0) {
        composePx
    } else {
        val rootPx = ViewCompat.getRootWindowInsets(view)
            ?.getInsetsIgnoringVisibility(WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0
        if (rootPx > 0) {
            rootPx
        } else {
            val res = view.resources
            val id = res.getIdentifier("status_bar_height", "dimen", "android")
            if (id > 0) res.getDimensionPixelSize(id) else 0
        }
    }
    var lastStablePx by remember { mutableIntStateOf(resolvedPx) }
    if (resolvedPx > 0 && resolvedPx != lastStablePx) {
        lastStablePx = resolvedPx
    }
    return with(density) { (if (resolvedPx > 0) resolvedPx else lastStablePx).toDp() }
}

@Composable
fun stableNavBarBottomPadding(): Dp {
    val density = LocalDensity.current
    val view = LocalView.current
    val composePx = WindowInsets.navigationBarsIgnoringVisibility.getBottom(density)
    val resolvedPx = if (composePx > 0) {
        composePx
    } else {
        ViewCompat.getRootWindowInsets(view)
            ?.getInsetsIgnoringVisibility(WindowInsetsCompat.Type.navigationBars())
            ?.bottom ?: 0
    }
    var lastStablePx by remember { mutableIntStateOf(resolvedPx) }
    if (resolvedPx > 0 && resolvedPx != lastStablePx) {
        lastStablePx = resolvedPx
    }
    return with(density) { (if (resolvedPx > 0) resolvedPx else lastStablePx).toDp() }
}

@Composable
fun floatingTopBarSpace(): Dp = stableStatusBarTopPadding() + FloatingBarTopPadding + FloatingBarHeight

@Composable
fun floatingTabBarSpace(): Dp = stableNavBarBottomPadding() + FloatingTabBarMargin + FloatingTabBarHeight

@Composable
fun rememberBlurBackdrop(
    enabled: Boolean = true,
    background: Color = MaterialTheme.colorScheme.background,
): LayerBackdrop? {
    val appearance by Appearance.settings.collectAsStateWithLifecycle()
    if (
        !enabled ||
        !appearance.blur ||
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        !isRenderEffectSupported()
    ) {
        return null
    }
    return rememberLayerBackdrop {
        drawRect(background)
        drawContent()
    }
}

fun Modifier.blurBackdropSource(backdrop: LayerBackdrop?): Modifier = if (backdrop != null) this.layerBackdrop(backdrop) else this

@Composable
fun Modifier.blurEffect(
    backdrop: LayerBackdrop?,
    enabled: Boolean = true,
    blurRadius: Float = 25f,
    shape: Shape = RectangleShape,
    blendColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    blendAlpha: Float = 0.8f,
): Modifier {
    if (!enabled || backdrop == null) return this
    val blend = blendColor.copy(alpha = blendAlpha)
    return this.then(
        Modifier.textureBlur(
            backdrop = backdrop,
            shape = shape,
            blurRadius = blurRadius,
            colors = BlurColors(
                blendColors = listOf(BlendColorEntry(color = blend)),
            ),
        ),
    )
}

@Composable
fun Modifier.barGlass(
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
    shape: Shape = CircleShape,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    drawFlatBackground: Boolean = true,
    strokeCornerRadius: Dp = Dp.Infinity,
    style: GlassStyle? = null,
): Modifier {
    val appearance by Appearance.settings.collectAsStateWithLifecycle()
    val effectiveStyle = style ?: resolveGlassStyle(backdrop, appearance.barEffect)
    return when (effectiveStyle) {
        GlassStyle.Liquid ->
            if (backdrop != null) {
                liquidGlass(backdrop, shape, containerColor, strokeCornerRadius)
            } else {
                (if (drawFlatBackground) background(containerColor, shape) else this)
                    .glassStroke(cornerRadius = strokeCornerRadius)
            }

        GlassStyle.Blur ->
            blurEffect(backdrop, shape = shape, blendColor = containerColor)
                .glassStroke(cornerRadius = strokeCornerRadius)

        GlassStyle.Flat ->
            (if (drawFlatBackground) background(containerColor, shape) else this)
                .glassStroke(cornerRadius = strokeCornerRadius)
    }
}

private const val FADE_STEPS = 16
const val DEFAULT_SCRIM_ALPHA = 0.85f

private fun smoothStep(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

fun topScrim(color: Color, maxAlpha: Float = DEFAULT_SCRIM_ALPHA): Brush = Brush.verticalGradient(
    colorStops = Array(FADE_STEPS + 1) { i ->
        val t = i / FADE_STEPS.toFloat()
        t to color.copy(alpha = maxAlpha * (1f - smoothStep(t)))
    },
)

fun bottomScrim(color: Color, maxAlpha: Float = DEFAULT_SCRIM_ALPHA): Brush = Brush.verticalGradient(
    colorStops = Array(FADE_STEPS + 1) { i ->
        val t = i / FADE_STEPS.toFloat()
        t to color.copy(alpha = maxAlpha * smoothStep(t))
    },
)

@Composable
fun Modifier.glassStroke(
    cornerRadius: Dp = Dp.Infinity,
    strokeWidth: Dp = 1.dp,
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val top = if (isDark) Color.White.copy(alpha = 0x28 / 255f) else Color.White
    val bottom = if (isDark) Color.White.copy(alpha = 0x14 / 255f) else Color.White
    return drawWithContent {
        drawContent()
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@drawWithContent
        val strokePx = strokeWidth.toPx().coerceAtLeast(0f)
        if (strokePx <= 0f) return@drawWithContent
        val maxRadius = min(width, height) / 2f
        val radius = if (cornerRadius == Dp.Infinity) maxRadius else min(cornerRadius.toPx(), maxRadius)
        drawGlassStroke(top, bottom, radius, strokePx)
    }
}

internal fun DrawScope.drawGlassStroke(
    topColor: Color,
    bottomColor: Color,
    radius: Float,
    strokePx: Float,
) {
    val outline = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius))) }
    clipPath(outline) {
        if (topColor.alpha > 0f) drawEdgeStroke(topColor, radius, strokePx, isTop = true)
        if (bottomColor.alpha > 0f) drawEdgeStroke(bottomColor, radius, strokePx * 2f / 3f, isTop = false)
    }
}

private fun DrawScope.drawEdgeStroke(
    color: Color,
    radius: Float,
    strokePx: Float,
    isTop: Boolean,
) {
    val half = strokePx / 2f
    val clipTop = if (isTop) 0f else max(size.height - radius * 2f, 0f)
    val clipBottom = if (isTop) min(radius * 2f, size.height) else size.height
    val offsetY = if (isTop) half else -half
    clipRect(left = -half, top = clipTop, right = size.width + half, bottom = clipBottom) {
        drawRoundRect(
            color = color,
            topLeft = Offset(-half, offsetY),
            size = Size(size.width + strokePx, size.height),
            cornerRadius = CornerRadius(radius),
            style = Stroke(width = strokePx),
        )
    }
}

@Composable
fun FloatingGlassButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
    size: Dp = FloatingBarHeight,
    content: @Composable () -> Unit,
) {
    val onHapticClick = hapticClick(block = onClick)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "floatingGlassButtonScale",
    )
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .barGlass(backdrop = backdrop, shape = CircleShape, containerColor = MaterialTheme.colorScheme.surfaceContainer)
            .clip(CircleShape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onHapticClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            content()
        }
    }
}

@Composable
fun FloatingTopBar(
    title: String? = null,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    trailingButton: (@Composable () -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val brush = remember(cs.background) { topScrim(cs.background) }
    val fadeExtra = 24.dp
    val statusTop = stableStatusBarTopPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(brush, size = Size(size.width, size.height + fadeExtra.toPx()))
            }
            .padding(top = statusTop + FloatingBarTopPadding)
            .padding(horizontal = FloatingBarHorizontalPadding),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                FloatingGlassButton(
                    contentDescription = "Back",
                    onClick = onBack,
                    backdrop = backdrop,
                    size = FloatingBarHeight,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = cs.onSurface)
                }
            }
            if (!title.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(FloatingBarHeight)
                        .barGlass(backdrop = backdrop, shape = CircleShape, containerColor = cs.surfaceContainer)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
                        ProvideTextStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) {
                            AnimatedContent(
                                targetState = title,
                                transitionSpec = {
                                    (
                                        fadeIn(tween(320, easing = AppMotion.EaseOutQuint)) +
                                            slideInVertically(tween(320, easing = AppMotion.EaseOutQuint)) { it / 3 }
                                        )
                                        .togetherWith(
                                            fadeOut(tween(180, easing = AppMotion.EaseOutQuint)) +
                                                slideOutVertically(tween(240, easing = AppMotion.EaseOutQuint)) { -it / 3 },
                                        )
                                },
                                label = "floatingTopBarTitle",
                            ) { animatedTitle ->
                                Text(
                                    text = animatedTitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            if (trailingButton != null) {
                trailingButton()
            } else if (actions != null) {
                Row(
                    modifier = Modifier
                        .height(FloatingBarHeight)
                        .animateContentSize(
                            animationSpec = tween(
                                durationMillis = AppMotion.AOIGRAM_TOOLBAR_MS,
                                easing = AppMotion.EaseOutQuint,
                            ),
                        )
                        .barGlass(backdrop = backdrop, shape = CircleShape, containerColor = cs.surfaceContainer)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
                        actions()
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
    autoFocus: Boolean = false,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val brush = remember(cs.background) { topScrim(cs.background) }
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val fadeExtra = 24.dp
    val statusTop = stableStatusBarTopPadding()

    LaunchedEffect(autoFocus) {
        if (autoFocus) focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(brush, size = Size(size.width, size.height + fadeExtra.toPx()))
            }
            .padding(top = statusTop + FloatingBarTopPadding)
            .padding(horizontal = FloatingBarHorizontalPadding),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                FloatingGlassButton(
                    contentDescription = "Back",
                    onClick = onBack,
                    backdrop = backdrop,
                    size = FloatingBarHeight,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = cs.onSurface)
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(FloatingBarHeight)
                    .barGlass(backdrop = backdrop, shape = CircleShape, containerColor = cs.surfaceContainer)
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val textFieldState = rememberTextFieldState(initialText = query)
                    LaunchedEffect(textFieldState) {
                        snapshotFlow { textFieldState.text.toString() }.collect { current ->
                            if (current != query) onQueryChange(current)
                        }
                    }
                    LaunchedEffect(query) {
                        if (textFieldState.text.toString() != query) {
                            textFieldState.setTextAndPlaceCursorAtEnd(query)
                        }
                    }
                    BasicTextField(
                        state = textFieldState,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                        cursorBrush = SolidColor(cs.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        onKeyboardAction = { focusManager.clearFocus() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )
                }
                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = fadeIn(tween(AppMotion.AOIGRAM_CLEAR_MS, easing = AppMotion.EaseOutQuint)) +
                        scaleIn(tween(AppMotion.AOIGRAM_CLEAR_MS, easing = AppMotion.EaseOutQuint), initialScale = 0.6f),
                    exit = fadeOut(tween(180, easing = AppMotion.EaseOutQuint)) +
                        scaleOut(tween(180, easing = AppMotion.EaseOutQuint), targetScale = 0.6f),
                ) {
                    IconButton(onClick = hapticClick { onQueryChange("") }, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            if (actions != null) {
                Row(
                    modifier = Modifier
                        .height(FloatingBarHeight)
                        .barGlass(backdrop = backdrop, shape = CircleShape, containerColor = cs.surfaceContainer)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
                        actions()
                    }
                }
            }
        }
    }
}

/**
 * Floating top bar whose trailing actions pill morphs in-place into a search field
 * (Aoigram SimpleActionBar style, 380ms EaseOutQuint) while preserving MeowBox's
 * title glass pill and blur/liquid glass surface unchanged.
 */
@Composable
fun FloatingMorphTopBar(
    searchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchPlaceholder: String,
    onSearchClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val brush = remember(cs.background) { topScrim(cs.background) }
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val fadeExtra = 24.dp
    val statusTop = stableStatusBarTopPadding()

    LaunchedEffect(searchActive) {
        if (searchActive) focusRequester.requestFocus()
    }

    val showBack = searchActive || onBack != null
    val backAction: () -> Unit = {
        if (searchActive) {
            focusManager.clearFocus()
            onSearchClose()
        } else {
            onBack?.invoke()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(brush, size = Size(size.width, size.height + fadeExtra.toPx()))
            }
            .padding(top = statusTop + FloatingBarTopPadding)
            .padding(horizontal = FloatingBarHorizontalPadding),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = showBack,
                enter = fadeIn(tween(AppMotion.AOIGRAM_TOOLBAR_MS, easing = AppMotion.EaseOutQuint)) +
                    scaleIn(tween(AppMotion.AOIGRAM_TOOLBAR_MS, easing = AppMotion.EaseOutQuint), initialScale = 0.72f) +
                    expandHorizontally(
                        animationSpec = tween(AppMotion.AOIGRAM_TOOLBAR_MS, easing = AppMotion.EaseOutQuint),
                        expandFrom = Alignment.Start,
                    ),
                exit = fadeOut(tween(200, easing = AppMotion.EaseOutQuint)) +
                    scaleOut(tween(220, easing = AppMotion.EaseOutQuint), targetScale = 0.72f) +
                    shrinkHorizontally(
                        animationSpec = tween(AppMotion.AOIGRAM_TOOLBAR_MS, easing = AppMotion.EaseOutQuint),
                        shrinkTowards = Alignment.Start,
                    ),
            ) {
                FloatingGlassButton(
                    contentDescription = "Back",
                    onClick = backAction,
                    backdrop = backdrop,
                    size = FloatingBarHeight,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = cs.onSurface)
                }
            }

            if (!searchActive) {
                if (!title.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(FloatingBarHeight)
                            .barGlass(backdrop = backdrop, shape = CircleShape, containerColor = cs.surfaceContainer)
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
                            ProvideTextStyle(MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Row(
                modifier = Modifier
                    .then(if (searchActive) Modifier.weight(1f) else Modifier)
                    .height(FloatingBarHeight)
                    .animateContentSize(
                        animationSpec = tween(
                            durationMillis = AppMotion.AOIGRAM_TOOLBAR_MS,
                            easing = AppMotion.EaseOutQuint,
                        ),
                    )
                    .barGlass(backdrop = backdrop, shape = CircleShape, containerColor = cs.surfaceContainer)
                    .padding(
                        start = if (searchActive) 16.dp else 4.dp,
                        end = if (searchActive) 6.dp else 4.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (searchActive) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = searchPlaceholder,
                                style = MaterialTheme.typography.bodyLarge,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val textFieldState = rememberTextFieldState(initialText = searchQuery)
                        LaunchedEffect(textFieldState) {
                            snapshotFlow { textFieldState.text.toString() }.collect { current ->
                                if (current != searchQuery) onSearchQueryChange(current)
                            }
                        }
                        LaunchedEffect(searchQuery) {
                            if (textFieldState.text.toString() != searchQuery) {
                                textFieldState.setTextAndPlaceCursorAtEnd(searchQuery)
                            }
                        }
                        BasicTextField(
                            state = textFieldState,
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                            cursorBrush = SolidColor(cs.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            onKeyboardAction = { focusManager.clearFocus() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                        )
                    }
                    AnimatedVisibility(
                        visible = searchQuery.isNotEmpty(),
                        enter = fadeIn(tween(AppMotion.AOIGRAM_CLEAR_MS, easing = AppMotion.EaseOutQuint)) +
                            scaleIn(tween(AppMotion.AOIGRAM_CLEAR_MS, easing = AppMotion.EaseOutQuint), initialScale = 0.6f),
                        exit = fadeOut(tween(180, easing = AppMotion.EaseOutQuint)) +
                            scaleOut(tween(180, easing = AppMotion.EaseOutQuint), targetScale = 0.6f),
                    ) {
                        IconButton(onClick = hapticClick { onSearchQueryChange("") }, shapes = IconButtonDefaults.shapes()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = cs.onSurfaceVariant,
                            )
                        }
                    }
                } else if (actions != null) {
                    CompositionLocalProvider(LocalContentColor provides cs.onSurface) {
                        actions()
                    }
                }
            }
        }
    }
}

private val FloatingGlassMenuRadius = 23.dp

/**
 * Aoigram SimpleActionBarMenuOverlay-style floating pill menu that grows out of the
 * toolbar anchor pill with a 23dp rounded surface, low-bouncy spring scale, and smooth
 * dismiss animation while reusing MeowBox's existing barGlass rendering.
 */
@Composable
fun FloatingGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scaleAnim = remember { Animatable(0.35f) }
    val alphaAnim = remember { Animatable(0f) }
    var visibleInPopup by remember { mutableStateOf(expanded) }

    LaunchedEffect(expanded) {
        if (expanded) {
            visibleInPopup = true
            launch {
                alphaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(180, easing = AppMotion.EaseOutQuint),
                )
            }
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = 480f,
                ),
            )
        } else if (visibleInPopup) {
            launch {
                scaleAnim.animateTo(
                    targetValue = 0.82f,
                    animationSpec = tween(160, easing = AppMotion.EaseOutQuint),
                )
            }
            alphaAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(150, easing = AppMotion.EaseOutQuint),
            )
            scaleAnim.snapTo(0.35f)
            visibleInPopup = false
        }
    }

    if (!visibleInPopup) return

    val cs = MaterialTheme.colorScheme
    val isDark = cs.background.luminance() < 0.5f
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val density = LocalDensity.current
    val menuShape = remember { RoundedCornerShape(FloatingGlassMenuRadius) }
    val popupOffsetY = remember(density) { with(density) { 6.dp.roundToPx() } }

    Popup(
        alignment = Alignment.TopEnd,
        offset = IntOffset(0, popupOffsetY),
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        val scale = scaleAnim.value
        val alpha = alphaAnim.value
        Column(
            modifier = modifier
                .graphicsLayer {
                    transformOrigin = TransformOrigin(if (isLtr) 1f else 0f, 0f)
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .dropShadow(
                    shape = menuShape,
                    shadow = Shadow(
                        radius = 18.dp,
                        color = Color.Black,
                        alpha = if (isDark) 0.30f else 0.14f,
                    ),
                )
                .width(IntrinsicSize.Max)
                .widthIn(min = 148.dp, max = 280.dp)
                .barGlass(
                    backdrop = backdrop,
                    shape = menuShape,
                    containerColor = cs.surfaceContainerHigh,
                    strokeCornerRadius = FloatingGlassMenuRadius,
                )
                .clip(menuShape)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 6.dp),
            content = content,
        )
    }
}

@Composable
fun FloatingGlassMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    isDestructive: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val contentColor = when {
        !enabled -> cs.onSurface.copy(alpha = 0.38f)
        isDestructive -> cs.error
        else -> cs.onSurface
    }
    val iconColor = when {
        !enabled -> cs.onSurface.copy(alpha = 0.38f)
        isDestructive -> cs.error
        else -> cs.onSurfaceVariant
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 44.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leadingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides iconColor) {
                Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                    leadingIcon()
                }
            }
        }
        Box(modifier = Modifier.weight(1f)) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)) {
                    text()
                }
            }
        }
        if (trailingIcon != null) {
            CompositionLocalProvider(LocalContentColor provides iconColor) {
                Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    trailingIcon()
                }
            }
        }
    }
}

@Composable
fun FloatingGlassMenuDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 14.dp, vertical = 4.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
    )
}

/**
 * Aoigram PillBulletinLayout / Bulletin style floating glass toast replacement for SnackbarHost.
 * Supports spring pop-in, horizontal swipe-to-dismiss, optional action pill, and reuses MeowBox's
 * existing barGlass surface.
 */
@Composable
fun FloatingBulletinHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
) {
    val cs = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val bulletinShape = remember { RoundedCornerShape(26.dp) }

    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        val enterAnim = remember(data) { Animatable(0f) }
        val swipeOffsetX = remember(data) { Animatable(0f) }
        val dismissThresholdPx = remember(density) { with(density) { 96.dp.toPx() } }

        LaunchedEffect(data) {
            enterAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = 460f,
                ),
            )
        }

        val progress = enterAnim.value
        val dragAlpha = (1f - abs(swipeOffsetX.value) / (dismissThresholdPx * 2f)).coerceIn(0f, 1f)

        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .widthIn(max = 420.dp)
                .graphicsLayer {
                    val scale = 0.88f + 0.12f * progress
                    scaleX = scale
                    scaleY = scale
                    translationY = (1f - progress) * with(density) { 20.dp.toPx() }
                    translationX = swipeOffsetX.value
                    alpha = (progress.coerceIn(0f, 1f)) * dragAlpha
                }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch { swipeOffsetX.snapTo(swipeOffsetX.value + delta) }
                    },
                    onDragStopped = { velocity ->
                        if (abs(swipeOffsetX.value) > dismissThresholdPx || abs(velocity) > 900f) {
                            data.dismiss()
                        } else {
                            scope.launch {
                                swipeOffsetX.animateTo(
                                    0f,
                                    spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium),
                                )
                            }
                        }
                    },
                )
                .barGlass(
                    backdrop = backdrop,
                    shape = bulletinShape,
                    containerColor = cs.surfaceContainerHigh,
                    strokeCornerRadius = 26.dp,
                )
                .clip(bulletinShape)
                .padding(start = 12.dp, end = if (data.visuals.actionLabel != null) 8.dp else 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = data.visuals.message,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = cs.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            data.visuals.actionLabel?.let { actionLabel ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(cs.primary.copy(alpha = 0.16f))
                        .clickable(role = Role.Button, onClick = hapticClick { data.performAction() })
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = cs.primary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Aoigram AnimatedTextView-style rolling number text that animates changing digits smoothly
 * with tabular numerals (tnum) to avoid horizontal layout jitter.
 */
@Composable
fun RollingNumberText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelMedium,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight? = null,
) {
    val resolvedStyle = remember(style, fontWeight) {
        style.copy(
            fontFeatureSettings = "tnum",
            fontWeight = fontWeight ?: style.fontWeight,
        )
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        text.forEachIndexed { index, ch ->
            if (ch.isDigit()) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = {
                        (
                            slideInVertically(tween(220, easing = AppMotion.EaseOutQuint)) { it / 2 } +
                                fadeIn(tween(180, easing = AppMotion.EaseOutQuint))
                            )
                            .togetherWith(
                                slideOutVertically(tween(200, easing = AppMotion.EaseOutQuint)) { -it / 2 } +
                                    fadeOut(tween(140, easing = AppMotion.EaseOutQuint)),
                            )
                    },
                    label = "rollingDigit_$index",
                ) { digit ->
                    Text(
                        text = digit.toString(),
                        style = resolvedStyle,
                        color = color,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            } else {
                Text(
                    text = ch.toString(),
                    style = resolvedStyle,
                    color = color,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
fun <T> FloatingTabBar(
    items: List<T>,
    selectedIndex: () -> Int,
    onSelected: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = LocalBlurBackdrop.current,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    activeContentColor: Color = indicatorColor,
    tabMinWidth: Dp = 76.dp,
    iconContent: @Composable (item: T, index: Int) -> Unit,
    labelContent: @Composable (item: T, index: Int) -> Unit,
) {
    val appearance by Appearance.settings.collectAsStateWithLifecycle()
    val glassStyle = resolveGlassStyle(backdrop, appearance.barEffect)
    if (glassStyle == GlassStyle.Liquid && backdrop != null) {
        LiquidFloatingTabBar(
            items = items,
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            backdrop = backdrop,
            modifier = modifier,
            containerColor = containerColor,
            indicatorColor = indicatorColor,
            contentColor = contentColor,
            activeContentColor = activeContentColor,
            tabMinWidth = tabMinWidth,
            iconContent = iconContent,
            labelContent = labelContent,
        )
        return
    }

    val pillShape = CircleShape
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val scope = rememberCoroutineScope()
    val performHaptic = rememberHapticAction()
    val tabsCount = items.size

    var tabWidthPx by remember { mutableFloatStateOf(0f) }
    var totalWidthPx by remember { mutableFloatStateOf(0f) }
    var isPressed by remember { mutableStateOf(false) }

    val pillPressScale by animateFloatAsState(
        targetValue = if (isPressed) 1.019f else 1f,
        animationSpec = tween(AppMotion.AOIGRAM_TAB_SCALE_MS, easing = AppMotion.EaseOutQuint),
        label = "floatingTabBarPressScale",
    )

    val offsetAnimation = remember { Animatable(0f) }
    val rubberBandPx = with(density) { 4.dp.toPx() }
    val panelOffset by remember(rubberBandPx) {
        derivedStateOf {
            if (totalWidthPx == 0f) {
                0f
            } else {
                val fraction = (offsetAnimation.value / totalWidthPx).coerceIn(-1f, 1f)
                rubberBandPx * fraction.sign * EaseOut.transform(abs(fraction))
            }
        }
    }

    var currentIndex by remember { mutableIntStateOf(selectedIndex().coerceIn(0, (tabsCount - 1).coerceAtLeast(0))) }
    val selectedIndexUpdated by rememberUpdatedState(selectedIndex)
    val onSelectedUpdated by rememberUpdatedState(onSelected)

    val valueAnimation = remember { Animatable(currentIndex.toFloat()) }
    // Aoigram MainTabsLayout spring: low-bouncy glide on tab indicator
    val valueSpec = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = 550f,
            visibilityThreshold = 0.001f,
        )
    }
    val settleSpec = remember { spring<Float>(Spring.DampingRatioLowBouncy, 360f, 0.5f) }

    fun indexAt(positionX: Float): Int {
        if (tabWidthPx == 0f) return currentIndex
        val horizontalPaddingPx = with(density) { 4.dp.toPx() }
        val logicalX = if (isLtr) positionX else totalWidthPx - positionX
        return ((logicalX - horizontalPaddingPx) / tabWidthPx).toInt().coerceIn(0, tabsCount - 1)
    }

    fun settleOffset() {
        scope.launch { offsetAnimation.animateTo(0f, settleSpec) }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { selectedIndexUpdated() }.collectLatest { index ->
            val safe = index.coerceIn(0, (tabsCount - 1).coerceAtLeast(0))
            if (currentIndex != safe) {
                currentIndex = safe
                valueAnimation.animateTo(safe.toFloat(), valueSpec)
            }
        }
    }

    fun activateTab(index: Int) {
        if (currentIndex != index) {
            performHaptic()
            currentIndex = index
            onSelectedUpdated(index)
        }
        scope.launch { valueAnimation.animateTo(index.toFloat(), valueSpec) }
    }

    val dragModifier = Modifier.pointerInput(tabsCount, isLtr) {
        inspectDragGestures(
            onDragStart = { down ->
                isPressed = true
                scope.launch { valueAnimation.animateTo(indexAt(down.position.x).toFloat(), valueSpec) }
            },
            onDragEnd = {
                isPressed = false
                val target = valueAnimation.targetValue.roundToInt().coerceIn(0, tabsCount - 1)
                if (currentIndex != target) {
                    performHaptic()
                    currentIndex = target
                    onSelectedUpdated(target)
                }
                scope.launch { valueAnimation.animateTo(target.toFloat(), valueSpec) }
                settleOffset()
            },
            onDragCancel = {
                isPressed = false
                scope.launch { valueAnimation.animateTo(currentIndex.toFloat(), valueSpec) }
                settleOffset()
            },
        ) { change, dragAmount ->
            val inside = change.position.x in 0f..totalWidthPx && change.previousPosition.x in 0f..totalWidthPx
            if (inside && tabWidthPx > 0f && dragAmount.x != 0f) {
                val next = (valueAnimation.targetValue + dragAmount.x / tabWidthPx * if (isLtr) 1f else -1f)
                    .coerceIn(0f, (tabsCount - 1).toFloat())
                scope.launch { valueAnimation.animateTo(next, valueSpec) }
                scope.launch { offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x) }
            }
        }
    }

    val tabsContent: @Composable RowScope.(Color) -> Unit = { color ->
        CompositionLocalProvider(LocalContentColor provides color) {
            items.forEachIndexed { index, item ->
                val isSelected = index == currentIndex
                val tabScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 1f,
                    animationSpec = tween(320, easing = AppMotion.EaseOutQuint),
                    label = "floatingTabItemScale",
                )
                Column(
                    modifier = Modifier
                        .defaultMinSize(minWidth = tabMinWidth)
                        .semantics(mergeDescendants = true) {
                            selected = isSelected
                            role = Role.Tab
                            onClick {
                                activateTab(index)
                                true
                            }
                        }
                        .fillMaxHeight()
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = tabScale
                            scaleY = tabScale
                        },
                    verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    iconContent(item, index)
                    labelContent(item, index)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .width(IntrinsicSize.Min)
            .graphicsLayer {
                scaleX = pillPressScale
                scaleY = pillPressScale
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .onGloballyPositioned { coords ->
                    totalWidthPx = coords.size.width.toFloat()
                    val contentWidthPx = totalWidthPx - with(density) { 8.dp.toPx() }
                    tabWidthPx = (contentWidthPx / tabsCount).coerceAtLeast(0f)
                }
                .graphicsLayer { translationX = panelOffset }
                .barGlass(backdrop = backdrop, shape = pillShape, containerColor = containerColor, style = resolveGlassStyle(backdrop, BarEffect.BLUR))
                .then(dragModifier)
                .height(FloatingTabBarHeight)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabsContent(contentColor)
        }

        if (tabWidthPx > 0f) {
            val tabWidthDp = with(density) { tabWidthPx.toDp() }
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .graphicsLayer {
                        val progressOffset = valueAnimation.value * tabWidthPx
                        translationX = if (isLtr) progressOffset + panelOffset else -progressOffset + panelOffset
                    }
                    .clip(pillShape)
                    .background(indicatorColor.copy(alpha = 0.15f), pillShape)
                    .height(FloatingTabBarHeight - 8.dp)
                    .width(tabWidthDp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier
                        .clearAndSetSemantics {}
                        .wrapContentWidth(align = Alignment.Start, unbounded = true)
                        .requiredWidth(with(density) { (totalWidthPx - 8.dp.toPx()).toDp() })
                        .height(FloatingTabBarHeight - 8.dp)
                        .graphicsLayer {
                            val progressOffset = valueAnimation.value * tabWidthPx
                            translationX = if (isLtr) -progressOffset else progressOffset
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabsContent(activeContentColor)
                }
            }
        }
    }
}

internal suspend fun PointerInputScope.inspectDragGestures(
    onDragStart: (down: PointerInputChange) -> Unit = {},
    onDragEnd: (change: PointerInputChange) -> Unit = {},
    onDragCancel: () -> Unit = {},
    onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit,
) {
    awaitEachGesture {
        val initialDown = awaitFirstDown(false, PointerEventPass.Initial)
        val down = awaitFirstDown(false)
        onDragStart(down)
        onDrag(initialDown, Offset.Zero)
        val upEvent = drag(
            pointerId = initialDown.id,
            onDrag = { onDrag(it, it.positionChange()) },
        )
        if (upEvent == null) {
            onDragCancel()
        } else {
            onDragEnd(upEvent)
        }
    }
}

private suspend inline fun AwaitPointerEventScope.drag(
    pointerId: PointerId,
    onDrag: (PointerInputChange) -> Unit,
): PointerInputChange? {
    val isPointerUp = currentEvent.changes.fastFirstOrNull { it.id == pointerId }?.pressed != true
    if (isPointerUp) return null
    var pointer = pointerId
    while (true) {
        val change = awaitDragOrUp(pointer) ?: return null
        if (change.isConsumed) return null
        if (change.changedToUpIgnoreConsumed()) return change
        onDrag(change)
        pointer = change.id
    }
}

private suspend inline fun AwaitPointerEventScope.awaitDragOrUp(pointerId: PointerId): PointerInputChange? {
    var pointer = pointerId
    while (true) {
        val event = awaitPointerEvent()
        val dragEvent = event.changes.fastFirstOrNull { it.id == pointer } ?: return null
        if (dragEvent.changedToUpIgnoreConsumed()) {
            val otherDown = event.changes.fastFirstOrNull { it.pressed }
            if (otherDown == null) {
                return dragEvent
            } else {
                pointer = otherDown.id
            }
        } else {
            val hasDragged = dragEvent.previousPosition != dragEvent.position
            if (hasDragged) return dragEvent
        }
    }
}
