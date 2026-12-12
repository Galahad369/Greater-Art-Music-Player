package com.local.listentomusic.playback

import com.local.listentomusic.model.StackAudioSide

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.roundToLong

/** IEEE float WAVE: fmt (18 bytes), fact (frame count), data. RIFF sizes are unsigned 32-bit. */
internal fun stackWavHeader(rate: Int, frames: Long): ByteBuffer {
    require(rate in 8000..192000)
    require(frames in 1..((0xffff_ffffL - 50) / 8)) { "This mix exceeds the 4 GiB WAV limit" }
    val bytes = frames * 8
    return ByteBuffer.allocate(58).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray()).putInt((50 + bytes).toInt()).put("WAVEfmt ".toByteArray())
        putInt(18).putShort(3).putShort(2).putInt(rate).putInt(rate * 8).putShort(8).putShort(32).putShort(0)
        put("fact".toByteArray()).putInt(4).putInt(frames.toInt())
        put("data".toByteArray()).putInt(bytes.toInt()).flip()
    }
}

/** Reads native PCM at the saved offset before the pitch-preserving rate adjustment. */
private class ExportLane(scope: CoroutineScope, context: Context, slot: StackSlot,
    private val spec: PcmSpec, outputRate: Int, private val gain: Double) {
    private val side = slot.side
    private val voice = PcmVoice(spec.rate, slot.alignmentOffsetUs ?: slot.offsetMs * 1000.0)
    private val tempo = FloatPcmTempo(spec.rate, slot.alignmentScale.toFloat(), 1f, outputRate)
    private val stream = StackPcmStream(scope, slot.file, spec, voice.wholeOffsetFrame.coerceAtLeast(0), context)
    private val lane = PcmLane(stream, offline = true) {}
    private val native = FloatArray(PCM_BLOCK_FRAMES * 2)
    private val window = FloatArray((PCM_BLOCK_FRAMES + PCM_SINC_RADIUS * 2) * 2)
    private var cursor = voice.wholeOffsetFrame
    private var pending = ByteBuffer.allocate(0)
    private var endSent = false

    private suspend fun fillNative(maxFrames: Int): Int {
        val count = minOf(maxFrames.toLong(), spec.durationFrames - cursor).coerceAtLeast(0).toInt()
        if (count == 0) return 0
        if (voice.integralOffset) {
            lane.prepare(cursor, cursor + count - 1)
            lane.copyStereoWindow(cursor, count, native)
        } else {
            val first = cursor - PCM_SINC_RADIUS + 1
            val width = count + PCM_SINC_RADIUS * 2 - 1
            lane.prepare(first, first + width - 1)
            lane.copyStereoWindow(first, width, window)
            for (i in 0 until count) {
                var left = 0.0
                var right = 0.0
                if (cursor + i >= 0) for (tap in voice.delayWeights.indices) {
                    val start = 2 * (i + tap)
                    left += window[start] * voice.delayWeights[tap]
                    right += window[start + 1] * voice.delayWeights[tap]
                }
                native[2 * i] = (left / voice.delayWeightSum).toFloat()
                native[2 * i + 1] = (right / voice.delayWeightSum).toFloat()
            }
        }
        placeStackSamples(native, count, side)
        cursor += count
        return count
    }

    suspend fun add(sum: DoubleArray, frames: Int) {
        if (!tempo.active) {
            val n = fillNative(frames)
            for (i in 0 until n * 2) sum[i] += native[i] * gain
            return
        }
        var index = 0
        while (index < 2 * frames) {
            currentCoroutineContext().ensureActive()
            while (pending.hasRemaining() && index < frames * 2) sum[index++] += pending.float * gain
            if (index == frames * 2 || endSent && tempo.ended) break
            if (!endSent) {
                val n = fillNative(PCM_BLOCK_FRAMES)
                if (n > 0) { pending = tempo.queue(native, n); continue }
                tempo.end()
                endSent = true
            }
            pending = tempo.drain()
            check(pending.hasRemaining() || tempo.ended) { "Could not finish the sample-rate conversion" }
        }
    }

    suspend fun close() {
        try { stream.close() } finally { tempo.close() }
    }
}

