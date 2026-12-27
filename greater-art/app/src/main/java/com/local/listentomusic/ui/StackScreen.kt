package com.local.listentomusic.ui

import android.graphics.Bitmap
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import com.local.listentomusic.playback.StackAlignmentController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.data.SavedStack
import com.local.listentomusic.data.SavedStackCodec
import com.local.listentomusic.data.SavedStackTrack
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.sourceMediaPath
import com.local.listentomusic.playback.STACK_LOOP_DEFAULT
import com.local.listentomusic.playback.StackPlayback
import com.local.listentomusic.playback.StackAlignmentMethod
import com.local.listentomusic.playback.StackRecommendation
import com.local.listentomusic.playback.StackRecommendationReason
import com.local.listentomusic.playback.StackSlot
import com.local.listentomusic.playback.stackMappedPosition
import com.local.listentomusic.playback.stackTransportUsesRepeatOneIcon
import com.local.listentomusic.playback.recommendStackTracks
import com.local.listentomusic.playback.stackRebaseMappings
import com.local.listentomusic.playback.hasSupportedAlignment
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.components.LiquidMetalSurface
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.gaChromeColor
import com.local.listentomusic.ui.theme.gaDividerColor
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val trackClearance = 28.dp

internal enum class StackTrackPhase { WAITING, AVAILABLE, ENDED }

internal fun StackSlot.phaseAt(masterMs: Long): StackTrackPhase {
    val localMs = stackMappedPosition(masterMs, this)
    return when {
        localMs < 0L -> StackTrackPhase.WAITING
        resolvedDurationMs > 0L && localMs >= resolvedDurationMs -> StackTrackPhase.ENDED
        else -> StackTrackPhase.AVAILABLE
    }
}

