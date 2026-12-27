package com.local.listentomusic.ui

import android.graphics.Bitmap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.TextButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.playback.StackPlayback
import com.local.listentomusic.playback.StackSlot
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaSpacing

internal enum class StackPanel { TOOLS, ALIGN }

internal fun moveTrackLabel(language: AppLanguage, left: Boolean) =
    if (left) scopedText(language, "Move left", "左移", "左へ", "Nach links", "Vers la gauche", "左移")
    else scopedText(language, "Move right", "右移", "右へ", "Nach rechts", "Vers la droite", "右移")

internal fun trackControlLabel(language: AppLanguage) = scopedText(language, "Track controls", "歌曲控制",
    "曲の設定", "Titelsteuerung", "Réglages de la piste", "歌曲控制")

internal fun waitingLabel(language: AppLanguage) =
    scopedText(language, "Waiting", "等候中", "待機中", "Warten", "En attente", "等緊")

@Composable
internal fun MixerDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onUndo: (() -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    Dialog(onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.safeDrawingPadding().padding(GaSpacing.md).widthIn(max = 536.dp),
            shape = RoundedCornerShape(GaRadius.chrome),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = GaSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(GaSpacing.sm),
                    content = content,
                )
                Column {
                    GaIconAction(Icons.Rounded.Close, uiText(language, "Close", "關閉"), onDismiss)
                    if (onUndo != null) GaIconAction(Icons.AutoMirrored.Rounded.Undo, uiText(language, "Undo", "復原"), onUndo)
                }
            }
        }
    }
}

