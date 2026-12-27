package com.local.listentomusic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Rect
import android.graphics.Bitmap
import android.os.Build
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.StayCurrentLandscape
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.WebAsset
import com.local.listentomusic.ui.theme.GaAlpha
import com.local.listentomusic.data.FloatingWindowMode
import com.local.listentomusic.data.nextFloatingMode
import com.local.listentomusic.playback.TemporaryPlaybackSpeed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.derivedStateOf
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.playback.StackPlayback
import com.local.listentomusic.playback.StackSession
import com.local.listentomusic.playback.stackMappedPosition
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.media3.ui.PlayerView
import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.playback.stackTransportUsesLoopIcon
import com.local.listentomusic.playback.stackTransportUsesRepeatOneIcon
import com.local.listentomusic.SleepTimerState
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.playerTitle
import com.local.listentomusic.model.queueCoverFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.LocalLyrics
import com.local.listentomusic.sleepTimerOptions
import com.local.listentomusic.ui.components.ambientBackdrop
import com.local.listentomusic.ui.components.adaptiveAmbientBackdrop
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaMotion
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.GaVideoOverlay
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

internal val playbackSpeeds = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f)
internal const val HOLD_2X_ACTIVATION_MS = 700L
internal const val HOLD_2X_LOCK_DISTANCE_DP = 72f
internal const val NOW_PLAYING_AMBIENT_BOTTOM_BLEND = 0.62f
internal const val NOW_PLAYING_AMBIENT_PANEL_ALPHA = 0.32f
internal const val NOW_PLAYING_AMBIENT_ROW_ALPHA = 0f
internal const val NOW_PLAYING_AMBIENT_OUTLINE_ALPHA = 0.34f
internal const val NOW_PLAYING_ART_STAGE_ALPHA = 0.32f

internal fun nowPlayingMetadataLine(file: MediaFile?): String =
    file?.let {
        listOf(it.artist.trim(), it.album.trim())
            .filter(String::isNotBlank)
            .distinct()
            .joinToString(" · ")
    }.orEmpty()

internal fun shouldLockHeldDoubleSpeed(dragAfterHoldPx: Float, thresholdPx: Float): Boolean =
    thresholdPx > 0f && dragAfterHoldPx >= thresholdPx
internal fun heldDoubleSpeedUnlockRequested(armed: Boolean, dragAfterHoldPx: Float, thresholdPx: Float): Boolean =
    armed && thresholdPx > 0f && dragAfterHoldPx <= -thresholdPx
internal fun isDoubleSpeed(speed: Float): Boolean = kotlin.math.abs(speed - 2f) <= 0.01f

/** The video speed banner is gesture feedback, not a permanent 2× status display. */
internal enum class VideoSpeedHint { PULL_UP_FOR_NORMAL, PULL_TO_LOCK, LOCK_CONFIRMED }

internal fun videoSpeedHint(
    unlockArmed: Boolean, temporaryDoubleSpeed: Boolean,
    lockConfirmationVisible: Boolean, speed: Float,
): VideoSpeedHint? = when {
    unlockArmed -> VideoSpeedHint.PULL_UP_FOR_NORMAL
    temporaryDoubleSpeed -> VideoSpeedHint.PULL_TO_LOCK
    lockConfirmationVisible && isDoubleSpeed(speed) -> VideoSpeedHint.LOCK_CONFIRMED
    else -> null
}

internal fun videoSpeedHintText(language: AppLanguage, hint: VideoSpeedHint): String = when (hint) {
    VideoSpeedHint.PULL_UP_FOR_NORMAL -> when (language) {
        AppLanguage.ENGLISH -> "2× · Pull up for 1×"
        AppLanguage.TRADITIONAL_CHINESE -> "2× · 上拉回到 1×"
        AppLanguage.CANTONESE -> "2× · 向上拉返 1×"
        AppLanguage.JAPANESE -> "2× · 上にスワイプして1×"
        AppLanguage.GERMAN -> "2× · Nach oben für 1×"
        AppLanguage.FRENCH -> "2× · Glisser vers le haut pour 1×"
    }
    VideoSpeedHint.PULL_TO_LOCK -> when (language) {
        AppLanguage.ENGLISH -> "2× · Pull down to lock"
        AppLanguage.TRADITIONAL_CHINESE -> "2× · 下拉鎖定"
        AppLanguage.CANTONESE -> "2× · 向下拉鎖定"
        AppLanguage.JAPANESE -> "2× · 下にスワイプして固定"
        AppLanguage.GERMAN -> "2× · Nach unten zum Sperren"
        AppLanguage.FRENCH -> "2× · Glisser vers le bas pour verrouiller"
    }
    VideoSpeedHint.LOCK_CONFIRMED -> when (language) {
        AppLanguage.ENGLISH -> "2× · Locked"
        AppLanguage.TRADITIONAL_CHINESE -> "2× · 已鎖定"
        AppLanguage.CANTONESE -> "2× · 鎖定咗"
        AppLanguage.JAPANESE -> "2× · 固定中"
        AppLanguage.GERMAN -> "2× · Gesperrt"
        AppLanguage.FRENCH -> "2× · Verrouillé"
    }
}

internal fun shouldShowPlayerLock(immersiveVideo: Boolean, videoControlsVisible: Boolean): Boolean =
    !immersiveVideo || videoControlsVisible

/** Middle 30% toggles chrome; side taps retain their double-tap seek behavior. */
internal fun isCenterVideoTap(x: Float, width: Float): Boolean =
    width > 0f && x.isFinite() && seekSideForX(x, width) == null

internal fun shouldAutoHideVideoChrome(
    immersive: Boolean, visible: Boolean, seeking: Boolean,
    panActive: Boolean, playerGestureActive: Boolean, temporarySpeed: Boolean,
    speedUnlockArmed: Boolean, timelineActive: Boolean = false,
): Boolean = immersive && visible && !seeking && !panActive &&
    !playerGestureActive && !temporarySpeed && !speedUnlockArmed && !timelineActive

/** Reserve the same 48dp slot per action. Drop secondary actions when safe width shrinks. */
internal data class ToolbarActionVisibility(
    val floatingLauncher: Boolean,
    val home: Boolean,
    val floatingMode: Boolean,
)
internal fun toolbarActionVisibility(
    availableWidthDp: Float, hasRotate: Boolean, hasFrameMode: Boolean = false,
): ToolbarActionVisibility {
    // 32dp horizontal chrome. Essential: Rotate, Lock, Fullscreen, Close
    // and (on immersive video) Fit/Crop. No optional button can displace them.
    val baseDp = (if (hasRotate) 224f else 176f) + if (hasFrameMode) 48f else 0f
    return ToolbarActionVisibility(
        floatingLauncher = availableWidthDp >= baseDp + 96f,
        home = availableWidthDp >= baseDp + 48f,
        floatingMode = availableWidthDp >= baseDp + 144f,
    )
}

/** Native Media3 resizing must never select FILL (stretch). The primary
 * fullscreen video is independent of the decorative wallpaper scale setting.
 * Crop preserves aspect ratio by trimming edges; Fit preserves the whole frame.
 */
internal enum class FullscreenFrameMode { FIT, CROP }
internal fun fullscreenResizeMode(mode: FullscreenFrameMode): Int = when (mode) {
    FullscreenFrameMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    FullscreenFrameMode.CROP -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
}

internal fun toolbarAvailableSlots(widthPx: Int, targetPx: Int, chromePx: Int): Int =
    if (targetPx <= 0) 0 else ((widthPx - chromePx).coerceAtLeast(0) / targetPx)

internal fun fittedVideoPanLimit(viewport: IntSize, aspectRatio: Float, scale: Float): Offset {
    if (viewport.width <= 0 || viewport.height <= 0 || !aspectRatio.isFinite() ||
        aspectRatio <= 0f || !scale.isFinite() || scale <= 1f) return Offset.Zero
    val width = viewport.width.toFloat()
    val height = viewport.height.toFloat()
    val fitWidth = minOf(width, height * aspectRatio)
    val fitHeight = minOf(height, width / aspectRatio)
    return Offset(
        ((fitWidth * scale - width) / 2f).coerceAtLeast(0f),
        ((fitHeight * scale - height) / 2f).coerceAtLeast(0f),
    )
}

internal fun clampVideoPan(
    requested: Offset, viewport: IntSize, aspectRatio: Float, scale: Float,
): Offset {
    val limit = fittedVideoPanLimit(viewport, aspectRatio, scale)
    return Offset(
        requested.x.coerceIn(-limit.x, limit.x),
        requested.y.coerceIn(-limit.y, limit.y),
    )
}

internal fun playerLockLocalOffset(
    rootBounds: androidx.compose.ui.geometry.Rect?,
    anchorBounds: androidx.compose.ui.geometry.Rect?,
): IntOffset? {
    if (rootBounds == null || anchorBounds == null) return null
    return IntOffset(
        (anchorBounds.left - rootBounds.left).roundToInt(),
        (anchorBounds.top - rootBounds.top).roundToInt(),
    )
}

private val LocalSystemPlayer = androidx.compose.runtime.compositionLocalOf { false }
private val LocalPlayerTitles = androidx.compose.runtime.compositionLocalOf {
    emptyMap<String, com.local.listentomusic.model.LocalOverride>()
}
@Composable private fun playerStatusInsets() = if (LocalSystemPlayer.current) WindowInsets(0) else WindowInsets.statusBars
@Composable private fun playerNavigationInsets() = if (LocalSystemPlayer.current) WindowInsets(0) else WindowInsets.navigationBars

internal enum class SeekSide { LEFT, RIGHT }

/** Side seek zones only. The middle 30% is deliberately inert. */
internal fun seekSideForX(x: Float, width: Float): SeekSide? = when {
    width <= 0f -> null
    x < width * .35f -> SeekSide.LEFT
    x > width * .65f -> SeekSide.RIGHT
    else -> null
}

internal fun doubleTapSeekDelta(x: Float, width: Float, seekOffsetMs: Long): Long? = when (seekSideForX(x, width)) {
    SeekSide.LEFT -> -seekOffsetMs
    SeekSide.RIGHT -> seekOffsetMs
    null -> null
}

internal const val SIDE_DOUBLE_TAP_MS = 400L

/** Two quick taps seek only when both land on the same active side zone. */
internal fun sideDoubleTapSeeks(
    side: SeekSide?,
    nowMs: Long,
    lastSide: SeekSide?,
    lastTapMs: Long,
): Boolean {
    val elapsedMs = nowMs - lastTapMs
    return side != null && side == lastSide && elapsedMs in 1L..SIDE_DOUBLE_TAP_MS
}

private val LocalFloatingMode = androidx.compose.runtime.compositionLocalOf { FloatingWindowMode.MINI_WINDOW }
private val LocalFloatingModeChange = androidx.compose.runtime.compositionLocalOf<(FloatingWindowMode) -> Unit> { {} }
private val LocalPlayerLocked = androidx.compose.runtime.compositionLocalOf { false }
private val LocalQuietQueue = androidx.compose.runtime.compositionLocalOf { false }
private val LocalToolbarCenter = androidx.compose.runtime.compositionLocalOf<@Composable () -> Unit> { {} }
private val LocalQueueScrollBounds = androidx.compose.runtime.compositionLocalOf<(androidx.compose.ui.geometry.Rect) -> Unit> { {} }

@Composable
private fun Modifier.playerControlSemantics(): Modifier =
    if (LocalPlayerLocked.current) clearAndSetSemantics { } else this

/** Frame Ambient must leave the native Fit margins outside the actual video.
 * Crop intentionally has no unused margins. Keep aspect/pixel geometry uniform.
 */
internal fun fullscreenAmbientVideoBounds(viewport: Rect?, displayAspect: Float): Rect? {
    viewport ?: return null
    val fitted = com.local.listentomusic.ui.components.aspectPreservingVideoSize(
        viewport.width(), viewport.height(), displayAspect, crop = false,
    ) ?: return viewport
    val dx = (viewport.width() - fitted.width) / 2
    val dy = (viewport.height() - fitted.height) / 2
    return Rect(viewport.left + dx, viewport.top + dy,
        viewport.left + dx + fitted.width, viewport.top + dy + fitted.height)
}

