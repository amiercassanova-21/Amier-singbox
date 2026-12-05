package io.nekohasekai.sagernet.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import io.nekohasekai.sagernet.ui.theme.Appearance
import kotlinx.coroutines.channels.Channel
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridItemInfo
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridItemScope
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

fun <T> List<T>.moveItem(fromIndex: Int, toIndex: Int): List<T> {
    if (fromIndex == toIndex || fromIndex !in indices || toIndex !in indices) return this
    return toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
}

@Composable
fun rememberDragDropState(
    listState: LazyListState,
    headerCount: Int = 0,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    onDragEnd: () -> Unit = {},
): DragDropState {
    val haptic = LocalHapticFeedback.current
    val currentHeaderCount by rememberUpdatedState(headerCount)
    val currentOnMove by rememberUpdatedState(onMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    val state = remember(listState) {
        DragDropState(
            listState = listState,
            headerCountProvider = { currentHeaderCount },
            onMove = { from, to -> currentOnMove(from, to) },
            onDragEnd = { currentOnDragEnd() },
            onHaptic = { type ->
                if (Appearance.settings.value.hapticsEnabled) {
                    haptic.performHapticFeedback(type)
                }
            },
        )
    }

    LaunchedEffect(state) {
        while (true) {
            val delta = state.scrollChannel.receive()
            listState.scrollBy(delta)
        }
    }

    return state
}

class DragDropState internal constructor(
    val listState: LazyListState,
    private val headerCountProvider: () -> Int,
    private val onMove: (Int, Int) -> Unit,
    private val onDragEnd: () -> Unit,
    private val onHaptic: (HapticFeedbackType) -> Unit,
) {
    var draggedIndex by mutableStateOf<Int?>(null)
        private set

    private var draggedDistance by mutableFloatStateOf(0f)
    private var initialDraggedItemOffset by mutableIntStateOf(0)
    private var initialDraggedItemSize by mutableIntStateOf(0)
    private var hasMoved = false

    internal val scrollChannel = Channel<Float>(Channel.CONFLATED)

    private val currentLazyItemInfo: LazyListItemInfo?
        get() {
            val idx = draggedIndex ?: return null
            val targetLazyIndex = idx + headerCountProvider()
            return listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetLazyIndex }
        }

    val draggedItemOffset: Float
        get() {
            val currentInfo = currentLazyItemInfo ?: return 0f
            return (initialDraggedItemOffset + draggedDistance) - currentInfo.offset
        }

    internal fun onDragStart(offset: Offset) {
        val headerCount = headerCountProvider()
        val adjustedY = offset.y.toInt() - listState.layoutInfo.beforeContentPadding
        val hit = listState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.index >= headerCount && adjustedY in item.offset..(item.offset + item.size)
        } ?: return

        draggedIndex = hit.index - headerCount
        initialDraggedItemOffset = hit.offset
        initialDraggedItemSize = hit.size
        draggedDistance = 0f
        hasMoved = false
        onHaptic(HapticFeedbackType.LongPress)
    }

    internal fun onDrag(dragAmount: Offset) {
        val currentDataIndex = draggedIndex ?: return
        draggedDistance += dragAmount.y

        val headerCount = headerCountProvider()
        val currentLazyIndex = currentDataIndex + headerCount
        val startOffset = initialDraggedItemOffset + draggedDistance
        val endOffset = startOffset + initialDraggedItemSize
        val middleOffset = (startOffset + endOffset) / 2f

        val targetItem = listState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.index >= headerCount &&
                item.index != currentLazyIndex &&
                middleOffset >= item.offset &&
                middleOffset <= item.offset + item.size
        }

        if (targetItem != null) {
            val targetDataIndex = targetItem.index - headerCount
            if (targetDataIndex >= 0 && targetDataIndex != currentDataIndex) {
                onMove(currentDataIndex, targetDataIndex)
                draggedIndex = targetDataIndex
                hasMoved = true
                onHaptic(HapticFeedbackType.SegmentTick)
            }
        } else {
            val overscroll = computeOverscroll(startOffset, endOffset)
            if (overscroll != 0f) {
                scrollChannel.trySend(overscroll)
            }
        }
    }

    internal fun onDragInterrupted() {
        val shouldCommit = draggedIndex != null && hasMoved
        draggedIndex = null
        draggedDistance = 0f
        initialDraggedItemOffset = 0
        initialDraggedItemSize = 0
        hasMoved = false
        if (shouldCommit) {
            onDragEnd()
        }
    }

    private fun computeOverscroll(startOffset: Float, endOffset: Float): Float {
        val layoutInfo = listState.layoutInfo
        val margin = 96f
        val topThreshold = layoutInfo.viewportStartOffset + margin
        val bottomThreshold = layoutInfo.viewportEndOffset - margin
        return when {
            endOffset > bottomThreshold && listState.canScrollForward ->
                ((endOffset - bottomThreshold) * 0.25f).coerceIn(4f, 28f)

            startOffset < topThreshold && listState.canScrollBackward ->
                ((startOffset - topThreshold) * 0.25f).coerceIn(-28f, -4f)

            else -> 0f
        }
    }
}

