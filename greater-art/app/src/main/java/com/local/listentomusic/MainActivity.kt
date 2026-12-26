package com.local.listentomusic

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Rational
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.OneShotPreDrawListener
import androidx.core.net.toUri
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.listentomusic.ui.GreaterArtApp
import com.local.listentomusic.ui.uiText
import com.local.listentomusic.ui.theme.GreaterArtTheme
import com.local.listentomusic.data.FloatingWindowMode
import com.local.listentomusic.playback.MiniWindowOverlayService
import com.local.listentomusic.playback.FullscreenVideoActivity
import com.local.listentomusic.playback.PlayerWindowVisibility
import com.local.listentomusic.data.usesAndroidPip
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val backgroundPlayer = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_BACKGROUND_PLAYER) moveTaskToBack(true)
        }
    }
    private val viewModel: MainViewModel by viewModels()
    private var isPictureInPicture by mutableStateOf(false)
    private var openPlayerRequest by mutableIntStateOf(0)
    private var playerScreenVisible = false
    private var libraryScreenVisible = true
    private var videoSourceRect = Rect()
    private var returnScan: kotlinx.coroutines.Job? = null
    private var miniWindowReturnJob: kotlinx.coroutines.Job? = null
    private var returningFromMiniWindow = false
    private var imeInsetsRoot: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ContextCompat.registerReceiver(this, backgroundPlayer, android.content.IntentFilter(ACTION_BACKGROUND_PLAYER),
            ContextCompat.RECEIVER_NOT_EXPORTED)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (imeInsetsRoot?.let(ViewCompat::getRootWindowInsets)
                        ?.isVisible(WindowInsetsCompat.Type.ime()) == true) {
                    // On older Android versions this callback can receive Back
                    // before the IME. Dismiss input instead of minimizing playback.
                    WindowCompat.getInsetsController(window, window.decorView)
                        .hide(WindowInsetsCompat.Type.ime())
                    return
                }
                if (viewModel.playback.value.hasMedia) {
                    when (viewModel.settings.value.floatingWindowMode) {
                        FloatingWindowMode.MINI_WINDOW ->
                            if (startMiniWindowIfAllowed(backgroundWhenReady = true)) return
                        FloatingWindowMode.FOLLOW_VIDEO, FloatingWindowMode.COMPACT ->
                            if (startNativePipIfAvailable()) return
                        FloatingWindowMode.NONE -> Unit
                    }
                    // No window or audio-only PiP: keep the MediaSession playing.
                    moveTaskToBack(true)
                    return
                }
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
                isEnabled = true
            }
        })
        openPlayerRequest = savedInstanceState?.getInt(STATE_OPEN_PLAYER_REQUEST) ?: 0
        WindowCompat.setDecorFitsSystemWindows(window, false)
        // Keep the display awake only while this Activity is visible. Android still
        // honors the physical power/lock key, and no wake lock survives the Activity.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        handleOpenPlayerIntent(intent)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(viewModel.playback, viewModel.settings) { playback, settings ->
                        listOf(
                            playback.isVideo,
                            playback.isPlaying,
                            (playback.videoAspectRatio * 100).roundToInt(),
                            settings.floatingWindowMode,
                        )
                    }
                    .distinctUntilChanged()
                    .collect { updatePictureInPictureParams() }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.playback.map { it.hasMedia }.distinctUntilChanged().collect { hasMedia ->
                    if (hasMedia && !com.local.listentomusic.ui.components.VideoSurfaceOwner.expandedOverlayActive &&
                        (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this@MainActivity))) {
                        ContextCompat.startForegroundService(this@MainActivity,
                            Intent(this@MainActivity, MiniWindowOverlayService::class.java)
                                .setAction(MiniWindowOverlayService.ACTION_DOCK))
                    } else if (!hasMedia) {
                        stopService(Intent(this@MainActivity, MiniWindowOverlayService::class.java))
                    }
                }
            }
        }
        setContent {
            PermissionAwareApp(
                viewModel = viewModel,
                openPlayerRequest = openPlayerRequest,
                onOpenPlayerRequestConsumed = { request ->
                    if (openPlayerRequest == request) openPlayerRequest = 0
                },
                isPictureInPicture = isPictureInPicture,
                onPlayerScreenChanged = {
                    playerScreenVisible = it
                    if (it && returningFromMiniWindow) completeMiniWindowReturn()
                    updatePictureInPictureParams()
                },
                onVideoBoundsChanged = {
                    if (videoSourceRect != it) {
                        videoSourceRect = Rect(it)
                        updatePictureInPictureParams()
                    }
                },
                onLibraryScreenChanged = {
                    libraryScreenVisible = it
                    com.local.listentomusic.playback.PlayerWindowVisibility.library(
                        it && lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
                },
                onEnterPictureInPicture = ::enterVideoPictureInPicture,
            )
        }
        val root = findViewById<View>(android.R.id.content)
        imeInsetsRoot = root
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                PlayerWindowVisibility.ime(insets.isVisible(WindowInsetsCompat.Type.ime()))
            }
            // Compose still needs the original insets for its IME layout.
            insets
        }
        ViewCompat.setWindowInsetsAnimationCallback(root, object : WindowInsetsAnimationCompat.Callback(
            WindowInsetsAnimationCompat.Callback.DISPATCH_MODE_CONTINUE_ON_SUBTREE,
        ) {
            override fun onPrepare(animation: WindowInsetsAnimationCompat) {
                if ((animation.typeMask and WindowInsetsCompat.Type.ime()) != 0 &&
                    lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    PlayerWindowVisibility.imeAnimationPrepared(animation)
                    // onStart occurs before drawing the new layout. Check after that
                    // traversal, because Android 11 omits onEnd for pre-start cancellation.
                    OneShotPreDrawListener.add(root) {
                        root.post {
                            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) syncImeVisibility()
                            PlayerWindowVisibility.discardPreparedImeAnimation(animation)
                        }
                    }
                }
            }

            override fun onStart(animation: WindowInsetsAnimationCompat,
                bounds: WindowInsetsAnimationCompat.BoundsCompat): WindowInsetsAnimationCompat.BoundsCompat {
                if ((animation.typeMask and WindowInsetsCompat.Type.ime()) != 0 &&
                    lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    PlayerWindowVisibility.imeAnimationStarted(animation)
                }
                return bounds
            }

            override fun onProgress(insets: WindowInsetsCompat,
                runningAnimations: MutableList<WindowInsetsAnimationCompat>): WindowInsetsCompat = insets

            override fun onEnd(animation: WindowInsetsAnimationCompat) {
                if ((animation.typeMask and WindowInsetsCompat.Type.ime()) != 0) {
                    if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) syncImeVisibility()
                    PlayerWindowVisibility.imeAnimationFinished(animation)
                }
            }
        })
        syncImeVisibility()
    }

    private fun syncImeVisibility() {
        val root = imeInsetsRoot ?: return
        ViewCompat.getRootWindowInsets(root)?.let {
            PlayerWindowVisibility.ime(it.isVisible(WindowInsetsCompat.Type.ime()))
        }
        ViewCompat.requestApplyInsets(root)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) syncImeVisibility()
        com.local.listentomusic.playback.PlayerWindowVisibility.windowFocus(hasFocus)
    }

    override fun onResume() {
        super.onResume()
        com.local.listentomusic.ui.components.VideoSurfaceOwner.setActivityForeground(true)
        // A Mini Window tap is a direct continuation of Now Playing. During that
        // handoff, keep the working overlay alive until the Now Playing surface is
        // registered instead of destroying it on Activity resume.
        if (returningFromMiniWindow && playerScreenVisible) {
            // If a transient pause interrupted the handoff, resume waiting for the
            // NOW_PLAYING surface instead of leaving the overlay stuck indefinitely.
            completeMiniWindowReturn()
        }
        viewModel.refreshPlaybackSession()
        if (viewModel.playback.value.hasMedia &&
            !com.local.listentomusic.ui.components.VideoSurfaceOwner.expandedOverlayActive &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this))) {
            ContextCompat.startForegroundService(this, Intent(this, MiniWindowOverlayService::class.java)
                .setAction(MiniWindowOverlayService.ACTION_DOCK))
        }
        // Reconcile files changed while the observer was stopped, after the return transition.
        returnScan?.cancel()
        returnScan = lifecycleScope.launch {
            if (viewModel.library.value.status == LibraryStatus.READY) kotlinx.coroutines.delay(1800)
            if (viewModel.library.value.status != LibraryStatus.SCANNING) viewModel.rescan()
        }
    }

    override fun onPause() {
        returnScan?.cancel()
        miniWindowReturnJob?.cancel()
        com.local.listentomusic.ui.components.VideoSurfaceOwner.setActivityForeground(false)
        super.onPause()
    }

    override fun onStart() {
        super.onStart()
        syncImeVisibility()
        com.local.listentomusic.playback.PlayerWindowVisibility.app(true)
        com.local.listentomusic.playback.PlayerWindowVisibility.library(libraryScreenVisible)
    }

    override fun onStop() {
        com.local.listentomusic.playback.PlayerWindowVisibility.library(false)
        com.local.listentomusic.playback.PlayerWindowVisibility.app(false)
        PlayerWindowVisibility.resetIme()
        super.onStop()
        // Background-only mode has no overlay-service notification/window.
        // Keep the independent MediaSession/PlaybackService running.
        if (viewModel.settings.value.floatingWindowMode != FloatingWindowMode.MINI_WINDOW &&
            !com.local.listentomusic.ui.components.VideoSurfaceOwner.expandedOverlayActive &&
            !com.local.listentomusic.ui.components.VideoSurfaceOwner.fullscreenActivityActive) {
            stopService(Intent(this, MiniWindowOverlayService::class.java))
        }
    }

    override fun onDestroy() {
        imeInsetsRoot?.let {
            ViewCompat.setWindowInsetsAnimationCallback(it, null)
            ViewCompat.setOnApplyWindowInsetsListener(it, null)
        }
        imeInsetsRoot = null
        runCatching { unregisterReceiver(backgroundPlayer) }
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenPlayerIntent(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // A fullscreen launch is an in-app surface handoff, not Home. Sending
        // ACTION_DETACH here would hide the outgoing picture before it is ready.
        if (com.local.listentomusic.ui.components.VideoSurfaceOwner.fullscreenActivityActive) return
        val playback = viewModel.playback.value
        val settings = viewModel.settings.value
        val mode = settings.floatingWindowMode
        if (com.local.listentomusic.ui.components.VideoSurfaceOwner.expandedOverlayActive) {
            if (!MiniWindowOverlayService.shareInProgress) {
                startService(Intent(this, MiniWindowOverlayService::class.java).setAction(
                    if (settings.autoPictureInPicture && mode.usesAndroidPip() &&
                        playback.isVideo && playback.isPlaying) MiniWindowOverlayService.ACTION_ENTER_NATIVE_PIP
                    else MiniWindowOverlayService.ACTION_DETACH
                ))
            }
            return
        }
        if (!settings.autoPictureInPicture || !playback.hasMedia) return
        if (mode.usesAndroidPip() && playback.isVideo && playback.isPlaying &&
            !isInPictureInPictureMode) {
            startNativePipIfAvailable()
        }
        // MINI_WINDOW follows Library visibility; NONE has no background overlay.
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isPictureInPicture = isInPictureInPictureMode
        // PiP is a small floating player: let Android's normal screen timeout apply.
        // The full-size app keeps the display awake even when playback is paused.
        if (isInPictureInPictureMode) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun updatePictureInPictureParams() {
        val playback = viewModel.playback.value
        // Native PiP is hosted by FullscreenVideoActivity, never the Library Activity.
        val autoEnter = false
        setPictureInPictureParams(buildPictureInPictureParams(autoEnter))
    }

    private fun enterVideoPictureInPicture() {
        if (!viewModel.playback.value.hasMedia) return
        when (viewModel.settings.value.floatingWindowMode) {
            FloatingWindowMode.MINI_WINDOW -> startMiniWindowIfAllowed(
                openSettingsWhenMissing = true, backgroundWhenReady = true)
            FloatingWindowMode.FOLLOW_VIDEO, FloatingWindowMode.COMPACT ->
                if (!startNativePipIfAvailable()) moveTaskToBack(true)
            FloatingWindowMode.NONE -> moveTaskToBack(true)
        }
    }

    /** Real Android PiP needs a player Activity, not the Library or a system overlay. */
    private fun startNativePipIfAvailable(): Boolean {
        if (!viewModel.playback.value.isVideo) return false
        val owner = com.local.listentomusic.ui.components.VideoSurfaceOwner
        if (owner.fullscreenActivityActive) return true
        owner.beginHandoff("NOW_PLAYING")
        owner.setFullscreenActivityVisible(true)
        return runCatching {
            startActivity(Intent(this, FullscreenVideoActivity::class.java).apply {
                putExtra(FullscreenVideoActivity.EXTRA_START_PIP, true)
                addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            })
            true
        }.getOrElse {
            owner.setFullscreenActivityVisible(false)
            owner.finishHandoff("MINI_WINDOW")
            false
        }
    }

    private fun startMiniWindowIfAllowed(
        openSettingsWhenMissing: Boolean = false,
        backgroundWhenReady: Boolean = false,
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            if (openSettingsWhenMissing) {
                runCatching {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            "package:$packageName".toUri(),
                        ),
                    )
                }
            }
            return false
        }
        return runCatching {
            ContextCompat.startForegroundService(this, Intent(this, MiniWindowOverlayService::class.java)
                .setAction(MiniWindowOverlayService.ACTION_DETACH))
            if (backgroundWhenReady) moveTaskToBack(true)
            true
        }.getOrElse {
            com.local.listentomusic.ui.components.VideoSurfaceOwner.finishHandoff("MINI_WINDOW")
            false
        }
    }

    private fun handleOpenPlayerIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            val type = intent.type
            intent.setDataAndType(null, null)
            intent.action = null
            viewModel.openSharedMedia(uri, type)
            // Without overlay access the normal in-app dock remains usable; do not
            // send a person opening a single file to an Android permission screen.
            if (Settings.canDrawOverlays(this)) openPlayerRequest++
            return
        }
        if (intent?.getBooleanExtra(MiniWindowOverlayService.EXTRA_OPEN_PLAYER, false) != true) return
        intent.removeExtra(MiniWindowOverlayService.EXTRA_OPEN_PLAYER)
        returningFromMiniWindow = true
        // Declare NOW_PLAYING as the foreground destination before onResume() changes
        // the Activity foreground state. This prevents a transient LIBRARY_MINI owner.
        com.local.listentomusic.ui.components.VideoSurfaceOwner.setPresentation(
            nowPlayingVisible = true,
            pictureInPicture = false,
        )
        com.local.listentomusic.ui.components.VideoSurfaceOwner.beginHandoff("NOW_PLAYING")
        openPlayerRequest++
        playerScreenVisible = true
    }

    private fun completeMiniWindowReturn() {
        miniWindowReturnJob?.cancel()
        if (!viewModel.playback.value.isVideo) {
            com.local.listentomusic.ui.components.VideoSurfaceOwner.finishHandoff("NOW_PLAYING")
            returningFromMiniWindow = false
            return
        }
        miniWindowReturnJob = lifecycleScope.launch {
            // Event-driven handoff: stop the overlay once NOW_PLAYING owns the active
            // video surface. The timeout is cleanup-only so an OEM/view failure cannot
            // leave a system overlay stuck above the foreground app.
            withTimeoutOrNull(1_500L) {
                com.local.listentomusic.ui.components.VideoSurfaceOwner.state
                    .first { it.owner == "NOW_PLAYING" && it.firstFrame }
            }
            com.local.listentomusic.ui.components.VideoSurfaceOwner.finishHandoff("NOW_PLAYING")
            returningFromMiniWindow = false
        }
    }

    private fun buildPictureInPictureParams(autoEnter: Boolean): PictureInPictureParams {
        val ratio = when (viewModel.settings.value.floatingWindowMode) {
            FloatingWindowMode.COMPACT -> 16f / 9f
            FloatingWindowMode.FOLLOW_VIDEO ->
                viewModel.playback.value.videoAspectRatio.coerceIn(0.5f, 2.0f)
            FloatingWindowMode.MINI_WINDOW, FloatingWindowMode.NONE -> 16f / 9f
        }
        return PictureInPictureParams.Builder()
            .setAspectRatio(Rational((ratio * 1_000).toInt(), 1_000))
            .apply {
                if (!videoSourceRect.isEmpty) setSourceRectHint(videoSourceRect)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setAutoEnterEnabled(autoEnter)
                    setSeamlessResizeEnabled(true)
                }
            }
            .build()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(STATE_OPEN_PLAYER_REQUEST, openPlayerRequest)
        super.onSaveInstanceState(outState)
    }

    companion object {
        const val ACTION_BACKGROUND_PLAYER = "com.local.listentomusic.BACKGROUND_PLAYER_TASK"
        private const val STATE_OPEN_PLAYER_REQUEST = "open_player_request"
    }
}