@Composable
internal fun StackCardStrip(
    modifier: Modifier,
    slots: List<StackSlot>,
    primary: String?,
    language: AppLanguage,
    state: LazyListState,
    drag: StackRowDrag,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    active: Boolean,
    playing: Boolean,
    phase: (StackSlot) -> StackTrackPhase,
    progress: String?,
    review: Boolean,
    message: String?,
    moveNotice: String,
    onUndo: (() -> Unit)?,
    onPlay: () -> Unit,
    onAdd: () -> Unit,
    onSaved: () -> Unit,
    onPanel: (StackPanel) -> Unit,
    onTrack: (String) -> Unit,
    onMove: (Int, Int) -> Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val canAdd = slots.size < StackPlayback.MAX_TRACKS
    val compact = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() < 620.dp * fontScale }
    val alignLabel = if (review) uiText(language, "Review offsets", "檢視偏移") else
        scopedText(language, "Align", "對齊", "同期", "Abgleichen", "Aligner", "對齊")
    val startLabel = when {
        !active -> uiText(language, "Play together", "一齊播放")
        playing -> uiText(language, "Pause Stack", "暫停疊播")
        else -> uiText(language, "Play Stack", "播放疊播")
    }
    val position = when {
        message != null -> message
        progress != null -> progress
        onUndo != null -> moveNotice
        else -> "${slots.size} / ${StackPlayback.MAX_TRACKS}"
    }
    // A quiet mixing surface over the wallpaper. Do not change the video itself.
    Column(
        modifier.background(colors.surface.copy(alpha = .89f))
            .inspectElement("STACK_SCREEN", "Stack mixer")
            .padding(horizontal = GaSpacing.lg),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = onPlay, enabled = (active || slots.size >= 2) && progress == null,
                modifier = Modifier.heightIn(min = GaControl.touchTarget)
                    .inspectElement(if (active) "STACK_MASTER_PLAY" else "STACK_START_BUTTON", startLabel),
                contentPadding = PaddingValues(horizontal = GaSpacing.sm),
            ) {
                Icon(if (playing && active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (compact) startLabel else null)
                if (!compact) {
                    Spacer(Modifier.width(GaSpacing.xs))
                    Text(startLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (active && slots.size >= 2) {
                TextButton(
                    onClick = { onPanel(StackPanel.ALIGN) },
                    modifier = Modifier.heightIn(min = GaControl.touchTarget),
                    contentPadding = PaddingValues(horizontal = GaSpacing.sm),
                ) {
                    Icon(Icons.Rounded.GraphicEq, if (compact) alignLabel else null, Modifier.size(GaControl.icon))
                    if (!compact) {
                        Spacer(Modifier.width(GaSpacing.xs))
                        Text(alignLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Text(position, Modifier.weight(1f).padding(horizontal = GaSpacing.sm).semantics {
                if (onUndo != null) liveRegion = LiveRegionMode.Polite
            },
                textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
                color = if (message == null) colors.onSurfaceVariant else colors.error)
            if (onUndo != null) {
                val undo = uiText(language, "Undo", "復原")
                if (compact) GaIconAction(Icons.AutoMirrored.Rounded.Undo, undo, onUndo)
                else TextButton(onClick = onUndo) { Text(undo) }
            }
            if (canAdd) GaIconAction(Icons.Rounded.Add, uiText(language, "Add", "加入"), onAdd,
                Modifier.inspectElement("STACK_ADD_BUTTON", "Add tracks"))
            GaIconAction(Icons.Rounded.FolderOpen, uiText(language, "Saved Stacks", "已儲存疊播"), onSaved,
                Modifier.inspectElement("STACK_SAVED_BUTTON", "Open saved mixes"))
            GaIconAction(Icons.Rounded.MoreHoriz, scopedText(language, "Stack controls", "疊播控制",
                "重ね再生の設定", "Mixsteuerung", "Réglages du mix", "疊播控制"),
                onClick = { onPanel(StackPanel.TOOLS) })
        }
        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = GaSpacing.md),
            contentAlignment = Alignment.Center,
        ) {
            // Fit whole cards, including spacing, in physical pixels. Keep the end flush
            // so a resting row never leaves half a title or a piece of the next cover.
            val columns = (maxWidth / 144.dp).toInt().coerceIn(2, 5)
            val density = LocalDensity.current
            // spacedBy rounds each gap separately, not the sum of all gaps.
            val gap = with(density) { GaSpacing.md.roundToPx().toDp() }
            val edge = with(density) {
                val fit = (constraints.maxWidth - (columns - 1) * gap.roundToPx()) / columns
                minOf(fit, constraints.maxHeight, 180.dp.roundToPx()).toDp()
            }
            val count = minOf(columns, slots.size + if (canAdd) 1 else 0)
            val shortCard = edge < 114.dp * density.fontScale
            // The order changes on drop, replacing the drag owner. Keep the last
            // visual position with the strip until the new slot has been laid out.
            var landing by remember(state) { mutableStateOf<LandingCard?>(null) }
            val lifted = drag.source ?: landing?.path
            LaunchedEffect(landing, drag, drag.source) {
                val card = landing ?: return@LaunchedEffect
                try {
                    if (drag.source == null) {
                        withFrameNanos { }
                        // A drop can change the first visible key at the same time as edge
                        // scrolling. Check the committed order before removing the lifted card.
                        val index = slots.indexOfFirst { it.file.path == card.path }
                        val layout = state.layoutInfo
                        val visible = layout.visibleItemsInfo.firstOrNull { it.key == card.path }
                        if (index >= 0 && (visible == null || visible.offset < layout.viewportStartOffset ||
                                visible.offset + visible.size > layout.viewportEndOffset)) {
                            state.scrollToItem(state.firstVisibleItemIndex.coerceIn(maxOf(0, index - count + 1), index))
                        }
                        state.layoutInfo.visibleItemsInfo.firstOrNull { it.key == card.path }?.let {
                            card.position.animateTo(it.offset.toFloat(), tween(130))
                        }
                    }
                } finally {
                    if (landing === card) landing = null
                }
            }
            val stripWidth = edge * count + gap * (count - 1)
            val bottom = (maxHeight - edge).coerceIn(0.dp, GaSpacing.sm)
            // Keep only the strip's unused horizontal motion away from the page
            // pager. A swipe anywhere else on Stack can still change pages.
            val stripScroll = remember {
                object : NestedScrollConnection {
                    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) =
                        Offset(available.x, 0f)

                    override suspend fun onPostFling(consumed: Velocity, available: Velocity) =
                        Velocity(available.x, 0f)
                }
            }
            LazyRow(
                modifier = Modifier.width(stripWidth)
                    .nestedScroll(stripScroll)
                    .padding(bottom = bottom)
                    .inspectElement("STACK_TRACK_LIST", "Swipe between singers"),
                state = state,
                flingBehavior = rememberSnapFlingBehavior(state, snapPosition = SnapPosition.Start),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                itemsIndexed(slots, key = { _, it -> it.file.path }) { index, slot ->
                    val path = slot.file.path
                    val isPrimary = path == primary
                    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
                    val handle = with(drag) {
                        if (slots.size > 1) Modifier.handle(
                            path, released = { landing = LandingCard(path, it, drag) },
                        ) { onMove(index, it) } else Modifier
                    }
                    // Keep pointer input on the stationary, pinned slot even at an edge.
                    val shiftPx = drag.neighborOffset(index, landing)
                    Box(Modifier.size(edge).then(handle)) {
                        if (path == lifted) return@Box
                        SingerCard(
                            slot, index, isPrimary, phase(slot), slots.size > 1, shortCard, language, onLoadThumbnail,
                            Modifier.fillMaxSize().offset { IntOffset(shiftPx().roundToInt(), 0) }.semantics {
                                customActions = buildList {
                                    if (index > 0) add(CustomAccessibilityAction(moveTrackLabel(language, ltr)) {
                                        onMove(index, index - 1)
                                    })
                                    if (index < slots.lastIndex) add(CustomAccessibilityAction(moveTrackLabel(language, !ltr)) {
                                        onMove(index, index + 1)
                                    })
                                }
                            }.clickable(role = Role.Button, onClickLabel = trackControlLabel(language)) {
                                onTrack(path)
                            }.inspectElement("STACK_TRACK_ROW", slot.file.name),
                        )
                    }
                }
                if (canAdd) item {
                    Surface(
                        onClick = onAdd,
                        modifier = Modifier.size(edge).inspectElement("STACK_EMPTY_SLOT", "Choose tracks"),
                        shape = RoundedCornerShape(GaRadius.control),
                        color = colors.surfaceVariant.copy(alpha = .65f),
                    ) {
                        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Add, null, Modifier.size(GaControl.heroIcon))
                            Text(if (shortCard) uiText(language, "Add", "加入")
                                else scopedText(language, "Add tracks", "加入歌曲", "曲を追加", "Titel hinzufügen", "Ajouter des titres", "加入歌曲"),
                                style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                                maxLines = if (shortCard) 1 else 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            if (lifted != null) {
                val index = slots.indexOfFirst { it.file.path == lifted }
                val slot = slots.getOrNull(index)
                if (slot != null) Box(Modifier.width(stripWidth).padding(bottom = bottom)) {
                    SingerCard(
                        slot, index, lifted == primary, phase(slot), true, shortCard, language, onLoadThumbnail,
                        Modifier.size(edge).offset {
                            val x = if (drag.source != null) drag.cardStart else landing?.position?.value ?: 0f
                            IntOffset(x.roundToInt(), 0)
                        }.shadow(8.dp, RoundedCornerShape(GaRadius.control)).semantics(mergeDescendants = true) {},
                    )
                }
            }
        }
    }
}

@Composable
private fun SingerCard(
    slot: StackSlot,
    index: Int,
    primary: Boolean,
    phase: StackTrackPhase,
    reorderable: Boolean,
    shortCard: Boolean,
    language: AppLanguage,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val status = when {
        slot.error != null -> uiText(language, "Playback unavailable", "無法播放")
        phase == StackTrackPhase.WAITING -> waitingLabel(language)
        phase == StackTrackPhase.ENDED -> uiText(language, "Ended", "已播完")
        slot.muted -> scopedText(language, "Muted", "已靜音", "ミュート中", "Stumm", "Muet", "已靜音")
        slot.solo -> uiText(language, "Solo", "獨奏")
        else -> slot.file.artist.ifBlank { "#" + (index + 1) }
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(GaRadius.control),
        color = if (primary) colors.primaryContainer else colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, if (primary) colors.primary else colors.outlineVariant.copy(alpha = .35f)),
    ) {
        Column(Modifier.padding(GaSpacing.sm), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Box(Modifier.align(Alignment.Center)) { QueueThumbnail(slot.file, onLoadThumbnail) }
                if (primary) {
                    Icon(Icons.Rounded.Star, uiText(language, "Primary visual", "主要畫面"),
                        Modifier.size(18.dp), tint = colors.onPrimaryContainer)
                } else {
                    Text((index + 1).toString(), style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant)
                }
                if (reorderable) Icon(Icons.Rounded.DragIndicator, null,
                    Modifier.align(Alignment.TopEnd).size(18.dp), tint = LocalContentColor.current.copy(alpha = .7f))
            }
            Spacer(Modifier.height(GaSpacing.xs))
            val lines = if (shortCard) 1 else 2
            Text(slot.file.displayTitle, minLines = lines, maxLines = lines, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text(status, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall,
                color = if (slot.error != null) colors.error else if (primary) colors.onPrimaryContainer else colors.onSurfaceVariant)
        }
    }
}
