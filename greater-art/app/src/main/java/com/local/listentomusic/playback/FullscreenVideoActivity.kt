package com.local.listentomusic.playback

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.util.Rational
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.listentomusic.MainActivity
import com.local.listentomusic.MainViewModel
import com.local.listentomusic.BuildConfig
import com.local.listentomusic.data.FloatingWindowMode
import com.local.listentomusic.data.usesAndroidPip
import com.local.listentomusic.ui.NowPlayingScreen
import com.local.listentomusic.ui.FullscreenTrackHost
import com.local.listentomusic.ui.DeveloperDiagnostics
import com.local.listentomusic.ui.DeveloperSummary
import com.local.listentomusic.ui.UiInspectorHost
import com.local.listentomusic.ui.UiInspectorState
import com.local.listentomusic.ui.hasLocalFailure
import com.local.listentomusic.ui.enforceImmersiveWindow
import com.local.listentomusic.ui.components.VideoSurfaceOwner
import com.local.listentomusic.ui.theme.MediaAdaptiveTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** A real Activity is required to rotate video; a system overlay cannot request orientation. */
class FullscreenVideoActivity : ComponentActivity() {
    private lateinit var presentationLease: SharedPlaybackResource.Lease<MainViewModel>
    private val viewModel: MainViewModel get() = presentationLease.value
    private var returnDestination = "EXPANDED"
    private var returnDispatched = false
    private var handoffCompletionJob: Job? = null
    private var pipVisible by mutableStateOf(false)
    private var pipTransitionRequested = false
    private var captionPickerVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        presentationLease = PlayerPresentationModel.acquire(application)
        if (intent.getBooleanExtra(EXTRA_START_PIP, false)) returnDestination = "DETACHED"
        // Fullscreen is a separate Activity; its own window must stay awake.
        // This applies to paused playback and is released when fullscreen closes.
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enforceImmersiveSystemBars()
        setContent {
            val playback by viewModel.displayedPlayback.collectAsStateWithLifecycle(
                initialValue = remember(viewModel) { viewModel.playback.value },
            )
            val queue by viewModel.queue.collectAsState()
            val controller by viewModel.controller.collectAsState()
            val settings by viewModel.settings.collectAsState()
            val artwork by produceState<android.graphics.Bitmap?>(null, playback.currentPath,
                settings.localOverrides[playback.currentPath]) {
                value = null
                // Use the same artwork loading path as expanded Now Playing.
                // A cache-only miss could leave fullscreen with a flat fallback
                // while the expanded player already showed a reflected palette.
                value = viewModel.loadCurrentArtwork(playback.currentPath)
            }
            val sleepTimer by viewModel.sleepTimer.collectAsState()
            val inspector = remember { UiInspectorState() }
            var toolbarBottom by remember { mutableStateOf(0f) }
            val developerVisible = settings.developerMode && !pipVisible
            MediaAdaptiveTheme(settings, playback.currentPath, artwork) {
                UiInspectorHost(enabled = developerVisible, state = inspector, language = settings.appLanguage) {
                FullscreenTrackHost(controller, playback.currentPath, settings.appLanguage,
                    onPicking = { captionPickerVisible = it }) {
                NowPlayingScreen(
                    floatingWindowMode = settings.floatingWindowMode,
                    onFloatingWindowModeChange = { viewModel.cycleFloatingWindowMode() },
                    playback = playback,
                    artwork = artwork,
                    ambientPreferences = settings,
                    queue = queue,
                    lyrics = null,
                    showFileDetails = settings.showFileDetails,
                    editableQueue = settings.editableQueue,
                    blackDiscMode = settings.blackDiscMode,
                    language = settings.appLanguage,
                    controller = controller,
                    contentPadding = PaddingValues(0.dp),
                    isPictureInPicture = pipVisible,
                    onVideoBoundsChanged = {},
                    onPictureInPicture = {
                        if (settings.floatingWindowMode.usesAndroidPip() && playback.isVideo) enterNativePip()
                        else finishTo("DETACHED")
                    },
                    onHome = {
                        returnDestination = "DOCKED"
                        startActivity(Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                Intent.FLAG_ACTIVITY_NO_ANIMATION)
                        })
                        finishTo("DOCKED")
                    },
                    onClose = { finishTo("DETACHED") },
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
                    onShareCurrentMedia = {},
                    onShareQueue = {},
                    initialFullscreen = true,
                    onFullscreenChanged = { if (!it) finishTo("EXPANDED") },
                    onToolbarBoundsChanged = { toolbarBottom = it.bottom },
                )
                }
                if (developerVisible) {
                    val engine by PlaybackDiagnostics.report.collectAsState()
                    val failure by com.local.listentomusic.diagnostics.CrashReports.latest.collectAsState()
                    val surface by VideoSurfaceOwner.state.collectAsState()
                    val stack by StackPlayback.state.collectAsState()
                    val warnings = surface.warnings(VideoSurfaceOwner.expectedOwner,
                        playback.isVideo && playback.isPlaying && controller?.playbackState == androidx.media3.common.Player.STATE_READY,
                        android.os.SystemClock.elapsedRealtime(), playback.videoFrameRendered) +
                        listOfNotNull(if (playback.errorMessage != null) "PLAYBACK_ERROR" else null)
                    DeveloperDiagnostics(
                        summaryLines = DeveloperSummary(
                            version = BuildConfig.VERSION_NAME, screen = "FULLSCREEN",
                            playing = playback.isPlaying, video = playback.isVideo,
                            queueSize = queue.size, stackTracks = stack.slots.size,
                            surfaceOwner = surface.owner, warnings = warnings,
                            hasFailure = hasLocalFailure(failure),
                        ).lines(settings.appLanguage),
                        detailReport = "version=${BuildConfig.VERSION_NAME}\nscreen=FULLSCREEN\n" +
                            "playing=${playback.isPlaying} playerWindowMode=FULLSCREEN\n" +
                            "controllerId=${System.identityHashCode(controller)}\n" +
                            "position=${playback.positionMs} duration=${playback.durationMs} queue=${queue.size}\n" +
                            VideoSurfaceOwner.describe() + "\nAUDIO ENGINE\n" + engine + "\n" + failure,
                        regions = inspector.regions.values.map { "${it.label}: ${it.detail}" },
                        warning = warnings.isNotEmpty() || hasLocalFailure(failure),
                        inspector = inspector,
                        onDisableDeveloperMode = { viewModel.setDeveloperMode(false) },
                        // Follow the measured toolbar, including cutouts and its
                        // narrow-screen wrapping, without covering its controls.
                        modifier = Modifier.padding(top = with(LocalDensity.current) { toolbarBottom.toDp() }),
                        language = settings.appLanguage,
                    )
                }
                BackHandler(developerVisible && (inspector.armed || inspector.selected != null)) {
                    inspector.cancel()
                    inspector.clearSelection()
                }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isInPictureInPictureMode) enforceImmersiveSystemBars()
        // Fullscreen is a real Activity, not a system overlay. Track it explicitly so
        // a transient ON_PAUSE (shade/dialog/OEM transition) cannot hand the primary
        // surface back to the hidden Mini Window while this Activity still owns video.
        VideoSurfaceOwner.setFullscreenActivityVisible(true)
        VideoSurfaceOwner.setActivityForeground(true)
        VideoSurfaceOwner.setPresentation(nowPlayingVisible = true, pictureInPicture = false)
        completeFullscreenHandoff()
        if (intent.getBooleanExtra(EXTRA_START_PIP, false)) {
            intent.removeExtra(EXTRA_START_PIP)
            // A direct PiP launch can precede connection. Wait for the live session
            // rather than treating initial empty state as a failed PiP request.
            lifecycleScope.launch {
                val ready = withTimeoutOrNull(8_000L) {
                    viewModel.playback.first { it.isVideo }
                    VideoSurfaceOwner.state.first { it.owner == "NOW_PLAYING" && it.firstFrame }
                } != null
                if (!isFinishing && !isInPictureInPictureMode) {
                    if (ready) enterNativePip() else finishTo("DETACHED")
                }
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean, newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pipVisible = isInPictureInPictureMode
        pipTransitionRequested = isInPictureInPictureMode
        if (isInPictureInPictureMode) window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        VideoSurfaceOwner.setPresentation(nowPlayingVisible = true, pictureInPicture = isInPictureInPictureMode)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && !isInPictureInPictureMode) enforceImmersiveSystemBars()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // This Activity handles orientation/configuration changes without recreation.
        // Re-apply after the new landscape geometry has been attached so OEM window
        // managers cannot leave a status-bar/cutout strip reserved on the rotated edge.
        window.decorView.post {
            if (!isInPictureInPictureMode) enforceImmersiveSystemBars()
            ViewCompat.requestApplyInsets(window.decorView)
        }
    }