@Composable
private fun PermissionAwareApp(
    viewModel: MainViewModel,
    openPlayerRequest: Int,
    onOpenPlayerRequestConsumed: (Int) -> Unit,
    isPictureInPicture: Boolean,
    onPlayerScreenChanged: (Boolean) -> Unit,
    onVideoBoundsChanged: (Rect) -> Unit,
    onLibraryScreenChanged: (Boolean) -> Unit,
    onEnterPictureInPicture: () -> Unit,
) {
    val context = LocalContext.current
    // GreaterArtApp requests overlay access only when a floating player is opened.
    val legacyPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { viewModel.rescan() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Playback still works if notification permission is declined. */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    GreaterArtApp(
        viewModel = viewModel,
        openPlayerRequest = openPlayerRequest,
        onOpenPlayerRequestConsumed = onOpenPlayerRequestConsumed,
        isPictureInPicture = isPictureInPicture,
        onPlayerScreenChanged = onPlayerScreenChanged,
        onVideoBoundsChanged = onVideoBoundsChanged,
        onLibraryScreenChanged = onLibraryScreenChanged,
        onEnterPictureInPicture = onEnterPictureInPicture,
        onGrantStorageAccess = grant@{
            if (BuildConfig.FOLDER_ONLY) return@grant
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val appSpecific = Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    "package:${context.packageName}".toUri(),
                )
                runCatching { context.startActivity(appSpecific) }.onFailure {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                }
            } else {
                legacyPermissionLauncher.launch(
                    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    ) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                )
            }
        },
    )
}
