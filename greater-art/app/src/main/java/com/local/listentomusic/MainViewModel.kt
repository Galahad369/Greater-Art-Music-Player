package com.local.listentomusic

import android.app.Application
import android.content.ComponentName
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.local.listentomusic.data.AppPreferences
import com.local.listentomusic.data.DocumentChange
import com.local.listentomusic.data.MediaScanner
import com.local.listentomusic.data.ScanResult
import com.local.listentomusic.data.ThumbnailRepository
import com.local.listentomusic.data.WaveformRepository
import com.local.listentomusic.data.PlaybackDevicePower
import com.local.listentomusic.data.playbackDevicePower
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.data.LibraryRowSize
import com.local.listentomusic.data.ThemeMode
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.AppBackgroundMode
import com.local.listentomusic.data.BackgroundScaleMode
import com.local.listentomusic.data.FloatingWindowMode
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.LocalLyrics
import com.local.listentomusic.model.SortMode
import com.local.listentomusic.model.loadLocalLyrics
import com.local.listentomusic.playback.PlaybackService
import com.local.listentomusic.playback.PlaybackConnection
import com.local.listentomusic.playback.progressClockNeeded
import com.local.listentomusic.playback.runPlaybackTicks
import com.local.listentomusic.playback.waveformWarmupAllowed
import com.local.listentomusic.playback.QueueStartOrder
import com.local.listentomusic.playback.StackQueue
import com.local.listentomusic.playback.StackQueueNavigation
import com.local.listentomusic.playback.StackSession
import com.local.listentomusic.playback.isActiveListSelection
import com.local.listentomusic.playback.playListSelection
import com.local.listentomusic.playback.playbackRequested
import com.local.listentomusic.playback.togglePlayback
import kotlinx.coroutines.Job
import com.local.listentomusic.data.openMedia
import com.local.listentomusic.data.deleteDocumentIdentity
import com.local.listentomusic.data.exactDeleteLeaf
import com.local.listentomusic.data.migrateLegacyMediaKey
import com.local.listentomusic.data.toSavedTrack
import com.local.listentomusic.data.storageVolumeRoots
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

internal enum class CycleMode { OFF, ONE, ALL, RANDOM }

internal fun resolveCycleMode(repeatMode: Int, random: Boolean): CycleMode = when {
    random -> CycleMode.RANDOM
    repeatMode == Player.REPEAT_MODE_ONE -> CycleMode.ONE
    repeatMode == Player.REPEAT_MODE_ALL -> CycleMode.ALL
    else -> CycleMode.OFF
}

internal fun videoDisplayAspectRatio(
    width: Int, height: Int, pixelWidthHeightRatio: Float,
): Float {
    if (width <= 0 || height <= 0 || !pixelWidthHeightRatio.isFinite() ||
        pixelWidthHeightRatio <= 0f) return 16f / 9f
    val result = width.toDouble() * pixelWidthHeightRatio.toDouble() / height
    return if (result.isFinite() && result > 0.0 && result <= Float.MAX_VALUE.toDouble())
        result.toFloat() else 16f / 9f
}

internal fun nextCycleMode(current: CycleMode): CycleMode = when (current) {
    CycleMode.OFF -> CycleMode.ONE
    CycleMode.ONE -> CycleMode.ALL
    CycleMode.ALL -> CycleMode.RANDOM
    CycleMode.RANDOM -> CycleMode.OFF
}

internal fun stackPlaylistName(name: String, keyword: String, trackCount: Int): String {
    val explicit = name.trim().take(60)
    if (explicit.isNotBlank()) return explicit
    val cleanKeyword = keyword.trim().take(80)
    if (cleanKeyword.isNotBlank()) return "Stack · ${cleanKeyword.take(42)}"
    return "Stack · ${trackCount.coerceAtLeast(1)} tracks"
}

// Sleep timer: minute targets. -1L = "stop at the end of the current track".
val sleepTimerOptions = listOf(5L, 10L, 15L, 30L, 60L, -1L)

data class SleepTimerState(
    val active: Boolean = false,
    val remainingMs: Long = 0L,
    val endOfTrack: Boolean = false,
)

enum class LibraryStatus { NEEDS_PERMISSION, SCANNING, READY, FOLDER_MISSING, CANNOT_READ }

data class LibraryUiState(
    val status: LibraryStatus = LibraryStatus.SCANNING,
    val files: List<MediaFile> = emptyList(),
    val sortMode: SortMode = SortMode.NAME_ASC,
    val query: String = "",
    val targetPath: String = MediaScanner.targetFolder().absolutePath,
    val scopedIssue: String? = null,
)

data class PlaybackUiState(
    val connected: Boolean = false,
    val currentPath: String? = null,
    val currentQueueIndex: Int = -1,
    val title: String = "Nothing playing",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val speed: Float = 1f,
    val repeatMode: Int = Player.REPEAT_MODE_ONE,
    val shuffleEnabled: Boolean = false,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
    val videoAspectRatio: Float = 16f / 9f,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val videoFrameRendered: Boolean = false,
    val errorMessage: String? = null,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val showSleepControl: Boolean = false,
    val showAbRepeat: Boolean = false,
    val stackCount: Int = 0,
    val mediaKind: MediaKind? = null,
    val playRequested: Boolean = isPlaying,
) {
    val hasMedia: Boolean get() = currentPath != null
    val isVideo: Boolean
        get() = hasMedia && (mediaKind?.let { it == MediaKind.VIDEO }
            ?: (videoWidth > 0 || currentPath?.substringAfterLast('.', "")?.lowercase(Locale.ROOT) in VIDEO_EXTENSIONS))

    private companion object {
        val VIDEO_EXTENSIONS = setOf("mp4", "mov", "m4v", "mkv", "webm", "3gp", "ts", "mpeg", "mpg", "flv", "avi")
    }
}