/** Temporary multi-track listening, sharing Library's wallpaper and visual language. */
@Composable
fun StackScreen(
    files: List<MediaFile>,
    language: AppLanguage,
    contentPadding: PaddingValues,
    nowPlayingPath: String?,
    playHistory: List<PlayHistoryEntry>,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    savedStacks: List<SavedStack>,
    onSaveStack: (String, String, List<StackSlot>, String?, Boolean) -> Unit,
    onDeleteStack: (String) -> Unit,
    onLocateStackFile: suspend (String, String, android.net.Uri) -> Boolean,
    onOpenPlayer: () -> Unit,
    onStartStack: (com.local.listentomusic.playback.StackSession) -> Boolean,
    wideMixer: Boolean = false,
) {
    val session by StackPlayback.state.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    val alignmentState by StackAlignmentController.state.collectAsStateWithLifecycle()
    val alignment = if (alignmentState.primaryPath == session.primaryPath && alignmentState.paths == session.slots.map { it.file.path })
        alignmentState else com.local.listentomusic.playback.StackAlignmentProgress()
    val pictureMode = alignment.method == StackAlignmentMethod.PICTURE
    val methodLabel = if (pictureMode) uiText(language, "Align by picture", "按畫面對齊")
        else uiText(language, "Align by sound", "按聲音對齊")
    val alignProgress = when {
        !alignment.running -> null
        alignment.readingPictureReference -> uiText(language, "Checking reference video", "正在檢查參考影片")
        else -> {
            val stage = when {
                alignment.widePictureSearch -> uiText(language, "Wider picture search", "正在擴大畫面搜尋範圍")
                pictureMode -> uiText(language, "Aligning by picture", "正在按畫面對齊")
                else -> uiText(language, "Aligning by sound", "正在按聲音對齊")
            }
            "$stage ${alignment.completed}/${alignment.total}"
        }
    }
    var stagedPaths by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val stagedExtra by produceState(emptyList<MediaFile>(), stagedPaths, files) {
        value = resolveSavedStackRows(context, stagedPaths.filter { path -> files.none { it.path == path } }, emptyList())
    }
    val staged = remember(files, stagedExtra, stagedPaths) {
        stagedPaths.mapNotNull { path -> files.firstOrNull { it.path == path } ?: stagedExtra.firstOrNull { it.path == path } }
    }
    var pickerOpen by remember { mutableStateOf(false) }
    var recommendationsOpen by remember { mutableStateOf(false) }
    var saveOpen by remember { mutableStateOf(false) }
    var exportMix by remember { mutableStateOf<StackExportSelection?>(null) }
    var savedOpen by rememberSaveable { mutableStateOf(false) }
    var inspectSavedId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteSaved by remember { mutableStateOf<SavedStack?>(null) }
    var stagedPresetRaw by rememberSaveable { mutableStateOf("") }
    val stagedPreset = remember(stagedPresetRaw) { com.local.listentomusic.data.SavedStackCodec.decode(stagedPresetRaw).firstOrNull() }
    var saveSnapshot by remember { mutableStateOf<List<StackSlot>>(emptyList()) }
    var savePrimary by remember { mutableStateOf<String?>(null) }
    var saveLoop by remember { mutableStateOf(true) }
    var expandedPath by rememberSaveable { mutableStateOf<String?>(null) }
    var offsetPath by rememberSaveable { mutableStateOf<String?>(null) }
    var reviewOffsets by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var scrubPosition by remember { mutableStateOf<Long?>(null) }

    // Keep the editable mix when Stop, a failed voice, or a two-to-one removal
    // ends simultaneous playback. Previously stagedPaths was cleared at Start.
    LaunchedEffect(session.slots, session.primaryPath, session.loopEnabled) {
        if (session.active) {
            stagedPaths = session.slots.map { it.file.path }
            stagedPresetRaw = com.local.listentomusic.data.SavedStackCodec.encode(listOf(SavedStack("draft", "draft", session.slots.map {
                com.local.listentomusic.data.SavedStackTrack(it.file.path, it.volume, it.muted, it.solo, it.offsetMs, it.alignmentScale, it.alignmentOffsetUs)
            }, session.primaryPath ?: session.slots.first().file.path, session.loopEnabled)))
        }
    }

    val rebasedDraft = if (session.active) emptyList() else staged.map { file ->
        val saved = stagedPreset?.tracks?.firstOrNull { it.path == file.path }
        StackSlot(file, saved?.volume ?: 1f, saved?.muted ?: false, saved?.solo ?: false, offsetMs = saved?.offsetMs ?: 0L,
            alignmentScale = saved?.alignmentScale ?: 1.0, alignmentOffsetUs = saved?.alignmentOffsetUs)
    }.let { slots ->
        if (slots.isNotEmpty() && stagedPreset != null && slots.none { it.file.path == stagedPreset.primaryPath })
            stackRebaseMappings(slots, slots.first())
        else slots
    }
    val resetUnsupportedDraftTiming = rebasedDraft.any { !it.hasSupportedAlignment() }
    val displayed = if (session.active) session.slots else rebasedDraft.map { slot ->
        if (slot.hasSupportedAlignment()) slot
        else slot.copy(offsetMs = 0L, alignmentScale = 1.0, alignmentOffsetUs = null)
    }
    val displayedPaths = remember(displayed) { displayed.map { it.file.path }.toSet() }
    val draftPrimary = stagedPreset?.primaryPath?.takeIf { it in displayedPaths } ?: staged.firstOrNull()?.path
    val currentPrimary = if (session.active) session.primaryPath else draftPrimary
    LaunchedEffect(session.active, session.primaryPath, displayedPaths) {
        if (!alignmentState.belongsTo(session)) StackAlignmentController.discard()
    }
    val nowPlayingSource = nowPlayingPath?.let(::sourceMediaPath)
    val nowPlayingFile = remember(files, nowPlayingPath, nowPlayingSource) {
        files.firstOrNull { it.path == nowPlayingPath }
            ?: files.firstOrNull { nowPlayingSource != null && it.sourcePath == nowPlayingSource }
    }
    val nowPlayingRepresented = displayed.any { it.file.path == nowPlayingPath }
    val canAdd = displayed.size < StackPlayback.MAX_TRACKS
    val remaining = (StackPlayback.MAX_TRACKS - displayed.size).coerceAtLeast(0)

    fun addFiles(candidates: List<MediaFile>) {
        val additions = candidates.filter { it.path !in displayedPaths }
            .distinctBy { it.path }
            .take(remaining)
        if (additions.isEmpty()) return
        if (session.active) {
            var failed = false
            additions.forEach { if (!StackPlayback.add(it)) failed = true }
            error = if (failed) uiText(language, "Some tracks could not be added", "部分歌曲無法加入") else null
        } else {
            stagedPaths = (stagedPaths + additions.map { it.path }).distinct().take(StackPlayback.MAX_TRACKS)
            error = null
        }
    }

    // Reordering cards does not change the player or the saved track order.
    var cardOrder by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val cards = remember(displayed, cardOrder) {
        displayed.sortedBy { slot -> cardOrder.indexOf(slot.file.path).takeIf { it >= 0 } ?: Int.MAX_VALUE }
    }
    val paths = remember(cards) { cards.map { it.file.path } }
    var undoOrder by remember(displayedPaths, session.active) { mutableStateOf<List<String>?>(null) }
    var moveNotice by remember(displayedPaths, session.active) { mutableStateOf("") }
    LaunchedEffect(undoOrder) {
        if (undoOrder != null) {
            kotlinx.coroutines.delay(6000)
            undoOrder = null
        }
    }
    fun startMix() {
        if (session.active || staged.size < 2) return
        val mix = com.local.listentomusic.playback.StackSession(
            slots = displayed, primaryPath = draftPrimary,
            loopEnabled = stagedPreset?.loopEnabled ?: STACK_LOOP_DEFAULT,
        )
        if (onStartStack(mix)) {
            error = null
        } else {
            error = uiText(language, "Could not start these files on this device", "這部裝置無法播放這些檔案")
        }
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().padding(contentPadding).consumeWindowInsets(contentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Keep a scrollable list if the dock or font scale leaves too little room for a card.
        val fontScale = LocalDensity.current.fontScale
        val useStrip = wideMixer && maxWidth >= 440.dp && maxHeight >= 72.dp + 86.dp * fontScale
        val largeText = maxWidth < 300.dp * fontScale
        val trackListState = key(useStrip) { rememberLazyListState() }
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val drag = remember(trackListState, paths, session.active, rtl) {
            StackRowDrag(trackListState, paths, horizontal = useStrip, rtl = rtl)
        }
        drag.ScrollAtEdge()
        // A scroll request lasts one measure. Issue it with the new order, not
        // with the preceding release frame where the old keys may still be laid out.
        var pendingStrip by remember(trackListState, displayedPaths, session.active) {
            mutableStateOf<Pair<List<String>, Int>?>(null)
        }
        pendingStrip?.let { (order, start) ->
            if (paths == order) SideEffect {
                trackListState.requestScrollToItem(start)
                pendingStrip = null
            }
        }
        fun reorder(order: List<String>, reveal: Int = expandedPath?.let(order::indexOf) ?: -1) {
            cardOrder = order
            pendingStrip = drag.stripStart(reveal)?.let { order to it }
        }
        fun move(index: Int, target: Int): Boolean {
            if (target !in paths.indices || index !in paths.indices || target == index) return false
            reorder(paths.toMutableList().apply { add(target, removeAt(index)) }, target)
            undoOrder = paths
            val card = scopedText(language, "Card order", "卡片順序", "カード順", "Kartenfolge", "Ordre des cartes", "卡片順序")
            moveNotice = "$card ${target + 1} / ${paths.size} · ${cards[index].file.displayTitle}"
            return true
        }
        val undoMove: (() -> Unit)? = undoOrder?.let { order -> { reorder(order); undoOrder = null } }
        LaunchedEffect(trackListState) {
            try {
                snapshotFlow { trackListState.isScrollInProgress }.collect { scrolling ->
                    ListScrollBudget.set("stack", scrolling)
                }
            } finally {
                ListScrollBudget.set("stack", false)
            }
        }
        var panel by remember(useStrip) { mutableStateOf<StackPanel?>(null) }

        fun LazyListScope.masterTools() {
            item(key = "stack-tools") {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${displayed.size} / ${StackPlayback.MAX_TRACKS}",
                        Modifier.weight(1f).padding(start = GaSpacing.xs), maxLines = 1,
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    GaIconAction(
                        Icons.Rounded.FolderOpen, uiText(language, "Saved Stacks", "已儲存疊播"),
                        onClick = { savedOpen = true },
                        modifier = Modifier.inspectElement("STACK_SAVED_BUTTON", "Open saved simultaneous mixes"),
                    )
                    GaIconAction(
                        Icons.Rounded.Star, uiText(language, "Recommend tracks", "推薦歌曲"),
                        onClick = { recommendationsOpen = true },
                        enabled = canAdd && (displayed.isNotEmpty() || nowPlayingFile != null),
                        modifier = Modifier.inspectElement("STACK_RECOMMEND_BUTTON", "Offline local recommendations"),
                    )
                    GaIconAction(
                        Icons.Rounded.Save, uiText(language, "Save Stack", "儲存疊播"),
                        onClick = {
                            saveSnapshot = displayed.toList()
                            savePrimary = currentPrimary
                            saveLoop = if (session.active) session.loopEnabled else stagedPreset?.loopEnabled ?: true
                            saveOpen = true
                        },
                        enabled = displayed.isNotEmpty(),
                        modifier = Modifier.inspectElement("STACK_SAVE_BUTTON", "Save this simultaneous mix, not the Library playlist"),
                    )
                    if (canAdd && largeText) {
                        GaIconAction(Icons.Rounded.Add, uiText(language, "Add", "加入"), { pickerOpen = true },
                            Modifier.inspectElement("STACK_ADD_BUTTON", "Choose local media files to add"))
                    } else if (canAdd) {
                        FilledTonalButton(
                            onClick = { pickerOpen = true },
                            modifier = Modifier.inspectElement("STACK_ADD_BUTTON", "Choose local media files to add"),
                            contentPadding = PaddingValues(horizontal = GaSpacing.lg),
                        ) {
                            Icon(Icons.Rounded.Add, null)
                            Spacer(Modifier.width(4.dp))
                            Text(uiText(language, "Add", "加入"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            if (error != null || resetUnsupportedDraftTiming) item(key = "stack-message") {
                error?.let { Text(it, Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.error) }
                if (resetUnsupportedDraftTiming) Text(
                    uiText(language, "Some offsets no longer fit the new reference and were reset. Review alignment before saving.",
                        "部分偏移超出新基準支援的範圍，已重設。儲存前請檢查對齊。"),
                    Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        fun LazyListScope.alignmentTools() {
            if (session.active && session.slots.size >= 2) item(key = "stack-alignment") {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = gaChromeColor(),
                    border = androidx.compose.foundation.BorderStroke(1.dp, gaDividerColor()),
                ) {
                    Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                        if (alignProgress != null) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text(alignProgress, Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.labelMedium)
                                TextButton(onClick = StackAlignmentController::cancel) { Text(uiText(language, "Cancel", "取消")) }
                            }
                        } else {
                            AlignmentActions(
                                language = language,
                                pictureAvailable = session.slots.any { it.file.path == session.primaryPath && it.file.kind == MediaKind.VIDEO } &&
                                    session.slots.any { it.file.path != session.primaryPath && it.file.kind == MediaKind.VIDEO && it.error == null },
                                onStart = { StackAlignmentController.start(context, it) },
                                onOpenPlayer = onOpenPlayer,
                            )
                        }
                        if (alignProgress != null) Text(
                            uiText(language, "Playback resumes after analysis", "分析後繼續播放"),
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        alignment.matched?.let { matched ->
                            val status = if (alignment.applied) uiText(language, "Timing applied", "已套用時間調整")
                                else uiText(language, "Suggested offsets", "建議偏移")
                            Text("$methodLabel · $status: $matched/${alignment.total}",
                                Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary)
                            if (matched < alignment.total) Text(uiText(language, "Uncertain matches kept unchanged", "未能確認的匹配保持不變"),
                                Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.labelSmall)
                        }
                        if (!alignment.running && alignment.eligiblePaths.isNotEmpty() && (alignment.matched != null || alignment.failed)) {
                            TextButton(onClick = { reviewOffsets = true },
                                modifier = Modifier.inspectElement("STACK_REVIEW_ALIGNMENT", "Review only the selected analysis result")) {
                                Text(uiText(language, "Review offsets", "檢視偏移"))
                            }
                        }
                        if (alignment.quickPictureTimedOut) Text(
                            uiText(language, "Quick scan reached its time limit", "快速搜尋已達時間上限"),
                            Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.labelSmall,
                        )
                        if (alignment.canRetryPictureWider) {
                            TextButton(onClick = { StackAlignmentController.retryPictureWider(context) },
                                modifier = Modifier.inspectElement("STACK_RETRY_PICTURE_WIDER", "Search up to 30 seconds in either direction")) {
                                Text(uiText(language, "Wider search (±30 s)", "擴大搜尋（±30 秒）"))
                            }
                        }
                        if (alignment.failed) Text(uiText(language, "Could not analyse these files", "無法分析這些檔案"),
                            Modifier.padding(horizontal = 8.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        val unavailableVideos = session.slots.count { it.videoUnavailable }
                        if (unavailableVideos > 0) Text(
                            uiText(language, "$unavailableVideos video tiles unavailable · audio continues", "$unavailableVideos 個影片畫面無法顯示 · 聲音繼續播放"),
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        fun LazyListScope.transport() {
            if (session.active) item(key = "stack-transport") {
                Column(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = GaSpacing.md, vertical = 6.dp)
                        .clip(RoundedCornerShape(GaRadius.chrome))
                        .background(gaChromeColor())
                        .border(1.dp, gaDividerColor(), RoundedCornerShape(GaRadius.chrome))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .inspectElement("STACK_MASTER_CONTROLS", "Shared seek and play/pause"),
                ) {
                    val duration = session.durationMs
                    val position = scrubPosition ?: session.positionMs
                    if (duration > 0L) {
                        CompactSlider(
                            value = position.coerceIn(0L, duration).toFloat(),
                            onValueChange = { scrubPosition = it.toLong() },
                            onValueChangeFinished = {
                                scrubPosition?.let(StackPlayback::seek)
                                scrubPosition = null
                            },
                            valueRange = 0f..duration.toFloat(),
                            enabled = alignProgress == null,
                            activeColor = MaterialTheme.colorScheme.primary,
                            inactiveColor = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.inspectElement("STACK_MASTER_TIMELINE", "Seeks all active tracks"),
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(formatPlaybackTime(position), style = MaterialTheme.typography.labelMedium)
                        Text(
                            if (session.synchronizing) uiText(language, "Synchronizing tracks…", "正在同步歌曲…")
                            else if (!session.playing) uiText(language, "Paused", "已暫停")
                            else {
                                val count = "${session.runningTracks}/${session.slots.count { it.error == null }}"
                                scopedText(language, "$count tracks playing", "$count 首播放中", "$count 曲を再生中",
                                    "$count aktiv", "$count en lecture", "$count 首播放緊")
                            },
                            Modifier.weight(1f).padding(horizontal = GaSpacing.sm),
                            textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(formatDuration(duration), style = MaterialTheme.typography.labelMedium)
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        IconButton(
                            onClick = { StackPlayback.setLoop(!session.loopEnabled) },
                            modifier = Modifier.size(GaControl.touchTarget).semantics { selected = session.loopEnabled }
                                .inspectElement("STACK_LOOP_BUTTON", if (session.loopEnabled) "Stack loop on" else "Stack loop off"),
                        ) {
                            val colors = MaterialTheme.colorScheme
                            Box(Modifier.size(36.dp).background(
                                if (session.loopEnabled) colors.secondaryContainer else Color.Transparent,
                                androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
                                Icon(
                                    if (stackTransportUsesRepeatOneIcon(session.slots.size, session.loopEnabled))
                                        Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    uiText(language, "Loop whole Stack", "循環整個疊播"),
                                    Modifier.size(GaControl.icon),
                                    tint = if (session.loopEnabled) colors.onSecondaryContainer else colors.onSurfaceVariant)
                            }
                        }
                        IconButton(
                            onClick = { if (session.playing) StackPlayback.pause() else StackPlayback.play() },
                            enabled = alignProgress == null,
                            modifier = Modifier.size(GaControl.hero).inspectElement("STACK_MASTER_PLAY", "Play or pause every track"),
                        ) {
                            Icon(
                                if (session.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                uiText(
                                    language,
                                    if (session.playing) "Pause Stack" else "Play Stack",
                                    if (session.playing) "暫停疊播" else "播放疊播",
                                ),
                                Modifier.size(GaControl.heroIcon),
                            )
                        }
                        GaIconAction(Icons.Rounded.Stop, uiText(language, "Stop", "停止"), { StackPlayback.stop() })
                    }
                }
            } else if (staged.isNotEmpty()) item(key = "stack-start") {
                val duration = com.local.listentomusic.playback.stackDuration(displayed, draftPrimary)
                Button(
                    onClick = ::startMix,
                    enabled = staged.size >= 2,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md)
                        .heightIn(min = GaControl.touchTarget).inspectElement("STACK_START_BUTTON", "Starts selected tracks together"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(GaSpacing.sm))
                    Text(uiText(language, "Play together", "一齊播放"))
                    if (duration > 0) Text("  ·  ${formatDuration(duration)}")
                }
            }

            if (nowPlayingFile != null && !nowPlayingRepresented) {
                item(key = "stack-now-playing-context:${nowPlayingFile.path}") {
                    StackNowPlayingRow(
                        file = nowPlayingFile,
                        language = language,
                        canAdd = canAdd,
                        onLoadThumbnail = onLoadThumbnail,
                        isScrolling = { trackListState.isScrollInProgress },
                        onAdd = { addFiles(listOf(nowPlayingFile)) },
                    )
                }
            }
        }
        fun LazyListScope.exportTool() {
            if (displayed.size >= 2 && currentPrimary != null) {
                item(key = "stack-export-wav") {
                    TextButton(
                        onClick = { exportMix = StackExportSelection(displayed.toList(), currentPrimary) },
                        modifier = Modifier.padding(horizontal = GaSpacing.md)
                            .inspectElement("STACK_EXPORT_MIX", "Export one pass of the mix to a new WAV file"),
                    ) { Text(scopedText(language, "Export mix as WAV", "匯出混音 WAV", "ミックスを WAV で書き出す",
                        "Mix als WAV exportieren", "Exporter le mix en WAV", "匯出混音 WAV")) }
                }
            }
        }

        fun phase(slot: StackSlot) = if (session.active) slot.phaseAt(session.positionMs) else StackTrackPhase.AVAILABLE

        var landing by remember(trackListState) { mutableStateOf<LandingCard?>(null) }
        val lifted = if (useStrip) null else drag.source ?: landing?.path
        LaunchedEffect(landing, drag, drag.source) {
            val card = landing ?: return@LaunchedEffect
            try {
                if (drag.source == null) {
                    // A long edge drag can scroll the original slot out of view.
                    // Resolve its new list index from a sibling after the order commits.
                    withFrameNanos { }
                    val visible = trackListState.layoutInfo.visibleItemsInfo
                    val index = paths.indexOf(card.path)
                    if (index >= 0 && visible.none { it.key == card.path }) {
                        visible.firstOrNull { it.key in paths }?.let { sibling ->
                            trackListState.scrollToItem(sibling.index - paths.indexOfFirst { it == sibling.key } + index)
                        }
                    }
                    trackListState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == card.path }?.let {
                        card.position.animateTo(it.offset.toFloat(), tween(130))
                    }
                }
            } finally {
                if (landing === card) landing = null
            }
        }
        val row: @Composable (StackSlot, Boolean) -> Unit = { slot, preview ->
            val path = slot.file.path
            val index = paths.indexOf(path)
            val isPrimary = path == currentPrimary
            val isNowPlaying = path == nowPlayingPath
            StackTrackRow(
                slot = slot,
                index = index,
                count = paths.size,
                drag = drag,
                preview = preview,
                onRelease = { landing = LandingCard(path, it, drag) },
                horizontalEditor = useStrip,
                stackActions = largeText,
                onMove = { to -> move(index, to) },
                language = language,
                sessionActive = session.active,
                isPrimary = isPrimary,
                isNowPlaying = isNowPlaying,
                phase = phase(slot),
                expanded = expandedPath == path,
                onLoadThumbnail = onLoadThumbnail,
                isScrolling = { trackListState.isScrollInProgress },
                onToggleExpanded = { expandedPath = if (expandedPath == path) null else path },
                onEditOffset = if (isPrimary || alignmentState.running) null else ({ offsetPath = path }),
                onRemove = {
                    if (expandedPath == path) expandedPath = null
                    cardOrder = cardOrder - path
                    stagedPaths = stagedPaths - path
                    if (stagedPaths.isEmpty()) stagedPresetRaw = ""
                    if (session.active) StackPlayback.remove(path)
                },
            )
        }

        Box(Modifier.widthIn(max = if (useStrip) 1080.dp else 760.dp).fillMaxSize()) {
            if (useStrip) {
                val readyToReview = !alignment.running && !alignment.applied && alignment.eligiblePaths.isNotEmpty() &&
                    (alignment.matched != null || alignment.failed)
                StackCardStrip(
                    modifier = Modifier.fillMaxSize(),
                    slots = cards, primary = currentPrimary, language = language,
                    state = trackListState, drag = drag, onLoadThumbnail = onLoadThumbnail,
                    playing = session.playing, active = session.active, phase = ::phase, progress = alignProgress,
                    review = readyToReview,
                    moveNotice = moveNotice, onUndo = undoMove,
                    message = error ?: if (resetUnsupportedDraftTiming) uiText(language, "Check offsets", "檢查偏移") else null,
                    onPlay = {
                        if (!session.active) startMix()
                        else if (session.playing) StackPlayback.pause() else StackPlayback.play()
                    },
                    onAdd = { pickerOpen = true }, onSaved = { savedOpen = true },
                    onPanel = {
                        if (it == StackPanel.ALIGN && readyToReview) reviewOffsets = true else panel = it
                    },
                    onTrack = { expandedPath = it }, onMove = ::move,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                        .inspectElement("STACK_SCREEN", "Simultaneous local playback")
                        .inspectElement("STACK_TRACK_LIST", "Stack tools and tracks"),
                    state = trackListState,
                    contentPadding = PaddingValues(top = GaSpacing.xs, bottom = trackClearance + GaControl.touchTarget),
                    verticalArrangement = Arrangement.spacedBy(GaSpacing.micro),
                ) {
                    masterTools()
                    alignmentTools()
                    transport()
                    items(cards, key = { it.file.path }) { slot ->
                        val path = slot.file.path
                        val shiftPx = drag.neighborOffset(paths.indexOf(path), landing)
                        Box(Modifier.graphicsLayer {
                            alpha = if (path == lifted) 0f else 1f
                            translationY = shiftPx()
                        }) { row(slot, false) }
                    }
                    exportTool()
                    if (cards.size < 2) {
                        item {
                            Surface(
                                onClick = { pickerOpen = true },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md, vertical = 5.dp)
                                    .inspectElement("STACK_EMPTY_SLOT", "Tap to choose local tracks"),
                                shape = RoundedCornerShape(GaRadius.control),
                                color = gaChromeColor(),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp, gaDividerColor(),
                                ),
                            ) {
                                Row(
                                    Modifier.heightIn(min = 62.dp).padding(horizontal = GaSpacing.md),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        Modifier.size(40.dp),
                                        RoundedCornerShape(9.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                    ) {
                                        Icon(
                                            Icons.Rounded.Add,
                                            null,
                                            Modifier.padding(9.dp),
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(uiText(language, "Add tracks", "加入歌曲"), fontWeight = FontWeight.SemiBold)
                                        Text(
                                            uiText(language, "Search or select several from Library", "搜尋或從音樂庫多選"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // Keep the pointer on its original pinned item. This separate drawing
                // stays under the finger even after that item has scrolled off-screen.
                if (lifted != null) cards.firstOrNull { it.file.path == lifted }?.let { slot ->
                    Box(Modifier.fillMaxSize().clipToBounds().clearAndSetSemantics { }) {
                        Box(Modifier.offset {
                            val top = if (drag.source != null) drag.cardStart else landing?.position?.value ?: 0f
                            IntOffset(0, top.roundToInt() - trackListState.layoutInfo.viewportStartOffset)
                        }.pointerInput(Unit) {
                            // This is a visual copy, never a second working set of buttons.
                            awaitPointerEventScope {
                                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                            }
                        }) { row(slot, true) }
                    }
                }
            }

            if (!useStrip && undoMove != null && lifted == null) {
                Snackbar(
                    modifier = Modifier.align(Alignment.TopCenter).padding(GaSpacing.sm)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    action = {
                        TextButton(onClick = undoMove) {
                            Text(uiText(language, "Undo", "復原"), color = MaterialTheme.colorScheme.inversePrimary)
                        }
                    },
                ) { Text(moveNotice, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
        if (useStrip) {
            val selected = cards.firstOrNull { it.file.path == expandedPath }
            if (selected != null) {
                MixerDialog(
                    language, onDismiss = { expandedPath = null },
                    onUndo = undoMove,
                ) {
                    item { row(selected, false) }
                }
            } else if (panel != null && (panel != StackPanel.ALIGN || session.slots.size >= 2)) {
                MixerDialog(language, onDismiss = { panel = null }) {
                    if (panel == StackPanel.ALIGN) alignmentTools() else {
                        masterTools()
                        transport()
                        // A new scan is still available when the shortcut opens a pending review.
                        alignmentTools()
                        exportTool()
                    }
                }
            }
        }
    }

    if (reviewOffsets && !alignment.running && alignment.eligiblePaths.isNotEmpty() &&
        (alignment.matched != null || alignment.failed)) {
        StackAlignmentReview(
            language = language,
            slots = displayed,
            alignment = alignment,
            onDismiss = { reviewOffsets = false },
            onApply = { StackAlignmentController.apply(); reviewOffsets = false },
            onManualOffset = { path ->
                reviewOffsets = false
                offsetPath = path
            },
            onWiderPictureSearch = {
                reviewOffsets = false
                StackAlignmentController.retryPictureWider(context)
            },
        )
    }

    displayed.firstOrNull { it.file.path == offsetPath && it.file.path != currentPrimary && !alignmentState.running }?.let { slot ->
        StackManualOffsetDialog(
            language = language,
            trackName = slot.file.name,
            originalMs = (slot.alignmentOffsetUs ?: slot.offsetMs * 1_000.0) / 1_000.0,
            onDismiss = { offsetPath = null },
            onApply = { milliseconds, resetRate ->
                val alignment = com.local.listentomusic.playback.StackAlignment(
                    milliseconds.roundToLong(), 1.0, true,
                    if (resetRate) 1.0 else slot.alignmentScale, milliseconds * 1_000.0,
                )
                StackAlignmentController.discard()
                if (session.active) {
                    StackPlayback.setAlignments(mapOf(slot.file.path to alignment))
                } else if (draftPrimary != null) {
                    val tracks = displayed.map {
                        val edit = it.file.path == slot.file.path
                        SavedStackTrack(it.file.path, it.volume, it.muted, it.solo,
                            if (edit) alignment.offsetMs else it.offsetMs,
                            if (edit) alignment.timeScale else it.alignmentScale,
                            if (edit) alignment.offsetUs else it.alignmentOffsetUs)
                    }
                    stagedPresetRaw = SavedStackCodec.encode(listOf(SavedStack("draft", "draft", tracks,
                        draftPrimary, stagedPreset?.loopEnabled ?: STACK_LOOP_DEFAULT)))
                }
                offsetPath = null
            },
        )
    }
    if (pickerOpen) {
        StackLibraryPicker(
            files = files,
            excludedPaths = displayedPaths,
            maxSelection = remaining,
            language = language,
            onLoadThumbnail = onLoadThumbnail,
            onDismiss = { pickerOpen = false },
            onPick = { addFiles(it); pickerOpen = false },
        )
    }

    if (recommendationsOpen) {
        val recommendationSeeds = remember(displayed, nowPlayingFile) {
            (displayed.map { it.file } + listOfNotNull(nowPlayingFile)).distinctBy { it.path }
        }
        StackRecommendationPicker(
            recommendations = remember(recommendationSeeds, files, playHistory, displayedPaths) {
                recommendStackTracks(
                    seeds = recommendationSeeds,
                    library = files.filter { it.path !in displayedPaths },
                    history = playHistory,
                    limit = 12,
                )
            },
            maxSelection = remaining,
            language = language,
            onLoadThumbnail = onLoadThumbnail,
            onDismiss = { recommendationsOpen = false },
            onPick = { addFiles(it); recommendationsOpen = false },
        )
    }

    if (savedOpen) {
        AlertDialog(
            onDismissRequest = { savedOpen = false },
            title = { Text(uiText(language, "Saved Stacks", "已儲存疊播")) },
            text = {
                if (savedStacks.isEmpty()) Text(uiText(language, "Save a mix here, separately from Library playlists.", "儲存疊播組合，與音樂庫播放清單分開。"))
                else LazyColumn(Modifier.heightIn(max = 380.dp)) {
                    items(savedStacks, key = { it.id }) { saved ->
                        ListItem(
                            headlineContent = { Text(saved.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text(uiText(language, "${saved.tracks.size} tracks · simultaneous", "${saved.tracks.size} 首 · 同時播放")) },
                            trailingContent = {
                                GaIconAction(Icons.Rounded.Delete, uiText(language, "Delete Stack", "刪除疊播"),
                                    onClick = { deleteSaved = saved }, tint = MaterialTheme.colorScheme.error)
                            },
                            modifier = Modifier.clickable {
                                inspectSavedId = saved.id
                                savedOpen = false
                            }.inspectElement("STACK_SAVED_ROW", saved.name),
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { savedOpen = false }) { Text(uiText(language, "Close", "關閉")) } },
        )
    }
    savedStacks.firstOrNull { it.id == inspectSavedId }?.let { saved ->
        SavedStackFilesDialog(saved, files, language, onLocateStackFile,
            onDismiss = { inspectSavedId = null; savedOpen = true },
            onLoad = { available ->
                if (session.active) StackPlayback.stop()
                cardOrder = emptyList()
                undoOrder = null
                expandedPath = null
                stagedPaths = available.map { it.path }
                stagedPresetRaw = SavedStackCodec.encode(listOf(saved))
                error = null
                inspectSavedId = null
            })
    }
    deleteSaved?.let { saved ->
        AlertDialog(
            onDismissRequest = { deleteSaved = null },
            title = { Text(uiText(language, "Delete Stack?", "刪除疊播？")) },
            text = { Text(uiText(language, "Remove ${saved.name}? Media files stay untouched.", "移除「${saved.name}」？媒體檔案不會被刪除。")) },
            confirmButton = { TextButton(onClick = { onDeleteStack(saved.id); deleteSaved = null }) {
                Text(uiText(language, "Delete", "刪除"), color = MaterialTheme.colorScheme.error)
            } },
            dismissButton = { TextButton(onClick = { deleteSaved = null }) { Text(uiText(language, "Cancel", "取消")) } },
        )
    }
    exportMix?.let { StackExportDialog(it, language) { exportMix = null } }
    if (saveOpen) {
        SaveStackDialog(
            language = language,
            count = saveSnapshot.size,
            onDismiss = { saveOpen = false },
            onSave = { name, keyword ->
                onSaveStack(name, keyword, saveSnapshot, savePrimary, saveLoop)
                saveOpen = false
            },
        )
    }
}

@Composable
private fun AlignmentActions(
    language: AppLanguage,
    pictureAvailable: Boolean,
    onStart: (StackAlignmentMethod) -> Unit,
    onOpenPlayer: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val width = (maxWidth - GaControl.touchTarget) / 2
        val sound = uiText(language, "Align by sound", "按聲音對齊")
        val picture = uiText(language, "Align by picture", "按畫面對齊")
        val style = MaterialTheme.typography.labelLarge
        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
        val widest = remember(style, measurer, sound, picture) {
            maxOf(measurer.measure(sound, style).size.width, measurer.measure(picture, style).size.width)
        }
        val compact = with(LocalDensity.current) { widest.toDp() + 36.dp > width }
        val showIcons = !compact || width >= 92.dp * LocalDensity.current.fontScale
        Column {
            if (compact) Text(
                scopedText(language, "Align", "對齊", "同期", "Abgleichen", "Aligner", "對齊"),
                Modifier.padding(start = GaSpacing.sm, top = GaSpacing.xs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    modifier = Modifier.weight(1f).inspectElement("STACK_ALIGN_SOUND_BUTTON", "Compare audio only"),
                    contentPadding = PaddingValues(horizontal = GaSpacing.xs),
                    onClick = { onStart(StackAlignmentMethod.SOUND) },
                ) {
                    if (showIcons) {
                        Icon(Icons.Rounded.GraphicEq, null, Modifier.size(GaControl.icon))
                        Spacer(Modifier.width(GaSpacing.xs))
                    }
                    if (compact) Text(scopedText(language, "Sound", "聲音", "音", "Ton", "Son", "聲音"),
                        Modifier.clearAndSetSemantics { contentDescription = sound }, style = style)
                    else Text(sound, style = style)
                }
                TextButton(
                    modifier = Modifier.weight(1f).inspectElement("STACK_ALIGN_PICTURE_BUTTON", "Compare video frames only"),
                    contentPadding = PaddingValues(horizontal = GaSpacing.xs),
                    enabled = pictureAvailable,
                    onClick = { onStart(StackAlignmentMethod.PICTURE) },
                ) {
                    if (showIcons) {
                        Icon(Icons.Rounded.Movie, null, Modifier.size(GaControl.icon))
                        Spacer(Modifier.width(GaSpacing.xs))
                    }
                    if (compact) Text(scopedText(language, "Picture", "畫面", "映像", "Bild", "Image", "畫面"),
                        Modifier.clearAndSetSemantics { contentDescription = picture }, style = style)
                    else Text(picture, style = style)
                }
                GaIconAction(
                    Icons.Rounded.OpenInFull, uiText(language, "Now Playing", "正在播放"),
                    onClick = onOpenPlayer,
                    modifier = Modifier.inspectElement("STACK_OPEN_PLAYER", "Open the primary video without replacing the mix"),
                )
            }
        }
    }
}

@Composable
private fun StackNowPlayingRow(
    file: MediaFile,
    language: AppLanguage,
    canAdd: Boolean,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    isScrolling: () -> Boolean,
    onAdd: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f),
        modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md, vertical = 2.dp)
            .inspectElement("STACK_NOW_PLAYING_CONTEXT", file.name),
        shape = RoundedCornerShape(GaRadius.control),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.46f),
        ),
        tonalElevation = 0.dp,
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QueueThumbnail(file, onLoadThumbnail, isScrolling)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    file.displayTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    uiText(language, "NOW PLAYING · not in Stack", "正在播放 · 未加入疊播"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            TextButton(onClick = onAdd, enabled = canAdd) { Text(uiText(language, "Add", "加入")) }
        }
    }
}

@Composable
private fun StackTrackRow(
    slot: StackSlot,
    index: Int,
    count: Int,
    drag: StackRowDrag,
    preview: Boolean,
    onRelease: (Float) -> Unit,
    horizontalEditor: Boolean,
    stackActions: Boolean,
    onMove: (Int) -> Boolean,
    language: AppLanguage,
    sessionActive: Boolean,
    isPrimary: Boolean,
    isNowPlaying: Boolean,
    phase: StackTrackPhase,
    expanded: Boolean,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    isScrolling: () -> Boolean,
    onToggleExpanded: () -> Unit,
    onEditOffset: (() -> Unit)?,
    onRemove: () -> Unit,
) {
    val path = slot.file.path
    val details = remember(path) { BringIntoViewRequester() }
    val leftFirst = LocalLayoutDirection.current == LayoutDirection.Ltr
    val up = if (horizontalEditor) moveTrackLabel(language, leftFirst) else uiText(language, "Move up", "上移")
    val down = if (horizontalEditor) moveTrackLabel(language, !leftFirst) else uiText(language, "Move down", "下移")
    var revealControls by remember(path) { mutableStateOf(false) }
    val detailState = if (expanded) {
        scopedText(language, "Expanded", "已展開", "展開", "Geöffnet", "Développé", "已展開")
    } else {
        scopedText(language, "Collapsed", "已收合", "折りたたみ", "Geschlossen", "Réduit", "已收合")
    }
    val rowColor = when {
        isNowPlaying -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
        slot.solo -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.44f)
        slot.muted -> MaterialTheme.colorScheme.surface.copy(alpha = 0.28f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.42f)
    }
    val outline = when {
        slot.error != null -> MaterialTheme.colorScheme.error.copy(alpha = 0.66f)
        isPrimary || isNowPlaying -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.48f)
        slot.solo -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.40f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.16f)
    }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md, vertical = stackTrackVerticalInset),
        shape = RoundedCornerShape(GaRadius.control),
        color = if (preview) rowColor.copy(alpha = .98f) else rowColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (preview) MaterialTheme.colorScheme.primary else outline),
        shadowElevation = if (preview) 8.dp else 0.dp,
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth()
                    .semantics {
                        stateDescription = detailState
                        customActions = buildList {
                            if (index > 0) add(CustomAccessibilityAction(up) { onMove(index - 1) })
                            if (index < count - 1) add(CustomAccessibilityAction(down) { onMove(index + 1) })
                        }
                    }
                    .clickable(onClickLabel = trackControlLabel(language), onClick = {
                        revealControls = !expanded && !horizontalEditor
                        onToggleExpanded()
                    })
                    .inspectElement("STACK_TRACK_ROW", slot.file.name).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Keep the trailing buttons out of the long-press hit area.
                Row(
                    modifier = Modifier.weight(1f)
                        .then(if (count > 1 && !horizontalEditor && !preview) with(drag) {
                            Modifier.handle(path, released = onRelease) { onMove(it) }
                        } else Modifier)
                        // Match the full row height so the drag starts in row coordinates.
                        .heightIn(min = if (stackActions && onEditOffset != null) GaControl.touchTarget * 2 else 68.dp)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (count > 1 && !horizontalEditor) Icon(Icons.Rounded.DragIndicator, null,
                        Modifier.width(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Box {
                        QueueThumbnail(slot.file, onLoadThumbnail, isScrolling)
                        if (isPrimary) Icon(
                            Icons.Rounded.Star, uiText(language, "Primary visual", "主要畫面"),
                            Modifier.align(Alignment.BottomEnd).size(18.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50))
                                .padding(2.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(Modifier.width(GaSpacing.sm))
                    Column(Modifier.weight(1f)) {
                        Text(
                            slot.file.displayTitle,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isPrimary || isNowPlaying) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        val status = when {
                            slot.error != null -> uiText(language, "Playback unavailable", "無法播放")
                            phase == StackTrackPhase.WAITING -> waitingLabel(language)
                            phase == StackTrackPhase.ENDED -> uiText(language, "Ended", "已播完")
                            slot.muted -> scopedText(language, "Muted", "已靜音", "ミュート中", "Stumm", "Muet", "已靜音")
                            slot.solo -> uiText(language, "Solo", "獨奏")
                            isNowPlaying -> uiText(language, "Now playing", "正在播放")
                            else -> slot.file.artist
                        }
                        Text(
                            status,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                slot.error != null -> MaterialTheme.colorScheme.error
                                isNowPlaying -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    Icon(
                        if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null,
                        modifier = Modifier.size(GaControl.icon),
                    )
                }
                val actions: @Composable () -> Unit = {
                    if (onEditOffset != null) {
                        GaIconAction(Icons.Rounded.Tune, uiText(language, "Manual offset", "手動偏移"),
                            onClick = onEditOffset, modifier = Modifier.inspectElement("STACK_MANUAL_OFFSET", slot.file.name))
                    }
                    GaIconAction(if (horizontalEditor) Icons.Rounded.RemoveCircleOutline else Icons.Rounded.Close,
                        uiText(language, "Remove track", "移除歌曲"),
                        onClick = onRemove, modifier = Modifier.inspectElement("STACK_REMOVE_BUTTON", slot.file.name))
                }
                if (stackActions) Column { actions() } else actions()
            }

            if (expanded) {
                Column(Modifier.fillMaxWidth()) {
                    HorizontalDivider(Modifier.padding(horizontal = GaSpacing.md), color = gaDividerColor())
                    if (count > 1) Row(Modifier.fillMaxWidth().padding(horizontal = GaSpacing.sm)) {
                        TextButton(onClick = { onMove(index - 1) }, Modifier.weight(1f), enabled = index > 0) {
                            Icon(if (!horizontalEditor) Icons.Rounded.ArrowUpward else Icons.AutoMirrored.Rounded.ArrowBack, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(GaSpacing.xs))
                            Text(up)
                        }
                        if (horizontalEditor) Text(
                            "${index + 1} / $count", Modifier.align(Alignment.CenterVertically)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            style = MaterialTheme.typography.labelMedium,
                        )
                        TextButton(onClick = { onMove(index + 1) }, Modifier.weight(1f), enabled = index < count - 1) {
                            Icon(if (!horizontalEditor) Icons.Rounded.ArrowDownward else Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(GaSpacing.xs))
                            Text(down)
                        }
                    }
                    if (sessionActive) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = GaSpacing.sm),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = { StackPlayback.setPrimary(path) },
                                enabled = !isPrimary && slot.error == null && phase == StackTrackPhase.AVAILABLE,
                                modifier = Modifier.weight(1.35f)) {
                                Text(if (isPrimary) uiText(language, "Primary visual", "主要畫面")
                                    else uiText(language, "Make primary", "設為主要"), textAlign = TextAlign.Center)
                            }
                            TextButton(onClick = { StackPlayback.toggleMute(path) }, modifier = Modifier.weight(1f)) {
                                Text(uiText(language, if (slot.muted) "Unmute" else "Mute", if (slot.muted) "取消靜音" else "靜音"))
                            }
                            TextButton(onClick = { StackPlayback.toggleSolo(path) }, modifier = Modifier.weight(1f)) {
                                Text(uiText(language, if (slot.solo) "Unsolo" else "Solo", if (slot.solo) "取消獨奏" else "獨奏"))
                            }
                        }
                        val volumeLabel = scopedText(language, "Volume", "音量", "音量", "Lautstärke", "Volume", "音量")
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md),
                            horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(volumeLabel, style = MaterialTheme.typography.labelMedium)
                            Slider(
                                slot.volume, { StackPlayback.setVolume(path, it) },
                                modifier = Modifier.weight(1f).semantics { contentDescription = "${slot.file.name}, $volumeLabel" }
                                    .inspectElement("STACK_TRACK_VOLUME", slot.file.name),
                            )
                            Text("${(slot.volume * 100).roundToLong()}%", Modifier.widthIn(min = 40.dp),
                                textAlign = TextAlign.End, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    // Reveal the last row of controls, including the bottom clearance.
                    Spacer(Modifier.fillMaxWidth().height(1.dp).bringIntoViewRequester(details))
                    val gap = with(LocalDensity.current) { trackClearance.toPx() }
                    val target = with(LocalDensity.current) { GaControl.touchTarget.toPx() }
                    if (revealControls) LaunchedEffect(details, gap) {
                        details.bringIntoView(Rect(0f, -target, 1f, gap))
                        revealControls = false
                    }
                }
            }
        }
    }
}

@Composable
private fun StackLibraryPicker(
    files: List<MediaFile>,
    excludedPaths: Set<String>,
    maxSelection: Int,
    language: AppLanguage,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    onDismiss: () -> Unit,
    onPick: (List<MediaFile>) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedPaths by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val choices = remember(files, excludedPaths, query) {
        files.filter {
            it.path !in excludedPaths &&
                (query.isBlank() || it.name.contains(query, true) || it.artist.contains(query, true) || it.album.contains(query, true))
        }
    }

    fun toggle(path: String) {
        selectedPaths = if (path in selectedPaths) selectedPaths - path
        else if (selectedPaths.size < maxSelection) selectedPaths + path
        else selectedPaths
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(.96f),
        title = {
            Column {
                Text(uiText(language, "Choose from Library", "從音樂庫選擇"), fontWeight = FontWeight.Bold)
                Text(
                    uiText(
                        language,
                        "${selectedPaths.size} selected · ${choices.size} matching",
                        "已選 ${selectedPaths.size} 首 · ${choices.size} 首符合",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column {
                LiquidMetalSurface(
                    modifier = Modifier.fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    OutlinedTextField(
                        query,
                        { query = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        trailingIcon = if (query.isNotEmpty()) {
                            { GaIconAction(Icons.Rounded.Clear, uiText(language, "Clear search", "清除搜尋"), onClick = { query = "" }) }
                        } else null,
                        placeholder = { Text(uiText(language, "Type song, artist, or album", "輸入歌曲、歌手或專輯")) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(
                        onClick = {
                            selectedPaths = choices.asSequence().map { it.path }.distinct().take(maxSelection).toList()
                        },
                        enabled = choices.isNotEmpty() && maxSelection > 0,
                    ) { Text(uiText(language, "Select visible", "選取顯示項目")) }
                    TextButton(onClick = { selectedPaths = emptyList() }, enabled = selectedPaths.isNotEmpty()) {
                        Text(uiText(language, "Clear", "清除"))
                    }
                }

                val pickerListState = rememberLazyListState()
                LaunchedEffect(pickerListState) {
                    try {
                        snapshotFlow { pickerListState.isScrollInProgress }.collect { scrolling ->
                            ListScrollBudget.set("stack_picker", scrolling)
                        }
                    } finally {
                        ListScrollBudget.set("stack_picker", false)
                    }
                }
                LazyColumn(Modifier.heightIn(min = 260.dp, max = 470.dp), state = pickerListState) {
                    items(choices, key = { it.path }) { file ->
                        val checked = file.path in selectedPaths
                        ListItem(
                            headlineContent = {
                                Text(file.displayTitle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            },
                            supportingContent = {
                                Text(
                                    listOf(file.artist.takeIf(String::isNotBlank), formatDuration(file.durationMs))
                                        .filterNotNull().joinToString(" • "),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            leadingContent = {
                                QueueThumbnail(file, onLoadThumbnail) { pickerListState.isScrollInProgress }
                            },
                            trailingContent = {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { toggle(file.path) },
                                    enabled = checked || selectedPaths.size < maxSelection,
                                )
                            },
                            modifier = Modifier.fillMaxWidth().clickable { toggle(file.path) }
                                .inspectElement("STACK_PICKER_ROW", file.name),
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                        HorizontalDivider(color = gaDividerColor())
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = selectedPaths.isNotEmpty(),
                onClick = { onPick(selectedPaths.mapNotNull { path -> files.firstOrNull { it.path == path } }) },
            ) { Text(uiText(language, "Add ${selectedPaths.size}", "加入 ${selectedPaths.size} 首")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText(language, "Close", "關閉")) } },
    )
}

@Composable
private fun StackRecommendationPicker(
    recommendations: List<StackRecommendation>,
    maxSelection: Int,
    language: AppLanguage,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    onDismiss: () -> Unit,
    onPick: (List<MediaFile>) -> Unit,
) {
    var selectedPaths by rememberSaveable { mutableStateOf(emptyList<String>()) }
    fun toggle(path: String) {
        selectedPaths = if (path in selectedPaths) selectedPaths - path
        else if (selectedPaths.size < maxSelection) selectedPaths + path
        else selectedPaths
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(.96f),
        title = {
            Column {
                Text(uiText(language, "Offline recommendations", "離線推薦"), fontWeight = FontWeight.Bold)
                Text(
                    uiText(
                        language,
                        "Local filename, folder, metadata, duration and play-history signals only",
                        "只使用本機檔名、資料夾、媒體資料、時長及播放記錄",
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            if (recommendations.isEmpty()) {
                Text(
                    uiText(
                        language,
                        "No strong local matches yet. Add a track or enable local play history to give Stack more context.",
                        "暫時沒有足夠相似的本機歌曲。先加入歌曲，或啟用本機播放記錄以提供更多線索。",
                    ),
                )
            } else {
                val listState = rememberLazyListState()
                LazyColumn(Modifier.heightIn(min = 220.dp, max = 470.dp), state = listState) {
                    items(recommendations, key = { it.file.path }) { recommendation ->
                        val file = recommendation.file
                        val checked = file.path in selectedPaths
                        ListItem(
                            headlineContent = {
                                Text(file.displayTitle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            },
                            supportingContent = {
                                Text(
                                    recommendation.reasons.joinToString(" • ") { recommendationReason(it, language) },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            leadingContent = { QueueThumbnail(file, onLoadThumbnail) { listState.isScrollInProgress } },
                            trailingContent = {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { toggle(file.path) },
                                    enabled = checked || selectedPaths.size < maxSelection,
                                )
                            },
                            modifier = Modifier.fillMaxWidth().clickable { toggle(file.path) }
                                .inspectElement("STACK_RECOMMENDATION_ROW", file.name),
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                        HorizontalDivider(color = gaDividerColor())
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = selectedPaths.isNotEmpty(),
                onClick = { onPick(recommendations.filter { it.file.path in selectedPaths }.map { it.file }) },
            ) { Text(uiText(language, "Add ${selectedPaths.size}", "加入 ${selectedPaths.size} 首")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText(language, "Close", "關閉")) } },
    )
}

@Composable
private fun SaveStackDialog(
    language: AppLanguage,
    count: Int,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var keyword by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiText(language, "Save Stack", "儲存疊播")) },
        text = {
            Column {
                Text(
                    uiText(
                        language,
                        "Save this $count-track simultaneous mix, including its primary track, levels, mute, solo and loop. It stays separate from Library playlists.",
                        "儲存這 $count 首的同時播放組合，包括主歌曲、音量、靜音、獨奏與循環，與音樂庫播放清單分開。",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    singleLine = true,
                    label = { Text(uiText(language, "Stack name (optional)", "疊播名稱（選填）")) },
                    supportingText = {
                        Text(
                            uiText(
                                language,
                                "Leave blank to use the keyword or a local Stack track-count name.",
                                "留空時會使用關鍵字，或以本機疊播歌曲數自動命名。",
                            ),
                        )
                    },
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = keyword,
                    onValueChange = { keyword = it.take(80) },
                    singleLine = true,
                    label = { Text(uiText(language, "My Stack keyword (optional)", "我的疊播關鍵字（選填）")) },
                    placeholder = { Text(uiText(language, "e.g. live, piano, Ado", "例如：live、piano、Ado")) },
                    supportingText = {
                        Text(
                            uiText(
                                language,
                                "A local label for this mix. It does not change its saved tracks.",
                                "此組合的本機標籤，不會改變已儲存的歌曲。",
                            ),
                        )
                    },
                )
            }
        },
        confirmButton = {
            Button(
                enabled = count > 0,
                onClick = { onSave(name.trim(), keyword.trim()) },
                modifier = Modifier.inspectElement("STACK_SAVE_CONFIRM_BUTTON", "Saves this mix, including primary, levels, loop and alignment offsets"),
            ) {
                Text(uiText(language, "Save", "儲存"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText(language, "Cancel", "取消")) } },
    )
}

private fun recommendationReason(reason: StackRecommendationReason, language: AppLanguage): String =
    when (reason) {
        StackRecommendationReason.FILENAME -> uiText(language, "similar name", "相似檔名")
        StackRecommendationReason.SAME_FOLDER -> uiText(language, "same folder", "同一資料夾")
        StackRecommendationReason.SAME_ARTIST -> uiText(language, "same artist", "同一歌手")
        StackRecommendationReason.SAME_ALBUM -> uiText(language, "same album", "同一專輯")
        StackRecommendationReason.SIMILAR_DURATION -> uiText(language, "similar length", "相近時長")
        StackRecommendationReason.PLAY_HISTORY -> uiText(language, "played nearby", "播放記錄相近")
    }