@Composable
fun NowPlayingScreen(
    floatingWindowMode: FloatingWindowMode,
    onFloatingWindowModeChange: (FloatingWindowMode) -> Unit,
    playback: PlaybackUiState,
    artwork: Bitmap?,
    queue: List<MediaFile>,
    lyrics: LocalLyrics?,
    showFileDetails: Boolean,
    editableQueue: Boolean,
    blackDiscMode: Boolean,
    language: AppLanguage,
    controller: MediaController?,
    contentPadding: PaddingValues,
    isPictureInPicture: Boolean,
    onVideoBoundsChanged: (Rect) -> Unit,
    onPictureInPicture: () -> Unit,
    onHome: () -> Unit,
    onClose: () -> Unit,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onSpeed: (Float) -> Unit,
    onRepeat: () -> Unit,
    onSleepTimer: (Long) -> Unit,
    sleepTimer: SleepTimerState,
    seekOffsetMs: Long = 5_000L,
    onSeekBy: (Long) -> Unit,
    onPlayQueueItem: (Int) -> Unit,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    onLoadWaveform: suspend (String) -> FloatArray?,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueItem: (Int) -> Unit,
    onBeginTemporaryDoubleSpeed: (TemporaryPlaybackSpeed.Origin) -> Boolean,
    onEndTemporaryDoubleSpeed: () -> Unit,
    onLockTemporaryDoubleSpeed: () -> Boolean,
    isFavourite: Boolean,
    onToggleFavourite: (String) -> Unit,
    onShareCurrentMedia: () -> Unit,
    onShareQueue: () -> Unit,
    onAddQueueItemToList: (MediaFile) -> Unit = {},
    systemOverlay: Boolean = false,
    initialFullscreen: Boolean = false,
    onFullscreenChanged: (Boolean) -> Unit = {},
    sharedVideoView: PlayerView? = null,
    onSharedVideoReleased: () -> Unit = {},
    ambientPreferences: com.local.listentomusic.data.UserPreferences? = null,
    onToolbarBoundsChanged: (androidx.compose.ui.geometry.Rect) -> Unit = {},
    toolbarInputModifier: Modifier = Modifier,
    toolbarCenterContent: @Composable () -> Unit = {},
) {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalSystemPlayer provides systemOverlay,
        LocalPlayerTitles provides ambientPreferences?.localOverrides.orEmpty(),
        LocalFloatingMode provides floatingWindowMode,
        LocalFloatingModeChange provides onFloatingWindowModeChange,
        LocalToolbarCenter provides toolbarCenterContent,
    ) {
    var fullscreen by rememberSaveable { mutableStateOf(initialFullscreen) }
    var fullscreenLandscape by rememberSaveable { mutableStateOf(false) }
    // Only aspect-preserving fullscreen options. Fit defaults to whole frame;
    // Crop trims edges when the user explicitly selects screen fill.
    var fullscreenFrameMode by rememberSaveable { mutableStateOf(FullscreenFrameMode.FIT) }
    val toggleFullscreen = {
        if (systemOverlay && playback.isVideo && !fullscreen) {
            // The real Activity owns fullscreen geometry. Keep the current
            // overlay stable while it opens instead of resizing video twice.
            onFullscreenChanged(true)
        } else {
            if (!fullscreen) fullscreenLandscape = false
            fullscreen = !fullscreen
        }
    }
    var controlsLocked by rememberSaveable { mutableStateOf(false) }
    // Interaction is gated in the initial pointer pass; semantics are hidden only
    // for controls, not for the queue's accessible scroll actions.
    val lockHaptics = LocalHapticFeedback.current
    // A new event restarts the brief notice, not the player's chrome timer.
    var lockFeedback by remember { mutableStateOf<Pair<Long, Boolean>?>(null) }
    var lockAttention by remember { mutableStateOf(false) }
    val toggleControlsLock = {
        controlsLocked = !controlsLocked
        if (controlsLocked) {
            lockHaptics.performHapticFeedback(HapticFeedbackType.LongPress)
            lockFeedback = android.os.SystemClock.uptimeMillis() to false
        } else lockFeedback = null
    }
    LaunchedEffect(controlsLocked, lockFeedback) {
        if (!controlsLocked) lockFeedback = null
        lockAttention = controlsLocked && lockFeedback?.second == true
        if (lockFeedback != null) {
            delay(160)
            lockAttention = false
            delay(1_440)
            lockFeedback = null
        }
    }
    // The lock and the fullscreen video chrome share one visibility source.
    var videoControlsVisible by rememberSaveable { mutableStateOf(true) }
    // Both fullscreen toolbar and the separately elevated Lock action use one
    // transition timeline. Lock stays above the input blocker when controls are locked.
    val videoChromeTransition = updateTransition(
        targetState = videoControlsVisible, label = "fullscreen video chrome"
    )
    LaunchedEffect(fullscreen) { onFullscreenChanged(fullscreen) }

    if (isPictureInPicture && playback.isVideo) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            VideoSurface(playback.currentPath, controller, onVideoBoundsChanged, Modifier.fillMaxSize(),
                sharedVideoView, onSharedVideoReleased)
        }
        return@CompositionLocalProvider
    }

    // Shared list state for queue scrolling (used by locate button)
        val queueListState = rememberLazyListState()
        var locateTrigger by remember { mutableStateOf(0) }

        // The queue composable owns filtering, so it also owns the mapping from
        // MediaSession index to visible list index. This callback only requests locate.
        val onLocateCurrent = {
            if (!queueListState.isScrollInProgress) locateTrigger++
        }

        var playerRootBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
        var normalToolbarBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
        val (reducedMotion, powerSaving) = com.local.listentomusic.ui.components.ambientSystemConstraints()
        val noticeGapPx = with(LocalDensity.current) { GaSpacing.sm.roundToPx() }

        // The Library wallpaper is independent from the player. Adaptive keeps its
        // motion and intensity; every other browsing mode gets steady Ambient.
        val playerAmbient = remember(ambientPreferences) {
            ambientPreferences?.let {
                it.copy(
                    backgroundMode = if (it.backgroundMode == com.local.listentomusic.data.AppBackgroundMode.ADAPTIVE_DYNAMIC)
                        it.backgroundMode else com.local.listentomusic.data.AppBackgroundMode.AMBIENT,
                    adaptiveReactToVideo = true,
                )
            }
        }
    BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
                .padding(PaddingValues(horizontal = 0.dp, vertical = contentPadding.calculateTopPadding()))
                .onGloballyPositioned { playerRootBounds = it.boundsInWindow() }
                .inspectElement("NOW_PLAYING_SCREEN", "Current artwork or video, queue, timeline, and transport controls"),
        ) {
        val landscape = maxWidth > maxHeight
        val portraitVideoHeight = minOf(maxWidth / playback.videoAspectRatio.coerceIn(0.75f, 2.25f), maxHeight * 0.34f)
        val immersiveVideo = playback.isVideo && (fullscreen || landscape)
        var queueScrollBounds by remember(immersiveVideo, maxWidth, maxHeight) {
            mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
        }
        val reportQueueScrollBounds: (androidx.compose.ui.geometry.Rect) -> Unit =
            remember(immersiveVideo, maxWidth, maxHeight) { { queueScrollBounds = it } }
        var lockContentBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
        val backdrop = if (playerAmbient != null) {
            Modifier.adaptiveAmbientBackdrop(artwork, playback.currentPath, playerAmbient,
                extraDim = playerAmbient.backgroundDim,
                scrolling = queueListState.isScrollInProgress,
                steady = playerAmbient.backgroundMode == com.local.listentomusic.data.AppBackgroundMode.AMBIENT,
                playerPresentation = true)
        } else Modifier.ambientBackdrop(
            artwork,
            MaterialTheme.colorScheme.background.luminance() > .5f,
            playback.currentPath,
            bottomBlend = NOW_PLAYING_AMBIENT_BOTTOM_BLEND,
        )
        val wantsFrameAmbient = playback.isVideo && playerAmbient?.adaptiveReactToVideo == true
        var frameAmbientFailed by remember(controller, playback.currentPath) { mutableStateOf(false) }
        var frameAmbientStage by remember { mutableStateOf<Rect?>(null) }
        var frameAmbientZoom by remember(playback.currentPath) { mutableFloatStateOf(1f) }
        var frameAmbientPan by remember(playback.currentPath) { mutableStateOf(Offset.Zero) }
        // Immersive Fit uses the actual video frame as the light boundary, not
        // the whole viewport (which would leave no space for reflected light).
        val ambientStage = if (immersiveVideo && fullscreenFrameMode == FullscreenFrameMode.FIT) {
            fullscreenAmbientVideoBounds(frameAmbientStage, playback.videoAspectRatio)
        } else frameAmbientStage
        val frameAmbientLight = if (playerAmbient?.backgroundMode ==
            com.local.listentomusic.data.AppBackgroundMode.AMBIENT) .8f
            else com.local.listentomusic.ui.components.ambientUnit(playerAmbient?.adaptiveIntensity ?: 0f)
        val useFrameAmbient = wantsFrameAmbient && !frameAmbientFailed && frameAmbientLight > 0f &&
            !powerSaving &&
            com.local.listentomusic.ambient.hasFrameAmbientTrack(controller, playback.currentPath)
        val rotateFullscreen = {
            fullscreenLandscape = if (fullscreen) !fullscreenLandscape else !landscape
            fullscreen = true
        }
        // Invalidate measured window coordinates on the *requested* rotation as
        // well as the effective viewport change; never show a stale lock anchor.
        var lockAnchorBounds by remember(
            playback.isVideo, immersiveVideo, fullscreenLandscape, maxWidth, maxHeight,
        ) {
            mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
        }
        val reportLockAnchor: (androidx.compose.ui.geometry.Rect) -> Unit = { lockAnchorBounds = it }

        FullscreenEffect(enabled = fullscreen || (playback.isVideo && landscape),
            landscape = if (fullscreen) fullscreenLandscape else null)
        BackHandler(enabled = fullscreen) { fullscreen = false }
        BackHandler(enabled = controlsLocked) { controlsLocked = false }

        androidx.compose.runtime.CompositionLocalProvider(
            LocalPlayerLocked provides controlsLocked,
            LocalQuietQueue provides (powerSaving || reducedMotion),
            LocalQueueScrollBounds provides reportQueueScrollBounds,
        ) {
        Box(Modifier.fillMaxSize().then(backdrop)
            .onGloballyPositioned { lockContentBounds = it.boundsInWindow() }
            .then(if (controlsLocked) Modifier.testTag("PLAYER_LOCK_INPUT_BLOCKER") else Modifier)
            .playerLockInput(controlsLocked,
                lockContentBounds?.let { root -> queueScrollBounds?.translate(-root.topLeft) },
            ) { position ->
                lockFeedback = android.os.SystemClock.uptimeMillis() to true
                if (immersiveVideo) {
                    videoControlsVisible = if (isCenterVideoTap(position.x, constraints.maxWidth.toFloat()))
                        !videoControlsVisible else true
                }
            }) {
        if (useFrameAmbient && controller != null) {
            com.local.listentomusic.ambient.FrameAmbientPresentation(
                controller, overlay = sharedVideoView != null, stage = ambientStage,
                crop = immersiveVideo && fullscreenFrameMode == FullscreenFrameMode.CROP,
                zoom = frameAmbientZoom, panX = frameAmbientPan.x, panY = frameAmbientPan.y,
                intensity = frameAmbientLight *
                    (1f - com.local.listentomusic.ui.components.ambientUnit(playerAmbient.backgroundDim)),
                onFailure = { frameAmbientFailed = true },
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (playback.isVideo) {
            // Native fullscreen video fills only its aspect-correct rectangle;
            // leave the unused Fit margins open to the sampled Ambient below.
            val pageInsets = if (immersiveVideo) WindowInsets(0) else playerStatusInsets()
            val videoPageModifier = Modifier.fillMaxSize()
                .windowInsetsPadding(pageInsets)
            Column(videoPageModifier) {
                if (!immersiveVideo) {
                                    NowPlayingTopBar(
                                        language = language,
                                        onPictureInPicture = onPictureInPicture,
                                        onHome = onHome,
                                        onFullscreen = toggleFullscreen,
                                        onClose = onClose,
                                        frameLit = useFrameAmbient,
                                        onLock = toggleControlsLock,
                                        locked = controlsLocked,
                                        lockAttention = lockAttention,
                                        onLockAnchorBoundsChanged = reportLockAnchor,
                                        onTopBarBoundsChanged = {
                                            normalToolbarBounds = it
                                            onToolbarBoundsChanged(it)
                                        },
                                        reservePullHandle = systemOverlay,
                                        modifier = toolbarInputModifier,
                                    )
                                }
                                VideoPlayerStage(
                    playback = playback,
                    controller = controller,
                    sharedVideoView = sharedVideoView,
                    onSharedVideoReleased = onSharedVideoReleased,
                    frameAmbient = useFrameAmbient,
                    onFrameAmbientStage = { frameAmbientStage = it },
                    onFrameAmbientTransform = { zoom, pan ->
                        if (frameAmbientZoom != zoom) frameAmbientZoom = zoom
                        if (frameAmbientPan != pan) frameAmbientPan = pan
                    },
                    onFullscreenToolbarBoundsChanged = onToolbarBoundsChanged,
                    immersive = immersiveVideo,
                    onVideoBoundsChanged = onVideoBoundsChanged,
                    onHome = onHome,
                    onClose = onClose,
                    onPictureInPicture = onPictureInPicture,
                    onFullscreen = toggleFullscreen,
                    onRotate = rotateFullscreen,
                    landscape = if (fullscreen) fullscreenLandscape else landscape,
                    onTogglePlay = onTogglePlay,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onSeek = onSeek,
                    seekOffsetMs = seekOffsetMs,
                    onSeekBy = onSeekBy,
                    onSpeed = onSpeed,
                    onBeginTemporaryDoubleSpeed = onBeginTemporaryDoubleSpeed,
                    onEndTemporaryDoubleSpeed = onEndTemporaryDoubleSpeed,
                    onLockTemporaryDoubleSpeed = onLockTemporaryDoubleSpeed,
                    onLockAnchorBoundsChanged = reportLockAnchor,
                    onToggleControlsLock = toggleControlsLock,
                    controlsLocked = controlsLocked,
                    lockAttention = lockAttention,
                    frameMode = fullscreenFrameMode,
                    onToggleFrameMode = {
                        fullscreenFrameMode = if (fullscreenFrameMode == FullscreenFrameMode.FIT)
                            FullscreenFrameMode.CROP else FullscreenFrameMode.FIT
                    },
                    controlsVisible = videoControlsVisible,
                    chromeTransition = videoChromeTransition,
                    onControlsVisibilityChange = { videoControlsVisible = it },
                    modifier = (if (immersiveVideo) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier.fillMaxWidth()
                            .height(portraitVideoHeight)
                    }).playerControlSemantics(),
                )
                if (!immersiveVideo) {
                                    SecondaryControls(
                                        playback = playback.copy(appLanguage = language),
                                        queue = queue,
                                        lyrics = lyrics,
                                        showFileDetails = showFileDetails,
                                        editableQueue = editableQueue,
                                        language = language,
                                        onSpeed = onSpeed,
                                        onBeginSpeedHold = { onBeginTemporaryDoubleSpeed(TemporaryPlaybackSpeed.Origin.SPEED_BUTTON) },
                                        onEndSpeedHold = onEndTemporaryDoubleSpeed,
                                        onRepeat = onRepeat,
                                        onPrevious = onPrevious,
                                        onTogglePlay = onTogglePlay,
                                        onNext = onNext,
                                        onSleepTimer = onSleepTimer,
                                        sleepTimer = sleepTimer,
                                        onPlayQueueItem = onPlayQueueItem,
                                        onLoadThumbnail = onLoadThumbnail,
                                        onSeek = onSeek,
                                        onMoveQueueItem = onMoveQueueItem,
                                        onRemoveQueueItem = onRemoveQueueItem,
                                        onShareQueue = onShareQueue,
                                        onAddQueueItemToList = onAddQueueItemToList,
                                        isFavourite = isFavourite,
                                        onToggleFavourite = { playback.currentPath?.let(onToggleFavourite) },
                                        onShareCurrentMedia = onShareCurrentMedia,
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        queueListState = queueListState,
                                        locateTrigger = locateTrigger,
                                        onLocateCurrent = onLocateCurrent,
                                    )
                                }
            }
        } else {
            // Audio uses the same presentation actions as video. Keep them outside
            // artwork/loading branches and consume safe insets only once.
            Column(Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout)
                .windowInsetsPadding(playerStatusInsets())
                .windowInsetsPadding(playerNavigationInsets())) {
                NowPlayingTopBar(
                    language = language,
                    onPictureInPicture = onPictureInPicture,
                    onHome = onHome,
                    onFullscreen = toggleFullscreen,
                    onRotate = if (fullscreen && !systemOverlay) rotateFullscreen else null,
                    landscape = fullscreenLandscape,
                    onClose = onClose,
                    fullscreen = fullscreen,
                    onLock = toggleControlsLock,
                    locked = controlsLocked,
                    lockAttention = lockAttention,
                    onLockAnchorBoundsChanged = reportLockAnchor,
                    onTopBarBoundsChanged = {
                        normalToolbarBounds = it
                        onToolbarBoundsChanged(it)
                    },
                    reservePullHandle = systemOverlay && !fullscreen,
                    modifier = toolbarInputModifier,
                )
                AudioPlayer(
                    playback = playback.copy(appLanguage = language),
                    artwork = artwork,
                    queue = queue,
                    lyrics = lyrics,
                    showFileDetails = showFileDetails,
                    editableQueue = editableQueue,
                    blackDiscMode = blackDiscMode,
                    language = language,
                    onTogglePlay = onTogglePlay,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onSeek = onSeek,
                    onSpeed = onSpeed,
                    onBeginSpeedHold = { onBeginTemporaryDoubleSpeed(TemporaryPlaybackSpeed.Origin.SPEED_BUTTON) },
                    onEndSpeedHold = onEndTemporaryDoubleSpeed,
                    onRepeat = onRepeat,
                    onSleepTimer = onSleepTimer,
                    sleepTimer = sleepTimer,
                    seekOffsetMs = seekOffsetMs,
                    onSeekBy = onSeekBy,
                    onPlayQueueItem = onPlayQueueItem,
                    onLoadThumbnail = onLoadThumbnail,
                    onLoadWaveform = onLoadWaveform,
                    onMoveQueueItem = onMoveQueueItem,
                    onRemoveQueueItem = onRemoveQueueItem,
                    onShareQueue = onShareQueue,
                    onAddQueueItemToList = onAddQueueItemToList,
                    isFavourite = isFavourite,
                    onToggleFavourite = { playback.currentPath?.let(onToggleFavourite) },
                    onShareCurrentMedia = onShareCurrentMedia,
                    queueListState = queueListState,
                    locateTrigger = locateTrigger,
                    onLocateCurrent = onLocateCurrent,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                )
            }
        }
        }
        }
        if (controlsLocked) {
            playerLockLocalOffset(playerRootBounds, lockAnchorBounds)?.let { lockOffset ->
                // The *visible* Lock/Unlock glyph lives inside NowPlayingTopBar
                // with Rotate, Fullscreen and Close, so it has identical scrim,
                // fade, geometry and clipping. Only this transparent hit target
                // is elevated over the locked-player input blocker.
                videoChromeTransition.AnimatedVisibility(
                    visible = { shouldShowPlayerLock(immersiveVideo, it) },
                    modifier = Modifier.offset { lockOffset }.size(GaControl.touchTarget),
                    enter = fadeIn(animationSpec = tween(180)),
                    exit = fadeOut(animationSpec = tween(180)),
                ) {
                    Box(Modifier.size(GaControl.touchTarget)
                        .inspectElement("PLAYER_UNLOCK_HIT_TARGET", "Unlocks blocked player controls")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = toggleControlsLock,
                        )
                        .semantics {
                            contentDescription = uiText(language, "Unlock player controls", "解鎖播放器控制")
                            stateDescription = uiText(language, "Controls locked", "控制已鎖定")
                        })
                }
            }
        }
        if (controlsLocked && lockFeedback != null && (!immersiveVideo || videoControlsVisible)) {
            val noticeDensity = LocalDensity.current
            Text(
                text = if (lockFeedback?.second == true)
                    uiText(language, "Tap lock to unlock", "輕觸鎖頭以解鎖")
                    else uiText(language, "Controls locked", "控制已鎖定"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopCenter).offset {
                    val videoBottom = if (immersiveVideo) constraints.maxHeight else
                        ((normalToolbarBounds?.bottom ?: playerRootBounds?.top ?: 0f) -
                            (playerRootBounds?.top ?: 0f)).roundToInt() +
                            with(noticeDensity) { portraitVideoHeight.roundToPx() }
                    IntOffset(0, (videoBottom - with(noticeDensity) {
                        (if (immersiveVideo) 100.dp else 36.dp).roundToPx()
                    }).coerceAtLeast(0))
                }.testTag("PLAYER_LOCK_NOTICE")
                    .semantics { liveRegion = LiveRegionMode.Polite }
                    .clip(RoundedCornerShape(GaRadius.control))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = GaAlpha.notice))
                    .padding(horizontal = GaSpacing.md, vertical = GaSpacing.xs),
            )
        }
        NowPlayingPowerSavingNotice(
            powerSaving = powerSaving,
            visible = !fullscreen && !immersiveVideo && playback.currentPath != null && normalToolbarBounds != null,
            language = language,
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().offset {
                val root = playerRootBounds
                val toolbar = normalToolbarBounds
                IntOffset(0, if (root != null && toolbar != null)
                    (toolbar.bottom - root.top).roundToInt().coerceAtLeast(0) + noticeGapPx else 0)
            }.padding(horizontal = GaSpacing.md),
        )
    }
}
}

