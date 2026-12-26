package com.local.listentomusic.playback

import android.content.Intent
import android.graphics.Rect
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.media3.ui.PlayerView
import com.local.listentomusic.MainViewModel
import com.local.listentomusic.model.mediaFileFromSession
import com.local.listentomusic.ui.AndroidShare
import com.local.listentomusic.ui.DeveloperDiagnostics
import com.local.listentomusic.ui.DeveloperDiagnosticsBadge
import com.local.listentomusic.ui.DeveloperDiagnosticsState
import com.local.listentomusic.ui.NowPlayingScreen
import com.local.listentomusic.ui.UiInspectorHost
import com.local.listentomusic.ui.UiInspectorState
import com.local.listentomusic.ui.inspectElement
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.MediaAdaptiveTheme
import com.local.listentomusic.ui.uiText
import com.local.listentomusic.ui.components.VideoSurfaceOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Expanded chrome for the persistent WindowManager player. The video view is borrowed, never created here. */
@Composable
internal fun PlayerWindowExpandedContent(
    viewModel: MainViewModel,
    videoView: PlayerView?,
    scope: CoroutineScope,
    onVideoReleased: () -> Unit,
    onHome: () -> Unit,
    onClose: () -> Unit,
    onShrink: () -> Unit,
    onFullscreen: (Boolean) -> Unit,
    onPull: (Float) -> Unit,
    onPullEnd: (totalDragPx: Float, averageVelocityYPxPerSecond: Float) -> Unit,
    onPullCancel: () -> Unit,
    onShare: (Intent) -> Unit,
    onShareFailure: (String) -> Unit,
) {
    val playback by viewModel.displayedPlayback.collectAsStateWithLifecycle(
        initialValue = remember(viewModel) { viewModel.playback.value },
    )
    val queue by viewModel.queue.collectAsState()
    val library by viewModel.library.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val controller by viewModel.controller.collectAsState()
    val sleepTimer by viewModel.sleepTimer.collectAsState()
    val inspector = remember { UiInspectorState() }
    val diagnostics = remember { DeveloperDiagnosticsState() }
    val density = LocalDensity.current.density
    var fullscreen by remember { mutableStateOf(false) }
    var toolbarBottom by remember { mutableStateOf(0f) }
    // Handle drags as the buttons' parent, not as an overlapping sibling that
    // wins hit testing and swallows otherwise valid icon-centre taps.
    val toolbarInput = Modifier.expandedPlayerPullInput(!fullscreen, density, onPull, onPullEnd, onPullCancel)
    var addToListFile by remember { mutableStateOf<com.local.listentomusic.model.MediaFile?>(null) }
    val artwork by key(playback.currentPath, settings.localOverrides[playback.currentPath]) {
        val path = playback.currentPath
        produceState<android.graphics.Bitmap?>(null) {
            value = viewModel.loadCurrentArtwork(path)
        }
    }
    val lyrics by produceState<com.local.listentomusic.model.LocalLyrics?>(null, playback.currentPath) {
        value = viewModel.loadLyrics(playback.currentPath)
    }

    // The panel stays at the full-player root. Only its badge enters the handle
    // slot; a service panel is inline content, not an independent Dialog window.
    val developerControls: @Composable () -> Unit = {
        if (settings.developerMode) {
            val engine by PlaybackDiagnostics.report.collectAsState()
            val failure by com.local.listentomusic.diagnostics.CrashReports.latest.collectAsState()
            val surface by VideoSurfaceOwner.state.collectAsState()
            val stack by StackPlayback.state.collectAsState()
            val warnings = surface.warnings(VideoSurfaceOwner.expectedOwner,
                playback.isVideo && playback.isPlaying && controller?.playbackState == androidx.media3.common.Player.STATE_READY,
                android.os.SystemClock.elapsedRealtime(), playback.videoFrameRendered) +
                listOfNotNull(if (playback.errorMessage != null) "PLAYBACK_ERROR" else null)
            DeveloperDiagnostics(
                summaryLines = com.local.listentomusic.ui.DeveloperSummary(
                    version = com.local.listentomusic.BuildConfig.VERSION_NAME,
                    screen = "NOW_PLAYING", playing = playback.isPlaying, video = playback.isVideo,
                    queueSize = queue.size, stackTracks = stack.slots.size,
                    surfaceOwner = surface.owner, warnings = warnings,
                    hasFailure = com.local.listentomusic.ui.hasLocalFailure(failure),
                ).lines(settings.appLanguage),
                detailReport = "version=${com.local.listentomusic.BuildConfig.VERSION_NAME}\nscreen=NOW_PLAYING\n" +
                    "playing=${playback.isPlaying} playerWindowMode=EXPANDED\n" +
                    "controllerId=${System.identityHashCode(controller)} playerViewId=${System.identityHashCode(videoView)}\n" +
                    "position=${playback.positionMs} duration=${playback.durationMs} queue=${queue.size}\n" +
                    VideoSurfaceOwner.describe() + "\nAUDIO ENGINE\n" + engine + "\n" + failure,
                regions = inspector.regions.values.map { "${it.label}: ${it.detail}" },
                warning = warnings.isNotEmpty() || com.local.listentomusic.ui.hasLocalFailure(failure),
                inspector = inspector,
                onDisableDeveloperMode = { viewModel.setDeveloperMode(false) },
                modifier = if (fullscreen) Modifier.padding(top = with(LocalDensity.current) { toolbarBottom.toDp() }) else Modifier,
                systemOverlay = true,
                language = settings.appLanguage,
                state = diagnostics,
                showBadge = fullscreen,
            )
        }
    }
    MediaAdaptiveTheme(settings, playback.currentPath, artwork) {
        UiInspectorHost(settings.developerMode, inspector, settings.appLanguage) {
            Box(Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                ) {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxWidth().weight(1f)) {
                            NowPlayingScreen(
                                floatingWindowMode = settings.floatingWindowMode,
                                onFloatingWindowModeChange = { viewModel.cycleFloatingWindowMode() },
                                playback = playback,
                                artwork = artwork,
                                ambientPreferences = settings,
                                queue = queue,
                                lyrics = lyrics,
                                showFileDetails = settings.showFileDetails,
                                editableQueue = settings.editableQueue,
                                blackDiscMode = settings.blackDiscMode,
                                language = settings.appLanguage,
                                controller = controller,
                                contentPadding = PaddingValues(0.dp),
                                isPictureInPicture = false,
                                onVideoBoundsChanged = { _: Rect -> },
                                onPictureInPicture = onShrink,
                                onHome = onHome,
                                onClose = onClose,
                                onTogglePlay = viewModel::togglePlayPause,
                                onPrevious = viewModel::previous,
                                onNext = viewModel::next,
                                onSeek = viewModel::seekTo,
                                onSpeed = viewModel::setSpeed,
                                onRepeat = viewModel::cycleRepeatMode,
                                onSleepTimer = viewModel::setSleepTimer,
                                sleepTimer = sleepTimer,
                                seekOffsetMs = settings.seekOffsetMs,
                                onSeekBy = viewModel::seekBy,
                                onPlayQueueItem = viewModel::playQueueItem,
                                onLoadThumbnail = viewModel::loadThumbnail,
                                onLoadWaveform = viewModel::loadWaveform,
                                onMoveQueueItem = viewModel::moveQueueItem,
                                onRemoveQueueItem = viewModel::removeQueueItem,
                                onBeginTemporaryDoubleSpeed = viewModel::beginTemporaryDoubleSpeed,
                                onEndTemporaryDoubleSpeed = viewModel::endTemporaryDoubleSpeed,
                                onLockTemporaryDoubleSpeed = viewModel::lockTemporaryDoubleSpeed,
                                isFavourite = playback.currentPath in settings.favouritePaths,
                                onToggleFavourite = viewModel::toggleFavourite,
                                onShareCurrentMedia = {
                                    val media = queue.firstOrNull { it.path == playback.currentPath }
                                        ?: library.files.firstOrNull { it.path == playback.currentPath }
                                        ?: controller?.currentMediaItem?.let(::mediaFileFromSession)
                                    if (media == null) onShareFailure(uiText(settings.appLanguage,
                                        "Media unavailable", "媒體不可用"))
                                    else scope.launch {
                                        AndroidShare.mediaChooser(viewModel.getApplication(), media, uiText(settings.appLanguage, "Share media file", "分享媒體檔案"))
                                            .onSuccess(onShare).onFailure { onShareFailure(uiText(settings.appLanguage, "Could not share this file", "無法分享此檔案")) }
                                    }
                                },
                                onAddQueueItemToList = { addToListFile = it },
                                onShareQueue = {
                                    scope.launch {
                                        AndroidShare.listChooser(viewModel.getApplication(),
                                            uiText(settings.appLanguage, "Current queue", "目前播放佇列"), queue,
                                            uiText(settings.appLanguage, "Share current queue", "分享目前播放佇列"))
                                            .onSuccess(onShare).onFailure { onShareFailure(it.message.orEmpty()) }
                                    }
                                },
                                systemOverlay = true,
                                onFullscreenChanged = {
                                    // Video entry is an Activity request, not a
                                    // fullscreen state of this retained overlay.
                                    if (!playback.isVideo) fullscreen = it
                                    onFullscreen(it)
                                },
                                sharedVideoView = videoView,
                                onSharedVideoReleased = onVideoReleased,
                                onToolbarBoundsChanged = { toolbarBottom = it.bottom },
                                toolbarInputModifier = toolbarInput,
                                toolbarCenterContent = {
                                    // A drag starting just under the status bar can open the
                                    // notification shade. Draw the grip on the actions' centerline.
                                    Box(
                                        Modifier.width(EXPANDED_PULL_HANDLE_WIDTH_DP.dp)
                                            .heightIn(min = GaControl.touchTarget)
                                            .inspectElement(
                                                "EXPANDED_MINI_PULL_HANDLE",
                                                "Pull down to reveal the page or app behind Now Playing",
                                            ),
                                        contentAlignment = Alignment.TopCenter,
                                    ) {
                                        if (settings.developerMode) {
                                            DeveloperDiagnosticsBadge(
                                                diagnostics.warning.value,
                                                diagnostics::openPanel,
                                                belowPullHandle = true,
                                            )
                                        }
                                        Box(
                                            Modifier.padding(top = GaControl.touchTarget / 2 - GaSpacing.micro)
                                                .size(width = 64.dp, height = GaSpacing.xs)
                                                .background(
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f),
                                                    RoundedCornerShape(999.dp),
                                                ),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
            addToListFile?.let { file ->
                val manualLists = settings.playlists.filter { it.rule == null }
                val favourite = file.path in settings.favouritePaths
                AlertDialog(
                    onDismissRequest = { addToListFile = null },
                    // This player is hosted by a Service, not an Activity with a dialog token.
                    properties = DialogProperties(windowType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY),
                    title = { Text(uiText(settings.appLanguage, "Add to list", "加入列表")) },
                    text = {
                        Column {
                            TextButton(
                                enabled = !favourite,
                                onClick = {
                                    viewModel.toggleFavourite(file.path)
                                    addToListFile = null
                                },
                            ) {
                                Text(if (favourite)
                                    uiText(settings.appLanguage, "✓ Favorites", "✓ 我的最愛")
                                else uiText(settings.appLanguage, "Favorites", "我的最愛"))
                            }
                            manualLists.forEach { playlist ->
                                val added = file.path in playlist.paths
                                TextButton(
                                    enabled = !added,
                                    onClick = {
                                        viewModel.addToPlaylist(playlist.id, file.path)
                                        addToListFile = null
                                    },
                                ) {
                                    Text(if (added) "✓  ${playlist.name}" else playlist.name)
                                }
                            }
                            if (manualLists.isEmpty()) {
                                Text(
                                    uiText(settings.appLanguage,
                                        "No manual playlists yet. Favorites is still available above.",
                                        "尚未有手動播放清單；你仍可加入上方的我的最愛。"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { addToListFile = null }) {
                            Text(uiText(settings.appLanguage, "Done", "完成"))
                        }
                    },
                )
            }
            developerControls()
        }
    }
}