class MainViewModel internal constructor(
    application: Application,
    private val presentationOnly: Boolean,
) : AndroidViewModel(application) {
    constructor(application: Application) : this(application, presentationOnly = false)
    private val preferences = AppPreferences(application)
    private val thumbnailRepository = com.local.listentomusic.data.MediaCaches.thumbnails(application)
    private val waveformRepository = com.local.listentomusic.data.MediaCaches.waveforms(application)
    val thumbnailStats = thumbnailRepository.stats
    val waveformDiagnostics = waveformRepository.diagnostics
    private var userPreferences = UserPreferences()
    private var preferencesLoaded = false
    private var scannedFiles: List<MediaFile> = emptyList()
    private var orderedFiles: List<MediaFile> = emptyList()
    private val metadataIndex = com.local.listentomusic.data.MetadataIndex(application)
    private var metadataJob: Job? = null
    private var sortingJob: Job? = null
    private var syncQueueAfterSort = false
    private var undoAction: (suspend () -> Unit)? = null
    private var undoJob: Job? = null
    val undoMessage = MutableStateFlow<String?>(null)
    val indexStatus = MutableStateFlow("Basic filenames")
    private var scopedPreviewJob: Job? = null
    val scopedPreviewStatus = MutableStateFlow("No scoped-folder preview has run.")
    val scopedDiscoveredMedia = MutableStateFlow<List<MediaFile>>(emptyList())
    private val libraryObserver = com.local.listentomusic.data.LibraryObserver(application) { rescan() }
    fun startLibraryObservation() { libraryObserver.start() }
    fun stopLibraryObservation() { libraryObserver.stop() }

    private val _library = MutableStateFlow(LibraryUiState())
    val library: StateFlow<LibraryUiState> = _library.asStateFlow()
    private val _stackFiles = MutableStateFlow<List<MediaFile>>(emptyList())
    val stackFiles: StateFlow<List<MediaFile>> = _stackFiles.asStateFlow()

    private val _queue = MutableStateFlow<List<MediaFile>>(emptyList())
    val queue: StateFlow<List<MediaFile>> = _queue.asStateFlow()

    private val graphRepository = com.local.listentomusic.data.GraphRepository(application)
    val graph = MutableStateFlow<com.local.listentomusic.graph.LibraryGraph?>(null)
    val graphLoading = MutableStateFlow(false)
    val graphError = MutableStateFlow<String?>(null)
    private var graphRequested = false
    private var graphJob: Job? = null
    private var graphGeneration = 0

    fun requestGraph() {
        graphRequested = true
        graphJob?.cancel()
        val generation = ++graphGeneration
        // Physical files only, independent of playlists, search and display-title overrides.
        val files = scannedFiles
        graphJob = viewModelScope.launch {
            graphLoading.value = true
            graphError.value = null
            try {
                val input = withContext(Dispatchers.Default) { files.distinctBy { it.sourcePath }.map {
                    com.local.listentomusic.graph.GraphInput(it.path, it.name)
                } }
                graph.value = graphRepository.load(input)
            }
            catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { graphError.value = "Could not prepare the graph. Your library and playback are unchanged." }
            finally { if (generation == graphGeneration) graphLoading.value = false }
        }
    }

    fun playGraphNode(path: String) {
        val file = scannedFiles.firstOrNull { it.path == path } ?: scannedFiles.firstOrNull { it.sourcePath == path }
            ?.copy(path = path, name = File(path).name, clipStartMs = 0, clipEndMs = null)
        file?.let(::play)
    }

    private val _playback = MutableStateFlow(PlaybackUiState())
    val playback: StateFlow<PlaybackUiState> = _playback.asStateFlow()
    private val devicePower = playbackDevicePower(application)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), PlaybackDevicePower())
    private val progressReaders = MutableStateFlow(0)
    // Only timelines (and the live inspector) request a clock. The Library shell,
    // window routing and playback history still receive every Media3/Stack event.
    val displayedPlayback = playback.onStart {
        progressReaders.update { it + 1 }
        _controller.value?.let(::publishPlayback)
    }.onCompletion { progressReaders.update { it - 1 } }

    // The playback service owns timer lifetime and monotonic clock; Activity
    // teardown must not silently abandon a pending sleep timer.
    val sleepTimer: StateFlow<SleepTimerState> = com.local.listentomusic.playback.PlaybackSleepTimer.state

    private val _controller = MutableStateFlow<MediaController?>(null)
    val controller: StateFlow<MediaController?> = _controller.asStateFlow()

    private val _settings = MutableStateFlow(UserPreferences())
    val settings: StateFlow<UserPreferences> = _settings.asStateFlow()
    private val _playHistory = MutableStateFlow<List<PlayHistoryEntry>>(emptyList())
    val playHistory: StateFlow<List<PlayHistoryEntry>> = _playHistory.asStateFlow()

    private var controllerLease: com.local.listentomusic.playback.SharedPlaybackResource.Lease<ListenableFuture<MediaController>>? = null
    private var tickerJob: Job? = null
    private var scanJob: Job? = null
    private var rescanQueued = false
        private var durationProbeJob: Job? = null
        private var waveformWarmupJob: Job? = null
    private var durationProbePath: String? = null
    private val probedDurations = mutableMapOf<String, Long>()
    private data class PendingPlay(val file: MediaFile, val keepActive: Boolean, val revision: Long, val singleFile: Boolean,
        val selectedQueue: List<MediaFile>?, val startMs: Long?)
    private var pendingPlay: PendingPlay? = null
    private var normalQueueRequest: Job? = null
    private var expandRestoredQueue = false
    private var lastPlaybackError: String? = null
        private var videoFrameRendered = false

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publishPlayback(player)
            if (events.contains(Player.EVENT_TIMELINE_CHANGED) || events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)) syncPlaybackQueue()
            if (!presentationOnly && player.isPlaying && (events.contains(Player.EVENT_IS_PLAYING_CHANGED) ||
                    events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION))) {
                player.currentMediaItem?.mediaId?.takeIf(String::isNotBlank)?.let { path ->
                    viewModelScope.launch { preferences.recordPlayed(path) }
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val (english, chinese) = when (error.errorCode) {
                PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                    "File not found. Rescan the Library." to "找不到檔案。請重新掃描媒體庫。"
                PlaybackException.ERROR_CODE_IO_NO_PERMISSION ->
                    "File access was lost. Choose its folder again." to "檔案存取權限已失效。請重新選擇資料夾。"
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED ->
                    "Could not read this file. Check that it is available." to "無法讀取此檔案。請確認檔案可用。"
                else -> "This file could not be decoded on this device." to "此裝置無法解碼此檔案。"
            }
            lastPlaybackError = com.local.listentomusic.ui.uiText(userPreferences.appLanguage, english, chinese)
            publishPlayback(_controller.value ?: return)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) lastPlaybackError = null
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT) videoFrameRendered = false
                    // PlaybackService handles the timer across Activity lifecycles,
                    // including Repeat One and end-of-queue transitions.
                }

        override fun onRenderedFirstFrame() {
            val diagnostics = com.local.listentomusic.playback.PlaybackDiagnostics
            if (diagnostics.requestedAtMs > 0 && diagnostics.firstFrameDelayMs == null) diagnostics.firstFrameDelayMs = android.os.SystemClock.elapsedRealtime() - diagnostics.requestedAtMs
            videoFrameRendered = true
            _controller.value?.let(::publishPlayback)
        }
    }

    init {
        viewModelScope.launch {
            var previousQueue: StackQueue? = null
            com.local.listentomusic.playback.StackPlayback.state.collect {
                val current = StackQueueNavigation.active
                if (previousQueue !== current) {
                    previousQueue = current
                    syncPlaybackQueue()
                }
                _controller.value?.let(::publishPlayback)
            }
        }
        if (!presentationOnly) viewModelScope.launch { preferences.playHistory.collect { _playHistory.value = it } }
        viewModelScope.launch {
            preferences.values.collect {
                val firstPreferences = !preferencesLoaded
                preferencesLoaded = true
                if (firstPreferences && !presentationOnly && it.hasPendingDocumentRelease) retryDocumentReleases()
                val searchChanged = userPreferences.extendedSearch != it.extendedSearch
                val storageChanged = _settings.value.scopedMediaTreeUri != it.scopedMediaTreeUri ||
                    _settings.value.excludedFolders != it.excludedFolders
                val libraryChanged = userPreferences.sortMode != it.sortMode || userPreferences.customOrder != it.customOrder ||
                    userPreferences.playlists != it.playlists || userPreferences.activePlaylistId != it.activePlaylistId ||
                    userPreferences.localOverrides != it.localOverrides ||
                    userPreferences.favouritePaths != it.favouritePaths || searchChanged
                userPreferences = it
                _settings.value = it
                if (storageChanged) invalidateScopedPreview(it.scopedMediaTreeUri)
                if (!it.showAbRepeat) com.local.listentomusic.playback.PracticeLoop.clear()
                _controller.value?.let(::publishPlayback)
                if (!presentationOnly) {
                    if (libraryChanged) applySortingAndFilter()
                    if (searchChanged) refreshMetadata()
                    if (firstPreferences || storageChanged) { scanJob?.cancel(); scanJob = null; rescan() }
                }
            }
        }
        viewModelScope.launch {
            PlaybackConnection.disconnected.collect { disconnected ->
                if (_controller.value === disconnected) clearDisconnectedController()
            }
        }
        connectController()
        // Also runs on service reconnection, not only on a new media-item event.
        if (!presentationOnly) waveformWarmupJob = viewModelScope.launch {
            val warmupAllowed = combine(devicePower.map { it.charging }.distinctUntilChanged(),
                com.local.listentomusic.playback.PlayerWindowVisibility.expandedShowing,
                com.local.listentomusic.playback.StackPlayback.state.map { it.active }.distinctUntilChanged(),
                ::waveformWarmupAllowed).distinctUntilChanged()
            combine(
                _queue,
                _library.map { it.files }.distinctUntilChanged(),
                _playback.map { it.currentPath }.distinctUntilChanged(),
                warmupAllowed,
            ) { queue, library, path, allowed ->
                // Expanded Now Playing and Stack own the latency budget. Stack may
                // already run eight decoders, so background future-track MediaCodec
                // waveform work must not compete with active playback.
                if (!allowed) emptyList()
                else com.local.listentomusic.model.waveformWarmupPaths(queue, library, path)
            }.distinctUntilChanged()
                .collectLatest { upcoming ->
                    if (upcoming.isEmpty()) return@collectLatest
                    delay(700)
                    // One producer: future-track decoding cannot jump ahead of the current track.
                    upcoming.forEach {
                        loadWaveformData(it)
                        delay(300)
                    }
                }
        }
    }

    fun rescan() {
        if (!preferencesLoaded) return
        if (!hasStorageAccess() && userPreferences.scopedMediaTreeUri == null) {
            scanJob?.cancel()
            scanJob = null
            rescanQueued = false
            scannedFiles = emptyList()
            applySortingAndFilter()
            if (graphRequested) requestGraph()
            _stackFiles.value = emptyList()
            _library.value = _library.value.copy(status = LibraryStatus.NEEDS_PERMISSION, scopedIssue = null)
            return
        }
        if (scanJob?.isActive == true) {
            rescanQueued = true
            return
        }
        scanJob = viewModelScope.launch {
            try {
            if (_library.value.files.isEmpty()) _library.value = _library.value.copy(status = LibraryStatus.SCANNING)
            val tree = userPreferences.scopedMediaTreeUri
            val discovered = tree?.let { scanSelectedFolder(it, userPreferences.excludedFolders.toSet()) }
            if (discovered != null) {
                scopedPreviewStatus.value = com.local.listentomusic.ui.scopedResultText(
                    userPreferences.appLanguage, discovered.records.size, discovered.inspected) +
                    discovered.issues.joinToString(" ", prefix = " ") {
                        com.local.listentomusic.ui.scopedProblemText(userPreferences.appLanguage, it.problem)
                    }
            }
            val issues = discovered?.issues.orEmpty().map { it.problem }.distinct()
            val unavailable = issues.any { it != com.local.listentomusic.data.DiscoveryProblem.LIMIT_REACHED } &&
                discovered?.records.isNullOrEmpty()
            if (unavailable) {
                scopedPreviewJob?.cancel()
                scopedDiscoveredMedia.value = emptyList()
            }
            val scopedIssue = issues.takeIf { it.isNotEmpty() }?.joinToString(" ") {
                com.local.listentomusic.ui.scopedProblemText(userPreferences.appLanguage, it)
            }
            val scan = if (discovered != null) ScanResult.Success(discovered.records.map { it.media })
                else MediaScanner.scan(userPreferences.excludedFolders.toSet())
            when (val result = scan) {
                is ScanResult.Success -> {
                    val previous = scannedFiles.associateBy { it.path }
                    val incoming = result.files.associateBy { it.path }
                    probedDurations.keys.removeAll { id ->
                        val before = previous[id]; val after = incoming[id]
                        before == null || after == null || before.sourcePath != after.sourcePath ||
                            before.modifiedMs != after.modifiedMs || before.sizeBytes != after.sizeBytes
                    }
                    scannedFiles = result.files
                    if (graphRequested) requestGraph()
                    refreshMetadata()
                    applySortingAndFilter()
                    _library.value = _library.value.copy(
                        status = if (unavailable) LibraryStatus.CANNOT_READ else LibraryStatus.READY,
                        scopedIssue = scopedIssue,
                    )
                }
                is ScanResult.FolderMissing -> {
                    scannedFiles = emptyList()
                    if (graphRequested) requestGraph()
                    applySortingAndFilter()
                    _library.value = _library.value.copy(
                        status = LibraryStatus.FOLDER_MISSING,
                        targetPath = result.path,
                        scopedIssue = null,
                    )
                }
                is ScanResult.PermissionMissing -> {
                    scannedFiles = emptyList()
                    if (graphRequested) requestGraph()
                    applySortingAndFilter()
                    _library.value = _library.value.copy(
                        status = LibraryStatus.CANNOT_READ,
                        targetPath = result.path,
                        scopedIssue = null,
                    )
                }
            }
            } finally {
                if (scanJob === kotlinx.coroutines.currentCoroutineContext()[Job]) {
                    scanJob = null
                    if (rescanQueued) {
                        rescanQueued = false
                        rescan()
                    }
                }
            }
        }
    }

    fun setQuery(query: String) {
        _library.value = _library.value.copy(query = query)
        applySortingAndFilter()
    }

    fun setSortMode(mode: SortMode) {
        if (mode == userPreferences.sortMode) return
        viewModelScope.launch {
            syncQueueAfterSort = true
            if (mode == SortMode.CUSTOM && userPreferences.customOrder.isEmpty()) {
                preferences.setCustomOrder(orderedFiles.map { it.path })
            } else {
                preferences.setSortMode(mode)
            }
        }
    }

    fun moveCustomItem(fromPath: String, toPath: String) {
        if (_library.value.query.isNotBlank()) return
        val fromIndex = orderedFiles.indexOfFirst { it.path == fromPath }
        val toIndex = orderedFiles.indexOfFirst { it.path == toPath }
        if (fromIndex !in orderedFiles.indices || toIndex !in orderedFiles.indices || fromIndex == toIndex) return
        userPreferences.activePlaylistId?.let { playlistId ->
            viewModelScope.launch { preferences.movePlaylistItem(playlistId, fromPath, toPath) }
            return
        }
        if (userPreferences.sortMode != SortMode.CUSTOM) return
        val moved = orderedFiles.toMutableList().apply {
            add(toIndex, removeAt(fromIndex))
        }
        orderedFiles = moved
        _library.value = _library.value.copy(files = moved)
        synchronizeExistingQueueOrder(moved)
        viewModelScope.launch { preferences.setCustomOrder(moved.map { it.path }) }
    }

    fun playLibraryItem(file: MediaFile) = requestPlay(file, keepActive = true)

    fun playLibraryChoice(file: MediaFile, queue: List<MediaFile>?, startMs: Long?) =
        requestPlay(file, keepActive = true, selectedQueue = queue, startMs = startMs)

    fun play(file: MediaFile) = requestPlay(file, keepActive = false)

    private fun isPlayingSelection(player: Player, file: MediaFile) =
        isActiveListSelection(file.path, player.currentMediaItem?.mediaId, playbackRequested(player))

    fun openSharedMedia(uri: android.net.Uri, type: String?) {
        val revision = QueueStartOrder.advance()
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                com.local.listentomusic.data.readSingleMedia(getApplication(), uri, type)
            }
            if (!QueueStartOrder.isCurrent(revision)) return@launch
            if (file == null) showActionError("Cannot read this media file.", "無法讀取此媒體檔案。")
            else requestPlay(file, keepActive = false, singleFile = true, reservedRevision = revision)
        }
    }

    private fun requestPlay(file: MediaFile, keepActive: Boolean, singleFile: Boolean = false, reservedRevision: Long? = null,
        selectedQueue: List<MediaFile>? = null, startMs: Long? = null) {
        clearDisconnectedController()
        val player = _controller.value
        if (keepActive && player != null && isPlayingSelection(player, file)) return
        val revision = reservedRevision ?: QueueStartOrder.advance()
        if (player == null) {
            // A tap can arrive while the MediaSession connection is still starting.
            // Keep it instead of silently dropping the user's request.
            pendingPlay = PendingPlay(file, keepActive, revision, singleFile, selectedQueue, startMs)
            if (controllerLease == null) connectController()
            return
        }
        playNow(player, file, revision, singleFile, selectedQueue, startMs)
    }

    private fun playNow(player: Player, file: MediaFile, revision: Long, singleFile: Boolean,
        selectedQueue: List<MediaFile>?, startMs: Long?) {
        val queue = if (singleFile) listOf(file) else selectedQueue ?: com.local.listentomusic.model.browsingQueue(file, orderedFiles, scannedFiles)
        val index = queue.indexOfFirst { it.path == file.path }.coerceAtLeast(0)
        val resumeAt = startMs ?: if (!singleFile && userPreferences.resumePlayback && file.path == userPreferences.lastPath) {
            userPreferences.lastPositionMs
        } else 0L
        startNormalQueue(player, queue, index, resumeAt, revision, clearRecordingOnStart = startMs == 0L)
    }

    /** Every normal queue replacement exits Stack first and shares one startup path. */
    private fun startNormalQueue(player: Player, queue: List<MediaFile>, index: Int, positionMs: Long, revision: Long,
        clearRecordingOnStart: Boolean = false, leaving: StackQueue? = null) {
        val selected = queue.getOrNull(index) ?: return
        normalQueueRequest?.cancel()
        val stackRevision = com.local.listentomusic.playback.StackPlayback.transportRevision
        normalQueueRequest = viewModelScope.launch {
            val readable = withContext(Dispatchers.IO) {
                com.local.listentomusic.data.mediaReadable(getApplication<Application>(), selected)
            }
            if (!QueueStartOrder.isCurrent(revision) || _controller.value !== player || _controller.value?.isConnected != true ||
                stackRevision != com.local.listentomusic.playback.StackPlayback.transportRevision) return@launch
            if (!readable) {
                showActionError("File unavailable. Rescan or select its folder again.", "檔案無法使用。請重新掃描或選擇資料夾。")
                return@launch
            }
            if (leaving != null && leaving !== StackQueueNavigation.active) return@launch
            val items = queue.mapTo(ArrayList(queue.size)) { it.toMediaItem() }
            if (leaving != null) {
                items[leaving.index] = StackQueueNavigation.park(leaving,
                    com.local.listentomusic.playback.StackPlayback.state.value, items[leaving.index])
            } else StackQueueNavigation.forget()
            com.local.listentomusic.playback.StackPlayback.stop()
            expandRestoredQueue = false
            com.local.listentomusic.playback.PlaybackDiagnostics.requestedAtMs = android.os.SystemClock.elapsedRealtime()
            com.local.listentomusic.playback.PlaybackDiagnostics.firstFrameDelayMs = null
            lastPlaybackError = null
            player.setMediaItems(items, index, positionMs.coerceAtLeast(0L))
            player.playWhenReady = true
            player.prepare()
            if (clearRecordingOnStart) {
                try { preferences.rememberRecordingPosition(selected.path, 0L) }
                catch (e: java.io.IOException) { android.util.Log.w("GreaterArt", "Could not clear recording position", e) }
            }
        }
    }

    private fun showActionError(english: String, chinese: String) {
        android.widget.Toast.makeText(getApplication<Application>(),
            com.local.listentomusic.ui.uiText(userPreferences.appLanguage, english, chinese),
            android.widget.Toast.LENGTH_LONG).show()
    }

    fun peekThumbnail(file: MediaFile): Bitmap? = thumbnailRepository.peekMemory(file)
    suspend fun loadThumbnail(file: MediaFile): Bitmap? = thumbnailRepository.load(file)
    internal suspend fun loadCoverDialogThumbnail(file: MediaFile): Bitmap? =
        if (file.coverUri.isBlank()) loadThumbnail(file) else thumbnailRepository.previewArtwork(file.coverUri)

    fun thumbnailViewport(holder: String, visible: List<MediaFile>, adjacent: List<MediaFile>, scrolling: Boolean) =
        thumbnailRepository.setViewport(holder, visible, adjacent, scrolling)
    // The overlay can outlive its Activity with the display off. Cancel a pending
    // display decode on screen-off; the same track can request it again on wake.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    suspend fun loadWaveform(path: String): FloatArray? =
        devicePower.map { it.interactive }.distinctUntilChanged()
            .transformLatest<Boolean, FloatArray?> { interactive -> if (interactive) emit(loadWaveformData(path)) }
            .first()

    private suspend fun loadWaveformData(path: String): FloatArray? {
        val file = scannedFiles.firstOrNull { it.path == path } ?: _queue.value.firstOrNull { it.path == path }
        val source = file?.sourcePath ?: com.local.listentomusic.model.sourceMediaPath(path)
        // Stat the physical source even before scanning finishes. Never cache under 0/0.
        val identity = withContext(Dispatchers.IO) {
            if (com.local.listentomusic.model.MediaSource.parse(source) is com.local.listentomusic.model.MediaSource.ContentUri)
                (file?.sizeBytes ?: 0L) to (file?.modifiedMs ?: 0L)
            else File(source).let { it.length() to it.lastModified() }
        }
        val peaks = waveformRepository.load(source, identity.first, identity.second) ?: return null
        if (file == null || file.clipStartMs == 0L && file.clipEndMs == null) return peaks
        return withContext(Dispatchers.IO) {
            val reader = MediaMetadataRetriever()
            val duration = try { reader.openMedia(getApplication<Application>(), source); reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0 }
                catch (_: Exception) { 0L } finally { runCatching { reader.release() } }
            if (duration <= 0) null else {
                val start = (file.clipStartMs.toDouble() / duration * peaks.size).toInt().coerceIn(0, peaks.size)
                val end = ((file.clipEndMs ?: duration).toDouble() / duration * peaks.size).toInt().coerceIn(start, peaks.size)
                peaks.copyOfRange(start, end).takeIf { it.isNotEmpty() }
            }
        }
    }

    fun startStack(mix: StackSession): Boolean {
        if (mix.slots.size < 2) return false
        // Capture the complete list, not the current text filter or the Stack picker.
        val source = if (orderedFiles.any { it.path == mix.primaryPath }) orderedFiles
            else _stackFiles.value.ifEmpty { orderedFiles }
        return StackQueueNavigation.start(mix, StackQueue.create(source, mix))
    }

    fun playQueueItem(index: Int) {
        val player = _controller.value ?: return
        val group = StackQueueNavigation.active
        if (group != null) {
            if (index in group.files.indices && index != group.index)
                startNormalQueue(player, group.files, index, 0L, QueueStartOrder.advance(), leaving = group)
            return
        }
        if (index !in 0 until player.mediaItemCount) return
        playListSelection(index, player.currentMediaItemIndex, playbackRequested(player)) {
            QueueStartOrder.advance()
            player.seekToDefaultPosition(index)
            player.play()
        }
    }

    suspend fun loadCurrentArtwork(path: String?, cachedOnly: Boolean = false): Bitmap? {
        val file = scannedFiles.firstOrNull { it.path == path } ?: _queue.value.firstOrNull { it.path == path } ?: return null
        val override = userPreferences.localOverrides[file.path]
        val displayed = file.copy(coverUri = override?.coverUri.orEmpty())
        return if (cachedOnly) thumbnailRepository.loadCached(displayed) else thumbnailRepository.load(displayed)
    }

    suspend fun loadLyrics(path: String?): LocalLyrics? = withContext(Dispatchers.IO) {
        val file = scannedFiles.firstOrNull { it.path == path }
        val loaded = loadLocalLyrics(file?.sourcePath ?: path?.let { com.local.listentomusic.model.sourceMediaPath(it) })
        if (file == null || file.clipStartMs == 0L && file.clipEndMs == null) loaded else loaded?.copy(lines = loaded.lines
            .filter { it.timeMs >= file.clipStartMs && (file.clipEndMs == null || it.timeMs < file.clipEndMs) }
            .map { line -> line.copy(timeMs = line.timeMs - file.clipStartMs, words = line.words.map { it.copy(timeMs = it.timeMs - file.clipStartMs) }) })
    }

    fun togglePlayPause() {
        clearDisconnectedController()
        val player = _controller.value
        if (player == null) {
            QueueStartOrder.advance()
            connectController()
            showActionError("Connecting to playback. Try again shortly.", "正在連接播放服務。請稍後重試。")
            return
        }
        togglePlayback(player)
    }

    fun seekBy(deltaMs: Long) {
        val stack = com.local.listentomusic.playback.StackPlayback.state.value
        if (stack.active) { com.local.listentomusic.playback.StackPlayback.seek(stack.positionMs + deltaMs); return }
        _controller.value?.let { seekTo(it.currentPosition + deltaMs) }
    }

    fun seekTo(positionMs: Long) {
        if (com.local.listentomusic.playback.StackPlayback.state.value.active) {
            com.local.listentomusic.playback.StackPlayback.seek(positionMs)
            return
        }
        _controller.value?.seekTo(positionMs.coerceAtLeast(0L))
        _controller.value?.let(::publishPlayback)
    }

    fun next() {
        if (com.local.listentomusic.playback.StackPlayback.state.value.active) {
            playQueueItem(_playback.value.currentQueueIndex + 1)
            return
        }
        _controller.value?.let {
            QueueStartOrder.advance()
            it.seekToNextMediaItem()
        }
    }

    fun previous() {
        if (com.local.listentomusic.playback.StackPlayback.state.value.active) {
            playQueueItem(_playback.value.currentQueueIndex - 1)
            return
        }
        _controller.value?.let {
            QueueStartOrder.advance()
            if (it.currentPosition > 4_000) it.seekTo(0) else it.seekToPreviousMediaItem()
        }
    }

    fun setSpeed(speed: Float) {
        _controller.value?.playbackParameters = PlaybackParameters(speed)
        _controller.value?.let(::publishPlayback)
    }

    fun beginTemporaryDoubleSpeed(origin: com.local.listentomusic.playback.TemporaryPlaybackSpeed.Origin): Boolean =
        com.local.listentomusic.playback.TemporaryPlaybackSpeed.begin(origin)

    fun endTemporaryDoubleSpeed() =
        com.local.listentomusic.playback.TemporaryPlaybackSpeed.end()

    fun lockTemporaryDoubleSpeed(): Boolean =
        com.local.listentomusic.playback.TemporaryPlaybackSpeed.lock()

    fun setPlaybackCycle(mode: Int, random: Boolean) {
        if (com.local.listentomusic.playback.StackPlayback.state.value.active) return
        _controller.value?.let {
            it.shuffleModeEnabled = random
            it.repeatMode = if (random) Player.REPEAT_MODE_ALL else mode
            publishPlayback(it)
        }
    }

    fun setMiniWindowSize(value: LibraryRowSize) = updatePreference { preferences.setMiniWindowSize(value) }
    fun setLibraryRowSize(value: LibraryRowSize) = updatePreference { preferences.setLibraryRowSize(value) }
    fun setThemeMode(value: ThemeMode) = updatePreference { preferences.setThemeMode(value) }
    fun setColorTheme(value: com.local.listentomusic.data.ColorTheme) = updatePreference { preferences.setColorTheme(value) }
    fun setShowThumbnails(value: Boolean) = updatePreference { preferences.setShowThumbnails(value) }
    fun setShowFileDetails(value: Boolean) = updatePreference { preferences.setShowFileDetails(value) }
    fun setResumePlayback(value: Boolean) = updatePreference { preferences.setResumePlayback(value) }
    fun setAutoPictureInPicture(value: Boolean) = updatePreference { preferences.setAutoPictureInPicture(value) }
    fun setFloatingWindowMode(value: FloatingWindowMode) =
        updatePreference { preferences.setFloatingWindowMode(value) }
    fun cycleFloatingWindowMode() = updatePreference { preferences.cycleFloatingWindowMode() }
    fun setAppLanguage(value: AppLanguage) = updatePreference { preferences.setAppLanguage(value) }
    fun setBackgroundMode(value: AppBackgroundMode) =
            updatePreference { preferences.setBackgroundMode(value) }
    fun setAdaptiveIntensity(value: Float) = updatePreference { preferences.setAdaptiveIntensity(value) }
    fun setAdaptiveReactToVideo(value: Boolean) = updatePreference { preferences.setAdaptiveReactToVideo(value) }
    fun setAdaptiveMotion(value: com.local.listentomusic.data.AmbientMotion) =
        updatePreference { preferences.setAdaptiveMotion(value) }
        fun setBackgroundScaleMode(value: BackgroundScaleMode) =
            updatePreference { preferences.setBackgroundScaleMode(value) }
    fun setWallpaper(video: Boolean, uri: String?) = viewModelScope.launch {
        documentChange { preferences.selectWallpaper(video, uri) }
    }
    fun setBackgroundDim(value: Float) = updatePreference { preferences.setBackgroundDim(value) }
    fun setSeekOffset(value: Long) = updatePreference { preferences.setSeekOffsetMs(value) }
    fun setAppFont(value: com.local.listentomusic.data.AppFont) =
        updatePreference { preferences.setAppFont(value) }
    fun setDeveloperMode(value: Boolean) = updatePreference { preferences.setDeveloperMode(value) }
    fun setEditableQueue(value: Boolean) = updatePreference { preferences.setEditableQueue(value) }
    fun setShowSleepControl(value: Boolean) = updatePreference { preferences.setShowSleepControl(value) }
    fun setShowAbRepeat(value: Boolean) = updatePreference { preferences.setShowAbRepeat(value) }
    fun setExtendedSearch(value: Boolean) = updatePreference { preferences.setExtendedSearch(value) }
    internal suspend fun saveLocalOverride(path: String, title: String, cover: String, picked: Boolean) = documentChange {
        preferences.saveLocalOverride(path, com.local.listentomusic.model.LocalOverride(title.trim().take(300), cover), picked)
    }
    fun createRulePlaylist(name: String, rule: com.local.listentomusic.model.PlaylistRule) = updatePreference {
        if (name.isNotBlank()) preferences.setActivePlaylist(preferences.createRulePlaylist(name.take(60), rule))
    }
    fun undoLastEdit() {
        val action = undoAction ?: return
        undoAction = null; undoMessage.value = null; undoJob?.cancel()
        viewModelScope.launch { action() }
    }
    private fun offerUndo(message: String, action: suspend () -> Unit) {
        undoJob?.cancel(); undoAction = action; undoMessage.value = message
        undoJob = viewModelScope.launch { delay(8_000); undoAction = null; undoMessage.value = null }
    }
    private var browsingTags = false
    fun setBrowsingTags(enabled: Boolean) {
        if (browsingTags == enabled) return
        browsingTags = enabled
        if (!userPreferences.extendedSearch) refreshMetadata()
    }
    private fun refreshMetadata() {
        metadataJob?.cancel()
        if (!userPreferences.extendedSearch && !browsingTags) { indexStatus.value = "Basic filenames"; return }
        val snapshot = scannedFiles
        metadataJob = viewModelScope.launch {
            indexStatus.value = "Indexing ${snapshot.size} files (cached tags reused)"
            delay(800)
            metadataIndex.enrich(snapshot, includeLyrics = userPreferences.extendedSearch) { batch -> withContext(Dispatchers.Main) {
                scannedFiles = batch; applySortingAndFilter()
            } }
            indexStatus.value = "Search index ready: ${snapshot.size} files"
        }
    }
    fun setReplayGainEnabled(value: Boolean) = updatePreference { preferences.setReplayGainEnabled(value) }
    fun setBluetoothOnlyListening(value: Boolean) = updatePreference { preferences.setBluetoothOnlyListening(value) }
    fun setBlackDiscMode(value: Boolean) = updatePreference { preferences.setBlackDiscMode(value) }
    fun setPlayHistoryEnabled(value: Boolean) = updatePreference { preferences.setPlayHistoryEnabled(value) }
    fun toggleFavourite(path: String) = updatePreference { preferences.toggleFavourite(path) }
    fun clearPlayHistory() = updatePreference { preferences.clearPlayHistory() }
    fun setJokeAdsEnabled(value: Boolean) = updatePreference { preferences.setJokeAdsEnabled(value) }
    private suspend fun documentChange(action: suspend () -> DocumentChange): Boolean {
        val result = try { action() }
            catch (_: java.io.IOException) { DocumentChange.NOT_SAVED }
            catch (_: SecurityException) { DocumentChange.NOT_SAVED }
            catch (_: org.json.JSONException) { DocumentChange.NOT_SAVED }
        when (result) {
            DocumentChange.NOT_SAVED -> showActionError("Could not save the document access change. Please retry.",
                "無法儲存文件存取權限變更。請重試。")
            DocumentChange.SAVED_WITH_PENDING_RELEASE -> showActionError("Selection saved. Retry the old access removal in Settings → Folders.",
                "已儲存所選項目。請至設定 → 資料夾重試移除舊權限。")
            DocumentChange.SAVED -> Unit
        }
        return result != DocumentChange.NOT_SAVED
    }

    fun retryDocumentReleases() = viewModelScope.launch {
        val done = try { preferences.retryDocumentReleases() } catch (_: java.io.IOException) { false }
        if (!done) showActionError("Some document access could not be removed. Retry in Settings → Folders.",
            "部分文件存取權限無法移除。請至設定 → 資料夾重試。")
    }

    fun clearScopedMediaTree() = viewModelScope.launch {
        documentChange { if (preferences.revokeScopedMediaTree()) DocumentChange.SAVED else DocumentChange.NOT_SAVED }
    }

    internal fun onScopedFolderSelected(change: DocumentChange, reselected: Boolean) = viewModelScope.launch {
        if (!documentChange { change }) return@launch
        // A recovered grant can have the exact same URI, so DataStore may not emit.
        if (reselected) {
            invalidateScopedPreview(userPreferences.scopedMediaTreeUri)
            rescan()
        }
    }
    private fun invalidateScopedPreview(uri: String?) {
        scopedPreviewJob?.cancel()
        scopedDiscoveredMedia.value = emptyList()
        scopedPreviewStatus.value = if (uri == null) "No scoped folder selected." else
            "Folder selected. Preview it to verify the persisted grant."
    }
    // Library and Settings must walk the same selected tree and skip the same subdirectories.
    private suspend fun scanSelectedFolder(tree: String, exclusions: Set<String>) =
        com.local.listentomusic.data.ScopedMediaDiscovery(
            com.local.listentomusic.data.AndroidScopedDiscoveryAccess(getApplication<Application>().contentResolver))
            .scan(listOf(tree), includeMediaStore = false, excludedFolders = exclusions)

    fun previewScopedMediaTree(includeMediaStore: Boolean = false) {
        val value = settings.value.scopedMediaTreeUri
        val exclusions = settings.value.excludedFolders.toSet()
        if (value.isNullOrBlank() && !includeMediaStore) {
            scopedPreviewStatus.value = "Select a folder first."
            return
        }
        scopedPreviewJob?.cancel()
        scopedDiscoveredMedia.value = emptyList()
        scopedPreviewJob = viewModelScope.launch {
            val language = settings.value.appLanguage
            scopedPreviewStatus.value = com.local.listentomusic.ui.scopedScanningText(language)
            val context = getApplication<Application>()
            scopedPreviewStatus.value = try {
                val result = withContext(Dispatchers.IO) {
                    if (!includeMediaStore) scanSelectedFolder(requireNotNull(value), exclusions)
                    else com.local.listentomusic.data.ScopedMediaDiscovery(
                        com.local.listentomusic.data.AndroidScopedDiscoveryAccess(context.contentResolver))
                        .scan(emptyList(), includeMediaStore = true)
                }
                scopedDiscoveredMedia.value = result.records.map { it.media }
                com.local.listentomusic.ui.scopedResultText(language, result.records.size, result.inspected) +
                    result.issues.map { it.problem }.distinct().joinToString(" ", prefix = if (result.issues.isEmpty()) "" else " ") {
                        com.local.listentomusic.ui.scopedProblemText(language, it)
                    }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: SecurityException) {
                "Folder permission was revoked. Select the folder again."
            } catch (_: Exception) {
                "Could not enumerate that folder. Try selecting it again."
            }
        }
    }
    fun setFolderExcluded(folder: String, excluded: Boolean) = updatePreference {
        preferences.setFolderExcluded(folder, excluded)
    }
    fun setActivePlaylist(id: String?) = updatePreference { preferences.setActivePlaylist(id) }

    fun backupSettings(uri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        val context = getApplication<Application>()
        val language = settings.value.appLanguage
        val success = try {
            // Build the payload before opening a truncating provider stream.
            // Third-party SAF providers cannot guarantee atomic replacement.
            val payload = preferences.exportBackup().toByteArray(Charsets.UTF_8)
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            val output = context.contentResolver.openOutputStream(uri, "wt")
                ?: error("Backup document unavailable")
            output.use { it.write(payload); it.flush() }
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            true
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
        withContext(Dispatchers.Main) {
            android.widget.Toast.makeText(context, com.local.listentomusic.ui.uiText(
                language, if (success) "Backup saved" else "Could not save backup",
                if (success) "設定已備份" else "無法儲存備份",
            ), android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun restoreSettings(uri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        val context = getApplication<Application>()
        val language = settings.value.appLanguage
        val success = try {
            val bytes = context.contentResolver.openInputStream(uri)!!.use { input ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (output.size() <= 5_000_000) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            require(bytes.size <= 5_000_000)
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            preferences.restoreBackup(bytes.toString(Charsets.UTF_8))
            true
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
        withContext(Dispatchers.Main) {
            if (success) { userPreferences = preferences.current(); scanJob?.cancel(); scanJob = null; rescan() }
            android.widget.Toast.makeText(context, com.local.listentomusic.ui.uiText(
                language, if (success) "Settings and playlists restored" else "Invalid or unreadable backup",
                if (success) "設定及播放清單已還原" else "備份無效或無法讀取",
            ), android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun importM3u(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
            val resolver = getApplication<Application>().contentResolver
            val raw = runCatching { resolver.openInputStream(uri)?.bufferedReader()?.use { input ->
                val data = StringBuilder(); val chars = CharArray(4096)
                while (true) { val count = input.read(chars); if (count < 0) break; data.append(chars, 0, count); require(data.length <= 5_000_000) }
                data.lines()
            } }.getOrNull() ?: run { playlistFeedback("Could not read playlist", "無法讀取播放清單"); return@launch }
            val index = com.local.listentomusic.model.M3uLibraryIndex(scannedFiles)
            val entries = com.local.listentomusic.model.parseM3u(raw)
            val root = MediaScanner.targetFolder()
            val matches = entries.mapNotNull { index.resolve(it, root, Uri::decode)?.path }
            val paths = matches.distinct()
            if (paths.isEmpty()) { playlistFeedback("No matching files in playlist", "播放清單沒有相符的檔案"); return@launch }
            val displayName = runCatching {
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0).substringBeforeLast('.') else null
                }
            }.getOrNull().orEmpty().ifBlank { "Imported playlist" }
            val id = preferences.createPlaylistWithPaths(displayName.take(60), paths)
            preferences.setActivePlaylist(id)
            val missing = entries.size - matches.size
            if (missing == 0) playlistFeedback("Playlist imported", "播放清單已匯入")
            else playlistFeedback("Playlist imported; $missing unavailable entries skipped", "已匯入播放清單；略過 $missing 個無法使用的項目")
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { playlistFeedback("Could not import playlist", "無法匯入播放清單") }
        }
    }

    fun exportActiveM3u(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val lines = com.local.listentomusic.model.exportM3u(orderedFiles)
                getApplication<Application>().contentResolver.openOutputStream(uri, "wt")
                    ?.bufferedWriter()?.use { it.write(lines) } ?: error("Output unavailable")
                playlistFeedback("Playlist exported", "播放清單已匯出")
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { playlistFeedback("Could not export playlist", "無法匯出播放清單") }
        }
    }
    private suspend fun playlistFeedback(english: String, chinese: String) = withContext(Dispatchers.Main) {
        android.widget.Toast.makeText(getApplication<Application>(),
            com.local.listentomusic.ui.uiText(userPreferences.appLanguage, english, chinese),
            android.widget.Toast.LENGTH_LONG).show()
    }
    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = preferences.createPlaylist(name)
            preferences.setActivePlaylist(id)
        }
    }
    fun addAllToPlaylist(id: String, paths: List<String>) {
        if (paths.isEmpty()) return
        updatePreference { preferences.addAllToPlaylist(id, paths) }
    }
    fun createPlaylistAndSeed(name: String, seedPath: String?, keyword: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = preferences.createPlaylist(name)
            val toAdd = buildList {
                seedPath?.let { add(it) }
                keyword?.takeIf { it.isNotBlank() }?.let { kw ->
                    val upper = kw.uppercase(Locale.ROOT)
                    orderedFiles.filter { it.path.uppercase(Locale.ROOT).contains(upper) || it.name.uppercase(Locale.ROOT).contains(upper) }
                        .forEach { add(it.path) }
                }
            }.distinct()
            if (toAdd.isNotEmpty()) preferences.addAllToPlaylist(id, toAdd)
            preferences.setActivePlaylist(id)
        }
    }
    fun playPlaylist(id: String) {
        val player = _controller.value ?: return
        val byPath = scannedFiles.associateBy { it.path }
        val queue = if (id == com.local.listentomusic.data.FAVOURITES_PLAYLIST_ID) {
            userPreferences.favouritePaths.mapNotNull(byPath::get)
        } else {
            val playlist = userPreferences.playlists.firstOrNull { it.id == id } ?: return
            playlist.rule?.let { rule -> scannedFiles.filter { rule.matches(it, MediaScanner.targetFolder().path) } }
                ?: com.local.listentomusic.model.expandStackKeyword(
                    explicitPaths = playlist.paths,
                    library = scannedFiles,
                    keyword = playlist.stackKeyword,
                )
        }
        if (queue.isNotEmpty()) startNormalQueue(player, queue, 0, 0L, QueueStartOrder.advance())
    }

    fun filesForPlaylist(id: String): List<MediaFile> {
        val decorated = scannedFiles.map { file -> userPreferences.localOverrides[file.path]?.let { override ->
            file.copy(name = override.title.ifBlank { file.name }, coverUri = override.coverUri)
        } ?: file }
        val byPath = decorated.associateBy(MediaFile::path)
        if (id == com.local.listentomusic.data.FAVOURITES_PLAYLIST_ID) {
            return userPreferences.favouritePaths.mapNotNull(byPath::get)
        }
        val playlist = userPreferences.playlists.firstOrNull { it.id == id } ?: return emptyList()
        return playlist.rule?.let { rule -> decorated.filter { rule.matches(it, MediaScanner.targetFolder().path) } }
            ?: com.local.listentomusic.model.expandStackKeyword(
                explicitPaths = playlist.paths,
                library = decorated,
                keyword = playlist.stackKeyword,
            )
    }
    fun renamePlaylist(id: String, name: String) {
        if (name.isBlank()) return
        updatePreference { preferences.renamePlaylist(id, name) }
    }
    fun deletePlaylist(id: String) {
        viewModelScope.launch {
            // Read DataStore at action time rather than trusting the asynchronously mirrored
            // userPreferences field. This keeps delete/undo correct after rapid playlist edits.
            val snapshot = preferences.current()
            val old = snapshot.playlists.firstOrNull { it.id == id } ?: return@launch
            val wasActive = snapshot.activePlaylistId == id
            preferences.deletePlaylist(id)
            offerUndo("Playlist removed") {
                preferences.restorePlaylist(old)
                if (wasActive) preferences.setActivePlaylist(old.id)
            }
        }
    }
    fun createSelectionPlaylist(name: String, paths: List<String>) = updatePreference {
        if (name.isNotBlank()) preferences.setActivePlaylist(preferences.createPlaylistWithPaths(name.take(60), paths))
    }
    fun saveStack(name: String, keyword: String, slots: List<com.local.listentomusic.playback.StackSlot>, primary: String?, loop: Boolean) {
        val clean = slots.distinctBy { it.file.path }.take(com.local.listentomusic.playback.StackPlayback.MAX_TRACKS)
        if (clean.isEmpty()) return
        val cleanKeyword = keyword.trim().take(80)
        val resolvedName = stackPlaylistName(name, cleanKeyword, clean.size)
        viewModelScope.launch {
            val id = java.util.UUID.randomUUID().toString()
            try {
                preferences.saveStack(com.local.listentomusic.data.SavedStack(id, resolvedName,
                    clean.map { it.toSavedTrack() },
                    primary?.takeIf { path -> clean.any { it.file.path == path } } ?: clean.first().file.path,
                    loop, cleanKeyword))
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                showActionError("Could not save Stack. Check the tracks and alignment.", "無法儲存疊播。請檢查歌曲和對齊。")
                return@launch
            }
            offerUndo("Saved \"$resolvedName\"") { preferences.deleteStack(id) }
        }
    }

    suspend fun locateStackFile(id: String, oldPath: String, uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        val app = getApplication<Application>()
        val replacement = com.local.listentomusic.data.readSingleMedia(app, uri) ?: return@withContext false
        val legacy = com.local.listentomusic.data.legacyPathForStableKey(replacement.path, com.local.listentomusic.data.storageVolumeRoots(app))
        val known = stackFiles.value.firstOrNull { it.path == replacement.path || it.path == legacy }
            ?.takeIf { com.local.listentomusic.data.mediaReadable(app, it) }
        val key = known?.path ?: replacement.path
        val resolver = app.contentResolver
        var acquired = false
        var saved = false
        try {
            if (known == null && resolver.persistedUriPermissions.none { it.uri == uri && it.isReadPermission }) {
                resolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                acquired = true
            }
            saved = preferences.replaceStackFile(id, oldPath, key)
            saved
        } catch (_: SecurityException) { false }
          catch (_: java.io.IOException) { false }
        finally {
            if (acquired && !saved) runCatching { resolver.releasePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        }
    }

    fun deleteStack(id: String) {
        viewModelScope.launch {
            val old = preferences.current().savedStacks.firstOrNull { it.id == id } ?: return@launch
            preferences.deleteStack(id)
            offerUndo("Stack removed") { preferences.saveStack(old) }
        }
    }
    fun addToPlaylist(id: String, path: String) = updatePreference { preferences.addToPlaylist(id, path) }
    fun removeFromActivePlaylist(path: String) {
        val id = userPreferences.activePlaylistId ?: return
        val old = userPreferences.playlists.firstOrNull { it.id == id } ?: return
        if (old.rule != null) return
        updatePreference {
            preferences.removeFromPlaylist(id, path)
            offerUndo("Song removed from playlist") { preferences.restorePlaylistItem(id, path, old.paths.indexOf(path)) }
        }
    }

    suspend fun clearThumbnailCache() {
        thumbnailRepository.clear()
        waveformRepository.clear()
    }

    fun resetAppSettings() {
        viewModelScope.launch {
            val complete = try { preferences.resetAppSettings() } catch (_: java.io.IOException) { false }
            if (!complete) {
                showActionError("Settings reset is incomplete. Retry Reset to finish removing document access.",
                    "設定尚未完全重設。請再次重設以完成移除文件存取權限。")
                return@launch
            }
            _controller.value?.let {
                it.playbackParameters = PlaybackParameters(1f)
                it.repeatMode = Player.REPEAT_MODE_ONE
                it.shuffleModeEnabled = false
                publishPlayback(it)
            }
        }
    }

    fun cycleRepeatMode() {
        val stack = com.local.listentomusic.playback.StackPlayback.state.value
        if (stack.active) {
            com.local.listentomusic.playback.StackPlayback.setLoop(!stack.loopEnabled)
            _controller.value?.let(::publishPlayback)
            return
        }
        _controller.value?.let { player ->
            val current = resolveCycleMode(player.repeatMode, player.shuffleModeEnabled)
            val next = nextCycleMode(current)
            applyCycleMode(player, next)
            publishPlayback(player)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val player = _controller.value ?: return
        if (fromIndex !in 0 until player.mediaItemCount || toIndex !in 0 until player.mediaItemCount) return
        player.moveMediaItem(fromIndex, toIndex)
        // Listener callbacks may already have updated the queue synchronously.
        // Read the player rather than applying the move twice to the UI snapshot.
        syncPlaybackQueue()
    }

    fun removeQueueItem(index: Int) {
        val player = _controller.value ?: return
        if (index !in _queue.value.indices || player.mediaItemCount <= 1) return
        val removed = player.getMediaItemAt(index)
        player.removeMediaItem(index)
        syncPlaybackQueue()
        offerUndo("Song removed from queue") {
            if (_controller.value === player) {
                // Duplicates are valid queue entries. Restore the exact removed
                // occurrence even when another item has the same mediaId.
                player.addMediaItem(index.coerceIn(0, player.mediaItemCount), removed)
                syncPlaybackQueue()
            }
        }
    }

    // One control owns the full cycle: Off → One → All → Random → Off.
    private fun applyCycleMode(player: Player, mode: CycleMode) {
        when (mode) {
            CycleMode.OFF -> {
                player.repeatMode = Player.REPEAT_MODE_OFF
                player.shuffleModeEnabled = false
            }
            CycleMode.ONE -> {
                player.repeatMode = Player.REPEAT_MODE_ONE
                player.shuffleModeEnabled = false
            }
            CycleMode.ALL -> {
                player.repeatMode = Player.REPEAT_MODE_ALL
                player.shuffleModeEnabled = false
            }
            CycleMode.RANDOM -> {
                player.repeatMode = Player.REPEAT_MODE_ALL
                player.shuffleModeEnabled = true
            }
        }
    }

    // -1L = pause at the end of this track, including Repeat One.
    fun setSleepTimer(minutes: Long) = com.local.listentomusic.playback.PlaybackSleepTimer.set(minutes)

    fun cancelSleepTimer() = com.local.listentomusic.playback.PlaybackSleepTimer.cancel()

    private fun connectController() {
        if (_controller.value != null || controllerLease != null) return
        val context = getApplication<Application>()
        val lease = PlaybackConnection.acquire(context)
        controllerLease = lease
        val future = lease.value
        future.addListener({
            if (controllerLease !== lease) return@addListener
            runCatching { future.get().also { check(it.isConnected) } }.onSuccess { mediaController ->
                lastPlaybackError = null
                _controller.value = mediaController
                mediaController.addListener(playerListener)
                expandRestoredQueue = mediaController.mediaItemCount == 1 &&
                    !com.local.listentomusic.playback.StackPlayback.state.value.active
                if (expandRestoredQueue && orderedFiles.isNotEmpty()) applySortingAndFilter()
                syncPlaybackQueue()
                publishPlayback(mediaController)
                startTicker()
                pendingPlay?.let { requested ->
                    pendingPlay = null
                    if (QueueStartOrder.isCurrent(requested.revision) &&
                        (!requested.keepActive || !isPlayingSelection(mediaController, requested.file))) {
                        playNow(mediaController, requested.file, requested.revision, requested.singleFile, requested.selectedQueue, requested.startMs)
                    }
                }
            }.onFailure {
                controllerLease = null
                lease.close()
                lastPlaybackError = "Could not connect to playback service."
                _playback.value = _playback.value.copy(connected = false, errorMessage = lastPlaybackError)
                // Keep pendingPlay intact for a future successful connection.
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun clearDisconnectedController() {
        val disconnected = _controller.value ?: return
        if (disconnected.isConnected) return
        disconnected.removeListener(playerListener)
        _controller.value = null
        controllerLease?.close()
        controllerLease = null
        tickerJob?.cancel()
        lastPlaybackError = com.local.listentomusic.ui.uiText(userPreferences.appLanguage,
            "Playback disconnected. Select a song or tap Play to reconnect.",
            "播放服務已中斷。選擇歌曲或點擊播放以重新連接。")
        _playback.value = _playback.value.copy(connected = false, isPlaying = false, playRequested = false,
            videoFrameRendered = false, errorMessage = lastPlaybackError)
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            combine(progressReaders, devicePower, playback.map { it.isPlaying && it.stackCount == 0 }.distinctUntilChanged()) {
                readers, power, advancing -> progressClockNeeded(readers > 0, power.interactive, advancing)
            }.runPlaybackTicks(500L, immediate = true) {
                _controller.value?.let(::publishPlayback)
            }
        }
    }

    private fun publishPlayback(player: Player) {
        if (player is MediaController && !player.isConnected) return
        val stack = com.local.listentomusic.playback.StackPlayback.state.value.takeIf { it.active }
        val group = StackQueueNavigation.active
        val item = player.currentMediaItem
        val path = stack?.primaryPath ?: item?.mediaId?.takeIf { it.isNotBlank() }
        val mediaKind = stack?.slots?.firstOrNull { it.file.path == path }?.file?.kind
            ?: when (item?.mediaMetadata?.mediaType) {
                MediaMetadata.MEDIA_TYPE_VIDEO -> MediaKind.VIDEO
                MediaMetadata.MEDIA_TYPE_MUSIC -> MediaKind.AUDIO
                else -> null
            }
        val timelineDuration = if (
            !player.currentTimeline.isEmpty &&
            player.currentMediaItemIndex in 0 until player.currentTimeline.windowCount
        ) {
            player.currentTimeline.getWindow(
                player.currentMediaItemIndex,
                androidx.media3.common.Timeline.Window(),
            ).durationMs
        } else {
            C.TIME_UNSET
        }
        val duration = resolveDurationMs(
            player.duration,
            player.contentDuration,
            timelineDuration,
            path?.let(probedDurations::get) ?: C.TIME_UNSET,
        )
        if (duration == 0L && path != null) probeDuration(path)
        val videoSize = player.videoSize
        // Media3's rendered FIT rectangle includes non-square/anamorphic pixels.
        val videoAspectRatio = videoDisplayAspectRatio(
            videoSize.width, videoSize.height, videoSize.pixelWidthHeightRatio,
        )
        // Match the UI cadence so player callbacks do not emit redundant state.
        val quantizedPosition = ((stack?.positionMs ?: player.currentPosition) / 500L) * 500L
        val next = PlaybackUiState(
            connected = true,
            currentPath = path,
            currentQueueIndex = group?.index ?: if (stack == null && player.currentMediaItemIndex in 0 until player.mediaItemCount) {
                player.currentMediaItemIndex
            } else -1,
            title = orderedFiles.firstOrNull { it.path == path }?.name ?: player.mediaMetadata.title?.toString()
                ?: player.currentMediaItem?.mediaId?.substringAfterLast('/')
                ?: "Nothing playing",
            isPlaying = stack?.playing ?: player.isPlaying,
            positionMs = quantizedPosition.coerceAtLeast(0L),
            durationMs = stack?.durationMs ?: duration,
            speed = player.playbackParameters.speed,
            repeatMode = if (stack == null) player.repeatMode
                else if (stack.loopEnabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF,
            shuffleEnabled = if (stack == null) player.shuffleModeEnabled else false,
            hasNext = group?.let { it.index < it.files.lastIndex } ?: player.hasNextMediaItem(),
            hasPrevious = group?.let { it.index > 0 } ?: (player.hasPreviousMediaItem() || player.currentPosition > 0),
            videoAspectRatio = videoAspectRatio,
            videoWidth = videoSize.width,
            videoHeight = videoSize.height,
            videoFrameRendered = videoFrameRendered,
            errorMessage = lastPlaybackError,
            appLanguage = userPreferences.appLanguage,
            showSleepControl = userPreferences.showSleepControl,
            showAbRepeat = userPreferences.showAbRepeat,
            stackCount = stack?.slots?.size ?: 0,
            mediaKind = mediaKind,
            playRequested = playbackRequested(player),
        )
        // Skip identical emits. Every StateFlow update triggers a
        // recomposition storm across every screen that reads `playback`.
        if (next == _playback.value) return
        _playback.value = next
    }

    private fun applySortingAndFilter() {
        sortingJob?.cancel()
        val prefs = userPreferences
        val raw = scannedFiles
        val query = _library.value.query.trim()
        sortingJob = viewModelScope.launch {
        val (all, ordered, shown) = withContext(Dispatchers.Default) {
        val decorated = raw.map { file -> prefs.localOverrides[file.path]?.let { override ->
            file.copy(name = override.title.ifBlank { file.name }, coverUri = override.coverUri)
        } ?: file }
        val names = Comparator<MediaFile> { a, b -> com.local.listentomusic.model.naturalNames.compare(a.name, b.name) }
        val sortedLibrary = when (prefs.sortMode) {
            SortMode.CUSTOM -> {
                val rank = prefs.customOrder.withIndex().associate { it.value to it.index }
                decorated.sortedWith(
                    compareBy<MediaFile> { rank[it.path] ?: Int.MAX_VALUE }
                        .then(names)
                )
            }
            SortMode.NAME_ASC -> decorated.sortedWith(names)
            SortMode.NAME_DESC -> decorated.sortedWith(names.reversed())
            SortMode.DATE_DESC -> decorated.sortedWith(compareByDescending<MediaFile> { it.modifiedMs }.then(names))
            SortMode.DATE_ASC -> decorated.sortedWith(compareBy<MediaFile> { it.modifiedMs }.then(names))
        }
        val ordered = if (prefs.activePlaylistId == com.local.listentomusic.data.FAVOURITES_PLAYLIST_ID) {
            sortedLibrary.filter { it.path in prefs.favouritePaths }
        } else prefs.activePlaylistId
            ?.let { id -> prefs.playlists.firstOrNull { it.id == id } }
            ?.let { playlist ->
                playlist.rule?.let { rule -> sortedLibrary.filter { rule.matches(it, MediaScanner.targetFolder().path) } }
                    ?: com.local.listentomusic.model.expandStackKeyword(
                        explicitPaths = playlist.paths,
                        library = sortedLibrary,
                        keyword = playlist.stackKeyword,
                    )
            }
            ?: sortedLibrary
        val normalized = com.local.listentomusic.model.searchText(query)
        val shown = if (query.isBlank()) ordered else ordered.filter {
            com.local.listentomusic.model.searchText(it.name).contains(normalized) ||
                (prefs.extendedSearch && it.searchExtras.contains(normalized))
        }
        Triple(sortedLibrary, ordered, shown)
        }
        _stackFiles.value = all
        orderedFiles = ordered
        if (syncQueueAfterSort) {
            syncQueueAfterSort = false
            synchronizeExistingQueueOrder(ordered)
        }
        // A cold service restore contains only the remembered item. Append the library
        // once without restarting it. Explicit one-song playlists/queue edits stay intact.
        _controller.value?.let { player ->
            if (expandRestoredQueue && ordered.isNotEmpty()) {
                expandRestoredQueue = false
                if (player.mediaItemCount == 1 && prefs.activePlaylistId == null &&
                    !com.local.listentomusic.playback.StackPlayback.state.value.active) {
                    val current = player.currentMediaItem?.mediaId
                    player.addMediaItems(ordered.filter { it.path != current }.map(MediaFile::toMediaItem))
                }
            }
        }
        syncPlaybackQueue()
        _library.value = _library.value.copy(
            files = shown,
            sortMode = prefs.sortMode,
        )
        }
    }

    private fun syncPlaybackQueue() {
        StackQueueNavigation.active?.let {
            _queue.value = it.files
            return
        }
        val player = _controller.value
        if (player == null || player.mediaItemCount == 0) { _queue.value = orderedFiles; return }
        val byId = (_queue.value + scannedFiles + orderedFiles).associateBy { it.path }
        // Session is authoritative. A scan race must never drop playable queue entries.
        val session = (0 until player.mediaItemCount).map(player::getMediaItemAt)
        _queue.value = com.local.listentomusic.model.reconcileSessionQueue(session.map { it.mediaId }, byId) { index ->
            com.local.listentomusic.model.mediaFileFromSession(session[index])
        }
    }

    /** Authorize from the raw scan, not a playlist alias, recents entry or editable title. Main thread only. */
    internal fun scopedDeleteCandidate(tree: Uri, id: String, source: String): MediaFile? {
        if (viewModelScope.coroutineContext[kotlinx.coroutines.Job]?.isActive != true || normalQueueRequest?.isActive == true ||
            settings.value.scopedMediaTreeUri != tree.toString() || !exactDeleteLeaf(tree, id, source)) return null
        val file = scannedFiles.firstOrNull { it.path == id && it.sourcePath == source && !it.relativePath.isNullOrBlank() }
            ?: return null
        if (_library.value.files.none { it.path == id && it.sourcePath == source }) return null
        val relative = requireNotNull(file.relativePath).lowercase(Locale.ROOT)
        if (settings.value.excludedFolders.any { folder ->
            val excluded = folder.replace('\\', '/').trim('/').lowercase(Locale.ROOT)
            excluded.isNotBlank() && relative.startsWith("$excluded/")
        }) return null
        val target = deleteDocumentIdentity(id) ?: return null
        val active = com.local.listentomusic.playback.ScopedDeletePlayback.currentItems?.invoke() ?: return null
        val volumes by lazy { storageVolumeRoots(getApplication<Application>()) }
        val sources = active + listOfNotNull(pendingPlay?.file?.sourcePath)
        for (value in sources) {
            val ref = deleteDocumentIdentity(value) ?: migrateLegacyMediaKey(value, volumes)?.let(::deleteDocumentIdentity)
            // Two distinct providers can expose the same file. Do not guess that their IDs differ.
            if (ref == null || ref.authority != target.authority || ref == target) return null
        }
        return file
    }

    internal fun scopedDocumentDeleted(id: String) {
        val target = deleteDocumentIdentity(id) ?: return
        val volumes by lazy { storageVolumeRoots(getApplication<Application>()) }
        fun matches(value: String) = target == (deleteDocumentIdentity(value)
            ?: migrateLegacyMediaKey(value, volumes)?.let(::deleteDocumentIdentity))
        com.local.listentomusic.playback.ScopedDeletePlayback.removeQueueCopies?.invoke(::matches)
        scannedFiles = scannedFiles.filterNot { matches(it.path) }
        orderedFiles = orderedFiles.filterNot { matches(it.path) }
        _queue.value = _queue.value.filterNot { matches(it.path) }
        graph.value = null
        invalidateScopedPreview(userPreferences.scopedMediaTreeUri)
        applySortingAndFilter()
        scanJob?.cancel()
        scanJob = null
        rescan()
    }

    /** Deletes one physical media file only. The caller owns the explicit confirmation UI. */
    suspend fun deleteMediaFile(file: MediaFile): String? {
        if (file.reference.source is com.local.listentomusic.model.MediaSource.ContentUri)
            return "URI deletion requires Android confirmation; use the system file manager for now. Nothing was deleted."
        val candidate = withContext(Dispatchers.IO) { runCatching { File(file.sourcePath).canonicalFile }.getOrNull() }
            ?: return "Android could not resolve this file. Nothing was deleted."
        val failure = withContext(Dispatchers.IO) {
            when {
                !MediaScanner.isInsideTarget(candidate) -> "Safety check blocked deletion outside Download."
                candidate.exists() && !candidate.isFile -> "The selected item is not a file. Nothing was deleted."
                !candidate.exists() -> null
                !candidate.delete() -> "Android refused to delete the file. Check file access and try again."
                else -> null
            }
        }
        if (failure != null) return failure

        // Remove every cue/queue entry backed by the deleted physical file. Media3 then
        // advances safely if it was the current item; an empty queue is explicitly stopped.
        _controller.value?.let { player ->
            val removed = (0 until player.mediaItemCount).filter { index ->
                com.local.listentomusic.model.sourceMediaPath(player.getMediaItemAt(index).mediaId) == candidate.path
            }
            removed.asReversed().forEach(player::removeMediaItem)
            if (player.mediaItemCount == 0) { player.stop(); player.clearMediaItems() }
        }
        scannedFiles = scannedFiles.filterNot { runCatching { File(it.sourcePath).canonicalPath == candidate.path }.getOrDefault(false) }
        orderedFiles = orderedFiles.filterNot { runCatching { File(it.sourcePath).canonicalPath == candidate.path }.getOrDefault(false) }
        _queue.value = _queue.value.filterNot { runCatching { File(it.sourcePath).canonicalPath == candidate.path }.getOrDefault(false) }
        graph.value = null
        applySortingAndFilter()
        scanJob?.cancel()
        scanJob = null
        rescan()
        return null
    }

    private fun synchronizeExistingQueueOrder(ordered: List<MediaFile>) {
        val player = _controller.value ?: return
        if (player.mediaItemCount == 0 || ordered.isEmpty()) return
        val sessionIds = (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId }
        if (!com.local.listentomusic.model.containsSameMedia(sessionIds, ordered)) return
        val current = player.currentMediaItem?.mediaId ?: return
        val index = ordered.indexOfFirst { it.path == current }
        if (index < 0 || sessionIds == ordered.map(MediaFile::path)) return
        val position = player.currentPosition.coerceAtLeast(0L)
        val playWhenReady = player.playWhenReady
        player.setMediaItems(ordered.map(MediaFile::toMediaItem), index, position)
        player.prepare()
        player.playWhenReady = playWhenReady
        syncPlaybackQueue()
    }

    fun setGraphOptions(options: com.local.listentomusic.graph.GraphOptions) = viewModelScope.launch { preferences.setGraphOptions(options) }

    fun refreshPlaybackSession() {
        clearDisconnectedController()
        if (_controller.value == null && controllerLease == null) connectController()
        syncPlaybackQueue()
        _controller.value?.let(::publishPlayback)
    }

    private fun hasStorageAccess(): Boolean = com.local.listentomusic.data.hasLegacyLibraryAccess(getApplication())

    private fun updatePreference(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    private fun probeDuration(path: String) {
        if (durationProbePath == path || probedDurations.containsKey(path)) return
        durationProbeJob?.cancel()
        durationProbePath = path
        durationProbeJob = viewModelScope.launch {
            val duration = withContext(Dispatchers.IO) {
                val retriever = MediaMetadataRetriever()
                try {
                        val location = scannedFiles.firstOrNull { it.path == path }?.sourcePath
                            ?: com.local.listentomusic.model.sourceMediaPath(path)
                        retriever.openMedia(getApplication<Application>(), location)
                        val full = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                        val clip = com.local.listentomusic.model.cueBounds(path)
                        if (clip == null) full else full?.let { ((clip.second ?: it) - clip.first).coerceAtLeast(0) }
                } catch (_: Exception) {
                    null
                } finally {
                    runCatching { retriever.release() }
                }
            }
            kotlinx.coroutines.currentCoroutineContext().ensureActive()
            // Cache unknown durations as zero to avoid reopening the same failing URI every 500ms.
            probedDurations[path] = duration?.coerceAtLeast(0L) ?: 0L
            durationProbePath = null
            _controller.value?.let(::publishPlayback)
        }
    }

    override fun onCleared() {
        libraryObserver.stop()
        tickerJob?.cancel()
        scanJob?.cancel()
        durationProbeJob?.cancel()
        waveformWarmupJob?.cancel()
        _controller.value?.removeListener(playerListener)
        controllerLease?.close()
        controllerLease = null
        _controller.value = null
        super.onCleared()
    }

}

internal fun resolveDurationMs(vararg candidates: Long): Long =
    candidates.firstOrNull { it > 0L && it != C.TIME_UNSET } ?: 0L
