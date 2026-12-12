package com.local.listentomusic.playback

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import com.local.listentomusic.BuildConfig
import com.local.listentomusic.data.MediaScanner
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.StackAudioSide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

private const val STACK_REJOIN_TAG = "GAStackRejoin"
private fun traceStackRejoin(): Boolean = Log.isLoggable(STACK_REJOIN_TAG, Log.DEBUG)

internal fun newStackAudioPlayer(context: Context, route: StackSideRoute = StackSideRoute(StackAudioSide.STEREO)): ExoPlayer =
    ExoPlayer.Builder(context, StackSideRenderers(context, route).setEnableDecoderFallback(true))
        .setLoadControl(DefaultLoadControl.Builder().setBufferDurationsMs(1_500, 6_000, 100, 200)
            .setTargetBufferBytes(2 * 1024 * 1024).setPrioritizeTimeOverSizeThresholds(false).build())
        .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(), false)
        .setHandleAudioBecomingNoisy(true)
        .setWakeMode(C.WAKE_MODE_LOCAL)
        .build()

/**
 * One MediaSession/primary player; up to seven companions. Companion video is
 * audio-only. Optional Fit tiles use silent, video-only previews so a decorative
 * decoder stall cannot pause the audio synchronization group.
 *
 * Sync model (1.15.59):
 * - Start gate: after start/seek/resume/primary swap/stall, every player is parked and
 *   released in the same main-looper message once all are READY, so no voice joins late.
 * - Drift is corrected with a pitch-preserving rate trim (at most ±5%) instead of seeks.
 *   Seeking a live voice forces a rebuffer that leaves it behind again, which was the
 *   source of the stutter/echo loop. Seeks remain only for large drift, with a learned lead.
 */