@Composable
private fun VideoPlayerStage(
    playback: PlaybackUiState,
    controller: MediaController?,
    sharedVideoView: PlayerView?,
    onSharedVideoReleased: () -> Unit,
    immersive: Boolean,
    onVideoBoundsChanged: (Rect) -> Unit,
    frameAmbient: Boolean,
    onFrameAmbientStage: (Rect) -> Unit,
    onFrameAmbientTransform: (Float, Offset) -> Unit,
    onFullscreenToolbarBoundsChanged: (androidx.compose.ui.geometry.Rect) -> Unit,
    onHome: () -> Unit,
    onClose: () -> Unit,
    onPictureInPicture: () -> Unit,
    onFullscreen: () -> Unit,
    onRotate: () -> Unit,
    landscape: Boolean,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    seekOffsetMs: Long = 5_000L,
    onSeekBy: (Long) -> Unit,
    onSpeed: (Float) -> Unit,
    onBeginTemporaryDoubleSpeed: (TemporaryPlaybackSpeed.Origin) -> Boolean,
    onEndTemporaryDoubleSpeed: () -> Unit,
    onLockTemporaryDoubleSpeed: () -> Boolean,
    onLockAnchorBoundsChanged: (androidx.compose.ui.geometry.Rect) -> Unit,
    onToggleControlsLock: () -> Unit,
    controlsLocked: Boolean,
    lockAttention: Boolean,
    frameMode: FullscreenFrameMode,
    onToggleFrameMode: () -> Unit,
    controlsVisible: Boolean,
    chromeTransition: Transition<Boolean>,
    onControlsVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier,
) {
    var seekFeedback by remember { mutableStateOf(0L to 0L) }
    var seeking by remember { mutableStateOf(false) }
    var seekPosition by remember { mutableFloatStateOf(0f) }
    val hasDuration = playback.durationMs > 0L
    val maximum = if (hasDuration) playback.durationMs.toFloat() else 1f
    val targetPosition = if (hasDuration) playback.positionMs.toFloat() else 0f
    val position = if (seeking) seekPosition else if (immersive && controlsVisible) {
        animateFloatAsState(targetPosition, tween(if (playback.isPlaying) 450 else 0, easing = LinearEasing),
            label = "timeline-position").value
    } else targetPosition
    val currentPlayback by androidx.compose.runtime.rememberUpdatedState(playback)
    val haptics = LocalHapticFeedback.current
    val lockThresholdPx = with(LocalDensity.current) { HOLD_2X_LOCK_DISTANCE_DP.dp.toPx() }
    var temporaryDoubleSpeed by remember { mutableStateOf(false) }
    var unlockDoubleSpeedArmed by remember { mutableStateOf(false) }
    // Clear the one-shot lock confirmation on a media change; never render
    // a permanent "2× Locked" banner over the video.
    var lockConfirmationVisible by remember(playback.currentPath) { mutableStateOf(false) }
    LaunchedEffect(lockConfirmationVisible, playback.currentPath) {
        if (lockConfirmationVisible) {
            delay(1_200)
            lockConfirmationVisible = false
        }
    }
    var panGestureActive by remember { mutableStateOf(false) }
    var playerGestureActive by remember { mutableStateOf(false) }
    var speedButtonPressed by remember { mutableStateOf(false) }
    var timelineInteractionActive by remember { mutableStateOf(false) }
    var lastViewportSize by remember { mutableStateOf(IntSize.Zero) }
    var toolbarWindowBounds by remember(immersive, landscape) {
        mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    }
    var stageWindowBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val density = LocalDensity.current
    val currentControlsVisible by rememberUpdatedState(controlsVisible)
    val currentImmersive by rememberUpdatedState(immersive)
    val tracks = LocalFullscreenTracks.current.takeIf { immersive }
    val toolbarBottomPx = if (toolbarWindowBounds != null && stageWindowBounds != null)
        (toolbarWindowBounds!!.bottom - stageWindowBounds!!.top).coerceAtLeast(0f)
    else with(density) { 72.dp.toPx() }
    val safeBottomPx = with(density) { 16.dp.toPx() } +
        WindowInsets.displayCutout.getBottom(density).toFloat() +
        playerNavigationInsets().getBottom(density).toFloat()
    val canShowTimeline = lastViewportSize.height == 0 ||
        lastViewportSize.height > toolbarBottomPx + with(density) { 90.dp.toPx() } + safeBottomPx
    val canShowTransport = lastViewportSize.height == 0 ||
        lastViewportSize.height > toolbarBottomPx + with(density) { 172.dp.toPx() } + safeBottomPx

    // A zoom/pan transform is viewport-relative, not an intrinsic media setting.
    // Do not carry it into a differently sized portrait/landscape viewport.
    var videoScale by remember { mutableFloatStateOf(1f) }
    var videoOffset by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(videoScale, videoOffset) { onFrameAmbientTransform(videoScale, videoOffset) }
    LaunchedEffect(playback.currentPath, playback.videoAspectRatio) {
        videoScale = 1f
        videoOffset = Offset.Zero
    }

    // Keep the full 2.5-second auto-hide timer while playing or paused, but
    // never interrupt a live slider/zoom/hold gesture. Gestures restart the timer.
    LaunchedEffect(immersive, controlsVisible, playback.currentPath,
        seeking, timelineInteractionActive, panGestureActive, playerGestureActive,
        temporaryDoubleSpeed, unlockDoubleSpeedArmed, speedButtonPressed,
    ) {
        if (shouldAutoHideVideoChrome(
                immersive, controlsVisible, seeking,
                panGestureActive, playerGestureActive,
                temporaryDoubleSpeed || speedButtonPressed, unlockDoubleSpeedArmed, timelineInteractionActive,
            )
        ) {
            delay(2_500)
            onControlsVisibilityChange(false)
        }
    }

    // Reset zoom when exiting immersive mode
    LaunchedEffect(immersive) {
        onControlsVisibilityChange(true)
        if (!immersive) {
            videoScale = 1f
            videoOffset = Offset.Zero
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned {
                val bounds = it.boundsInWindow()
                stageWindowBounds = bounds
                onFrameAmbientStage(Rect(bounds.left.roundToInt(), bounds.top.roundToInt(),
                    bounds.right.roundToInt(), bounds.bottom.roundToInt()))
            }
            .onSizeChanged { size ->
                if (size != lastViewportSize) {
                    lastViewportSize = size
                    videoScale = 1f
                    videoOffset = Offset.Zero
                    onControlsVisibilityChange(true)
                }
            }
            .testTag("VIDEO_STAGE")
            .inspectElement("VIDEO_STAGE", "Side double-tap seeks; pinch to zoom in fullscreen")
            .background(if (frameAmbient || immersive) Color.Transparent else Color.Black)
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        // The video itself is transformed, but gesture ownership lives on the
        // transparent layer above PlayerView. PlayerView/native AndroidView can
        // otherwise consume touches before Compose's transform detector sees them.
        Box(
            Modifier.graphicsLayer {
                scaleX = videoScale
                scaleY = videoScale
                translationX = videoOffset.x
                translationY = videoOffset.y
            }
        ) {
            if (!frameAmbient) {
                VideoSurface(playback.currentPath, controller, onVideoBoundsChanged, Modifier.fillMaxSize(),
                    sharedVideoView, onSharedVideoReleased,
                    frameMode = if (immersive) frameMode else FullscreenFrameMode.FIT,
                    hideEmbeddedCaptions = tracks?.external != null)
            }
        }
        tracks?.external?.let { ExternalCaptions(it, controller, Modifier.fillMaxSize()) }
        // PlayerView is a native AndroidView and can consume touches before a
        // parent detector sees them. This transparent layer is the single input
        // surface for fullscreen gestures. It only consumes the transform after a
        // second pointer appears, so ordinary one-finger tap/drag controls remain.
        Box(
            Modifier.fillMaxSize()
                .pointerInput(immersive, playback.currentPath, playback.videoAspectRatio) {
                    if (immersive) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            panGestureActive = true
                            try {
                            var multiTouch = false
                            var oneFingerPanActive = false
                            do {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.filter { it.pressed }
                                multiTouch = multiTouch || pressed.size > 1
                                if (multiTouch) {
                                    if (pressed.size > 1) {
                                        val nextScale = (videoScale * event.calculateZoom()).coerceIn(1f, 4f)
                                        videoOffset = clampVideoPan(
                                            videoOffset + event.calculatePan(),
                                            size, playback.videoAspectRatio, nextScale,
                                        )
                                        videoScale = nextScale
                                    }
                                    event.changes.forEach { it.consume() }
                                } else if (videoScale > 1.01f) {
                                    val move = pressed.firstOrNull { it.id == down.id }
                                    if (move != null) {
                                        val distance = (move.position - down.position).getDistance()
                                        if (oneFingerPanActive || distance > viewConfiguration.touchSlop) {
                                            oneFingerPanActive = true
                                            videoOffset = clampVideoPan(
                                                videoOffset + (move.position - move.previousPosition),
                                                size, playback.videoAspectRatio, videoScale,
                                            )
                                            move.consume()
                                        }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                            if (!multiTouch && !oneFingerPanActive && videoScale > 1.01f) {
                                // Zoomed taps use the same middle toggle; side taps
                                // reveal the controls, never trigger a pan/seek.
                                if (isCenterVideoTap(down.position.x, size.width.toFloat()))
                                    onControlsVisibilityChange(!currentControlsVisible)
                                else if (!currentControlsVisible) onControlsVisibilityChange(true)
                            }
                            } finally {
                                // Cancellation on a media/configuration change must
                                // not keep the 2.5s auto-hide suspended indefinitely.
                                panGestureActive = false
                            }
                        }
                    }
                }
                // Keep the recognizer installed across scale changes; dynamically
                // replacing its Modifier used to cancel gestures mid-pinch.
                .pointerInput(seekOffsetMs, playback.currentPath, lockThresholdPx) {
            coroutineScope {
                val timerScope = this
                var lastSeekSide: SeekSide? = null
                var lastSeekTapMs = 0L
                awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                playerGestureActive = true
                try {
                val pressStartedMs = android.os.SystemClock.uptimeMillis()
                val startPosition = down.position
                val startedAtDoubleSpeed = isDoubleSpeed(currentPlayback.speed)
                var currentY = startPosition.y
                var activationY = startPosition.y
                var maxMovement = 0f
                var multiTouch = false
                var holdActivated = false
                var lockedThisGesture = false
                var unlockArmed = false
                var unlockedThisGesture = false

                fun tryLockCurrentHold() {
                    if (!holdActivated || lockedThisGesture || multiTouch || videoScale > 1.01f) return
                    if (!shouldLockHeldDoubleSpeed(currentY - activationY, lockThresholdPx)) return
                    if (onLockTemporaryDoubleSpeed()) {
                        lockedThisGesture = true
                        temporaryDoubleSpeed = false
                        lockConfirmationVisible = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                }

                val activation = timerScope.launch {
                    delay(HOLD_2X_ACTIVATION_MS)
                        if (multiTouch || videoScale > 1.01f) return@launch
                        if (startedAtDoubleSpeed) {
                            activationY = currentY
                            unlockArmed = true
                            unlockDoubleSpeedArmed = true
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else if (currentPlayback.isPlaying &&
                            onBeginTemporaryDoubleSpeed(TemporaryPlaybackSpeed.Origin.VIDEO_GESTURE)
                        ) {
                            holdActivated = true
                            activationY = currentY
                            temporaryDoubleSpeed = true
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }

                    var anyPressed = true
                    while (anyPressed) {
                        val event = awaitPointerEvent()
                        if (event.changes.size > 1) multiTouch = true
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null) {
                            currentY = change.position.y
                            val dx = kotlin.math.abs(change.position.x - startPosition.x)
                            val dy = kotlin.math.abs(change.position.y - startPosition.y)
                            maxMovement = maxOf(maxMovement, dx, dy)
                            if (!multiTouch && dy > 4f) onControlsVisibilityChange(true)
                            tryLockCurrentHold()
                            if (!multiTouch && videoScale <= 1.01f &&
                                heldDoubleSpeedUnlockRequested(unlockArmed, currentY - activationY, lockThresholdPx)) {
                                onSpeed(1f)
                                unlockedThisGesture = true
                                unlockArmed = false
                                unlockDoubleSpeedArmed = false
                                lockConfirmationVisible = false
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            if (!multiTouch && (holdActivated || unlockArmed || unlockedThisGesture || dy > viewConfiguration.touchSlop)) {
                                change.consume()
                            }
                        }
                        anyPressed = event.changes.any { it.pressed }
                    }
                activation.cancel()

                val heldMs = android.os.SystemClock.uptimeMillis() - pressStartedMs
                unlockDoubleSpeedArmed = false

                if (multiTouch || videoScale > 1.01f) {
                    if (holdActivated && !lockedThisGesture) {
                        onEndTemporaryDoubleSpeed()
                        temporaryDoubleSpeed = false
                    }
                    return@awaitEachGesture
                }

                if (startedAtDoubleSpeed && (unlockArmed || unlockedThisGesture)) {
                    lastSeekSide = null
                    lastSeekTapMs = 0L
                    return@awaitEachGesture
                }

                if (holdActivated) {
                    if (!lockedThisGesture) {
                        onEndTemporaryDoubleSpeed()
                        temporaryDoubleSpeed = false
                    }
                    lastSeekSide = null
                    lastSeekTapMs = 0L
                    return@awaitEachGesture
                }

                if (heldMs < HOLD_2X_ACTIVATION_MS && maxMovement <= viewConfiguration.touchSlop) {
                    // Centre tap toggles. Side taps only reveal hidden chrome and
                    // retain the same-side double-tap seeking contract.
                    val side = seekSideForX(startPosition.x, size.width.toFloat())
                    if (currentImmersive && isCenterVideoTap(startPosition.x, size.width.toFloat())) {
                        onControlsVisibilityChange(!currentControlsVisible)
                        lastSeekSide = null
                        lastSeekTapMs = 0L
                        return@awaitEachGesture
                    }
                    if (currentImmersive && !currentControlsVisible) onControlsVisibilityChange(true)
                    val nowMs = android.os.SystemClock.uptimeMillis()
                    if (sideDoubleTapSeeks(side, nowMs, lastSeekSide, lastSeekTapMs)) {
                        val delta = when (side) {
                            SeekSide.LEFT -> -seekOffsetMs
                            SeekSide.RIGHT -> seekOffsetMs
                            null -> return@awaitEachGesture
                        }
                        onSeekBy(delta)
                        seekFeedback = delta to nowMs
                        lastSeekSide = null
                        lastSeekTapMs = 0L
                    } else {
                        lastSeekSide = side
                        lastSeekTapMs = nowMs
                    }
                } else {
                    lastSeekSide = null
                    lastSeekTapMs = 0L
                }
                } finally {
                    playerGestureActive = false
                    unlockDoubleSpeedArmed = false
                    // Release an interrupted temporary 2× hold on cancellation,
                    // but never undo an explicitly locked 2× speed.
                    if (temporaryDoubleSpeed) {
                        temporaryDoubleSpeed = false
                        onEndTemporaryDoubleSpeed()
                    }
                }
                }
            }
        })
        val speedGestureLabel = videoSpeedHint(
            unlockDoubleSpeedArmed, temporaryDoubleSpeed, lockConfirmationVisible, playback.speed
        )?.let { videoSpeedHintText(playback.appLanguage, it) }
        val fittedVideo = com.local.listentomusic.ui.components.aspectPreservingVideoSize(
            lastViewportSize.width, lastViewportSize.height, playback.videoAspectRatio,
            immersive && frameMode == FullscreenFrameMode.CROP,
        )
        val videoBottomInsetPx = fittedVideo?.let {
            ((lastViewportSize.height - it.height) / 2f).coerceAtLeast(0f)
        } ?: 0f
        val visibleControlsInsetPx = if (immersive && controlsVisible) {
            safeBottomPx + with(density) {
                (if (canShowTransport) 120.dp else if (canShowTimeline) 64.dp else 0.dp).toPx()
            }
        } else 0f
        val speedHintBottomPadding = with(density) {
            maxOf(videoBottomInsetPx, visibleControlsInsetPx)
                .coerceAtMost((lastViewportSize.height - 48.dp.toPx()).coerceAtLeast(0f)).toDp() + 8.dp
        }
        AnimatedVisibility(
            visible = speedGestureLabel != null,
            enter = fadeIn(tween(100)),
            exit = fadeOut(tween(120)),
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(start = GaSpacing.sm, end = GaSpacing.sm, bottom = speedHintBottomPadding),
        ) {
            Text(
                speedGestureLabel.orEmpty(),
                color = GaVideoOverlay.foreground,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("VIDEO_SPEED_HINT").clip(CircleShape).background(GaVideoOverlay.scrim)
                    .padding(horizontal = GaSpacing.md, vertical = GaSpacing.xs),
            )
        }
        SeekFeedback(
            seekFeedback.first,
            seekFeedback.second,
            Modifier.align(if (seekFeedback.first < 0) Alignment.CenterStart else Alignment.CenterEnd)
                // Side-seek feedback must avoid landscape camera/display cutouts.
                .then(if (immersive) Modifier.windowInsetsPadding(WindowInsets.displayCutout) else Modifier),
        )

        chromeTransition.AnimatedVisibility(
            visible = { it },
            enter = fadeIn(animationSpec = tween(180)),
            exit = fadeOut(animationSpec = tween(180)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize()) {
                if (immersive) {
                                    NowPlayingTopBar(
                                        language = playback.appLanguage,
                                        onPictureInPicture = onPictureInPicture,
                                        onHome = onHome,
                                        onFullscreen = onFullscreen,
                                        onClose = onClose,
                                        overlay = true,
                                        fullscreen = true,
                                        speed = playback.speed,
                                        onSpeed = onSpeed,
                                        onBeginSpeedHold = { onBeginTemporaryDoubleSpeed(TemporaryPlaybackSpeed.Origin.SPEED_BUTTON) },
                                        onEndSpeedHold = onEndTemporaryDoubleSpeed,
                                        onSpeedPressedChange = { speedButtonPressed = it },
                                        onRotate = onRotate,
                                        landscape = landscape,
                                        onLock = onToggleControlsLock,
                                        locked = controlsLocked,
                                        lockAttention = lockAttention,
                                        frameMode = frameMode,
                                        onTracks = tracks?.open,
                                        onToggleFrameMode = onToggleFrameMode,
                                        onLockAnchorBoundsChanged = onLockAnchorBoundsChanged,
                                        onTopBarBoundsChanged = {
                                            toolbarWindowBounds = it
                                            onFullscreenToolbarBoundsChanged(it)
                                        },
                                        modifier = Modifier.align(Alignment.TopCenter)
                                            // The video itself stays edge-to-edge; chrome must
                                            // avoid notches/camera cutouts on both orientations.
                                            .windowInsetsPadding(WindowInsets.displayCutout)
                                            .windowInsetsPadding(playerStatusInsets()),
                                    )
                                }

                if (immersive && canShowTransport) Row(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.displayCutout)
                        .windowInsetsPadding(playerNavigationInsets()).padding(bottom = 64.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OverlayIconButton(onClick = onPrevious, enabled = playback.hasPrevious) {
                        Icon(Icons.Rounded.SkipPrevious, uiText(playback.appLanguage, "Previous", "上一首"), modifier = Modifier.size(GaControl.prominentIcon))
                    }
                    // Keep the center play control available whenever controls are visible.
                    Box(
                        modifier = Modifier.size(GaControl.hero).clip(CircleShape)
                            .background(GaVideoOverlay.playSurface).clickable(onClick = onTogglePlay),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (playback.playRequested) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            uiText(playback.appLanguage, if (playback.playRequested) "Pause" else "Play", if (playback.playRequested) "暫停" else "播放"),
                            modifier = Modifier.size(GaControl.heroIcon),
                            tint = com.local.listentomusic.ui.theme.videoOverlayAccent(MaterialTheme.colorScheme.secondary),
                        )
                    }
                    OverlayIconButton(onClick = onNext, enabled = playback.hasNext) {
                        Icon(Icons.Rounded.SkipNext, uiText(playback.appLanguage, "Next", "下一首"), modifier = Modifier.size(GaControl.prominentIcon))
                    }
                }

                val timelineModifier = if (immersive) {
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.displayCutout)
                        .windowInsetsPadding(playerNavigationInsets())
                } else {
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                }
                if (immersive && canShowTimeline) Column(
                    modifier = timelineModifier.padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    CompactSlider(
                        value = position.coerceIn(0f, maximum),
                        onValueChange = { seeking = true; seekPosition = it },
                        onValueChangeFinished = {
                            if (seeking && hasDuration) onSeek(seekPosition.toLong())
                            seeking = false
                        },
                        valueRange = 0f..maximum,
                        enabled = hasDuration,
                        activeColor = com.local.listentomusic.ui.theme.videoOverlayAccent(MaterialTheme.colorScheme.secondary),
                        inactiveColor = GaVideoOverlay.inactiveTrack,
                        onInteractionActiveChange = { timelineInteractionActive = it },
                        videoOverlay = true,
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val timestampPlate = Modifier.clip(RoundedCornerShape(GaRadius.compact))
                            .background(GaVideoOverlay.control)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                        Text(
                            formatPlaybackTime(if (seeking) position.toLong() else playback.positionMs),
                            modifier = timestampPlate,
                            color = GaVideoOverlay.foreground,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(formatDuration(playback.durationMs), modifier = timestampPlate,
                            color = GaVideoOverlay.foreground, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioPlayer(
    playback: PlaybackUiState,
    artwork: Bitmap?,
    queue: List<MediaFile>,
    lyrics: LocalLyrics?,
    showFileDetails: Boolean,
    editableQueue: Boolean,
    blackDiscMode: Boolean,
    language: AppLanguage,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onSpeed: (Float) -> Unit,
    onBeginSpeedHold: () -> Boolean,
    onEndSpeedHold: () -> Unit,
    onRepeat: () -> Unit,
    onSleepTimer: (Long) -> Unit,
    sleepTimer: SleepTimerState,
    seekOffsetMs: Long = 5_000L,
    onSeekBy: (Long) -> Unit,
    onPlayQueueItem: (Int) -> Unit,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    onLoadWaveform: suspend (String) -> FloatArray?,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueItem: (Int) -> Unit,
    onShareQueue: () -> Unit,
    onAddQueueItemToList: (MediaFile) -> Unit,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onShareCurrentMedia: () -> Unit,
    queueListState: androidx.compose.foundation.lazy.LazyListState,
    locateTrigger: Int,
    onLocateCurrent: () -> Unit,
    modifier: Modifier,
) {
    var waveformLoading by remember(playback.currentPath) { mutableStateOf(true) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    val waveform by produceState<FloatArray?>(null, playback.currentPath) {
        value = null
        // Playback and artwork get the first frame; stale requests are cancelled by
        // produceState when the user skips rapidly.
        value = playback.currentPath?.let { onLoadWaveform(it) }
        waveformLoading = false
    }
    BoxWithConstraints(
        modifier = modifier,
    ) {
        val compactHeight = maxWidth > maxHeight
        val twoPanes = compactHeight && maxWidth >= 460.dp && maxHeight < 340.dp
        val artSize = if (twoPanes) minOf(104.dp, maxHeight * .32f)
            else if (compactHeight) minOf(maxWidth * 0.25f, maxHeight * 0.65f)
            else minOf(maxWidth * 0.72f, maxHeight * 0.30f)
        val artworkShape = if (blackDiscMode) CircleShape else RoundedCornerShape(GaRadius.panel)
        var seekFeedback by remember { mutableStateOf(0L to 0L) }
        val artworkContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .padding(vertical = 6.dp)
                .sizeIn(maxWidth = artSize, maxHeight = artSize)
                .aspectRatio(1f)
                .testTag("AUDIO_ARTWORK")
                .clip(artworkShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = NOW_PLAYING_ART_STAGE_ALPHA))
                .pointerInput(seekOffsetMs, playback.currentPath) {
                    var lastSeekSide: SeekSide? = null
                    var lastSeekTapMs = 0L
                    detectTapGestures(
                        onTap = { offset ->
                            val side = seekSideForX(offset.x, size.width.toFloat())
                            val nowMs = android.os.SystemClock.uptimeMillis()
                            if (sideDoubleTapSeeks(side, nowMs, lastSeekSide, lastSeekTapMs)) {
                                val delta = when (side) {
                                    SeekSide.LEFT -> -seekOffsetMs
                                    SeekSide.RIGHT -> seekOffsetMs
                                    null -> return@detectTapGestures
                                }
                                onSeekBy(delta)
                                seekFeedback = delta to nowMs
                                lastSeekSide = null
                                lastSeekTapMs = 0L
                            } else {
                                lastSeekSide = side
                                lastSeekTapMs = nowMs
                            }
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            if (blackDiscMode) {
                BlackDiscArtwork(
                    artwork = artwork,
                    isPlaying = playback.isPlaying,
                    mediaPath = playback.currentPath,
                    language = language,
                    modifier = Modifier.fillMaxSize().padding(5.dp),
                )
            } else if (artwork != null) {
                Image(
                    bitmap = artwork.asImageBitmap(),
                    contentDescription = uiText(language, "Album artwork", "專輯封面"),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().padding(2.dp)
                        .clip(if (blackDiscMode) CircleShape else RoundedCornerShape(GaRadius.chrome)),
                )
            } else {
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(116.dp),
                    tint = MaterialTheme.colorScheme.secondary,
                )
            }
            SeekFeedback(seekFeedback.first, seekFeedback.second, Modifier.align(if (seekFeedback.first < 0) Alignment.CenterStart else Alignment.CenterEnd))
        }
        }
        val currentFile = queue.getOrNull(playback.currentQueueIndex)?.takeIf { it.path == playback.currentPath }
            ?: queue.firstOrNull { it.path == playback.currentPath }
        val queueContent: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit = {
            if (playback.showAbRepeat || playback.showSleepControl) {
                Spacer(Modifier.height(4.dp))
                SecondaryControlRow(playback, onSleepTimer, sleepTimer)
            }
            PlaybackError(playback.errorMessage)
            NowPlayingQueue(
                searchOpen = searchOpen,
                onCloseSearch = { searchOpen = false },
                queue = queue,
                lyrics = lyrics,
                showFileDetails = showFileDetails,
                editableQueue = editableQueue,
                positionMs = if (lyrics == null) 0L else playback.positionMs,
                currentQueueIndex = playback.currentQueueIndex,
                playing = playback.isPlaying,
                language = language,
                onPlay = onPlayQueueItem,
                onSeek = onSeek,
                onLoadThumbnail = onLoadThumbnail,
                onMoveQueueItem = onMoveQueueItem,
                onRemoveQueueItem = onRemoveQueueItem,
                onAddQueueItemToList = onAddQueueItemToList,
                modifier = Modifier.fillMaxWidth().weight(1f),
                queueListState = queueListState,
                locateTrigger = locateTrigger,
                onLocateCurrent = onLocateCurrent,
            )
        }
        val transport: @Composable () -> Unit = {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("NOW_PLAYING_TRANSPORT_AREA"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.fillMaxWidth().playerControlSemantics()) {
                    WaveformTimeline(playback, waveform, onSeek, language, waveformLoading, artwork, twoPanes)
                }
                PlayerBottomControls(playback, onRepeat, onPrevious, onTogglePlay, onNext, onSpeed,
                    onBeginSpeedHold, onEndSpeedHold)
            }
        }
        val playbackContent: @Composable (Modifier) -> Unit = { bodyModifier ->
            Column(
                modifier = bodyModifier.padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    .testTag("CURRENT_MEDIA_HEADER_CONTAINER").playerControlSemantics()) {
                    CurrentMediaHeader(
                        playback = playback,
                        mediaFile = currentFile,
                        isFavourite = isFavourite,
                        onToggleFavourite = onToggleFavourite,
                        onShareCurrentMedia = onShareCurrentMedia,
                        onShareQueue = onShareQueue,
                        canShareQueue = queue.isNotEmpty(),
                        headline = true,
                        onSearch = { searchOpen = !searchOpen },
                    )
                }
                queueContent()
                transport()
            }
        }

        if (twoPanes) {
            val controlsWidth = maxOf(280.dp, maxWidth * .50f)
            val showArtist = maxHeight >= 220.dp * LocalDensity.current.fontScale
            // Reserve the bottom controls before measuring artwork. The queue and its
            // search field use the other pane, so neither takes height from Play.
            Row(Modifier.fillMaxSize()) {
                Column(
                    Modifier.width(controlsWidth).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        Modifier.fillMaxWidth().weight(1f).padding(horizontal = GaSpacing.md)
                            .testTag("CURRENT_MEDIA_HEADER_CONTAINER").playerControlSemantics(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        artworkContent()
                        Column(Modifier.weight(1f).padding(start = GaSpacing.sm)) {
                            Text(
                                LocalPlayerTitles.current.playerTitle(playback.currentPath, currentFile, playback.title),
                                Modifier.fillMaxWidth().testTag("CURRENT_MEDIA_TITLE")
                                    .inspectElement("CURRENT_MEDIA_TITLE", playback.title)
                                    .basicMarquee(iterations = 1, initialDelayMillis = 1_200),
                                style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium,
                                maxLines = 1, color = MaterialTheme.colorScheme.onSurface,
                            )
                            val detail = nowPlayingMetadataLine(currentFile)
                            if (detail.isNotBlank() && showArtist) {
                                Text(detail, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    transport()
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Row(Modifier.fillMaxWidth().playerControlSemantics(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly) {
                        CurrentMediaActions(playback, isFavourite, onToggleFavourite, onShareCurrentMedia,
                            onShareQueue, queue.isNotEmpty()) { searchOpen = !searchOpen }
                    }
                    queueContent()
                }
            }
        } else if (compactHeight) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                artworkContent()
                playbackContent(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                artworkContent()
                playbackContent(Modifier.fillMaxWidth().weight(1f))
            }
        }
    }
}

@Composable
private fun BlackDiscArtwork(
    artwork: Bitmap?,
    isPlaying: Boolean,
    mediaPath: String?,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val rotation = remember(mediaPath) { Animatable(0f) }
    val spindleColor = MaterialTheme.colorScheme.secondary.copy(alpha = .72f)
    LaunchedEffect(mediaPath, isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        while (true) {
            rotation.animateTo(
                targetValue = rotation.value + 360f,
                animationSpec = tween(durationMillis = 14_000, easing = LinearEasing),
            )
            if (rotation.value >= 3600f) rotation.snapTo(rotation.value % 360f)
        }
    }
    Box(
        modifier = modifier.testTag("BLACK_DISC_ARTWORK").graphicsLayer { rotationZ = rotation.value },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            // The dark vinyl must remain distinguishable from the Default and
            // Void dark backgrounds, even with no embedded album artwork.
            drawCircle(Color(0xFF909A96), radius)
            drawCircle(Color(0xFF070808), radius * .975f)
            drawCircle(Color(0xFF222827), radius * .92f, style = Stroke(width = 2.dp.toPx()))
            listOf(.94f, .87f, .79f, .70f, .61f, .52f).forEachIndexed { index, scale ->
                drawCircle(
                    color = if (index % 2 == 0) Color.White.copy(alpha = .11f) else Color.Black.copy(alpha = .72f),
                    radius = radius * scale,
                    style = Stroke(width = (1f + index * .18f).dp.toPx()),
                )
            }
            drawCircle(Color(0xFF171A1A), radius * .23f)
            drawCircle(spindleColor, radius * .055f)
        }
        if (artwork != null) {
            Image(
                bitmap = artwork.asImageBitmap(),
                contentDescription = uiText(language, "Album artwork", "專輯封面"),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(.36f).clip(CircleShape),
            )
        } else {
            Icon(
                Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color(0xFFCAD0CB),
                modifier = Modifier.fillMaxSize(.16f),
            )
        }
    }
}

@Composable
private fun SecondaryControls(
    playback: PlaybackUiState,
    queue: List<MediaFile>,
    lyrics: LocalLyrics?,
    showFileDetails: Boolean,
    editableQueue: Boolean,
    language: AppLanguage,
    onSpeed: (Float) -> Unit,
    onBeginSpeedHold: () -> Boolean,
    onEndSpeedHold: () -> Unit,
    onRepeat: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onSleepTimer: (Long) -> Unit,
    sleepTimer: SleepTimerState,
    onPlayQueueItem: (Int) -> Unit,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    onSeek: (Long) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueItem: (Int) -> Unit,
    onShareQueue: () -> Unit,
    onAddQueueItemToList: (MediaFile) -> Unit,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onShareCurrentMedia: () -> Unit,
    modifier: Modifier,
    queueListState: androidx.compose.foundation.lazy.LazyListState,
    locateTrigger: Int,
    onLocateCurrent: () -> Unit,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier.windowInsetsPadding(playerNavigationInsets()),
        horizontalAlignment = Alignment.Start,
    ) {
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                .testTag("CURRENT_MEDIA_HEADER_CONTAINER").playerControlSemantics(),
        ) {
        CurrentMediaHeader(
            playback = playback,
            mediaFile = queue.getOrNull(playback.currentQueueIndex)
                ?.takeIf { it.path == playback.currentPath }
                ?: queue.firstOrNull { it.path == playback.currentPath },
            isFavourite = isFavourite,
            onToggleFavourite = onToggleFavourite,
            onShareCurrentMedia = onShareCurrentMedia,
            onShareQueue = onShareQueue,
            canShareQueue = queue.isNotEmpty(),
            headline = false,
            onSearch = { searchOpen = !searchOpen },
        )
        }
        if (playback.showAbRepeat || playback.showSleepControl) {
            Spacer(Modifier.height(4.dp))
            SecondaryControlRow(playback, onSleepTimer, sleepTimer)
        }
        PlaybackError(playback.errorMessage)
        NowPlayingQueue(
            searchOpen = searchOpen,
            onCloseSearch = { searchOpen = false },
            queue = queue,
            lyrics = lyrics,
            showFileDetails = showFileDetails,
            editableQueue = editableQueue,
            positionMs = if (lyrics == null) 0L else playback.positionMs,
            currentQueueIndex = playback.currentQueueIndex,
            playing = playback.isPlaying,
            language = language,
            onPlay = onPlayQueueItem,
            onSeek = onSeek,
            onLoadThumbnail = onLoadThumbnail,
            onMoveQueueItem = onMoveQueueItem,
            onRemoveQueueItem = onRemoveQueueItem,
            onAddQueueItemToList = onAddQueueItemToList,
            modifier = Modifier.fillMaxWidth().weight(1f),
            queueListState = queueListState,
            locateTrigger = locateTrigger,
            onLocateCurrent = onLocateCurrent,
        )
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                .testTag("NOW_PLAYING_TRANSPORT_AREA").playerControlSemantics()
                .padding(vertical = 4.dp),
        ) {
            Timeline(playback, onSeek)
            PlayerBottomControls(playback, onRepeat, onPrevious, onTogglePlay, onNext, onSpeed,
                onBeginSpeedHold, onEndSpeedHold)
        }
    }
}

@Composable
internal fun NowPlayingQueue(
    searchOpen: Boolean,
    onCloseSearch: () -> Unit,
    queue: List<MediaFile>,
    currentQueueIndex: Int,
    playing: Boolean,
    language: AppLanguage,
    lyrics: LocalLyrics?,
    showFileDetails: Boolean,
    editableQueue: Boolean,
    positionMs: Long,
    onPlay: (Int) -> Unit,
    onSeek: (Long) -> Unit,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueItem: (Int) -> Unit,
    onAddQueueItemToList: (MediaFile) -> Unit,
    modifier: Modifier = Modifier,
    queueListState: androidx.compose.foundation.lazy.LazyListState,
    locateTrigger: Int,
    onLocateCurrent: () -> Unit,
    stackState: androidx.compose.runtime.State<StackSession> = StackPlayback.state.collectAsState(),
    onPromote: (String) -> Unit = StackPlayback::setPrimary,
    locked: Boolean = LocalPlayerLocked.current,
) {
    val onScrollBounds = LocalQueueScrollBounds.current
    val scrollArea = Modifier.fillMaxSize().onGloballyPositioned { onScrollBounds(it.boundsInWindow()) }
    var query by rememberSaveable { mutableStateOf("") }
    val actionTint = MaterialTheme.colorScheme.secondary
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(searchOpen) {
        if (searchOpen) {
            searchFocus.requestFocus()
            keyboard?.show()
        } else {
            query = ""
            keyboard?.hide()
        }
    }
    BackHandler(enabled = searchOpen) { onCloseSearch() }
    // Position ticks must not rebuild the queue. Only the displayed mix changes its rows.
    val slots by remember(stackState) { derivedStateOf { stackState.value.slots } }
    val primary by remember(stackState) { derivedStateOf { stackState.value.primaryPath } }
    val grouped = primary != null && primary == queue.getOrNull(currentQueueIndex)?.path
    val companions = remember(slots, primary, grouped) {
        if (grouped) slots.filter { it.file.path != primary }.map { it.file } else emptyList()
    }
    val entries = remember(queue) { com.local.listentomusic.model.queueEntries(queue) }
    val visibleQueue = remember(entries, query, companions, currentQueueIndex) {
        com.local.listentomusic.model.visibleQueueRows(entries, currentQueueIndex, companions, query)
    }
    val listState = queueListState
    var openActionsKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(locked) {
        if (locked) { openActionsKey = null; keyboard?.hide() }
    }
    val visibleIndex = remember(visibleQueue, currentQueueIndex) {
        visibleQueue.indexOfFirst { !it.isCompanion && it.index == currentQueueIndex }
    }
    val lastLayer = remember(visibleQueue, visibleIndex) {
        var last = visibleIndex
        while (last >= 0 && visibleQueue.getOrNull(last + 1)?.isCompanion == true) last++
        visibleQueue.getOrNull(last)?.stableKey
    }
    val locateIndex = if (grouped && query.isBlank()) (visibleIndex - 1).coerceAtLeast(0) else visibleIndex
    LaunchedEffect(currentQueueIndex, locateIndex) {
        if (visibleIndex >= 0 && !listState.isScrollInProgress) listState.scrollToItem(locateIndex)
    }
    var handledLocateTrigger by remember { mutableStateOf(0) }
    LaunchedEffect(locateTrigger, visibleIndex) {
        // Consume each Locate request exactly once, even after the filter changes.
        if (locateTrigger > handledLocateTrigger && visibleIndex >= 0) {
            handledLocateTrigger = locateTrigger
            listState.animateScrollToItem(locateIndex)
        }
    }
    LaunchedEffect(listState) {
        try {
            snapshotFlow { listState.isScrollInProgress }.collect { scrolling ->
                ListScrollBudget.set("now_playing_queue", scrolling)
                if (scrolling) openActionsKey = null
            }
        } finally {
            ListScrollBudget.set("now_playing_queue", false)
        }
    }
    Column(modifier.testTag("NOW_PLAYING_QUEUE").inspectElement("NOW_PLAYING_QUEUE", "Ordered playback queue and optional synchronized lyrics")) {
        if (searchOpen) Row(
            Modifier.fillMaxWidth().inspectElement("QUEUE_SEARCH_FIELD", "Locate | Search current queue | Clear/Close"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Dedicated targets on opposite ends minimize accidental Locate/Close taps.
            GaIconAction(
                Icons.Rounded.MyLocation, uiText(language, "Locate current song", "定位當前播放"),
                onClick = { query = ""; onLocateCurrent() },
                tint = actionTint,
                enabled = !locked && currentQueueIndex in queue.indices,
                modifier = Modifier.inspectElement("LOCATE_CURRENT_BUTTON", "Reveal and locate the playing song"),
            )
            Spacer(Modifier.width(4.dp))
            OutlinedTextField(
                enabled = !locked,
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).height(52.dp).focusRequester(searchFocus),
                singleLine = true,
                placeholder = { Text(uiText(language, "Search current queue", "搜尋目前播放佇列")) },
            )
            Spacer(Modifier.width(4.dp))
            GaIconAction(
                Icons.Rounded.Clear,
                uiText(language, if (query.isNotEmpty()) "Clear search" else "Close search",
                    if (query.isNotEmpty()) "清除搜尋" else "關閉搜尋"),
                onClick = { if (query.isNotEmpty()) query = "" else onCloseSearch() },
                enabled = !locked,
                tint = actionTint,
                modifier = Modifier.inspectElement("QUEUE_SEARCH_CLEAR_CLOSE", "Clear the filter or close search"),
            )
        }
        if (lyrics != null) {
            SyncedLyricsPanel(
                lyrics = lyrics,
                positionMs = positionMs,
                onSeek = onSeek,
                modifier = Modifier.fillMaxWidth().height(118.dp).playerControlSemantics(),
            )
            Spacer(Modifier.height(6.dp))
        }
        if (queue.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    uiText(language, "No songs in this list", "這個列表沒有歌曲"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            val edge = MaterialTheme.colorScheme.surface
            val wrapArtist = LocalDensity.current.fontScale >= 1.5f
            val queueArea = scrollArea.testTag("NOW_PLAYING_QUEUE_LIST")
                .inspectElement("NOW_PLAYING_QUEUE_LIST", "Scrollable playback queue")
                .drawWithCache {
                    val depth = minOf(10.dp.toPx(), size.height / 4f)
                    val clear = edge.copy(alpha = 0f)
                    // Fully cover the last few pixels of a clipped glyph, not the whole row.
                    val top = Brush.verticalGradient(0f to edge, .23f to edge, 1f to clear, endY = depth)
                    val bottom = Brush.verticalGradient(0f to clear, .77f to edge, 1f to edge,
                        startY = size.height - depth, endY = size.height)
                    val strip = androidx.compose.ui.geometry.Size(size.width, depth)
                    onDrawWithContent {
                        drawContent()
                        if (depth <= 0f) return@onDrawWithContent
                        val layout = listState.layoutInfo
                        val first = layout.visibleItemsInfo.firstOrNull() ?: return@onDrawWithContent
                        val last = layout.visibleItemsInfo.last()
                        val above = if (first.index == 0) (layout.viewportStartOffset - first.offset) / depth else 1f
                        val below = if (last.index == layout.totalItemsCount - 1)
                            (last.offset + last.size - layout.viewportEndOffset) / depth else 1f
                        if (above > 0) drawRect(top, size = strip, alpha = above.coerceAtMost(1f))
                        if (below > 0) drawRect(bottom, Offset(0f, size.height - depth), strip, alpha = below.coerceAtMost(1f))
                    }
                }
            LazyColumn(
                modifier = if (grouped) queueArea.inspectElement("NOW_PLAYING_STACK_ROWS", "Mix within playback queue") else queueArea,
                state = listState,
            ) {
                items(visibleQueue, key = { it.stableKey }, contentType = { it.isCompanion }) { entry ->
                    val index = entry.index
                    val file = entry.file
                    val child = entry.isCompanion
                    val selected = !child && index == currentQueueIndex
                    val slot = if (grouped && index == currentQueueIndex) slots.firstOrNull { it.file.path == file.path } else null
                    val available = if (child && slot != null) {
                        val inRange by remember(slot, stackState) {
                            derivedStateOf {
                                val time = stackMappedPosition(stackState.value.positionMs, slot)
                                time >= 0L && (slot.resolvedDurationMs <= 0 || time < slot.resolvedDurationMs)
                            }
                        }
                        inRange && slot.error == null
                    } else !child
                    val actionsOpen = !locked && openActionsKey == entry.stableKey
                    val revealProgress by animateFloatAsState(
                        targetValue = if (actionsOpen) 1f else 0f,
                        animationSpec = tween(durationMillis = GaMotion.standardMs),
                        label = "queue-actions-reveal",
                    )
                    val density = LocalDensity.current
                    val actionWidth = GaControl.touchTarget
                    val actionWidthPx = with(density) { actionWidth.toPx() }
                    val row = Modifier.fillMaxWidth().clipToBounds()
                    Box(
                        if (child) row.inspectElement("NOW_PLAYING_STACK_SUBROW", "Select primary video: ${file.name}")
                        else row.inspectElement("NOW_PLAYING_QUEUE_ROW", file.name),
                    ) {
                        if (actionsOpen || revealProgress > 0f) GaIconAction(
                            Icons.AutoMirrored.Rounded.PlaylistAdd, uiText(language, "Add to list", "加入列表"),
                            onClick = {
                                openActionsKey = null
                                onAddQueueItemToList(file)
                            },
                            enabled = !locked && actionsOpen,
                            tint = actionTint,
                            modifier = Modifier.align(Alignment.CenterEnd)
                                .drawWithContent content@{
                                    // The underlay never moves. Reveal only the strip exposed
                                    // by the translated foreground so transparent rows cannot
                                    // leak the action through before it is uncovered.
                                    clipRect(left = size.width * (1f - revealProgress)) {
                                        this@content.drawContent()
                                    }
                                }
                                .inspectElement("QUEUE_ADD_TO_LIST", "Add ${file.name} to a song list"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .graphicsLayer { translationX = -actionWidthPx * revealProgress }
                                .background(when {
                                    selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
                                    child -> MaterialTheme.colorScheme.primary.copy(alpha = 0.045f)
                                    else -> Color.Transparent
                                })
                                .then(if (!child) Modifier else Modifier.drawBehind {
                                    // Join only the subordinate covers. A later copy is an ordinary queue item.
                                    val sign = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Ltr) 1f else -1f
                                    val x = if (sign > 0f) 28.dp.toPx() else size.width - 28.dp.toPx()
                                    val end = if (entry.stableKey == lastLayer) center.y else size.height
                                    val ink = actionTint.copy(alpha = .36f)
                                    drawLine(ink, Offset(x, 0f), Offset(x, end), 1.dp.toPx())
                                    drawLine(ink, Offset(x, center.y), Offset(x + sign * 8.dp.toPx(), center.y), 1.dp.toPx())
                                })
                                .clickable(enabled = !locked && (!child || available || actionsOpen)) {
                                    when {
                                        actionsOpen -> openActionsKey = null
                                        child -> onPromote(file.path)
                                        !selected || !grouped -> onPlay(index)
                                    }
                                }
                                .padding(start = if (child) 42.dp else 12.dp, end = 4.dp,
                                    top = if (child) 0.dp else 4.dp, bottom = if (child) 0.dp else 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val overrides = LocalPlayerTitles.current
                            val coverFile = remember(file, overrides) { overrides.queueCoverFile(file) }
                            QueueCover(coverFile, onLoadThumbnail,
                                Modifier.size(if (child) 30.dp else 40.dp).clip(RoundedCornerShape(4.dp)), current = selected) {
                                if (selected) QueueMeter(playing, language) { listState.isScrollInProgress }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    overrides.playerTitle(file.path, file, file.name),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                val detail = when {
                                    !available || slot?.error != null -> uiText(language, "Playback unavailable", "無法播放")
                                    slot != null && selected -> uiText(language, "Primary visual", "主要畫面")
                                    slot?.muted == true -> uiText(language, "Muted", "已靜音")
                                    slot?.solo == true -> uiText(language, "Solo", "獨奏")
                                    slot != null -> "${(slot.volume * 100).toInt()}% · " +
                                        java.lang.String.format(java.util.Locale.ROOT, "%+.2fs", slot.offsetMs / 1000.0)
                                    showFileDetails -> remember(file, wrapArtist) { mediaDetails(file, wrapArtist) }
                                    else -> null
                                }
                                if (detail != null) {
                                    val ink = if (slot != null && selected) actionTint else MaterialTheme.colorScheme.onSurfaceVariant
                                    val style = MaterialTheme.typography.labelSmall
                                    val artist = if (wrapArtist) detail.substringBeforeLast('\n', "") else ""
                                    if (artist.isNotEmpty()) {
                                        Text(artist, maxLines = 1, overflow = TextOverflow.Ellipsis, style = style, color = ink)
                                        // The technical line has no user text. Keep each unit with its value.
                                        val technical = remember(detail) { detail.substringAfterLast('\n') }
                                        androidx.compose.foundation.layout.FlowRow(
                                            modifier = Modifier.clearAndSetSemantics { contentDescription = technical },
                                            maxLines = 1,
                                        ) {
                                            remember(technical) { technical.split(" · ") }.forEachIndexed { i, part ->
                                                Text(if (i == 0) part else " · $part", maxLines = 1, style = style, color = ink)
                                            }
                                        }
                                    } else {
                                        Text(detail, maxLines = 1, overflow = TextOverflow.Ellipsis, style = style, color = ink)
                                    }
                                }
                            }
                            val more: @Composable () -> Unit = {
                                GaIconAction(
                                    Icons.Rounded.MoreVert, uiText(language, "Actions", "操作"),
                                    onClick = { openActionsKey = if (actionsOpen) null else entry.stableKey },
                                    enabled = !locked,
                                    tint = actionTint,
                                    modifier = Modifier.inspectElement("QUEUE_MORE_BUTTON", "Actions for ${file.name}"),
                                )
                            }
                            if (!editableQueue || slots.isNotEmpty()) {
                                more()
                            } else BoxWithConstraints {
                                // The title has weight, so this is the space shared by the title and actions.
                                val twoRows = maxWidth < GaControl.touchTarget * 4 + 112.dp * LocalDensity.current.fontScale
                                val move: @Composable () -> Unit = {
                                    GaIconAction(Icons.Rounded.KeyboardArrowUp, uiText(language, "Move up", "上移"),
                                        onClick = { onMoveQueueItem(index, index - 1) },
                                        enabled = !locked && index > 0, tint = actionTint)
                                    GaIconAction(Icons.Rounded.KeyboardArrowDown, uiText(language, "Move down", "下移"),
                                        onClick = { onMoveQueueItem(index, index + 1) },
                                        enabled = !locked && index < queue.lastIndex, tint = actionTint)
                                }
                                val remove: @Composable () -> Unit = {
                                    GaIconAction(Icons.Rounded.RemoveCircleOutline, uiText(language, "Remove", "移除"),
                                        onClick = { onRemoveQueueItem(index) },
                                        enabled = !locked && queue.size > 1, tint = actionTint)
                                }
                                Row {
                                    if (twoRows) {
                                        Column { move() }
                                        Column { more(); remove() }
                                    } else {
                                        more()
                                        move()
                                        remove()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncedLyricsPanel(
    lyrics: LocalLyrics,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isSynced = lyrics.lines.any { it.timeMs > 0L }
    val activeIndex = if (isSynced) lyrics.lines.indexOfLast { it.timeMs <= positionMs } else -1
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = activeIndex.coerceAtLeast(0))
    LaunchedEffect(activeIndex, lyrics.sourcePath) {
        if (activeIndex >= 0) listState.animateScrollToItem(activeIndex, scrollOffset = -24)
    }
    LazyColumn(
        modifier = modifier.clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f)),
        state = listState,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        itemsIndexed(
            lyrics.lines,
            key = { index, line -> "${line.timeMs}:$index" },
        ) { index, line ->
            val isActiveLine = index == activeIndex
            val wordPosition = if (isActiveLine) positionMs else 0L
            val spokenColor = MaterialTheme.colorScheme.secondary
            val pendingColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f)
            // Only the active line depends on playback position; other lines reuse their text.
            val lineText = remember(line, isActiveLine, wordPosition, spokenColor, pendingColor) {
                androidx.compose.ui.text.buildAnnotatedString {
                    if (line.words.isEmpty()) append(line.text) else line.words.forEach { word ->
                        pushStyle(androidx.compose.ui.text.SpanStyle(
                            color = if (isActiveLine && word.timeMs <= wordPosition) spokenColor else pendingColor))
                        append(word.text); pop()
                    }
                }
            }
            Text(
                text = lineText,
                modifier = Modifier.fillMaxWidth().clickable(enabled = isSynced) { onSeek(line.timeMs) }
                    .padding(vertical = 5.dp),
                color = if (index == activeIndex) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.64f),
                style = if (index == activeIndex) MaterialTheme.typography.titleMedium
                    else MaterialTheme.typography.bodyMedium,
                fontWeight = if (index == activeIndex) FontWeight.SemiBold else FontWeight.Normal,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun QueueThumbnail(
    file: MediaFile,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    @Suppress("UNUSED_PARAMETER") isScrolling: () -> Boolean = { false },
) = QueueCover(file, onLoadThumbnail, Modifier.size(40.dp).clip(RoundedCornerShape(9.dp)))

@Composable
private fun QueueCover(
    file: MediaFile,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    modifier: Modifier,
    current: Boolean = false,
    marker: @Composable () -> Unit = {},
) {
    var thumbnail by remember(file.path, file.thumbnailRequestId) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(file.path, file.thumbnailRequestId) {
        // ListScrollBudget gates cache misses centrally, not RAM hits in each row.
        if (thumbnail != null) return@LaunchedEffect
        thumbnail = onLoadThumbnail(file)
    }
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center,
    ) {
        val cover = remember(thumbnail) { thumbnail?.asImageBitmap() }
        if (cover != null) {
            Image(
                bitmap = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (!current) {
            Icon(
                if (file.kind == MediaKind.VIDEO) Icons.Rounded.Movie else Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
            )
        }
        marker()
    }
}

@Composable
private fun QueueMeter(playing: Boolean, language: AppLanguage, isScrolling: () -> Boolean) {
    val moving = motionActive(playing && !LocalQuietQueue.current && !isScrolling())
    var phase by remember { mutableFloatStateOf(0f) }
    // Keep the last drawn height during a scroll. Resume from there, not from frame zero.
    LaunchedEffect(moving) {
        if (!moving) return@LaunchedEffect
        var previous = withInfiniteAnimationFrameNanos { it }
        while (true) {
            val now = withInfiniteAnimationFrameNanos { it }
            phase = (phase + (now - previous).coerceIn(0L, 64_000_000L) / 1_100_000_000f) % 1f
            previous = now
        }
    }
    val status = if (playing) uiText(language, "Playing", "播放中") else uiText(language, "Paused", "已暫停")
    Canvas(Modifier.fillMaxSize().testTag("QUEUE_CURRENT_MARKER").semantics { stateDescription = status }) {
        drawRect(Color.Black.copy(alpha = 0.42f))
        val t = phase * 2 * kotlin.math.PI
        val bottom = center.y + 7.dp.toPx()
        for (i in 0..2) {
            val x = center.x + ((i - 1) * 6).dp.toPx()
            val height = if (playing) 10f + 5f * kotlin.math.sin(t * (i + 2) + i * 2.4).toFloat() else 4f
            drawLine(Color.White, Offset(x, bottom), Offset(x, bottom - height.dp.toPx()), 3.dp.toPx(), StrokeCap.Round)
        }
    }
}

@Composable
private fun Timeline(playback: PlaybackUiState, onSeek: (Long) -> Unit) {
    var seeking by remember(playback.currentPath) { mutableStateOf(false) }
    var seekPosition by remember(playback.currentPath) { mutableFloatStateOf(0f) }
    val hasDuration = playback.durationMs > 0L
    val maximum = if (hasDuration) playback.durationMs.toFloat() else 1f
    val position = if (seeking) seekPosition else if (hasDuration) playback.positionMs.toFloat() else 0f
    CompactSlider(
        value = position.coerceIn(0f, maximum),
        onValueChange = {
            seeking = true
            val range = com.local.listentomusic.playback.PracticeLoop.state.value
            val markers = if (playback.showAbRepeat && range.path == playback.currentPath) listOfNotNull(range.start, range.end) else emptyList()
            seekPosition = snapPracticePosition(it.toLong(), playback.durationMs, markers).toFloat()
        },
        onValueChangeFinished = {
            if (seeking && hasDuration) onSeek(seekPosition.toLong())
            seeking = false
        },
        valueRange = 0f..maximum,
        enabled = hasDuration,
        activeColor = MaterialTheme.colorScheme.secondary,
        inactiveColor = MaterialTheme.colorScheme.outlineVariant,
    )
    PracticeMarkers(playback)
    TimelineReadouts(
        formatPlaybackTime(if (seeking) position.toLong() else playback.positionMs),
        formatDuration(playback.durationMs), seeking,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WaveformTimeline(
    playback: PlaybackUiState,
    waveform: FloatArray?,
    onSeek: (Long) -> Unit,
    language: AppLanguage,
    loading: Boolean,
    artwork: Bitmap?,
    compact: Boolean = false,
) {
    var seeking by remember(playback.currentPath) { mutableStateOf(false) }
    var seekFraction by remember(playback.currentPath) { mutableFloatStateOf(0f) }
    val hasDuration = playback.durationMs > 0L
    val playbackFraction = if (hasDuration) {
        playback.positionMs.toDouble().div(playback.durationMs.toDouble()).toFloat().coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(playbackFraction, androidx.compose.animation.core.tween(if (playback.isPlaying) 450 else 0), label = "wave-progress")
    val fraction = if (seeking) seekFraction else animatedProgress
    val active = MaterialTheme.colorScheme.secondary
    val inactive = MaterialTheme.colorScheme.outlineVariant
    val thumbScale = animateFloatAsState(if (seeking) 1.22f else 1f, androidx.compose.animation.core.tween(130), label = "wave-thumb")
    val displayPeaks = remember(waveform) {
        waveform?.takeIf { it.isNotEmpty() }?.let { raw ->
            val groups = minOf(60, raw.size)
            val peaks = FloatArray(groups) { g ->
                val first = g * raw.size / groups
                val last = ((g + 1) * raw.size / groups).coerceAtMost(raw.size)
                (first until last).maxOfOrNull { raw[it].takeIf(Float::isFinite) ?: 0f } ?: 0f
            }
            peaks.map { it.coerceIn(0f, 1f) }.toFloatArray()
        }
    }

    val waveformStatus = if (waveform != null) null
        else if (loading) uiText(language, "Waveform is being prepared; seeking is ready", "正在準備波形，仍可拖曳播放位置")
        else uiText(language, "Waveform unavailable; seeking still works", "無法讀取波形，仍可拖曳播放位置")
    val sliderState = remember(playback.currentPath) { SliderState(fraction) }
    sliderState.value = fraction
    Slider(
            state = sliderState,
            onValueChange = {
                seeking = true
                val range = com.local.listentomusic.playback.PracticeLoop.state.value
                val markers = if (playback.showAbRepeat && range.path == playback.currentPath) listOfNotNull(range.start, range.end) else emptyList()
                val position = snapPracticePosition((it * playback.durationMs).toLong(), playback.durationMs, markers)
                seekFraction = if (hasDuration) position.toFloat() / playback.durationMs else 0f
            },
            onValueChangeFinished = {
                if (seeking && hasDuration) {
                    onSeek((playback.durationMs.toDouble() * seekFraction).toLong())
                }
                seeking = false
            },
            enabled = hasDuration,
            modifier = Modifier.fillMaxWidth().height(if (compact) GaControl.touchTarget else 56.dp)
                .semantics { if (compact && waveformStatus != null) contentDescription = waveformStatus },
            thumb = {
                Box(
                    Modifier.width(4.dp).height(28.dp)
                        .graphicsLayer { scaleY = thumbScale.value }
                        .clip(RoundedCornerShape(999.dp))
                        .background(active),
                )
            },
        track = {
            AnimatedWaveformBars(displayPeaks, fraction, active, inactive, playback.isPlaying, Modifier.fillMaxWidth().height(44.dp))
        },
    )
    PracticeMarkers(playback)
    if (!compact && waveformStatus != null) {
        Text(
            if (LocalDensity.current.fontScale <= 1.2f) waveformStatus
            else if (loading) uiText(language, "Loading waveform", "波形載入中")
            else uiText(language, "No waveform", "無波形"),
            modifier = Modifier.clearAndSetSemantics { contentDescription = waveformStatus },
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    TimelineReadouts(
        formatPlaybackTime(
            if (seeking && hasDuration) (playback.durationMs.toDouble() * seekFraction).toLong()
            else playback.positionMs,
        ),
        if (hasDuration) formatDuration(playback.durationMs) else uiText(language, "Loading duration…", "正在讀取長度…"),
        seeking, artwork,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CompactSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier,
    onInteractionActiveChange: (Boolean) -> Unit = {},
    videoOverlay: Boolean = false,
) {
    val range = valueRange.endInclusive - valueRange.start
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val dragged by interactions.collectIsDraggedAsState()
    val activeChanged by rememberUpdatedState(onInteractionActiveChange)
    LaunchedEffect(pressed, dragged) { activeChanged(pressed || dragged) }
    DisposableEffect(Unit) { onDispose { activeChanged(false) } }
    val thumbScale = animateFloatAsState(if (pressed || dragged) 1.22f else 1f, androidx.compose.animation.core.tween(130), label="video-seek-thumb")
    val fraction = if (range > 0f) {
        ((value - valueRange.start) / range).coerceIn(0f, 1f)
    } else 0f
    // Spring-animate the fill so dragging feels fluid rather than stepped.
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = androidx.compose.animation.core.tween(100),
        label = "sliderFill",
    )
    val sliderState = remember(valueRange) { SliderState(value, trackRange = valueRange) }
    sliderState.value = value
    Slider(
        state = sliderState,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        enabled = enabled,
        interactionSource = interactions,
        modifier = modifier.fillMaxWidth().height(48.dp).inspectElement("PLAYBACK_TIMELINE", "Drag to seek playback"),
        thumb = { _ ->
            Box(
                Modifier.size(if (videoOverlay) 24.dp else 18.dp)
                    .then(if (videoOverlay) Modifier.background(GaVideoOverlay.control, CircleShape)
                        else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(18.dp)
                        .graphicsLayer { scaleX = thumbScale.value; scaleY = thumbScale.value }
                        .clip(CircleShape).background(activeColor)
                        .border(1.dp, MaterialTheme.colorScheme.surface.copy(alpha = 0.55f), CircleShape),
                )
            }
        },
        track = { _ ->
            Box(
                Modifier.fillMaxWidth().height(if (videoOverlay) 12.dp else 3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (videoOverlay) GaVideoOverlay.control
                        else Color.Transparent),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(Modifier.fillMaxWidth().height(3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(inactiveColor.copy(alpha = 0.34f))) {
                    Box(
                        Modifier.fillMaxWidth(animatedFraction).fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(activeColor),
                    )
                }
            }
        },
    )
}

@Composable
internal fun PlayerBottomControls(
    playback: PlaybackUiState,
    onRepeat: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onSpeed: (Float) -> Unit,
    onBeginSpeedHold: () -> Boolean,
    onEndSpeedHold: () -> Unit,
) {
    var speedMenuOpen by remember { mutableStateOf(false) }
    val accent = MaterialTheme.colorScheme.secondary
    val actionColors = IconButtonDefaults.iconButtonColors(contentColor = accent)
    val cycleLabel = when {
        playback.stackCount > 0 && playback.repeatMode == Player.REPEAT_MODE_ALL ->
            uiText(playback.appLanguage, "Loop", "循環")
        playback.stackCount > 0 -> uiText(playback.appLanguage, "Off", "關閉")
        playback.shuffleEnabled -> uiText(playback.appLanguage, "Random", "隨機")
        playback.repeatMode == Player.REPEAT_MODE_ONE -> uiText(playback.appLanguage, "One", "單曲")
        playback.repeatMode == Player.REPEAT_MODE_ALL -> uiText(playback.appLanguage, "All", "全部")
        else -> uiText(playback.appLanguage, "Off", "關閉")
    }
    val labelStyle = MaterialTheme.typography.labelSmall
    val labelMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val showCycleLabel = remember(labelMeasurer, cycleLabel, labelStyle, density) {
        val size = labelMeasurer.measure(cycleLabel, labelStyle, maxLines = 1).size
        with(density) { size.width <= GaControl.touchTarget.roundToPx() &&
            size.height <= (GaControl.touchTarget - GaControl.icon).roundToPx() }
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 8.dp).playerControlSemantics()
            .testTag("TRANSPORT_CONTROLS")
            .inspectElement("TRANSPORT_CONTROLS", "Repeat/random, previous, play/pause, next, and speed"),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
                    onClick = onRepeat,
                    colors = actionColors,
                    modifier = Modifier.size(GaControl.touchTarget)
                        .semantics { if (!showCycleLabel) stateDescription = cycleLabel }
                        .inspectElement(
                            "REPEAT_BUTTON",
                            if (playback.stackCount > 0) "Loop whole Stack: $cycleLabel" else cycleLabel,
                        ),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        val stackLoop = stackTransportUsesLoopIcon(playback.stackCount)
                        val stackLoopOn = stackLoop && playback.repeatMode == Player.REPEAT_MODE_ALL
                        val active = if (stackLoop) stackLoopOn else playback.shuffleEnabled ||
                            playback.repeatMode != Player.REPEAT_MODE_OFF
                        Icon(
                            when {
                                stackTransportUsesRepeatOneIcon(playback.stackCount, stackLoopOn) -> Icons.Rounded.RepeatOne
                                stackLoop -> Icons.Rounded.Repeat
                                playback.shuffleEnabled -> Icons.Rounded.Shuffle
                                playback.repeatMode == Player.REPEAT_MODE_ONE -> Icons.Rounded.RepeatOne
                                else -> Icons.Rounded.Repeat
                            },
                            uiText(
                                playback.appLanguage,
                                if (stackLoop) if (stackLoopOn) "Loop" else "Loop off" else "Repeat mode",
                                if (stackLoop) if (stackLoopOn) "循環" else "不循環" else "重複模式",
                            ),
                            Modifier.size(GaControl.icon).testTag("PLAYER_TRANSPORT_ICON"),
                            tint = if (!active && (stackLoop || !showCycleLabel)) accent.copy(alpha = .72f) else accent,
                        )
                        if (showCycleLabel) {
                            Text(cycleLabel, style = labelStyle, maxLines = 1)
                        } else {
                            // Reserve the mark in both states so the repeat glyph never moves.
                            Box(Modifier.padding(top = 3.dp).size(5.dp)
                                .background(if (active) accent else Color.Transparent, CircleShape))
                        }
                    }
                }
        IconButton(onClick = onPrevious, enabled = playback.hasPrevious || (playback.stackCount == 0 && playback.positionMs > 4_000L),
            colors = actionColors,
            modifier = Modifier.size(GaControl.touchTarget).inspectElement("PREVIOUS_BUTTON", "Previous media or restart current")) {
            Icon(Icons.Rounded.SkipPrevious, uiText(playback.appLanguage, "Previous", "上一首"), modifier = Modifier.size(GaControl.icon).testTag("PLAYER_TRANSPORT_ICON"))
        }
        val playPress = remember { MutableInteractionSource() }
        val quiet = LocalQuietQueue.current
        val playInk = MaterialTheme.colorScheme.onSecondary
        val held by playPress.collectIsPressedAsState()
        val focused by playPress.collectIsFocusedAsState()
        val faceScale = animateFloatAsState(
            if (held && !quiet) .86f else 1f,
            animationSpec = tween(if (held) 55 else 125),
            label = "transport-press",
        )
        Box(
            modifier = Modifier.size(GaControl.touchTarget)
                .clip(CircleShape)
                .background(accent)
                .then(if (held && quiet) Modifier.background(playInk.copy(alpha = .16f)) else Modifier)
                .border(
                    if (focused) 2.dp else 1.dp,
                    if (focused) playInk else playInk.copy(alpha = .18f),
                    CircleShape,
                )
                .inspectElement("PLAY_PAUSE_BUTTON", if (playback.playRequested) "Pause" else "Play")
                .testTag("PLAY_PAUSE_BUTTON")
                .clickable(
                    role = Role.Button,
                    indication = null,
                    interactionSource = playPress,
                    onClick = onTogglePlay,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (playback.playRequested) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                if (playback.playRequested) uiText(playback.appLanguage, "Pause", "暫停") else uiText(playback.appLanguage, "Play", "播放"),
                modifier = Modifier.size(GaControl.prominentIcon).graphicsLayer {
                    scaleX = faceScale.value
                    scaleY = faceScale.value
                },
                tint = playInk,
            )
        }
        IconButton(onClick = onNext, enabled = playback.hasNext, colors = actionColors, modifier = Modifier.size(GaControl.touchTarget).inspectElement("NEXT_BUTTON", "Next media")) {
            Icon(Icons.Rounded.SkipNext, uiText(playback.appLanguage, "Next", "下一首"), modifier = Modifier.size(GaControl.icon).testTag("PLAYER_TRANSPORT_ICON"))
        }
        Box {
            PlaybackSpeedButton(
                onClick = { speedMenuOpen = true },
                onBeginHold = onBeginSpeedHold,
                onEndHold = onEndSpeedHold,
                modifier = Modifier.testTag("SPEED_BUTTON").inspectElement("SPEED_BUTTON", speedLabel(playback.speed)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (density.fontScale < 1.5f) SpeedDialIcon(playback.speed, accent, Modifier.size(GaControl.icon))
                    Text(speedLabel(playback.speed), color = accent,
                        style = labelStyle, maxLines = 1,
                        autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
                            minFontSize = 8.sp, maxFontSize = labelStyle.fontSize,
                        ))
                }
            }
            DropdownMenu(speedMenuOpen, { speedMenuOpen = false }) {
                playbackSpeeds.forEach { speed -> DropdownMenuItem(
                    text = { Text(if (speed == playback.speed) "✓  ${speedLabel(speed)}" else speedLabel(speed)) },
                    onClick = { speedMenuOpen = false; onSpeed(speed) },
                ) }
            }
        }
    }
}

@Composable
private fun CurrentMediaHeader(
    playback: PlaybackUiState,
    mediaFile: MediaFile?,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onShareCurrentMedia: () -> Unit,
    onShareQueue: () -> Unit,
    canShareQueue: Boolean,
    headline: Boolean,
    onSearch: () -> Unit,
) {
    val metadataLine = nowPlayingMetadataLine(mediaFile)
    val title: @Composable () -> Unit = {
        Text(
            LocalPlayerTitles.current.playerTitle(playback.currentPath, mediaFile, playback.title),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth().testTag("CURRENT_MEDIA_TITLE").inspectElement("CURRENT_MEDIA_TITLE", playback.title)
                .padding(start = if (headline) 0.dp else 2.dp)
                .basicMarquee(iterations = 1, initialDelayMillis = 1_200),
        )
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // At large text sizes put the actions next to the artist, not the title.
        val splitTitle = LocalDensity.current.fontScale >= 1.4f && maxWidth < 440.dp
        Column {
            if (splitTitle) title()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 4.dp)) {
                    if (!splitTitle) title()
                    if (metadataLine.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            metadataLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth().padding(start = if (headline) 0.dp else 2.dp),
                        )
                    }
                }
                CurrentMediaActions(playback, isFavourite, onToggleFavourite, onShareCurrentMedia,
                    onShareQueue, canShareQueue, onSearch)
            }
        }
    }
}

@Composable
private fun CurrentMediaActions(
    playback: PlaybackUiState,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onShareCurrentMedia: () -> Unit,
    onShareQueue: () -> Unit,
    canShareQueue: Boolean,
    onSearch: () -> Unit,
) {
    var shareMenuOpen by remember { mutableStateOf(false) }
    val actionColors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
    IconButton(
        onClick = onToggleFavourite,
        colors = actionColors,
        modifier = Modifier.size(GaControl.touchTarget).inspectElement("FAVOURITE_BUTTON", "Stores the current file in the local Favorites list"),
    ) {
        Icon(
            if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            uiText(playback.appLanguage, if (isFavourite) "Remove from Favorites" else "Add to Favorites", if (isFavourite) "從我的最愛移除" else "加入我的最愛"),
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(GaControl.icon).testTag("PLAYER_HEADER_ACTION_ICON"),
        )
    }
    IconButton(onClick = onSearch, colors = actionColors, modifier = Modifier.size(GaControl.touchTarget).inspectElement("QUEUE_SEARCH_BUTTON", "Search the current list")) {
        Icon(Icons.Rounded.Search, uiText(playback.appLanguage, "Search current queue", "搜尋目前播放佇列"), Modifier.size(GaControl.icon).testTag("PLAYER_HEADER_ACTION_ICON"))
    }
    Box {
        IconButton(
            onClick = { shareMenuOpen = true },
            colors = actionColors,
            modifier = Modifier.size(GaControl.touchTarget).inspectElement("SHARE_BUTTON", "Choose the current file or an M3U8 queue"),
        ) {
            Icon(Icons.Rounded.Share, uiText(playback.appLanguage, "Share", "分享"), Modifier.size(GaControl.icon).testTag("PLAYER_HEADER_ACTION_ICON"))
        }
        DropdownMenu(shareMenuOpen, { shareMenuOpen = false }) {
            DropdownMenuItem(
                text = { Text(uiText(playback.appLanguage, "Current media file", "目前媒體檔案")) },
                enabled = playback.currentPath != null,
                onClick = { shareMenuOpen = false; onShareCurrentMedia() },
            )
            DropdownMenuItem(
                text = { Text(uiText(playback.appLanguage, "Queue as M3U8", "將播放佇列分享為 M3U8")) },
                enabled = canShareQueue,
                onClick = { shareMenuOpen = false; onShareQueue() },
            )
        }
    }
}

@Composable
private fun SecondaryControlRow(
    playback: PlaybackUiState,
    onSleepTimer: (Long) -> Unit,
    sleepTimer: SleepTimerState,
) {
    val practice by com.local.listentomusic.playback.PracticeLoop.state.collectAsState()
    var sleepMenuOpen by remember { mutableStateOf(false) }
    val activeColor = MaterialTheme.colorScheme.secondary
    val controlColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.46f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.24f),
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
    )
    val sleepLabel = when {
        sleepTimer.endOfTrack -> uiText(playback.appLanguage, "End", "播完")
        sleepTimer.active -> formatSleepRemaining(sleepTimer.remainingMs)
        else -> uiText(playback.appLanguage, "Sleep", "睡眠")
    }
    Row(Modifier.fillMaxWidth().playerControlSemantics(), verticalAlignment = Alignment.CenterVertically) {
        if (playback.showAbRepeat) Button(
            onClick = { com.local.listentomusic.playback.PracticeLoop.mark(playback.currentPath, playback.positionMs) },
            modifier = Modifier.weight(1f).height(GaControl.touchTarget), colors = controlColors,
            shape = RoundedCornerShape(GaRadius.control), contentPadding = PaddingValues(horizontal = 4.dp),
        ) {
            Text(when { practice.end != null -> "A–B ×"; practice.start != null -> "Set B"; else -> "Set A" }, style = MaterialTheme.typography.labelMedium)
        }
        if (playback.showSleepControl) Box(Modifier.weight(1f)) {
            Button(
                onClick = { sleepMenuOpen = true },
                modifier = Modifier.fillMaxWidth().height(GaControl.touchTarget),
                colors = controlColors,
                shape = RoundedCornerShape(GaRadius.control),
                contentPadding = PaddingValues(horizontal = 7.dp),
            ) {
                Icon(
                    Icons.Rounded.Bedtime,
                    null,
                    tint = activeColor,
                    modifier = Modifier.size(23.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(sleepLabel, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium)
            }
            DropdownMenu(expanded = sleepMenuOpen, onDismissRequest = { sleepMenuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(uiText(playback.appLanguage, "Off", "關閉")) },
                    onClick = { sleepMenuOpen = false; onSleepTimer(0L) },
                )
                sleepTimerOptions.forEach { minutes ->
                    DropdownMenuItem(
                        text = {
                            val text = when (minutes) {
                                -1L -> uiText(playback.appLanguage, "End of track", "播完這首")
                                else -> uiText(playback.appLanguage, "$minutes min", "$minutes 分鐘")
                            }
                            Text(text)
                        },
                        onClick = { sleepMenuOpen = false; onSleepTimer(minutes) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeMarkers(playback: PlaybackUiState) {
    val range by com.local.listentomusic.playback.PracticeLoop.state.collectAsState()
    if (!playback.showAbRepeat || range.path != playback.currentPath || range.start == null || playback.durationMs <= 0) return
    val color = MaterialTheme.colorScheme.secondary
    val markerTextSize = with(LocalDensity.current) { MaterialTheme.typography.labelSmall.fontSize.toPx() }
    Canvas(Modifier.fillMaxWidth().height(18.dp).padding(horizontal = 10.dp)) {
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color.toArgb()
            textSize = markerTextSize
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        listOf("A" to range.start, "B" to range.end).forEach { (label, time) ->
            if (time != null) {
                val x = (time.toDouble() / playback.durationMs).toFloat().coerceIn(0f, 1f) * size.width
                drawLine(color, Offset(x, 0f), Offset(x, 5.dp.toPx()), 2.dp.toPx())
                drawContext.canvas.nativeCanvas.drawText(label, (x - paint.measureText(label) / 2).coerceIn(0f, (size.width - paint.measureText(label)).coerceAtLeast(0f)), size.height - 1.dp.toPx(), paint)
            }
        }
    }
}

private fun formatSleepRemaining(ms: Long): String {
    return formatPlaybackTime(ms)
}

@Composable
private fun PlaybackError(message: String?) {
    if (message != null) {
        Spacer(Modifier.height(14.dp))
        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

/**
 * One visual specification for every Now Playing toolbar action, including the
 * input-safe Lock action. Its caller owns placement and chrome visibility; it
 * keeps every slot fixed. Only selected Lock gets a local state highlight.
 */
@Composable
private fun PlayerToolbarAction(
    onClick: () -> Unit,
    glyph: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    foreground: Color,
    inspectorId: String,
    inspectorDescription: String,
    modifier: Modifier = Modifier,
    rotationBadgeBackground: Color? = null,
    selected: Boolean = false,
    attention: Boolean = false,
    videoOverlay: Boolean = false,
) {
    val lockScale = if (selected) animateFloatAsState(
        if (attention) 1.12f else 1f, tween(120), label = "lock attention"
    ) else null
    IconButton(
        onClick = onClick,
        modifier = modifier.size(GaControl.touchTarget)
            .inspectElement(inspectorId, inspectorDescription),
    ) {
        Box(Modifier.size(32.dp).then(when {
            selected -> Modifier.testTag("PLAYER_LOCK_SELECTED")
                .graphicsLayer { scaleX = lockScale!!.value; scaleY = lockScale.value }
                .background(MaterialTheme.colorScheme.primary, CircleShape)
            videoOverlay -> Modifier.background(GaVideoOverlay.control, CircleShape)
            else -> Modifier
        }),
            contentAlignment = Alignment.Center) {
            Icon(glyph, description, modifier = Modifier.size(if (selected) 24.dp else GaControl.icon),
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else foreground)
            if (rotationBadgeBackground != null) {
                Icon(
                    Icons.AutoMirrored.Rounded.RotateRight, null,
                    modifier = Modifier.size(14.dp).align(Alignment.TopEnd)
                        .background(rotationBadgeBackground, CircleShape),
                    tint = foreground,
                )
            }
        }
    }
}

@Composable
internal fun NowPlayingTopBar(
    language: AppLanguage,
    onPictureInPicture: () -> Unit,
    onHome: () -> Unit,
    onFullscreen: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    overlay: Boolean = false,
    reservePullHandle: Boolean = false,
    @Suppress("UNUSED_PARAMETER") frameLit: Boolean = false,
    fullscreen: Boolean = false,
    speed: Float = 1f,
    onSpeed: ((Float) -> Unit)? = null,
    onBeginSpeedHold: (() -> Boolean)? = null,
    onEndSpeedHold: () -> Unit = {},
    onSpeedPressedChange: (Boolean) -> Unit = {},
    onLock: (() -> Unit)? = null,
    locked: Boolean = false,
    lockAttention: Boolean = false,
    frameMode: FullscreenFrameMode? = null,
    onToggleFrameMode: (() -> Unit)? = null,
    onTracks: (() -> Unit)? = null,
    onRotate: (() -> Unit)? = null,
    landscape: Boolean = false,
    onLockAnchorBoundsChanged: (androidx.compose.ui.geometry.Rect) -> Unit = {},
    onTopBarBoundsChanged: (androidx.compose.ui.geometry.Rect) -> Unit = {},
) {
    // Ambient behind normal chrome is not foreground video. Do not let it
    // bypass the shared live accent. Actual video overlays keep their contrast palette.
    val foregroundColor = if (overlay)
        com.local.listentomusic.ui.theme.videoOverlayAccent(MaterialTheme.colorScheme.secondary)
    else MaterialTheme.colorScheme.secondary
    val backgroundColor = if (overlay) GaVideoOverlay.scrim else Color.Transparent
    BoxWithConstraints(modifier.fillMaxWidth().playerControlSemantics()
        .onGloballyPositioned { onTopBarBoundsChanged(it.boundsInWindow()) }) {
        // Keep 48dp targets at every width. Under 224dp, provide two compact
        // rows rather than squeezing/clipping Rotate, Lock, Fullscreen and Close.
        val density = LocalDensity.current
        // Round the combined inset once. At 420dpi, independently rounded
        // 12dp + 4dp pads steal two pixels from six exact 48dp targets.
        val hasPullHandle = reservePullHandle && !fullscreen
        val touchPx = with(density) { GaControl.touchTarget.roundToPx() }
        val handlePx = with(density) { com.local.listentomusic.playback.EXPANDED_PULL_HANDLE_WIDTH_DP.dp.roundToPx() }
        // At 360 dp the six targets and grip fit exactly. Spend only spare pixels on padding.
        val outerPadding = if (hasPullHandle) with(density) {
            val available = constraints.maxWidth - handlePx - 6 * touchPx
            if (available >= 0) minOf(GaSpacing.sm, (available / 2).toDp()) else GaSpacing.sm
        } else GaSpacing.md
        val outerPx = with(density) { outerPadding.roundToPx() }
        val insetPx = if (hasPullHandle) outerPx else with(density) { GaSpacing.lg.roundToPx() }
        val innerPadding = with(density) { (insetPx - outerPx).toDp() }
        val slots = toolbarAvailableSlots(constraints.maxWidth, touchPx, insetPx * 2)
        val canToggleFrame = frameMode != null && onToggleFrameMode != null
        val hasSpeed = fullscreen && onSpeed != null
        val extraSlots = (if (hasSpeed) 1 else 0) + (if (onTracks != null) 1 else 0)
        val actions = toolbarActionVisibility(32f + (slots - extraSlots) * 48f, onRotate != null, canToggleFrame)
        val essentialSlots = (if (onRotate != null) 4 else 3) + (if (canToggleFrame) 1 else 0) + extraSlots
        val compact = slots < essentialSlots
        val oneColumn = slots < 2
        val shape = RoundedCornerShape(GaRadius.chrome)
        val rowHeight = if (fullscreen) 52.dp else GaControl.touchTarget
        val chrome = Modifier.fillMaxWidth()
            .padding(horizontal = outerPadding, vertical = if (fullscreen) 6.dp else 0.dp)
            .then(if (overlay) {
                Modifier.clip(shape)
                    .background(backgroundColor)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            } else Modifier)
            .padding(horizontal = innerPadding)

        val speedButton: @Composable () -> Unit = {
            if (hasSpeed) {
                var menuOpen by remember { mutableStateOf(false) }
                Box {
                    PlaybackSpeedButton(
                        onClick = { menuOpen = true },
                        onBeginHold = onBeginSpeedHold,
                        onEndHold = onEndSpeedHold,
                        onPressedChange = onSpeedPressedChange,
                        modifier = Modifier.testTag("FULLSCREEN_SPEED_BUTTON")
                            .inspectElement("FULLSCREEN_SPEED_BUTTON", speedLabel(speed)),
                    ) {
                        // The selected tint is checked against this actual plate,
                        // not just the weaker fullscreen toolbar scrim.
                        Box(
                            Modifier.size(width = 44.dp, height = 30.dp)
                                .clip(CircleShape).background(GaVideoOverlay.control),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(speedLabel(speed), color = foregroundColor,
                                style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                    DropdownMenu(menuOpen, { menuOpen = false }) {
                        playbackSpeeds.forEach { choice ->
                            DropdownMenuItem(text = { Text(if (choice == speed) "✓  ${speedLabel(choice)}" else speedLabel(choice)) },
                                onClick = { menuOpen = false; onSpeed(choice) })
                        }
                    }
                }
            }
        }
        val rotateButton: @Composable () -> Unit = {
            if (onRotate != null) PlayerToolbarAction(
                onClick = onRotate,
                glyph = if (landscape) Icons.Rounded.StayCurrentPortrait else Icons.Rounded.StayCurrentLandscape,
                description = fullscreenRotationLabel(language, landscape),
                foreground = foregroundColor,
                videoOverlay = overlay,
                inspectorId = "ROTATE_SCREEN_BUTTON",
                inspectorDescription = fullscreenRotationLabel(language, landscape),
                rotationBadgeBackground = backgroundColor,
            )
        }
        val lockSlot: @Composable () -> Unit = {
            val anchored = Modifier.onGloballyPositioned {
                onLockAnchorBoundsChanged(it.boundsInWindow())
            }
            if (onLock == null) {
                // Component-only toolbar previews can reserve this slot without
                // enabling a non-functional Lock action.
                Spacer(anchored.size(GaControl.touchTarget))
            } else {
                PlayerToolbarAction(
                    onClick = onLock,
                    glyph = if (locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    description = uiText(language,
                        if (locked) "Unlock player controls" else "Lock player controls",
                        if (locked) "解鎖播放器控制" else "鎖定播放器控制"),
                    foreground = foregroundColor,
                videoOverlay = overlay,
                    inspectorId = "PLAYER_LOCK_BUTTON",
                    inspectorDescription = if (locked)
                        "Unlock Now Playing controls" else "Lock Now Playing controls",
                    modifier = anchored.semantics {
                        stateDescription = uiText(language,
                            if (locked) "Controls locked" else "Controls unlocked",
                            if (locked) "控制已鎖定" else "控制已解鎖")
                    },
                    selected = locked,
                    attention = lockAttention,
                )
            }
        }
        val frameModeButton: @Composable () -> Unit = {
            if (canToggleFrame) PlayerToolbarAction(
                onClick = onToggleFrameMode,
                glyph = if (frameMode == FullscreenFrameMode.FIT) Icons.Rounded.Crop
                    else Icons.Rounded.AspectRatio,
                description = if (frameMode == FullscreenFrameMode.FIT)
                    uiText(language, "Crop video to screen", "裁切影片填滿螢幕")
                    else uiText(language, "Fit whole video", "完整顯示影片"),
                foreground = foregroundColor,
                videoOverlay = overlay,
                inspectorId = "FULLSCREEN_FRAME_MODE_BUTTON",
                inspectorDescription = if (frameMode == FullscreenFrameMode.FIT)
                    "Crop video to screen (no stretch)" else "Fit whole video (no stretch)",
            )
        }
        val fullscreenButton: @Composable () -> Unit = {
            PlayerToolbarAction(
                onClick = onFullscreen,
                glyph = if (fullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                description = if (fullscreen) uiText(language, "Exit fullscreen", "離開全螢幕")
                    else uiText(language, "Fullscreen", "全螢幕"),
                foreground = foregroundColor,
                videoOverlay = overlay,
                inspectorId = "FULLSCREEN_BUTTON",
                inspectorDescription = if (fullscreen) "Exit fullscreen" else "Enter fullscreen",
            )
        }
        val tracksButton: @Composable () -> Unit = {
            if (onTracks != null) PlayerToolbarAction(
                onClick = onTracks, glyph = Icons.Rounded.ClosedCaption,
                description = uiText(language, "Audio and subtitles", "音軌與字幕"),
                foreground = foregroundColor, videoOverlay = overlay,
                inspectorId = "FULLSCREEN_TRACKS_BUTTON", inspectorDescription = "Choose audio and subtitle tracks",
            )
        }
        val closeButton: @Composable () -> Unit = {
            PlayerToolbarAction(
                onClick = onClose,
                glyph = Icons.Rounded.Close,
                description = uiText(language, "Close player", "關閉播放器"),
                foreground = foregroundColor,
                videoOverlay = overlay,
                inspectorId = "CLOSE_PLAYER_BUTTON",
                inspectorDescription = "Closes Now Playing without stopping playback",
            )
        }
        val floatingLauncherButton: @Composable () -> Unit = {
            PlayerToolbarAction(
                onClick = onPictureInPicture,
                glyph = Icons.Rounded.PictureInPictureAlt,
                description = uiText(language, "Open floating player", "開啟浮動播放器"),
                foreground = foregroundColor,
                videoOverlay = overlay,
                inspectorId = "FLOATING_PLAYER_BUTTON",
                inspectorDescription = "Opens the selected floating-player mode",
            )
        }
        val homeButton: @Composable () -> Unit = {
            PlayerToolbarAction(
                onClick = onHome,
                glyph = Icons.Rounded.Home,
                description = uiText(language, "Home", "首頁"),
                foreground = foregroundColor,
                videoOverlay = overlay,
                inspectorId = "HOME_BUTTON",
                inspectorDescription = "Returns to Library",
            )
        }
        val floatingModeButton: @Composable () -> Unit = {
            val selectedMode = LocalFloatingMode.current
            val onModeChange = LocalFloatingModeChange.current
            PlayerToolbarAction(
                onClick = { onModeChange(selectedMode.nextFloatingMode()) },
                glyph = when (selectedMode) {
                    FloatingWindowMode.MINI_WINDOW -> Icons.Rounded.WebAsset
                    FloatingWindowMode.FOLLOW_VIDEO, FloatingWindowMode.COMPACT -> Icons.Rounded.OndemandVideo
                    FloatingWindowMode.NONE -> Icons.Rounded.Block
                },
                description = floatingModeDescription(language, selectedMode),
                foreground = foregroundColor,
                videoOverlay = overlay,
                inspectorId = "FLOATING_MODE_BUTTON",
                inspectorDescription = "Switch floating playback mode: ${floatingModeLabel(language, selectedMode)}",
            )
        }
        if (hasPullHandle) {
            val left = listOf(floatingLauncherButton, homeButton, floatingModeButton)
            val right = listOf(lockSlot, fullscreenButton, closeButton)
            // Keep a clear center lane, even when each side wraps independently.
            // Allow a taller center label at large font scales, without shrinking its target.
            if (constraints.maxWidth < insetPx * 2 + touchPx * 2 + handlePx) {
                Column(chrome, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.fillMaxWidth().heightIn(min = rowHeight).testTag("EXPANDED_TOOLBAR_HANDLE_GAP"),
                        contentAlignment = Alignment.TopCenter) {
                        LocalToolbarCenter.current()
                    }
                    (left + right).forEach { it() }
                }
            } else {
                val perSide = ((constraints.maxWidth - insetPx * 2 - handlePx) / 2 / touchPx).coerceIn(1, 3)
                val rows = (left.size + perSide - 1) / perSide
                Row(chrome, verticalAlignment = Alignment.CenterVertically) {
                    ToolbarSide(left, perSide)
                    Box(
                        Modifier.width(with(density) { handlePx.toDp() })
                            .heightIn(min = with(density) { (touchPx * rows).toDp() })
                            .testTag("EXPANDED_TOOLBAR_HANDLE_GAP"),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        LocalToolbarCenter.current()
                    }
                    ToolbarSide(right, perSide)
                }
            }
        } else if (compact) {
            Column(chrome, horizontalAlignment = Alignment.CenterHorizontally) {
                if (!oneColumn && (hasSpeed || onTracks != null))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { speedButton(); tracksButton() }
                if (oneColumn) {
                    speedButton()
                    tracksButton()
                    rotateButton()
                    lockSlot()
                    fullscreenButton()
                    closeButton()
                    frameModeButton()
                } else {
                    Row(Modifier.height(rowHeight), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {
                        rotateButton()
                        lockSlot()
                    }
                    Row(Modifier.height(rowHeight), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {
                        fullscreenButton()
                        closeButton()
                    }
                    if (canToggleFrame) Row(Modifier.height(rowHeight),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {
                        frameModeButton()
                    }
                }
            }
        } else {
            Row(chrome.height(rowHeight), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                speedButton()
                tracksButton()
                if (actions.floatingLauncher) floatingLauncherButton()
                if (actions.home) homeButton()
                if (actions.floatingMode) floatingModeButton()
                rotateButton()
                lockSlot()
                frameModeButton()
                fullscreenButton()
                closeButton()
            }
        }
    }
}

@Composable
private fun RowScope.ToolbarSide(actions: List<@Composable () -> Unit>, perRow: Int) {
    Column(Modifier.weight(1f)) {
        actions.chunked(perRow).forEach { row ->
            Row(
                Modifier.fillMaxWidth().height(GaControl.touchTarget),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) { row.forEach { it() } }
        }
    }
}

internal fun fullscreenRotationLabel(language: AppLanguage, landscape: Boolean): String = when (language) {
    AppLanguage.ENGLISH -> if (landscape) "Rotate to portrait" else "Rotate to landscape"
    AppLanguage.TRADITIONAL_CHINESE -> if (landscape) "旋轉至直向" else "旋轉至橫向"
    AppLanguage.CANTONESE -> if (landscape) "轉返直向" else "轉做橫向"
    AppLanguage.JAPANESE -> if (landscape) "縦向きに回転" else "横向きに回転"
    AppLanguage.GERMAN -> if (landscape) "Ins Hochformat drehen" else "Ins Querformat drehen"
    AppLanguage.FRENCH -> if (landscape) "Passer en portrait" else "Passer en paysage"
}

@Composable
internal fun OverlayIconButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = com.local.listentomusic.ui.theme.videoOverlayAccent(MaterialTheme.colorScheme.secondary),
            disabledContentColor = com.local.listentomusic.ui.theme
                .videoOverlayAccent(MaterialTheme.colorScheme.secondary).copy(alpha = 0.38f),
        ),
        modifier = Modifier.size(GaControl.touchTarget).clip(CircleShape)
            .background(GaVideoOverlay.control),
        content = content,
    )
}

@OptIn(UnstableApi::class)
@Composable
internal fun VideoSurface(
    mediaKey: String?,
    controller: MediaController?,
    onBoundsChanged: (Rect) -> Unit,
    modifier: Modifier,
    sharedVideoView: PlayerView? = null,
    onSharedVideoReleased: () -> Unit = {},
    frameMode: FullscreenFrameMode = FullscreenFrameMode.FIT,
    hideEmbeddedCaptions: Boolean = false,
) {
    val surfaceLifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    var surfaceActive by remember(surfaceLifecycle) { mutableStateOf(surfaceLifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) }
    val activity = LocalContext.current.findActivity()
    DisposableEffect(surfaceLifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) surfaceActive = true
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) surfaceActive = activity?.isInPictureInPictureMode == true
        }
        surfaceLifecycle.addObserver(observer)
        onDispose { surfaceLifecycle.removeObserver(observer) }
    }
    // Keep the same PlayerView across media transitions. Keying this view by path
    // created a fresh surface after Media3 had already rendered the new first frame,
    // producing generation N+1 / last-frame generation N false alarms.
    key(controller, sharedVideoView) {
        AndroidView(
        factory = { context ->
            (sharedVideoView ?: com.local.listentomusic.ui.components.AspectPreservingPlayerView(context)).apply {
                (parent as? ViewGroup)?.removeView(this)
                tag = if (sharedVideoView == null) "NOW_PLAYING" else "MINI_WINDOW"
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                useController = false
                // Media3 API 34 Compose/SurfaceView synchronization workaround.
                // Preserve the owned PlayerView and player identity.
                if (Build.VERSION.SDK_INT == 34) setEnableComposeSurfaceSyncWorkaround(true)
                // Explicitly forbid resizeMode=FILL: Media3 Fit or Zoom (crop)
                // always preserves source/pixel aspect ratio.
                resizeMode = fullscreenResizeMode(frameMode)
                setKeepContentOnPlayerReset(true)
                if (surfaceActive) com.local.listentomusic.ui.components.VideoSurfaceOwner.attach(
                    controller, this, overlay = sharedVideoView != null)
            }
        },
        update = { view ->
            // A borrowed/reparented PlayerView can retain a previous owner mode.
            // Restore the fullscreen aspect policy on every Compose update.
            val requiredResize = fullscreenResizeMode(frameMode)
            if (view.resizeMode != requiredResize) view.resizeMode = requiredResize
            view.subtitleView?.visibility = if (hideEmbeddedCaptions) android.view.View.INVISIBLE else android.view.View.VISIBLE
            if (surfaceActive || activity?.isInPictureInPictureMode == true)
                com.local.listentomusic.ui.components.VideoSurfaceOwner.attach(controller, view,
                    overlay = sharedVideoView != null)
            else if (sharedVideoView == null) com.local.listentomusic.ui.components.VideoSurfaceOwner.detach(view)
        },
        onRelease = { view ->
            view.subtitleView?.visibility = android.view.View.VISIBLE
            if (sharedVideoView == null) com.local.listentomusic.ui.components.VideoSurfaceOwner.detach(view)
            else onSharedVideoReleased()
        },
        modifier = modifier.onGloballyPositioned { coordinates ->
            val bounds = coordinates.boundsInWindow()
            onBoundsChanged(
                Rect(
                    bounds.left.roundToInt(),
                    bounds.top.roundToInt(),
                    bounds.right.roundToInt(),
                    bounds.bottom.roundToInt(),
                )
            )
        },
        )
    }
}

internal fun shouldRehideImmersiveBars(
    fullscreen: Boolean,
    statusBarsVisible: Boolean,
    navigationBarsVisible: Boolean,
): Boolean = fullscreen && (statusBarsVisible || navigationBarsVisible)

internal fun immersiveCutoutModeForSdk(sdkInt: Int): Int? = when {
    sdkInt >= Build.VERSION_CODES.R -> WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
    sdkInt >= Build.VERSION_CODES.P -> WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
    else -> null
}

@RequiresApi(Build.VERSION_CODES.P)
private fun windowCutoutMode(window: Window): Int =
    window.attributes.layoutInDisplayCutoutMode

@RequiresApi(Build.VERSION_CODES.P)
private fun setWindowCutoutMode(window: Window, mode: Int) {
    val attributes = window.attributes
    if (attributes.layoutInDisplayCutoutMode != mode) {
        attributes.layoutInDisplayCutoutMode = mode
        window.attributes = attributes
    }
}

/**
 * Apply one consistent edge-to-edge contract for landscape Now Playing and the
 * dedicated fullscreen Activity. System edge gestures remain Android-owned, but
 * the app window itself may render through status/navigation/cutout safe regions.
 */
internal fun enforceImmersiveWindow(window: Window) {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        immersiveCutoutModeForSdk(Build.VERSION.SDK_INT)?.let { mode ->
            setWindowCutoutMode(window, mode)
        }
    }
    WindowCompat.getInsetsController(window, window.decorView).apply {
        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun FullscreenEffect(enabled: Boolean, landscape: Boolean? = null) {
    // A WindowManager presentation delegates fullscreen to its real Activity;
    // it must not rotate an incidental Activity supplied through a wrapped context.
    if (LocalSystemPlayer.current) return
    val activity = LocalContext.current.findActivity() ?: return
    val systemDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val orientation = LocalConfiguration.current.orientation

    // MainActivity handles orientation itself via configChanges, so the Activity is not
    // recreated. Reassert the fullscreen contract after the landscape/portrait relayout
    // instead of relying only on the original enter-fullscreen call.
    LaunchedEffect(activity, enabled, orientation, landscape) {
        if (enabled) {
            activity.requestedOrientation = when (landscape) {
                true -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                false -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                null -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            }
            enforceImmersiveWindow(activity.window)
            ViewCompat.requestApplyInsets(activity.window.decorView)
        }
    }

    val latestSystemDark by rememberUpdatedState(systemDark)
    DisposableEffect(activity, enabled) {
        val window = activity.window
        val decorView = window.decorView
        val insets = WindowCompat.getInsetsController(window, decorView)
        val previousCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            windowCutoutMode(window)
        } else null

        fun enforceImmersiveBars() = enforceImmersiveWindow(window)

        val focusListener = android.view.ViewTreeObserver.OnWindowFocusChangeListener { hasFocus ->
            if (enabled && hasFocus) enforceImmersiveBars()
        }

        if (enabled) {
            enforceImmersiveBars()
            decorView.viewTreeObserver.addOnWindowFocusChangeListener(focusListener)
            ViewCompat.setOnApplyWindowInsetsListener(decorView) { view, applied ->
                val statusVisible = applied.isVisible(WindowInsetsCompat.Type.statusBars())
                val navigationVisible = applied.isVisible(WindowInsetsCompat.Type.navigationBars())
                if (shouldRehideImmersiveBars(true, statusVisible, navigationVisible)) {
                    view.post {
                        if (activity.hasWindowFocus()) enforceImmersiveBars()
                    }
                }
                applied
            }
        } else {
            insets.isAppearanceLightStatusBars = !latestSystemDark
            insets.isAppearanceLightNavigationBars = !latestSystemDark
        }

        onDispose {
            if (enabled) {
                if (decorView.viewTreeObserver.isAlive) {
                    decorView.viewTreeObserver.removeOnWindowFocusChangeListener(focusListener)
                }
                ViewCompat.setOnApplyWindowInsetsListener(decorView, null)
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                if (previousCutoutMode != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    setWindowCutoutMode(window, previousCutoutMode)
                }
                insets.show(WindowInsetsCompat.Type.systemBars())
            }
            insets.isAppearanceLightStatusBars = !latestSystemDark
            insets.isAppearanceLightNavigationBars = !latestSystemDark
        }
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal fun speedLabel(speed: Float): String =
    if (speed % 1f == 0f) "${speed.toInt()}×" else "$speed×"