fun Modifier.dragContainer(
    dragDropState: DragDropState,
    enabled: Boolean = true,
): Modifier = if (!enabled) {
    this
} else {
    pointerInput(dragDropState) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset -> dragDropState.onDragStart(offset) },
            onDrag = { change, offset ->
                change.consume()
                dragDropState.onDrag(offset)
            },
            onDragEnd = { dragDropState.onDragInterrupted() },
            onDragCancel = { dragDropState.onDragInterrupted() },
        )
    }
}

@Composable
fun LazyItemScope.DraggableItem(
    dragDropState: DragDropState,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable (isDragging: Boolean) -> Unit,
) {
    val isDragging = index == dragDropState.draggedIndex
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.02f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dragItemScale",
    )
    val itemModifier = if (isDragging) {
        modifier
            .zIndex(1f)
            .graphicsLayer {
                translationY = dragDropState.draggedItemOffset
                scaleX = scale
                scaleY = scale
                alpha = 0.96f
            }
    } else {
        modifier
            .zIndex(0f)
            .then(animateItemExpressive())
    }
    Box(modifier = itemModifier) {
        content(isDragging)
    }
}

@Composable
fun rememberStaggeredDragDropState(
    gridState: LazyStaggeredGridState,
    headerCount: Int = 0,
    horizontalContentPaddingPx: Int = 0,
    onMove: (fromIndex: Int, toIndex: Int) -> Unit,
    onDragEnd: () -> Unit = {},
): StaggeredDragDropState {
    val haptic = LocalHapticFeedback.current
    val currentHeaderCount by rememberUpdatedState(headerCount)
    val currentHorizontalPadding by rememberUpdatedState(horizontalContentPaddingPx)
    val currentOnMove by rememberUpdatedState(onMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    val state = remember(gridState) {
        StaggeredDragDropState(
            gridState = gridState,
            headerCountProvider = { currentHeaderCount },
            horizontalPaddingProvider = { currentHorizontalPadding },
            onMove = { from, to -> currentOnMove(from, to) },
            onDragEnd = { currentOnDragEnd() },
            onHaptic = { type ->
                if (Appearance.settings.value.hapticsEnabled) {
                    haptic.performHapticFeedback(type)
                }
            },
        )
    }

    LaunchedEffect(state) {
        while (true) {
            val delta = state.scrollChannel.receive()
            gridState.scrollBy(delta)
        }
    }

    return state
}

class StaggeredDragDropState internal constructor(
    val gridState: LazyStaggeredGridState,
    private val headerCountProvider: () -> Int,
    private val horizontalPaddingProvider: () -> Int,
    private val onMove: (Int, Int) -> Unit,
    private val onDragEnd: () -> Unit,
    private val onHaptic: (HapticFeedbackType) -> Unit,
) {
    var draggedIndex by mutableStateOf<Int?>(null)
        private set

    private var draggedDelta by mutableStateOf(Offset.Zero)
    private var initialDraggedItemOffset by mutableStateOf(IntOffset.Zero)
    private var initialDraggedItemSize by mutableStateOf(IntSize.Zero)
    private var hasMoved = false

    internal val scrollChannel = Channel<Float>(Channel.CONFLATED)

    private val currentGridItemInfo: LazyStaggeredGridItemInfo?
        get() {
            val idx = draggedIndex ?: return null
            val targetGridIndex = idx + headerCountProvider()
            return gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetGridIndex }
        }

    val draggedItemOffset: Offset
        get() {
            val currentInfo = currentGridItemInfo ?: return Offset.Zero
            return Offset(
                x = (initialDraggedItemOffset.x + draggedDelta.x) - currentInfo.offset.x,
                y = (initialDraggedItemOffset.y + draggedDelta.y) - currentInfo.offset.y,
            )
        }

    internal fun onDragStart(offset: Offset) {
        val headerCount = headerCountProvider()
        val adjustedX = offset.x.toInt() - horizontalPaddingProvider()
        val adjustedY = offset.y.toInt() - gridState.layoutInfo.beforeContentPadding
        val hit = gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.index >= headerCount &&
                adjustedX in item.offset.x..(item.offset.x + item.size.width) &&
                adjustedY in item.offset.y..(item.offset.y + item.size.height)
        } ?: return

        draggedIndex = hit.index - headerCount
        initialDraggedItemOffset = hit.offset
        initialDraggedItemSize = hit.size
        draggedDelta = Offset.Zero
        hasMoved = false
        onHaptic(HapticFeedbackType.LongPress)
    }

    internal fun onDrag(dragAmount: Offset) {
        val currentDataIndex = draggedIndex ?: return
        draggedDelta += dragAmount

        val headerCount = headerCountProvider()
        val currentGridIndex = currentDataIndex + headerCount
        val startX = initialDraggedItemOffset.x + draggedDelta.x
        val startY = initialDraggedItemOffset.y + draggedDelta.y
        val centerX = startX + initialDraggedItemSize.width / 2f
        val centerY = startY + initialDraggedItemSize.height / 2f
        val endY = startY + initialDraggedItemSize.height

        val targetItem = gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            item.index >= headerCount &&
                item.index != currentGridIndex &&
                centerX >= item.offset.x &&
                centerX <= item.offset.x + item.size.width &&
                centerY >= item.offset.y &&
                centerY <= item.offset.y + item.size.height
        }

        if (targetItem != null) {
            val targetDataIndex = targetItem.index - headerCount
            if (targetDataIndex >= 0 && targetDataIndex != currentDataIndex) {
                onMove(currentDataIndex, targetDataIndex)
                draggedIndex = targetDataIndex
                hasMoved = true
                onHaptic(HapticFeedbackType.SegmentTick)
            }
        } else {
            val overscroll = computeOverscroll(startY, endY)
            if (overscroll != 0f) {
                scrollChannel.trySend(overscroll)
            }
        }
    }

    internal fun onDragInterrupted() {
        val shouldCommit = draggedIndex != null && hasMoved
        draggedIndex = null
        draggedDelta = Offset.Zero
        initialDraggedItemOffset = IntOffset.Zero
        initialDraggedItemSize = IntSize.Zero
        hasMoved = false
        if (shouldCommit) {
            onDragEnd()
        }
    }

    private fun computeOverscroll(startY: Float, endY: Float): Float {
        val layoutInfo = gridState.layoutInfo
        val margin = 96f
        val topThreshold = layoutInfo.viewportStartOffset + margin
        val bottomThreshold = layoutInfo.viewportEndOffset - margin
        return when {
            endY > bottomThreshold && gridState.canScrollForward ->
                ((endY - bottomThreshold) * 0.25f).coerceIn(4f, 28f)

            startY < topThreshold && gridState.canScrollBackward ->
                ((startY - topThreshold) * 0.25f).coerceIn(-28f, -4f)

            else -> 0f
        }
    }
}

fun Modifier.staggeredDragContainer(
    dragDropState: StaggeredDragDropState,
    enabled: Boolean = true,
): Modifier = if (!enabled) {
    this
} else {
    pointerInput(dragDropState) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset -> dragDropState.onDragStart(offset) },
            onDrag = { change, offset ->
                change.consume()
                dragDropState.onDrag(offset)
            },
            onDragEnd = { dragDropState.onDragInterrupted() },
            onDragCancel = { dragDropState.onDragInterrupted() },
        )
    }
}

@Composable
fun LazyStaggeredGridItemScope.StaggeredDraggableItem(
    dragDropState: StaggeredDragDropState,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable (isDragging: Boolean) -> Unit,
) {
    val isDragging = index == dragDropState.draggedIndex
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.03f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "staggeredDragItemScale",
    )
    val itemModifier = if (isDragging) {
        modifier
            .zIndex(1f)
            .graphicsLayer {
                val offset = dragDropState.draggedItemOffset
                translationX = offset.x
                translationY = offset.y
                scaleX = scale
                scaleY = scale
                alpha = 0.96f
            }
    } else {
        modifier
            .zIndex(0f)
            .animateItem()
    }
    Box(modifier = itemModifier) {
        content(isDragging)
    }
}