internal class StackPlaybackCoordinator(
    private val context: Context,
    private val main: ExoPlayer,
    private val scope: CoroutineScope,
    private val companionFactory: ((Context) -> ExoPlayer)? = null,
    private val onPrimaryBoundary: () -> Boolean = { false },
    private val setRateParameters: (ExoPlayer, PlaybackParameters) -> Unit = { player, parameters ->
        player.playbackParameters = parameters
    },
    private val primarySide: StackSideRoute = StackSideRoute(),
    private val onLevelsChanged: () -> Unit,
) {
    private class Voice(var file: MediaFile, val player: ExoPlayer, val route: StackSideRoute) {
        var driftEma = 0.0
        var hasDrift = false
        var settleUntilMs = 0L
        var lastSeekMs = 0L
        var lastRateMs = 0L
        var rateTrim = 1f
        // Noise-adaptive dead zone (see StackSyncControl.kt): measured per voice, never looser than the old 12 ms.
        val noise = StackDriftNoise()
        val dwell = StackTrimDwell()
        var noiseSigmaMs = -1.0
        var deadbandMs = STACK_MAX_DEADBAND_MS
        var seekLeadMs = STACK_INITIAL_SEEK_LEAD_MS
        var measuringSeekResidual = false
        var bufferingSinceMs = 0L
        val lateJoin = StackLateJoin()
        var entryWake: Runnable? = null
        var entryWakeAtMs = 0L
        var traceEntryUntilMs = 0L
        var traceEntryNextMs = 0L
        var controlledSeekUntilMs = 0L
        var videoOwner: Any? = null
        var videoView: androidx.media3.ui.PlayerView? = null
        var videoUnavailable = false
        var videoFrames = 0
        var videoPreview: ExoPlayer? = null
        var tileClock = StackTileClock()
        var catchFirstTile = true
        var lastVideoSyncMs = 0L
        var lastVideoSeekMs = 0L

        fun resetDrift(nowMs: Long) {
            driftEma = 0.0
            hasDrift = false
            noise.reset()
            dwell.reset()
            noiseSigmaMs = -1.0
            deadbandMs = STACK_MAX_DEADBAND_MS
            settleUntilMs = nowMs + STACK_SETTLE_MS
        }
    }

    private val voices = mutableListOf<Voice>()
    private val slots = mutableListOf<StackSlot>()
    private var primaryPath: String? = null
    private var anchorMs = 0L
    private var anchorTimeMs = 0L
    private var playing = false
    private var clockSpeed = 1f
    private var sourceGain = 1f
    private var previousRepeat = Player.REPEAT_MODE_OFF
    private var previousShuffle = false
    private var loopEnabled = false
    private var ticker: Job? = null
    /** Wakes an idle (paused) ticker immediately when play or a seek arrives. */
    private val tickerWake = Channel<Unit>(Channel.CONFLATED)
    private var internalMainChange = false
    private var released = false
    private var recoveringPrimaryVideo = false
    private var videoRecoveryJob: Job? = null
    private var videoRecoveryToken: Any? = null
    private val recoveredPrimaryVideos = mutableSetOf<String>()
    private var gateDeadlineMs = 0L
    private var entryEpochNs = 0L
    private var armingGate = false
    private var lastPublishMs = 0L
    private var lastFailureReportMs = 0L
    private val mainHandler = Handler(Looper.getMainLooper())
    private val gated: Boolean get() = gateDeadlineMs != 0L
    // Only the opt-in Android test build may hand an applied timing to the shared stream.
    // The existing player still owns the screen, audio focus, pitch, speed and session.
    private var liveMix = false
    private var levelRefresh: Job? = null

    private fun useLiveMix(): Boolean {
        if (!BuildConfig.STACK_LIVE_OUTPUT || slots.size < 2) return false
        val primary = slots.firstOrNull { it.file.path == primaryPath } ?: return false
        val durationUs = knownDuration(primary.file) * 1000.0
        return slots.all { slot ->
            slot.error == null && stackLiveAnchorUs(slot.alignmentOffsetUs ?: slot.offsetMs * 1000.0,
                slot.alignmentScale, durationUs, 0.0) != null
        }
    }

    private fun replaceMix(shared: Boolean, atMs: Long = position()) {
        val primary = slots.firstOrNull { it.file.path == primaryPath } ?: return
        levelRefresh?.cancel()
        levelRefresh = null
        gateDeadlineMs = 0L
        primarySide.entryClock.requested = false
        internalMainChange = true
        try {
            main.pause()
            for (voice in voices) {
                cancelEntryWake(voice)
                stopEntryTrace(voice)
                setVoiceReadyToPlay(voice, false)
                // Never send the independent track to a second output at zero gain.
                if (shared) voice.player.stop()
            }
            liveMix = shared
            anchorMs = atMs
            anchorTimeMs = SystemClock.elapsedRealtime()
            primarySide.position = if (shared) StackAudioSide.STEREO else primary.side
            if (shared) {
                for (voice in voices) {
                    seekAttachedVideo(voice, boundedSeek(voicePosition(voice.file, atMs), knownDuration(voice.file)), anchorTimeMs)
                }
                main.setMediaSource(stackLiveSource(context, slots.toList(), primary.file.path), atMs)
            } else {
                main.setMediaItem(primary.file.toMediaItem(), atMs)
                for (voice in voices) {
                    parkVoice(voice, atMs, anchorTimeMs, alwaysSeek = true)
                    voice.player.prepare()
                }
            }
            applyVolumes(sourceGain)
            main.prepare()
        } finally { internalMainChange = false }
        if (playing) {
            armStartGate(atMs)
            tryOpenStartGate()
        }
        publish()
    }

    val active: Boolean get() = slots.isNotEmpty()
    val primary: String? get() = primaryPath
    val changingMain: Boolean get() = internalMainChange
    val repeatModeForPersistence: Int
        get() = persistedRepeatMode(active, previousRepeat, main.repeatMode)

    fun voiceDiagnostics(): String = voices.mapIndexed { index, voice ->
        "${index + 1}:${voice.player.playbackState}/${voice.player.isPlaying}@${voice.player.currentPosition}ms" +
            " trim=${voice.rateTrim} drift=${voice.driftEma.toLong()}ms lead=${voice.seekLeadMs}ms" +
            " sigma=${if (voice.noiseSigmaMs < 0.0) "n/a" else "${(voice.noiseSigmaMs * 10).toLong() / 10.0}ms"}" +
            " deadzone=${(voice.deadbandMs * 10).toLong() / 10.0}ms" +
            " tile=${voice.videoView != null} video=${voice.videoPreview?.videoSize?.width ?: 0}x${voice.videoPreview?.videoSize?.height ?: 0} frames=${voice.videoFrames}"
    }.joinToString(",").ifEmpty { "none" }

    private fun valid(file: MediaFile): Boolean {
        if (file.reference.source is com.local.listentomusic.model.MediaSource.ContentUri)
            return com.local.listentomusic.data.mediaReadable(context, file)
        val source = File(file.sourcePath)
        return source.isFile && source.canRead() && MediaScanner.isInsideTarget(source) &&
            source.extension.lowercase() in MediaScanner.supportedExtensions
    }

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == mainHandler.looper) block() else mainHandler.post(block)
    }

    private fun safePlayer(op: () -> Unit) {
        try { op() } catch (failure: Exception) { reportPlayerFailure(failure) }
    }

    private fun reportPlayerFailure(failure: Exception) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastFailureReportMs > 5_000L) {
            lastFailureReportMs = now
            com.local.listentomusic.diagnostics.CrashReports.recordRecoverable("stack-player", failure)
        }
    }

    private fun releaseVoice(voice: Voice) {
        cancelEntryWake(voice)
        stopEntryTrace(voice)
        detachVideo(voice)
        safePlayer { voice.player.stop() }
        safePlayer { voice.player.release() }
    }

    private fun detachVideo(voice: Voice) {
        voice.videoOwner = null
        voice.videoView?.let { view -> safePlayer { view.player = null } }
        voice.videoView = null
        val preview = voice.videoPreview
        voice.videoPreview = null
        voice.tileClock.clear()
        voice.catchFirstTile = true
        preview?.let { safePlayer { it.release() } }
    }

    private fun failVideo(voice: Voice, failure: Exception) {
        voice.videoUnavailable = true
        detachVideo(voice)
        val index = slots.indexOfFirst { it.file.path == voice.file.path }
        if (index >= 0) slots[index] = slots[index].copy(videoUnavailable = true)
        com.local.listentomusic.diagnostics.CrashReports.recordRecoverable("stack-video-tile", failure)
        publish()
    }

    /** Presentation only: no duplicate audio, primary reload or quality constraint. */
    fun attachVideo(path: String, owner: Any, view: androidx.media3.ui.PlayerView?) = onMain {
        val voice = voices.firstOrNull { it.file.path == path } ?: return@onMain
        if (view == null) {
            if (voice.videoOwner === owner) detachVideo(voice)
        } else if (!released && !voice.videoUnavailable) {
            if (voice.videoOwner === owner && voice.videoView === view) return@onMain
            voice.videoView?.let { old -> safePlayer { old.player = null } }
            voice.videoOwner = owner
            voice.videoView = view
            try {
                val preview = voice.videoPreview ?: createVideoPreview(voice).also { voice.videoPreview = it }
                view.player = preview
            } catch (failure: Exception) {
                failVideo(voice, failure)
            }
        }
    }

    private fun createVideoPreview(voice: Voice): ExoPlayer {
        val preview = ExoPlayer.Builder(context, DefaultRenderersFactory(context).setEnableDecoderFallback(true))
            .setLoadControl(DefaultLoadControl.Builder().setBufferDurationsMs(1_500, 6_000, 100, 200)
                .setTargetBufferBytes(4 * 1024 * 1024).setPrioritizeTimeOverSizeThresholds(true).build())
            .build()
        try {
            preview.trackSelectionParameters = preview.trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true).setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
            preview.volume = 0f
            // This player is dedicated to one silent tile. The primary keeps its Ambient listener.
            val tileClock = StackTileClock()
            voice.tileClock = tileClock
            if (voice.file.clipStartMs == 0L) {
                preview.setVideoFrameMetadataListener { ptsUs, releaseNs, _, _ -> tileClock.frame(ptsUs, releaseNs) }
            }
            preview.addListener(object : Player.Listener {
                override fun onRenderedFirstFrame() { if (voice.videoPreview === preview) voice.videoFrames++ }
                override fun onPlayerError(error: PlaybackException) {
                    if (!released && voice.videoPreview === preview) failVideo(voice, error)
                }
            })
            preview.setMediaItem(voice.file.toMediaItem(), boundedSeek(voicePosition(voice.file, position()), knownDuration(voice.file)))
            preview.playbackParameters = main.playbackParameters.withSpeed(tileBaseSpeed(voice))
            preview.playWhenReady = tileShouldPlay(voice)
            preview.prepare()
            return preview
        } catch (failure: Exception) { preview.release(); throw failure }
    }

    /** Transport commands are deliberate. The periodic drift cooldown must not eat a small seek. */
    private fun seekAttachedVideo(voice: Voice, targetMs: Long, nowMs: Long) {
        val preview = voice.videoPreview ?: return
        safePlayer {
            voice.tileClock.clear()
            voice.catchFirstTile = true
            if (preview.currentPosition != targetMs) {
                preview.seekTo(targetMs)
                voice.lastVideoSeekMs = nowMs
            }
        }
    }

    private fun setVoiceReadyToPlay(voice: Voice, ready: Boolean) {
        voice.player.playWhenReady = ready
        val preview = voice.videoPreview ?: return
        safePlayer {
            if (preview.playWhenReady != ready) preview.playWhenReady = ready
        }
    }

    private fun tileBaseSpeed(voice: Voice): Float =
        (main.playbackParameters.speed * (slots.firstOrNull { it.file.path == voice.file.path }?.alignmentScale ?: 1.0)).toFloat()

    private fun tileShouldPlay(voice: Voice): Boolean = playing && !gated &&
        if (liveMix) main.isPlaying && voiceInWindow(voice, position()) else voice.player.playWhenReady

    private fun syncVideo(voice: Voice, nowMs: Long) {
        val preview = voice.videoPreview ?: return
        if (nowMs - voice.lastVideoSyncMs < 250L) return
        voice.lastVideoSyncMs = nowMs
        preview.playWhenReady = tileShouldPlay(voice)
        val base = tileBaseSpeed(voice)
        val moving = preview.playWhenReady && main.isPlaying && preview.playbackState == Player.STATE_READY
        val before = SystemClock.elapsedRealtimeNanos()
        val targetMs = boundedSeek(voicePosition(voice.file, position()), knownDuration(voice.file))
        val reported = preview.currentPosition
        if (!stackClockPairReliable(SystemClock.elapsedRealtimeNanos() - before, maxOf(base, preview.playbackParameters.speed).toDouble())) return
        val shown = voice.tileClock.positionMs(System.nanoTime(), preview.playbackParameters.speed, reported)
        val needsFirstSeek = if (moving && voice.catchFirstTile && shown != null) {
            voice.catchFirstTile = false
            kotlin.math.abs(targetMs - shown) >= 250L
        } else false
        if (moving && (needsFirstSeek ||
                shouldRealignStackVideo(reported, targetMs, true, nowMs - voice.lastVideoSeekMs))) {
            // One catch-up on attachment/transport (not on each rendered frame). Keep the
            // existing cooldown for large later seeks; ordinary differences only steer this tile.
            voice.tileClock.clear()
            voice.lastVideoSeekMs = nowMs
            preview.seekTo(targetMs)
        } else {
            val speed = if (moving) stackTileSpeed(base, targetMs, shown ?: reported, preview.videoFormat?.frameRate ?: 0f) else base
            if (preview.playbackParameters.speed != speed) preview.playbackParameters = preview.playbackParameters.withSpeed(speed)
        }
    }

    private fun createVoice(file: MediaFile, side: StackAudioSide = StackAudioSide.STEREO): Voice? {
        val route = StackSideRoute(side)
        var engine: ExoPlayer? = null
        return runCatching {
            (companionFactory?.invoke(context) ?: newStackAudioPlayer(context, route)).also { engine = it }.also { engine ->
                engine.trackSelectionParameters = engine.trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true).build()
                engine.repeatMode = Player.REPEAT_MODE_OFF
                engine.skipSilenceEnabled = false
                engine.setMediaItem(file.toMediaItem())
                engine.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_BUFFERING) {
                            onMain {
                                val voice = voices.firstOrNull { it.player === engine }
                                if (voice != null) {
                                    if (voice.bufferingSinceMs == 0L) voice.bufferingSinceMs = SystemClock.elapsedRealtime()
                                    if (voice.lateJoin.pending && voice.player.playWhenReady)
                                        setVoiceReadyToPlay(voice, false)
                                }
                            }
                        }
                        if (playbackState != Player.STATE_READY) return
                        onMain { onVoiceReady(engine) }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        // Same pattern as Parallel layers: mutate on the main looper only.
                        onMain {
                            if (released || !active) return@onMain
                            val failed = voices.firstOrNull { it.player === engine } ?: return@onMain
                            voices.remove(failed)
                            releaseVoice(failed)
                            val index = slots.indexOfFirst { it.file.path == failed.file.path }
                            if (index >= 0) slots[index] = slots[index].copy(error = "Playback unavailable")
                            // Fewer than two healthy tracks is normal single-track playback.
                            if (slots.count { it.error == null } < 2) {
                                stop(clearMain = false)
                            } else {
                                if (gated) tryOpenStartGate()
                                publish()
                                onLevelsChanged()
                            }
                        }
                    }
                })
                engine.prepare()
            }.let { Voice(file, it, route) }
        }.getOrElse { engine?.release(); null }
    }

    private fun boundedSeek(positionMs: Long, durationMs: Long): Long =
        if (durationMs > 0L) positionMs.coerceIn(0L, durationMs) else positionMs.coerceAtLeast(0L)

    private fun voicePosition(file: MediaFile, masterMs: Long): Long =
        slots.firstOrNull { it.file.path == file.path }?.let { stackMappedPosition(masterMs, it) } ?: masterMs

    private fun voiceInWindow(voice: Voice, masterMs: Long): Boolean {
        val target = voicePosition(voice.file, masterMs)
        val duration = knownDuration(voice.file)
        return target >= 0L && (duration <= 0L || target < duration)
    }

    /** Rate trim is relative to the master's own speed; pitch always follows the master. */
    private fun applyRate(voice: Voice, trim: Float) {
        val base = main.playbackParameters
        val scale = slots.firstOrNull { it.file.path == voice.file.path }?.alignmentScale ?: 1.0
        val next = PlaybackParameters((base.speed * trim * scale).toFloat(), base.pitch)
        voice.rateTrim = trim
        if (voice.player.playbackParameters != next) setRateParameters(voice.player, next)
    }

    /** Park a voice exactly on its target so the gate or entry logic can start it on time. */
    private fun parkVoice(voice: Voice, masterMs: Long, nowMs: Long, alwaysSeek: Boolean, leadMs: Long = 0L) {
        val target = boundedSeek(voicePosition(voice.file, masterMs) + leadMs, knownDuration(voice.file))
        setVoiceReadyToPlay(voice, false)
        if (alwaysSeek || kotlin.math.abs(voice.player.currentPosition - target) > STACK_START_ALIGNMENT_MS) {
            voice.player.seekTo(target)
            if (alwaysSeek) seekAttachedVideo(voice, target, nowMs)
        }
        applyRate(voice, 1f)
        voice.resetDrift(nowMs)
    }

    private fun setMainPlayWhenReady(value: Boolean) {
        if (main.playWhenReady == value) return
        internalMainChange = true
        try { main.playWhenReady = value } finally { internalMainChange = false }
    }

    private fun cancelEntryWake(voice: Voice) {
        voice.entryWake?.let(mainHandler::removeCallbacks)
        voice.entryWake = null
        voice.entryWakeAtMs = 0L
    }

    private fun traceEntry(event: String, voice: Voice? = null, target: Long = -1L, position: Long = -1L) {
        if (traceStackRejoin()) {
            Log.d(STACK_REJOIN_TAG, "event=$event voice=${voice?.let(voices::indexOf) ?: -1} " +
                "target=$target position=$position bootNs=${SystemClock.elapsedRealtimeNanos()}")
        }
    }

    private fun stopEntryTrace(voice: Voice) {
        voice.traceEntryUntilMs = 0L
        voice.route.entryClock.requested = false
        voice.route.entryClock.clear()
    }

    /** The normal 50 ms tick can miss a 5 ms entry window. Always re-read both clocks at wake. */
    private fun wakeForEntry(voice: Voice, delayMs: Long) {
        val due = SystemClock.uptimeMillis() + delayMs.coerceAtMost(500L)
        if (voice.entryWake != null && kotlin.math.abs(due - voice.entryWakeAtMs) <= 2L) return
        cancelEntryWake(voice)
        val wake = Runnable {
            voice.entryWake = null
            if (playing && !gated && !released && main.isPlaying && voice.lateJoin.pending &&
                voice in voices && !voice.player.playWhenReady) syncVoices(listOf(voice))
        }
        voice.entryWake = wake
        voice.entryWakeAtMs = due
        mainHandler.postAtTime(wake, due)
    }

    /** Hold every player until all of them can produce audio at the same instant. */
    private fun armStartGate(requestedMaster: Long? = null, seekChanged: Set<String> = emptySet()) {
        if (!playing || !active) return
        primarySide.entryClock.requested = false
        val master = requestedMaster ?: position()
        anchorMs = master
        anchorTimeMs = SystemClock.elapsedRealtime()
        gateDeadlineMs = SystemClock.elapsedRealtime() + STACK_START_GATE_TIMEOUT_MS
        armingGate = true
        try {
            setMainPlayWhenReady(false)
            if (liveMix) return
            voices.toList().forEach { voice -> safePlayer {
                cancelEntryWake(voice)
                stopEntryTrace(voice)
                parkVoice(voice, master, anchorTimeMs, alwaysSeek = voice.file.path in seekChanged)
            } }
        } finally { armingGate = false }
    }

    private fun tryOpenStartGate() {
        if (!gated || armingGate || recoveringPrimaryVideo || released || !active) return
        if (!playing) { gateDeadlineMs = 0L; return }
        if (main.playerError != null) { pause(); return }
        if (main.playbackState == Player.STATE_ENDED) {
            gateDeadlineMs = 0L
            onPrimaryEnded()
            return
        }
        val master = position()
        val joining = if (liveMix) emptyList() else voices.filter { voiceInWindow(it, master) }
        val expired = SystemClock.elapsedRealtime() >= gateDeadlineMs
        if (!stackStartGateCanOpen(main.playbackState == Player.STATE_READY,
                joining.all { it.player.playbackState == Player.STATE_READY }, expired)) return
        gateDeadlineMs = 0L
        val nowMs = SystemClock.elapsedRealtime()
        anchorMs = master
        anchorTimeMs = nowMs
        // Late voices (gate timeout) stay parked; the entry logic starts them on time.
        joining.forEach { voice ->
            voice.lateJoin.onGroupRelease(voice.player.playbackState == Player.STATE_READY)
            if (voice.lateJoin.pending) traceEntry("parked-after-deadline", voice, master)
        }
        entryEpochNs = SystemClock.elapsedRealtimeNanos()
        primarySide.entryClock.requested = joining.any { it.lateJoin.pending }
        joining.filter { it.player.playbackState == Player.STATE_READY }.forEach { voice ->
            safePlayer {
                applyRate(voice, 1f)
                voice.resetDrift(nowMs)
                setVoiceReadyToPlay(voice, true)
            }
        }
        // Only the actual primary can be asked to play to its own EOF.
        val primaryDuration = slots.firstOrNull { it.file.path == primaryPath }?.let { knownDuration(it.file) } ?: 0L
        setMainPlayWhenReady(primaryDuration <= 0L || master < primaryDuration)
        publish()
    }

    private fun onVoiceReady(player: ExoPlayer) {
        if (released || !active) return
        val readyVoice = voices.firstOrNull { it.player === player } ?: return
        readyVoice.bufferingSinceMs = 0L
        // A primary video failure can demote its file to a healthy audio-only voice.
        // Clear the failure only after that exact file actually reaches READY.
        val index = slots.indexOfFirst { it.file.path == readyVoice.file.path }
        if (index >= 0 && slots[index].error != null && player.playerError == null &&
            player.currentMediaItem?.mediaId == readyVoice.file.path) {
            slots[index] = slots[index].copy(error = null)
            onLevelsChanged()
            publish()
        }
        if (gated) { tryOpenStartGate(); return }
        if (!playing) { publish(); return }
        if (!main.isPlaying) return
        syncVoices(listOf(readyVoice))
    }

    private fun syncVoices(batch: List<Voice>) {
        if (liveMix || batch.isEmpty()) return
        // The session's end is shared. Read it once, outside the timed pair, not once per companion.
        val duration = sessionDuration()
        visitStackClockPairs(batch, SystemClock::elapsedRealtimeNanos, { position(duration) },
            { it.player.currentPosition }, ::reportPlayerFailure) { voice, master, current, span ->
            syncVoice(voice, master, current, span, SystemClock.elapsedRealtime())
        }
    }

    /** Single place where a running voice is started, parked, trimmed or (rarely) seeked. */
    private fun syncVoice(voice: Voice, masterMs: Long, current: Long, spanNs: Long, nowMs: Long) {
        val slot = slots.firstOrNull { it.file.path == voice.file.path } ?: return
        // QA only: collect both existing sink readings, never change the rate or audio bytes.
        if (voice.traceEntryUntilMs != 0L) {
            if (nowMs >= voice.traceEntryUntilMs) {
                stopEntryTrace(voice)
                if (voices.none { it.lateJoin.pending || it.traceEntryUntilMs != 0L }) primarySide.entryClock.requested = false
            } else if (nowMs >= voice.traceEntryNextMs) {
                voice.traceEntryNextMs = nowMs + 100L
                val p = primarySide.entryClock.last
                val v = voice.route.entryClock.last
                if (p != null && v != null) Log.d(STACK_REJOIN_TAG,
                    "pair voice=${voices.indexOf(voice)} bootNs=${SystemClock.elapsedRealtimeNanos()} " +
                        "pUs=${p.mediaUs} pNs=${p.atNs} vUs=${v.mediaUs} vNs=${v.atNs} " +
                        "pRate=$clockSpeed vRate=${voice.player.playbackParameters.speed} scale=${slot.alignmentScale} offsetUs=${slot.alignmentOffsetUs}")
            }
        }
        val maxSpeed = maxOf(clockSpeed * slot.alignmentScale, voice.player.playbackParameters.speed.toDouble())
        if (!stackClockPairReliable(spanNs, maxSpeed)) {
            // Don't turn a scheduling pause into a seek or leave an old speed correction running blind.
            voice.hasDrift = false
            voice.dwell.reset()
            if (voice.rateTrim != 1f) applyRate(voice, 1f)
            return
        }
        val duration = knownDuration(voice.file)
        val entryMaster = if (voice.lateJoin.pending && !voice.player.playWhenReady) {
            val fallback = anchorMs + ((nowMs - anchorTimeMs) * clockSpeed.toDouble()).toLong()
            primarySide.entryClock.position(masterMs, fallback, SystemClock.elapsedRealtimeNanos(), entryEpochNs, clockSpeed)
        } else masterMs
        val rawTarget = stackMappedPosition(entryMaster, slot)
        if (duration > 0L && rawTarget >= duration) {
            if (voice.player.playWhenReady) setVoiceReadyToPlay(voice, false)
            return
        }
        if (!voice.player.playWhenReady) {
            if (voice.player.playbackState != Player.STATE_READY) return
            if (voice.lateJoin.pending) {
                when (val step = voice.lateJoin.next(current, rawTarget, clockSpeed * slot.alignmentScale,
                        voice.seekLeadMs, duration)) {
                    is StackLateJoin.Action.Seek -> {
                        cancelEntryWake(voice)
                        traceEntry("catchup-seek", voice, step.toMs, current)
                        voice.player.seekTo(step.toMs)
                    }
                    is StackLateJoin.Action.Wait -> wakeForEntry(voice, step.wallMs)
                    StackLateJoin.Action.Play -> {
                        cancelEntryWake(voice)
                        traceEntry("catchup-play", voice, rawTarget, current)
                        if (traceStackRejoin()) {
                            Log.d(STACK_REJOIN_TAG, "entry-clock reported=$masterMs projected=$entryMaster sampleUs=${primarySide.entryClock.last?.mediaUs}")
                            voice.route.entryClock.clear()
                            voice.route.entryClock.requested = true
                            voice.traceEntryUntilMs = nowMs + 950L
                            voice.traceEntryNextMs = nowMs
                        }
                        applyRate(voice, 1f)
                        voice.resetDrift(nowMs)
                        setVoiceReadyToPlay(voice, true)
                    }
                }
                return
            }
            val gap = current - rawTarget // > 0: parked ahead, waiting for the master
            val desired = boundedSeek(rawTarget + voice.seekLeadMs, duration)
            if (rawTarget >= 0L && kotlin.math.abs(gap) >= STACK_HARD_RESYNC_MS &&
                kotlin.math.abs(current - desired) >= STACK_HARD_RESYNC_MS
            ) {
                voice.player.seekTo(desired)
                return
            }
            if (gap <= STACK_ENTRY_LEAD_MS) {
                applyRate(voice, 1f)
                voice.resetDrift(nowMs)
                setVoiceReadyToPlay(voice, true)
            }
            return
        }
        if (rawTarget < 0L) {
            setVoiceReadyToPlay(voice, false)
            voice.player.seekTo(0L)
            return
        }
        if (!voice.player.isPlaying) {
            // Buffering: settle time counts from when audio actually flows again.
            voice.settleUntilMs = nowMs + STACK_SETTLE_MS
            return
        }
        if (voice.lateJoin.pending) {
            voice.lateJoin.joined()
            if (voices.none { it.lateJoin.pending || it.traceEntryUntilMs != 0L }) primarySide.entryClock.requested = false
        }
        if (nowMs < voice.settleUntilMs) return

        val drift = (current - rawTarget).toDouble()
        voice.driftEma = if (voice.hasDrift) voice.driftEma * 0.6 + drift * 0.4 else drift
        voice.hasDrift = true
        voice.noise.add(drift)
        val sigma = voice.noise.sigmaMs()
        voice.noiseSigmaMs = sigma ?: -1.0
        voice.deadbandMs = stackAdaptiveDeadbandMs(sigma)
        if (voice.measuringSeekResidual) {
            voice.seekLeadMs = stackNextSeekLead(voice.seekLeadMs, drift)
            voice.measuringSeekResidual = false
        }
        when (stackSyncActionFor(voice.driftEma, nowMs - voice.lastSeekMs, voice.deadbandMs)) {
            StackSyncAction.SEEK -> {
                applyRate(voice, 1f)
                voice.controlledSeekUntilMs = nowMs + STACK_CONTROLLED_SEEK_GRACE_MS
                voice.player.seekTo(boundedSeek(rawTarget + voice.seekLeadMs, duration))
                voice.lastSeekMs = nowMs
                voice.measuringSeekResidual = true
                voice.resetDrift(nowMs)
            }
            StackSyncAction.RATE -> {
                // A small drift must persist before the first trim, so a noise spike cannot start one.
                val confirmed = if (voice.rateTrim == 1f && needsDwell(voice.driftEma))
                    voice.dwell.confirm(true, if (voice.driftEma > 0.0) 1 else -1) else true
                if (confirmed && nowMs - voice.lastRateMs >= STACK_RATE_UPDATE_MS) {
                    voice.lastRateMs = nowMs
                    val trim = stackRateTrimFor(voice.driftEma, voice.deadbandMs)
                    if (trim != voice.rateTrim && stackTrimWorthApplying(voice.rateTrim, trim)) applyRate(voice, trim)
                }
            }
            StackSyncAction.NONE -> {
                voice.dwell.confirm(false)
                // Hysteresis: only drop the trim once comfortably inside the dead zone.
                if (voice.rateTrim != 1f && stackTrimShouldRelease(voice.driftEma, voice.deadbandMs)) {
                    applyRate(voice, 1f)
                }
            }
        }
    }

    fun setOffsets(offsets: Map<String, Long>) {
        setAlignments(offsets.mapValues { StackAlignment(it.value, 1.0, true) })
    }

    fun setAlignments(alignments: Map<String, StackAlignment>, fromReview: Boolean = false) {
        if (!active) return
        val changed = mutableSetOf<String>()
        val reviewed = mutableSetOf<String>()
        for (i in slots.indices) {
            val slot = slots[i]
            alignments[slot.file.path]?.let { value ->
                if (!value.confident || !value.offsetUs.isFinite() || value.timeScale !in .97..1.03) return@let
                val isPrimary = slot.file.path == primaryPath
                if (!isPrimary) reviewed += slot.file.path
                val next = if (isPrimary) 0L else value.offsetMs.coerceIn(-30_000L, 30_000L)
                val scale = if (isPrimary) 1.0 else value.timeScale
                val offsetUs = if (isPrimary) 0.0 else value.offsetUs.coerceIn(-30_000_000.0, 30_000_000.0)
                if (next != slot.offsetMs || scale != slot.alignmentScale ||
                    offsetUs != (slot.alignmentOffsetUs ?: slot.offsetMs * 1000.0)) {
                    slots[i] = slot.copy(offsetMs = next, alignmentScale = scale, alignmentOffsetUs = offsetUs)
                    changed += slot.file.path
                }
            }
        }
        // A zero suggestion can be correct while its separately decoded tile is stale.
        // Only snap accepted, attached tiles. Leave an unchecked or unmatched take alone.
        val unchangedTiles = voices.filter {
            it.videoPreview != null && it.file.path in reviewed && it.file.path !in changed
        }
        // Play together restores a map (including zeros) before the players resolve
        // track lengths. Stopping them then makes the very first scan see empty files.
        // Only Review starts a shared stream; manual edits can update an existing one.
        val tryLive = (fromReview || liveMix) && reviewed.isNotEmpty() && useLiveMix()
        if (changed.isEmpty() && unchangedTiles.isEmpty() && (!tryLive || liveMix)) return
        val master = position()
        val nowMs = SystemClock.elapsedRealtime()
        unchangedTiles.forEach { voice ->
            seekAttachedVideo(voice, boundedSeek(voicePosition(voice.file, master), knownDuration(voice.file)), nowMs)
        }
        if (tryLive || liveMix) {
            if (!liveMix || changed.isNotEmpty()) replaceMix(tryLive, master)
            return
        }
        if (changed.isEmpty()) return
        if (playing) {
            // Apply is one group transition. Do not let the reference advance
            // while an individually parked singer seeks and fills its buffer.
            armStartGate(master, changed)
            tryOpenStartGate()
        } else {
            voices.filter { it.file.path in changed }.forEach { voice ->
                safePlayer { parkVoice(voice, master, nowMs, alwaysSeek = true) }
            }
        }
        publish()
    }

    private fun knownDuration(file: MediaFile): Long {
        val live = if (file.path == primaryPath) main.duration
            else voices.firstOrNull { it.file.path == file.path }?.player?.duration ?: C.TIME_UNSET
        if (live > 0L && live != C.TIME_UNSET) return live
        if (liveMix) slots.firstOrNull { it.file.path == file.path && it.resolvedDurationMs > 0L }?.let { return it.resolvedDurationMs }
        return file.durationMs.coerceAtLeast(0L)
    }

    private fun sessionDuration(): Long =
        slots.asSequence().filter { it.error == null }
            .maxOfOrNull { stackTimelineEnd(it, knownDuration(it.file)) } ?: 0L

    fun start(files: List<MediaFile>, sides: Map<String, StackAudioSide> = emptyMap()): Boolean {
        if (released) return false
        val unique = files.distinctBy { it.path }
        if (unique.size !in 2..StackPlayback.MAX_TRACKS || unique.size != files.size || unique.any { !valid(it) }) return false
        val prepared = mutableListOf<Voice>()
        for (file in unique.drop(1)) {
            val voice = createVoice(file, sides[file.path] ?: StackAudioSide.STEREO) ?: run { prepared.forEach(::releaseVoice); return false }
            prepared += voice
        }
        // Allocation/initial setup can fail under decoder pressure. Keep the
        // working session until every replacement companion has been staged.
        stop(clearMain = false)
        previousRepeat = main.repeatMode
        previousShuffle = main.shuffleModeEnabled
        slots += unique.map { StackSlot(it, side = sides[it.path] ?: StackAudioSide.STEREO) }
        voices += prepared
        primaryPath = unique.first().path
        primarySide.position = slots.first().side
        anchorMs = 0L
        anchorTimeMs = SystemClock.elapsedRealtime()
        clockSpeed = main.playbackParameters.speed
        loopEnabled = STACK_LOOP_DEFAULT
        internalMainChange = true
        try {
            main.repeatMode = Player.REPEAT_MODE_OFF
            main.shuffleModeEnabled = false
            main.playWhenReady = false
            main.setMediaItem(unique.first().toMediaItem(), 0L)
            main.prepare()
        } catch (_: Exception) {
            stop(clearMain = false)
            return false
        } finally { internalMainChange = false }
        playing = true
        val nowMs = SystemClock.elapsedRealtime()
        voices.toList().forEach { voice -> safePlayer { voice.player.playWhenReady = false; voice.resetDrift(nowMs) } }
        armStartGate()
        onLevelsChanged()
        publish()
        startTicker()
        return true
    }

    fun add(file: MediaFile): Boolean {
        if (released || !active || !canAddStackTrack(slots, file) || !valid(file)) return false
        val voice = createVoice(file) ?: return false
        if (liveMix) replaceMix(false)
        val master = position()
        slots += StackSlot(file)
        voices += voice
        // Park slightly ahead; the entry logic starts it the moment the master catches up.
        voice.player.playWhenReady = false
        voice.player.seekTo(boundedSeek(master + voice.seekLeadMs, knownDuration(file)))
        applyRate(voice, 1f)
        voice.resetDrift(SystemClock.elapsedRealtime())
        onLevelsChanged()
        publish()
        return true
    }

    fun remove(path: String) {
        val index = slots.indexOfFirst { it.file.path == path }
        if (index < 0) return
        if (liveMix) replaceMix(false)
        if (slots.size == 1) { stop(clearMain = true); return }
        if (slots.size == 2) {
            val resume = playing
            if (path == primaryPath) {
                val survivor = slots.first { it.file.path != path }
                if (!setPrimary(survivor.file.path)) { stop(clearMain = true); return }
            }
            stop(clearMain = false)
            // Leaving Stack mode must not leave the surviving primary paused by
            // the synchronisation gate used while promoting it.
            if (resume && main.currentMediaItem != null) main.play()
            return
        }
        if (path == primaryPath) {
            val now = position()
            val replacement = slots.firstOrNull {
                it.file.path != path && it.error == null && (knownDuration(it.file) <= 0L || now < knownDuration(it.file))
            }
            if (replacement == null || !setPrimary(replacement.file.path)) {
                stop(clearMain = true)
                return
            }
        }
        slots.removeAll { it.file.path == path }
        voices.firstOrNull { it.file.path == path }?.let { voices.remove(it); releaseVoice(it) }
        if (gated) tryOpenStartGate()
        onLevelsChanged()
        publish()
    }

    fun setPrimary(path: String): Boolean = setPrimary(path, requestedMasterMs = null)

    private fun setPrimary(path: String, requestedMasterMs: Long?): Boolean {
        if (path == primaryPath) return true
        val target = slots.firstOrNull { it.file.path == path } ?: return false
        val replacement = voices.firstOrNull { it.file.path == path } ?: return false
        val old = slots.firstOrNull { it.file.path == primaryPath }?.file ?: return false
        val now = requestedMasterMs ?: position()
        val promotedPosition = stackMappedPosition(now, target)
        if (promotedPosition < 0L) return false // The take has not started yet.
        val targetDuration = knownDuration(target.file)
        if (targetDuration > 0L && promotedPosition >= targetDuration) return false
        val rebased = stackRebaseMappings(slots, target)
        // Reject an unsupported rebase before touching players; never silently clamp a map.
        if (rebased.any { !it.hasSupportedAlignment() }) return false
        if (liveMix) replaceMix(false, now)
        voices.toList().forEach { voice -> safePlayer { voice.player.pause() } }
        internalMainChange = true
        try {
            detachVideo(replacement)
            replacement.videoUnavailable = false
            replacement.videoFrames = 0
            replacement.route.position = slots.first { it.file.path == old.path }.side
            primarySide.position = target.side
            replacement.player.setMediaItem(old.toMediaItem(), boundedSeek(now, knownDuration(old)))
            replacement.player.prepare()
            replacement.file = old
            main.playWhenReady = false
            main.setMediaItem(target.file.toMediaItem(), boundedSeek(promotedPosition, knownDuration(target.file)))
            main.prepare()
            primaryPath = path
            for (i in slots.indices) slots[i] = rebased[i].copy(
                videoUnavailable = if (slots[i].file.path == old.path || slots[i].file.path == path) false else slots[i].videoUnavailable)
            anchorMs = promotedPosition
            anchorTimeMs = SystemClock.elapsedRealtime()
            replacement.player.playWhenReady = false
        } catch (_: Exception) {
            stop(clearMain = false)
            return false
        } finally { internalMainChange = false }
        val nowMs = SystemClock.elapsedRealtime()
        voices.toList().forEach { voice -> safePlayer { applyRate(voice, 1f); voice.resetDrift(nowMs) } }
        if (playing) armStartGate()
        onLevelsChanged()
        publish()
        return true
    }

    fun setVolume(path: String, level: Float) = edit(path) { it.copy(volume = if (level.isFinite()) level.coerceIn(0f, 1f) else 0f) }
    fun setSide(path: String, side: StackAudioSide) {
        val route = if (path == primaryPath) primarySide else voices.firstOrNull { it.file.path == path }?.route ?: return
        if (!route.supported && side != StackAudioSide.STEREO) return
        if (!liveMix || path != primaryPath) route.position = side
        edit(path) { it.copy(side = side) }
    }
    fun toggleMute(path: String) = edit(path) { it.copy(muted = !it.muted) }
    fun toggleSolo(path: String) = edit(path) { it.copy(solo = !it.solo) }
    private fun edit(path: String, change: (StackSlot) -> StackSlot) {
        val index = slots.indexOfFirst { it.file.path == path }
        if (index < 0) return
        slots[index] = change(slots[index])
        if (liveMix) {
            // Media3 can already have several seconds of the old mix in its queue.
            // Coalesce slider moves and reopen once at the current playhead.
            levelRefresh?.cancel()
            levelRefresh = scope.launch {
                delay(80L)
                levelRefresh = null
                if (liveMix) replaceMix(true)
            }
        }
        onLevelsChanged()
        publish()
    }

    fun position(): Long = position(sessionDuration())

    private fun position(duration: Long): Long {
        // Media3 acknowledges seeks asynchronously; the barrier must retain the
        // requested timeline, not replace it with a stale pre-seek position.
        if (gated) return boundedSeek(anchorMs, duration)
        val fallback = if (playing && !gated) {
            anchorMs + ((SystemClock.elapsedRealtime() - anchorTimeMs) * clockSpeed).toLong()
        } else anchorMs
        val primaryAvailable = main.currentMediaItem?.mediaId == primaryPath &&
            main.playbackState != Player.STATE_IDLE
        return boundedSeek(stackMasterPosition(main.currentPosition, fallback, primaryAvailable), duration)
    }

    fun play() {
        if (!active) return
        if (anchorMs >= sessionDuration() && sessionDuration() > 0L) seek(0L)
        if (playing) return
        playing = true
        tickerWake.trySend(Unit)
        anchorTimeMs = SystemClock.elapsedRealtime()
        val master = position()
        val nowMs = SystemClock.elapsedRealtime()
        voices.toList().forEach { voice -> safePlayer { parkVoice(voice, master, nowMs, alwaysSeek = false) } }
        armStartGate()
        publish()
    }

    fun pause() {
        if (!active) return
        primarySide.entryClock.requested = false
        anchorMs = position()
        playing = false
        gateDeadlineMs = 0L
        voices.toList().forEach { voice -> safePlayer {
            cancelEntryWake(voice)
            stopEntryTrace(voice)
            setVoiceReadyToPlay(voice, false)
        } }
        internalMainChange = true
        try { main.pause() } finally { internalMainChange = false }
        publish()
    }

    fun seek(targetMs: Long) = seekAll(targetMs, primaryEvent = false)

    private fun seekAll(targetMs: Long, primaryEvent: Boolean) {
        if (!active) return
        val plan = stackSeekPlan(targetMs, sessionDuration(), primaryEvent)
        val primaryDuration = slots.firstOrNull { it.file.path == primaryPath }?.let { knownDuration(it.file) } ?: 0L
        if (plan.seekPrimary && primaryDuration > 0L && plan.positionMs >= primaryDuration) {
            val survivor = slots.asSequence().filter { it.file.path != primaryPath && it.error == null }
                .filter { stackMappedPosition(plan.positionMs, it) >= 0L &&
                    (knownDuration(it.file) <= 0L || stackMappedPosition(plan.positionMs, it) < knownDuration(it.file)) }
                .maxByOrNull { stackTimelineEnd(it, knownDuration(it.file)) }
            if (survivor != null) {
                // Media3 clamps a seek past this primary's EOF. Promote using
                // the requested timeline BEFORE that clamped clock can replace it.
                if (setPrimary(survivor.file.path, plan.positionMs)) return
                // Unsupported rebases must keep the old bounded seek fallback,
                // not silently discard the action or clamp another slot's map.
            }
        }
        anchorMs = plan.positionMs
        tickerWake.trySend(Unit)
        anchorTimeMs = SystemClock.elapsedRealtime()
        val nowMs = SystemClock.elapsedRealtime()
        voices.toList().forEach { voice ->
            safePlayer { parkVoice(voice, anchorMs, nowMs, alwaysSeek = !primaryEvent) }
        }
        if (plan.seekPrimary) {
            val duration = sessionDuration()
            internalMainChange = true
            try { main.seekTo(boundedSeek(anchorMs, duration)) } finally { internalMainChange = false }
        }
        if (playing) armStartGate(plan.positionMs)
        publish()
    }

    fun onMainPlayChanged(ready: Boolean) {
        if (!active || internalMainChange) return
        // Media3 may finish dispatching the previous item's callbacks after an
        // EOF promotion has already changed the primary and opened its gate.
        if (ready != main.playWhenReady) return
        if (gated) {
            // An external Play request must still respect the readiness barrier.
            // False is also emitted by our own gate, sometimes after a reentrant
            // Media3 callback returns. User Pause is intercepted as a command by
            // PlaybackService, even when an already-parked player emits no event.
            if (ready) { setMainPlayWhenReady(false); tryOpenStartGate() }
            return
        }
        if (ready) play() else pause()
    }

    fun onMainSeek() {
        if (active && !internalMainChange) seekAll(main.currentPosition, primaryEvent = true)
    }

    fun onMainReady() {
        if (!active) return
        if (gated) tryOpenStartGate() else if (!playing) publish()
    }

    fun onMainIsPlayingChanged(isPlaying: Boolean) {
        if (!active || !playing || gated || internalMainChange) return
        if (!isPlaying && main.playbackState == Player.STATE_ENDED && !internalMainChange) {
            onPrimaryEnded()
            return
        }
        val master = position()
        val nowMs = SystemClock.elapsedRealtime()
        anchorMs = master
        anchorTimeMs = nowMs
        if (!isPlaying) {
            voices.toList().forEach { voice -> safePlayer { voice.player.pause() } }
            // A primary stall would otherwise let companions race ahead; regroup instead.
            if (main.playWhenReady && main.playbackState == Player.STATE_BUFFERING) armStartGate()
            publish()
            return
        }
        syncVoices(voices.toList())
        publish()
    }

    fun onMainSpeedChanged() {
        if (!active || internalMainChange) return
        entryEpochNs = SystemClock.elapsedRealtimeNanos()
        anchorMs = position()
        anchorTimeMs = SystemClock.elapsedRealtime()
        clockSpeed = main.playbackParameters.speed
        val nowMs = SystemClock.elapsedRealtime()
        voices.toList().forEach { voice -> safePlayer { applyRate(voice, 1f); voice.resetDrift(nowMs) } }
    }

    fun onMainMediaChanged(path: String?) {
        if (path != main.currentMediaItem?.mediaId) return // Reentrant callback for the retired item.
        if (active && !internalMainChange && path != primaryPath) stop(clearMain = false)
    }

    fun onPrimaryError(error: PlaybackException? = null) {
        if (!active) return
        if (liveMix) {
            // A failing companion read is not proof the leader's video is bad.
            Log.w(STACK_REJOIN_TAG, "Returning to individual streams after live mix failure", error)
            replaceMix(false)
            return
        }
        if (error != null) com.local.listentomusic.diagnostics.CrashReports.recordRecoverable("stack-primary", error)
        val failedPath = primaryPath
        // Native decoder allocation may fail while several decorative lanes exist.
        // Release those lanes, then retry the same full-quality primary once; never
        // reduce quality or incorrectly discard a singer because its video failed.
        if (error != null && error.errorCode in 4000..4999 && failedPath != null &&
            voices.any { it.videoPreview != null } && recoveredPrimaryVideos.add(failedPath)) {
            recoveringPrimaryVideo = true
            voices.filter { it.videoPreview != null }.forEach { voice ->
                voice.videoUnavailable = true
                detachVideo(voice)
                val tileIndex = slots.indexOfFirst { it.file.path == voice.file.path }
                if (tileIndex >= 0) slots[tileIndex] = slots[tileIndex].copy(videoUnavailable = true)
            }
            if (playing) armStartGate(position())
            publish()
            videoRecoveryJob?.cancel()
            val recoveryToken = Any()
            videoRecoveryToken = recoveryToken
            videoRecoveryJob = scope.launch {
                try {
                    // ExoPlayer releases codec resources asynchronously. Let that
                    // finish before requesting the primary's native decoder again.
                    delay(300L)
                    if (released || !active || primaryPath != failedPath ||
                        main.currentMediaItem?.mediaId != failedPath) return@launch
                    val resumeAt = position()
                    internalMainChange = true
                    try { main.prepare(); main.seekTo(resumeAt) }
                    finally { internalMainChange = false }
                    if (playing) armStartGate(resumeAt)
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    if (videoRecoveryToken === recoveryToken) {
                        com.local.listentomusic.diagnostics.CrashReports.recordRecoverable("stack-video-recovery", failure)
                        pause()
                    }
                } finally {
                    // A cancelled old session must never pause/publish into its successor.
                    if (videoRecoveryToken === recoveryToken) {
                        videoRecoveryToken = null
                        videoRecoveryJob = null
                        recoveringPrimaryVideo = false
                        publish()
                    }
                }
            }
            return
        }
        val index = slots.indexOfFirst { it.file.path == primaryPath }
        if (index >= 0) slots[index] = slots[index].copy(error = "Playback unavailable")
        val replacement = slots.firstOrNull { it.file.path != primaryPath && it.error == null && voices.any { voice -> voice.file.path == it.file.path } }
        if (replacement == null || !setPrimary(replacement.file.path)) pause()
        publish()
    }

    fun applyVolumes(mainBaseGain: Float) {
        sourceGain = mainBaseGain
        if (!active) return
        if (liveMix) {
            // Per-track gain and placement were applied once in the shared stream.
            main.volume = sourceGain
            return
        }
        val solo = slots.any { it.solo && !it.muted && it.error == null }
        val audibleCount = stackAudibleTrackCount(slots)
        main.volume = (slots.firstOrNull { it.file.path == primaryPath }
            ?.let { stackAudibleVolume(it, solo, audibleCount) } ?: 0f) * sourceGain
        voices.toList().forEach { voice ->
            voice.player.volume = (slots.firstOrNull { it.file.path == voice.file.path }
                ?.let { stackAudibleVolume(it, solo, audibleCount) } ?: 0f) * sourceGain
        }
    }

    fun setLoop(enabled: Boolean) {
        if (!active || loopEnabled == enabled) return
        loopEnabled = enabled
        publish()
    }

    fun onPrimaryEnded() {
        // A shorter primary reaching EOF does not end the entire Stack: promote
        // the longest surviving take first, then honor Stack repeat at the true end.
        if (!active || !playing || internalMainChange || gated || main.playbackState != Player.STATE_ENDED) return
        if (onPrimaryBoundary()) { pause(); return }
        val at = position()
        val duration = sessionDuration()
        val primaryLength = slots.firstOrNull { it.file.path == primaryPath }?.let { knownDuration(it.file) } ?: 0L
        if (duration > primaryLength && primaryLength > 0L) {
            val survivor = slots.asSequence()
                .filter { it.file.path != primaryPath && it.error == null }
                .filter { stackMappedPosition(at, it) >= 0L &&
                    (knownDuration(it.file) <= 0L || stackMappedPosition(at, it) < knownDuration(it.file)) }
                .maxByOrNull { stackTimelineEnd(it, knownDuration(it.file)) }
            if (survivor != null && setPrimary(survivor.file.path)) return
        }
        if (loopEnabled) seek(0L) else pause()
    }

    fun stop(clearMain: Boolean) {
        primarySide.entryClock.requested = false
        if (!active) return
        levelRefresh?.cancel()
        levelRefresh = null
        val restore = if (liveMix && !clearMain && main.currentMediaItem?.mediaId == primaryPath)
            slots.firstOrNull { it.file.path == primaryPath }?.file else null
        val resumeAt = if (restore != null) position() else 0L
        liveMix = false
        primarySide.position = null
        videoRecoveryToken = null
        videoRecoveryJob?.cancel(); videoRecoveryJob = null
        recoveringPrimaryVideo = false
        recoveredPrimaryVideos.clear()
        ticker?.cancel(); ticker = null
        val dying = voices.toList()
        voices.clear()
        slots.clear()
        playing = false
        loopEnabled = false
        primaryPath = null
        anchorMs = 0L
        gateDeadlineMs = 0L
        dying.forEach(::releaseVoice)
        safePlayer {
            if (clearMain) main.stop()
            if (restore != null) {
                main.setMediaItem(restore.toMediaItem(), resumeAt)
                main.prepare()
            }
            main.repeatMode = previousRepeat
            main.shuffleModeEnabled = previousShuffle
        }
        StackPlayback.publish(StackSession())
        onLevelsChanged()
    }

    fun release() {
        stop(clearMain = false)
        released = true
    }

    private fun publish() {
        lastPublishMs = SystemClock.elapsedRealtime()
        for (index in slots.indices) {
            val resolved = knownDuration(slots[index].file)
            val path = slots[index].file.path
            val supported = if (path == primaryPath) primarySide.supported else voices.firstOrNull { it.file.path == path }?.route?.supported ?: false
            if (slots[index].resolvedDurationMs != resolved || slots[index].sideAvailable != supported) {
                slots[index] = slots[index].copy(resolvedDurationMs = resolved, sideAvailable = supported)
            }
        }
        val healthy = slots.filter { it.error == null }.mapTo(mutableSetOf()) { it.file.path }
        val running = if (liveMix) {
            if (!main.isPlaying) 0 else 1 + voices.count { voiceInWindow(it, position()) }
        } else (if (main.isPlaying && primaryPath in healthy) 1 else 0) +
            voices.count { it.player.isPlaying && it.file.path in healthy }
        val drift = voices.filter { it.player.isPlaying && it.hasDrift }.maxOfOrNull { kotlin.math.abs(it.driftEma).toLong() } ?: 0L
        StackPlayback.publish(StackSession(slots.toList(), primaryPath, position(), sessionDuration(), playing, loopEnabled,
            synchronizing = gated, runningTracks = running, maxDriftMs = drift))
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = scope.launch {
            while (isActive && active) {
                // Paused seeks, Apply and ready callbacks publish their own changes.
                // Only active playback and the start gate need periodic sync.
                awaitStackTick(playing || gated, tickerWake)
                if (!playing && !gated) continue
                if (gated) {
                    tryOpenStartGate()
                } else {
                    val now = position()
                    val duration = sessionDuration()
                    if (playing && duration > 0L && now >= duration) {
                        if (onPrimaryBoundary()) { pause(); continue }
                        if (shouldRestartStack(loopEnabled, playing, now, duration)) {
                            seek(0L)
                        } else {
                            pause()
                            anchorMs = duration
                            publish()
                        }
                        continue
                    }
                    val currentPrimary = slots.firstOrNull { it.file.path == primaryPath }?.file
                    val primaryDuration = currentPrimary?.let(::knownDuration) ?: 0L
                    if (playing && primaryDuration > 0L && now >= primaryDuration) {
                        // The mapped ticker may reach EOF before Media3 emits
                        // ENDED. Honor sleep before promotion or loop restart.
                        if (onPrimaryBoundary()) { pause(); continue }
                        val nextVisual = slots.asSequence()
                            .filter { it.file.path != primaryPath && it.error == null }
                            .filter { stackMappedPosition(now, it) >= 0L &&
                                (knownDuration(it.file) <= 0L || stackMappedPosition(now, it) < knownDuration(it.file)) }
                            .maxByOrNull { stackTimelineEnd(it, knownDuration(it.file)) }
                        if (nextVisual == null || !setPrimary(nextVisual.file.path)) pause()
                    }
                    if (playing && !gated && !liveMix && main.isPlaying) {
                        val master = position()
                        val nowMs = SystemClock.elapsedRealtime()
                        val stalled = voices.any { voice ->
                            voice.player.playbackState == Player.STATE_BUFFERING && voiceInWindow(voice, master) &&
                                voice.lateJoin.requiresGroupWait(nowMs, voice.bufferingSinceMs, voice.controlledSeekUntilMs)
                        }
                        if (stalled) { traceEntry("group-wait", target = master); armStartGate(master); publish(); continue }
                        syncVoices(voices.toList())
                    }
                }
                // Delayed starts need a fine timer; Compose does not need 20 updates/second.
                voices.toList().forEach { voice -> safePlayer { syncVideo(voice, SystemClock.elapsedRealtime()) } }
                if (SystemClock.elapsedRealtime() - lastPublishMs >= 250L) publish()
            }
        }
    }
}
