package io.nekohasekai.sagernet.ui.components

import android.os.SystemClock
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay

object AppMotion {
    const val FADE_OUT_MS = 90
    const val FADE_IN_MS = 210
    const val SHARED_AXIS_MS = 300
    const val FADE_THROUGH_SCALE_MS = 300
    const val IMAGE_CROSSFADE_MS = 180

    const val SHARED_AXIS_SLIDE_DP = 30
    const val FADE_THROUGH_START_SCALE = 0.92f
    const val AOIGRAM_TOOLBAR_MS = 380
    const val AOIGRAM_CLEAR_MS = 250
    const val AOIGRAM_TAB_SCALE_MS = 380

    val EaseOutQuint = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    private val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    private val fadeThroughEnter: EnterTransition =
        fadeIn(tween(FADE_IN_MS, delayMillis = FADE_OUT_MS, easing = LinearOutSlowInEasing)) +
            scaleIn(
                tween(FADE_THROUGH_SCALE_MS, delayMillis = FADE_OUT_MS, easing = EmphasizedDecelerate),
                initialScale = FADE_THROUGH_START_SCALE,
            )
    private val fadeThroughExit: ExitTransition =
        fadeOut(tween(FADE_OUT_MS, easing = FastOutLinearInEasing))

    fun fadeThrough(): ContentTransform = ContentTransform(fadeThroughEnter, fadeThroughExit, sizeTransform = SizeTransform(clip = false))

    fun toolbarSearchMorph(expanding: Boolean): ContentTransform = if (expanding) {
        ContentTransform(
            targetContentEnter =
                fadeIn(tween(AOIGRAM_TOOLBAR_MS / 2, easing = EaseOutQuint)) +
                    expandHorizontally(
                        animationSpec = tween(AOIGRAM_TOOLBAR_MS, easing = EaseOutQuint),
                        expandFrom = androidx.compose.ui.Alignment.End,
                    ),
            initialContentExit = fadeOut(tween(140, easing = FastOutLinearInEasing)),
            sizeTransform = SizeTransform(clip = false),
        )
    } else {
        ContentTransform(
            targetContentEnter = fadeIn(tween(220, delayMillis = 60, easing = EaseOutQuint)),
            initialContentExit =
                fadeOut(tween(180, easing = EaseOutQuint)) +
                    shrinkHorizontally(
                        animationSpec = tween(AOIGRAM_TOOLBAR_MS, easing = EaseOutQuint),
                        shrinkTowards = androidx.compose.ui.Alignment.End,
                    ),
            sizeTransform = SizeTransform(clip = false),
        )
    }

    fun crossfade(m: MotionScheme): ContentTransform = ContentTransform(
        fadeIn(m.fastEffectsSpec<Float>()),
        fadeOut(m.fastEffectsSpec<Float>()),
        sizeTransform = SizeTransform(clip = false),
    )

    fun pop(m: MotionScheme): ContentTransform = ContentTransform(
        fadeIn(m.defaultEffectsSpec<Float>()) +
            scaleIn(m.defaultSpatialSpec<Float>(), initialScale = FADE_THROUGH_START_SCALE),
        fadeOut(m.fastEffectsSpec<Float>()) +
            scaleOut(m.fastSpatialSpec<Float>(), targetScale = FADE_THROUGH_START_SCALE),
        sizeTransform = SizeTransform(clip = false),
    )

    fun sharedAxisXEnter(
        forward: Boolean,
        slidePx: Int,
    ): EnterTransition = fadeIn(tween(FADE_IN_MS, delayMillis = FADE_OUT_MS, easing = LinearOutSlowInEasing)) +
        slideInHorizontally(tween(SHARED_AXIS_MS, easing = FastOutSlowInEasing)) {
            if (forward) slidePx else -slidePx
        }

    fun sharedAxisXExit(
        forward: Boolean,
        slidePx: Int,
    ): ExitTransition = fadeOut(tween(FADE_OUT_MS, easing = FastOutLinearInEasing)) +
        slideOutHorizontally(tween(SHARED_AXIS_MS, easing = FastOutSlowInEasing)) {
            if (forward) -slidePx else slidePx
        }