    override fun onPause() {
        VideoSurfaceOwner.setActivityForeground(false)
        super.onPause()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (captionPickerVisible || pipTransitionRequested || isInPictureInPictureMode) return
        val settings = viewModel.settings.value
        if (settings.autoPictureInPicture && settings.floatingWindowMode.usesAndroidPip() &&
            viewModel.playback.value.isVideo && viewModel.playback.value.isPlaying) {
            enterNativePip()
        } else {
            finishTo("DETACHED")
        }
    }

    override fun onDestroy() {
        handoffCompletionJob?.cancel()
        // Any terminal destruction must release fullscreen suppression. Android/OEM
        // recreation is the only case where ownership should intentionally survive.
        if (!isChangingConfigurations) dispatchReturn()
        super.onDestroy()
        presentationLease.close()
    }

    private fun enforceImmersiveSystemBars() {
        enforceImmersiveWindow(window)
    }

    private fun enterNativePip() {
        if (isInPictureInPictureMode || pipTransitionRequested || !viewModel.playback.value.isVideo) return
        pipTransitionRequested = true
        returnDestination = "DETACHED"
        val ratio = viewModel.playback.value.videoAspectRatio.coerceIn(.5f, 2f)
        val accepted = runCatching {
            enterPictureInPictureMode(
                PictureInPictureParams.Builder()
                    .setAspectRatio(Rational((ratio * 1_000).toInt(), 1_000))
                    .build()
            )
        }.getOrDefault(false)
        if (!accepted) {
            pipTransitionRequested = false
            finishTo("DETACHED")
        }
    }

