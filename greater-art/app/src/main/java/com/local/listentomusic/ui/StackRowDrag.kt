package com.local.listentomusic.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first

internal val stackTrackVerticalInset = 2.dp

internal class LandingCard(val path: String, start: Float, val owner: StackRowDrag) {
    val position = Animatable(start)
}

/** Preview a drop without mutating the mix, even while the source scrolls off screen. */
internal class StackRowDrag(
    private val list: LazyListState,
    private val paths: List<String>,
    private val horizontal: Boolean = false,
    private val rtl: Boolean = false,
) {
    var source by mutableStateOf<String?>(null)
        private set
    private var finger by mutableFloatStateOf(0f)
    private var grab = 0f
    private var trackSize = 0
    private var previewDistance = 0
    val cardStart: Float get() = finger - grab
    private var target by mutableStateOf<String?>(null)
    private var moved by mutableStateOf(false)

    // Edge scrolling moves by pixels, so a drop or cancellation can sit between cards.
    // Pin a visible position rather than following the first card's key to the new order.
    fun stripStart(reveal: Int = -1): Int? {
        if (!horizontal) return null
        val layout = list.layoutInfo
        val first = layout.visibleItemsInfo.minByOrNull { kotlin.math.abs(it.offset) } ?: return null
        val gap = layout.mainAxisItemSpacing
        val count = ((layout.viewportSize.width + gap) / (first.size + gap).coerceAtLeast(1)).coerceAtLeast(1)
        return if (reveal < 0) first.index else first.index.coerceIn(reveal - count + 1, reveal)
    }

    private fun settleCards() {
        stripStart()?.let { list.requestScrollToItem(it) }
    }

    private fun hitTest() {
        val info = list.layoutInfo
        val center = if (horizontal) cardStart + trackSize / 2f else finger
        val hit = info.visibleItemsInfo.filter { it.key in paths }.minByOrNull {
            maxOf(it.offset - center, center - it.offset - it.size, 0f)
        }
        target = hit?.key as? String
    }

    private fun previewShift(index: Int): Int {
        val from = paths.indexOf(source)
        val to = paths.indexOf(target)
        return when {
            from < 0 || to < 0 -> 0
            index > from && index <= to -> -1
            index < from && index >= to -> 1
            else -> 0
        }
    }

    // Keep the animation keyed to the same drag through release. The neighbor's
    // new list index is its preview destination, even if it is still moving.
    @Composable
    fun neighborOffset(index: Int, landing: LandingCard?): () -> Float {
        val owner = landing?.owner ?: this
        val slot = key(owner) {
            animateFloatAsState((index + previewShift(index)).toFloat(), tween(115), label = "Stack insertion")
        }
        return { (slot.value - index) * owner.previewDistance }
    }

    @Composable
    fun ScrollAtEdge() {
        val edge = with(LocalDensity.current) { 56.dp.toPx() }
        LaunchedEffect(source) {
            fun edgeStep(): Float {
                if (source == null || !moved) return 0f
                val layout = list.layoutInfo
                val step = when {
                    finger < layout.viewportStartOffset + edge && list.canScrollBackward ->
                        finger - layout.viewportStartOffset - edge
                    finger > layout.viewportEndOffset - edge && list.canScrollForward ->
                        finger - layout.viewportEndOffset + edge
                    else -> return 0f
                }
                // Portrait includes tools beyond the valid drop targets.
                if (!horizontal && layout.visibleItemsInfo.any {
                        if (step < 0) it.key == paths.first() && it.offset >= layout.viewportStartOffset
                        else it.key == paths.last() && it.offset + it.size <= layout.viewportEndOffset
                    }) return 0f
                return step.coerceIn(-edge, edge)
            }
            while (source != null) {
                // No animation frames while the user holds still away from a scrollable edge.
                snapshotFlow { edgeStep() }.first { it != 0f }
                var last = withFrameNanos { it }
                while (source != null) {
                    val now = withFrameNanos { it }
                    val step = edgeStep()
                    if (step == 0f) break
                    val elapsed = (now - last).coerceAtMost(32_000_000L) / 1e9f
                    last = now
                    if (list.scrollBy(step * 11 * elapsed) != 0f) hitTest()
                }
            }
        }
    }

    @Composable
    fun Modifier.handle(path: String, released: ((Float) -> Unit)? = null, drop: (Int) -> Unit): Modifier {
        val container = LocalPinnableContainer.current
        val latestRelease by rememberUpdatedState(released)
        val latestDrop by rememberUpdatedState(drop)
        return pointerInput(this@StackRowDrag, path, container) {
            var pin: androidx.compose.ui.layout.PinnableContainer.PinnedHandle? = null
            fun end() {
                pin?.release()
                pin = null
                if (source == path) {
                    source = null
                    target = null
                }
            }
            try {
                detectDragGesturesAfterLongPress(
                    onDragStart = start@{ point ->
                        if (source != null) return@start
                        list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == path }?.let { row ->
                            pin = container?.pin()
                            moved = false
                            source = path
                            // LazyRow offsets are measured from the logical start of the strip.
                            grab = when {
                                !horizontal -> stackTrackVerticalInset.roundToPx() + point.y
                                rtl -> row.size - point.x
                                else -> point.x
                            }
                            trackSize = row.size
                            previewDistance = row.size + list.layoutInfo.mainAxisItemSpacing
                            finger = row.offset + grab
                            target = path
                        }
                    },
                    onDragCancel = {
                        if (source == path) {
                            if (moved) latestRelease?.invoke(cardStart)
                            end()
                            settleCards()
                        }
                    },
                    onDragEnd = finish@{
                        if (source != path) return@finish
                        val index = paths.indexOf(target)
                        if (moved) latestRelease?.invoke(cardStart)
                        end()
                        if (index < 0 || paths[index] == path) {
                            settleCards()
                        } else {
                            // Keep the viewport fixed when its first visible key changes index.
                            if (!horizontal) list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
                            latestDrop(index)
                        }
                    },
                ) move@{ change, delta ->
                    if (source != path) return@move
                    change.consume()
                    finger += when {
                        !horizontal -> delta.y
                        rtl -> -delta.x
                        else -> delta.x
                    }
                    moved = true
                    hitTest()
                }
            } finally {
                end()
            }
        }
    }
}