/** Independent offline render. The player's decoder, clock, surface and output are never borrowed. */
internal suspend fun exportStackMix(context: Context, slots: List<StackSlot>, primary: String,
    destination: Uri, onPercent: (Int) -> Unit) = withContext(Dispatchers.IO) {
    require(destination.scheme == "content" && slots.none { it.file.sourcePath == destination.toString() })
    require(slots.size in 1..StackPlayback.MAX_TRACKS && slots.all { it.hasSupportedAlignment() })
    val master = slots.single { it.file.path == primary }
    require(master.alignmentScale == 1.0 && (master.alignmentOffsetUs ?: master.offsetMs * 1000.0) == 0.0) {
        "Review the primary track before exporting"
    }
    val anySolo = slots.any { it.solo && !it.muted && it.error == null }
    require(slots.none { !it.muted && (!anySolo || it.solo) && it.error != null }) { "Replace the unavailable track first" }
    val count = stackAudibleTrackCount(slots)
    val active = slots.map { it to stackAudibleVolume(it, anySolo, count) }.filter { it.second > 0f }
    require(active.isNotEmpty()) { "Unmute a track or increase its volume before exporting" }
    val formats = (active.map { it.first } + master).distinctBy { it.file.path }
        .associate { it.file.path to pcmSpec(it.file, context) }
    val masterFormat = formats.getValue(primary)
    val rate = formats.values.maxOf { it.rate }
    val total = (masterFormat.durationFrames.toDouble() * rate / masterFormat.rate).roundToLong()
    val header = stackWavHeader(rate, total)
    val descriptor = requireNotNull(context.contentResolver.openFileDescriptor(destination, "rw"))
    ParcelFileDescriptor.AutoCloseOutputStream(descriptor).use { output ->
        val channel = output.channel
        // Never truncate a selected original or an existing export, even if a provider returns it.
        require(channel.size() == 0L) { "Choose a new, empty file for the mix" }
        channel.position(header.remaining().toLong())
        var complete = false
        try {
            coroutineScope {
                val lanes = mutableListOf<ExportLane>()
                try {
                    for ((slot, gain) in active) {
                        lanes += ExportLane(this, context, slot, formats.getValue(slot.file.path), rate, gain.toDouble())
                    }
                    val sum = DoubleArray(PCM_BLOCK_FRAMES * 2)
                    val bytes = ByteBuffer.allocate(PCM_BLOCK_FRAMES * 8).order(ByteOrder.LITTLE_ENDIAN)
                    var written = 0L
                    var reported = -1
                    while (written < total) {
                        ensureActive()
                        val n = minOf(PCM_BLOCK_FRAMES.toLong(), total - written).toInt()
                        sum.fill(0.0, 0, n * 2)
                        for (lane in lanes) lane.add(sum, n)
                        bytes.clear()
                        for (i in 0 until n * 2) bytes.putFloat(sum[i].toFloat())
                        bytes.flip()
                        channel.writeAll(bytes)
                        written += n
                        val percent = (written * 100 / total).toInt()
                        if (percent != reported) { onPercent(percent); reported = percent }
                    }
                } finally { withContext(NonCancellable) { lanes.forEach { it.close() } } }
            }
            currentCoroutineContext().ensureActive()
            check(channel.position() == 58L + total * 8)
            channel.position(0)
            channel.writeAll(header)
            channel.force(true)
            complete = true
        } finally {
            if (!complete) channel.truncate(0)
        }
    }
}

private fun FileChannel.writeAll(bytes: ByteBuffer) {
    while (bytes.hasRemaining()) check(write(bytes) > 0) { "Destination stopped accepting data" }
}