    /** Clear the service's fullscreen suppression before Android tears this Activity down. */
    private fun finishTo(destination: String) {
        returnDestination = destination
        dispatchReturn()
        finish()
    }

    private fun completeFullscreenHandoff() {
        handoffCompletionJob?.cancel()
        handoffCompletionJob = lifecycleScope.launch {
            // Normal entry commits immediately on the destination's first frame.
            // A failed/blocked surface returns safely instead of covering the Activity
            // forever or revealing an unrendered destination on a fixed timer.
            val rendered = withTimeoutOrNull(8_000L) {
                VideoSurfaceOwner.fullscreenFrameReady.first { it }
            } == true
            if (!returnDispatched) {
                if (rendered) VideoSurfaceOwner.finishHandoff("NOW_PLAYING")
                else finishTo(returnDestination)
            }
        }
    }

    private fun dispatchReturn() {
        if (returnDispatched) return
        returnDispatched = true
        handoffCompletionJob?.cancel()
        VideoSurfaceOwner.beginHandoff("MINI_WINDOW")
        VideoSurfaceOwner.setFullscreenActivityVisible(false)
        // Native PiP / background-only exit must never resurrect a detached overlay.
        if (returnDestination == "DETACHED" &&
            viewModel.settings.value.floatingWindowMode != FloatingWindowMode.MINI_WINDOW) {
            stopService(Intent(this, MiniWindowOverlayService::class.java))
            VideoSurfaceOwner.finishHandoff("MINI_WINDOW")
            return
        }
        val delivered = runCatching {
            startService(Intent(this, MiniWindowOverlayService::class.java).apply {
                action = MiniWindowOverlayService.ACTION_FULLSCREEN_RETURN
                putExtra(MiniWindowOverlayService.EXTRA_FULLSCREEN_DESTINATION, returnDestination)
            })
        }.isSuccess
        if (!delivered) {
            // Allow onDestroy() to retry instead of permanently suppressing the player.
            returnDispatched = false
            VideoSurfaceOwner.finishHandoff("MINI_WINDOW")
        }
    }
    companion object {
        const val EXTRA_START_PIP = "com.local.listentomusic.player.START_PIP"
    }

}