    fun sharedAxisX(
        forward: Boolean,
        slidePx: Int,
    ): ContentTransform = ContentTransform(
        targetContentEnter = sharedAxisXEnter(forward = forward, slidePx = slidePx),
        initialContentExit = sharedAxisXExit(forward = forward, slidePx = slidePx),
        sizeTransform = SizeTransform(clip = false),
    )

    @Composable
    fun fadeEnter(): EnterTransition = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec<Float>())

    @Composable
    fun fadeExit(): ExitTransition = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec<Float>())

    @Composable
    fun popEnter(): EnterTransition {
        val m = MaterialTheme.motionScheme
        return fadeIn(m.defaultEffectsSpec<Float>()) +
            scaleIn(m.defaultSpatialSpec<Float>(), initialScale = FADE_THROUGH_START_SCALE)
    }

    @Composable
    fun popExit(): ExitTransition {
        val m = MaterialTheme.motionScheme
        return fadeOut(m.fastEffectsSpec<Float>()) +
            scaleOut(m.fastSpatialSpec<Float>(), targetScale = FADE_THROUGH_START_SCALE)
    }

    @Composable
    fun expandEnter(): EnterTransition {
        val m = MaterialTheme.motionScheme
        return fadeIn(m.defaultEffectsSpec<Float>()) + expandVertically(m.defaultSpatialSpec<IntSize>())
    }

    @Composable
    fun expandExit(): ExitTransition {
        val m = MaterialTheme.motionScheme
        return fadeOut(m.fastEffectsSpec<Float>()) + shrinkVertically(m.fastSpatialSpec<IntSize>())
    }

    @Composable
    fun expandHorizontalEnter(): EnterTransition {
        val m = MaterialTheme.motionScheme
        return fadeIn(m.defaultEffectsSpec<Float>()) + expandHorizontally(m.defaultSpatialSpec<IntSize>())
    }

    @Composable
    fun expandHorizontalExit(): ExitTransition {
        val m = MaterialTheme.motionScheme
        return fadeOut(m.fastEffectsSpec<Float>()) + shrinkHorizontally(m.fastSpatialSpec<IntSize>())
    }

    @Composable
    fun slideInEnd(): EnterTransition = slideInHorizontally(tween(SHARED_AXIS_MS, easing = EmphasizedDecelerate)) { it }

    @Composable
    fun slideOutEnd(): ExitTransition = slideOutHorizontally(tween(FADE_IN_MS, easing = EmphasizedAccelerate)) { it }

    @Composable
    fun slideInBottom(): EnterTransition {
        val m = MaterialTheme.motionScheme
        return fadeIn(m.defaultEffectsSpec<Float>()) +
            slideInVertically(m.defaultSpatialSpec<IntOffset>()) { it / 2 }
    }

    @Composable
    fun slideOutBottom(): ExitTransition {
        val m = MaterialTheme.motionScheme
        return fadeOut(m.fastEffectsSpec<Float>()) +
            slideOutVertically(m.fastSpatialSpec<IntOffset>()) { it / 2 }
    }
}

@Composable
fun LazyItemScope.animateItemExpressive(): Modifier {
    val m = MaterialTheme.motionScheme
    return Modifier.animateItem(
        fadeInSpec = m.defaultEffectsSpec<Float>(),
        placementSpec = m.defaultSpatialSpec<IntOffset>(),
        fadeOutSpec = m.fastEffectsSpec<Float>(),
    )
}

private const val SKELETON_MIN_VISIBLE_MS = 220L

@Composable
fun <P> rememberHeldPhase(
    target: P,
    loadingPhase: P,
): P {
    var shown by remember { mutableStateOf(target) }
    var loadingSince by remember { mutableLongStateOf(SystemClock.uptimeMillis()) }
    LaunchedEffect(target) {
        if (target == loadingPhase) {
            if (shown != loadingPhase) loadingSince = SystemClock.uptimeMillis()
        } else if (shown == loadingPhase) {
            val remaining = SKELETON_MIN_VISIBLE_MS - (SystemClock.uptimeMillis() - loadingSince)
            if (remaining > 0L) delay(remaining)
        }
        shown = target
    }
    return shown
}
