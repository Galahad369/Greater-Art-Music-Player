package com.local.listentomusic.playback

import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.FilteringMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.extractor.DefaultExtractorsFactory
import java.io.IOException
import java.io.InterruptedIOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import kotlin.math.floor

/** A private in-process URI. Only this MediaSource has its factory; no file, provider or grant. */
internal fun stackLiveSource(context: Context, slots: List<StackSlot>, primary: String): MediaSource {
    val leader = slots.single { it.file.path == primary }
    require(slots.size in 2..StackPlayback.MAX_TRACKS && slots.none { it.error != null })
    val original = DefaultMediaSourceFactory(context, DefaultExtractorsFactory().setConstantBitrateSeekingEnabled(true))
        .createMediaSource(leader.file.toMediaItem())
    // Keep the original media ID, native video and subtitles. Never select the lead audio twice.
    val visual = FilteringMediaSource(original, setOf(C.TRACK_TYPE_VIDEO, C.TRACK_TYPE_TEXT, C.TRACK_TYPE_METADATA))
    val audio = ProgressiveMediaSource.Factory(DataSource.Factory { StackLiveSource(context, slots, primary) })
        .setContinueLoadingCheckIntervalBytes(64 * 1024)
        .createMediaSource(MediaItem.fromUri("ga-stack://local/mix.wav"))
    return MergingMediaSource(visual, audio)
}

/** Called only by Media3's loader. Each open, including a seek or retry, owns its decoders. */
private class StackLiveSource(
    private val context: Context,
    private val slots: List<StackSlot>,
    private val primary: String,
) : BaseDataSource(false) {
    private var uri: Uri? = null
    private var scope: CoroutineScope? = null
    private var mix: StackLiveMix? = null
    private var remaining = 0L

    override fun getUri(): Uri? = uri

    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)
        try {
            val specs = slots.map { pcmSpec(it.file, context) }
            val rate = specs.maxOf { it.rate }
            val leader = specs[slots.indexOfFirst { it.file.path == primary }]
            val end = leader.durationFrames * rate / leader.rate
            require(end in 1..((0xffff_ffffL - 50) / 8))
            val available = StackLiveMix.HEADER + end * 8 - dataSpec.position
            require(available >= 0)
            remaining = if (dataSpec.length == C.LENGTH_UNSET.toLong()) available else minOf(available, dataSpec.length)
            val first = StackLiveMix.firstFrame(dataSpec.position)
            // Check the decoded length too: catalog duration can be rounded or stale.
            val voices = slots.mapIndexed { i, s ->
                val anchor = requireNotNull(stackLiveAnchorUs(s.alignmentOffsetUs ?: s.offsetMs * 1000.0,
                    s.alignmentScale, end * 1e6 / rate, first * 1e6 / rate))
                PcmVoice(specs[i].rate, anchor, s.volume, s.muted, s.solo, s.side)
            }
            val work = CoroutineScope(Dispatchers.IO)
            scope = work
            val lanes = slots.mapIndexed { i, slot ->
                val from = floor(pcmSourceFrame(first, rate, voices[i])).toLong().coerceAtLeast(0)
                PcmLane(StackPcmStream(work, slot.file, specs[i], from, context)) {}
            }
            mix = StackLiveMix(rate, end, voices, dataSpec.position) { index, start, count, samples ->
                lanes[index].prepare(start, start + count - 1)
                lanes[index].copyStereoWindow(start, count, samples)
            }
            android.util.Log.i("GAStackLive", "opened lanes=${slots.size} rate=$rate frame=$first")
        } catch (e: Exception) {
            close()
            throw IOException("Cannot open live Stack", e)
        }
        uri = dataSpec.uri
        transferStarted(dataSpec)
        return remaining
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (remaining == 0L) return C.RESULT_END_OF_INPUT
        val n = try {
            // Media3 interrupts its loading thread on cancellation. Never block its
            // playback thread or the UI, or turn an incomplete block into silence.
            runBlocking { checkNotNull(mix).read(buffer, offset, minOf(length.toLong(), remaining).toInt()) }
        } catch (e: InterruptedException) {
            throw InterruptedIOException("Live mix read cancelled").apply { initCause(e) }
        } catch (e: Exception) {
            throw IOException("Cannot read live Stack", e)
        }
        if (n <= 0) throw IOException("Incomplete live Stack")
        remaining -= n
        bytesTransferred(n)
        return n
    }

    override fun close() {
        scope?.cancel()
        scope = null
        mix = null
        remaining = 0
        if (uri != null) {
            uri = null
            transferEnded()
        }
    }
}
