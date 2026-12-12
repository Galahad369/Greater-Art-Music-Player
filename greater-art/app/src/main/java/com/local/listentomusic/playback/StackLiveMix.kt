package com.local.listentomusic.playback

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Keep the original samples and pitch for clock fits too small to require stretching.
 * Anchor each open at its exact mapped time. Only admit a fit if the largest possible
 * deviation over the ENTIRE primary is below 1 ms, even with no further seeks.
 * This is a playback decision, never a change to the saved fit or the matcher.
 */
internal fun stackLiveAnchorUs(offsetUs: Double, scale: Double, durationUs: Double, atUs: Double): Double? {
    if (offsetUs !in -30_000_000.0..30_000_000.0) return null
    if (scale == 1.0) return offsetUs
    if (!durationUs.isFinite() || durationUs <= 0.0 || atUs !in 0.0..durationUs) return null
    val drift = scale - 1.0
    if (kotlin.math.abs(drift) >= .0001 || kotlin.math.abs(drift) * durationUs >= 1000.0) return null
    if (offsetUs + drift * durationUs !in -30_000_000.0..30_000_000.0) return null
    return offsetUs + drift * atUs
}

/**
 * One seekable float stereo stream. The reader can stop in the middle of a sample.
 * Only the output frame selects source samples; decoder speed is not a clock.
 */
internal class StackLiveMix(
    private val rate: Int,
    private val end: Long,
    private val voices: List<PcmVoice>,
    position: Long,
    private val fill: suspend (index: Int, first: Long, count: Int, samples: FloatArray) -> Unit,
) {
    private val mixer = PcmWindowMixer()
    private val gains = FloatArray(voices.size)
    private val starts = LongArray(voices.size)
    private val windows = Array(voices.size) { FloatArray((PCM_BLOCK_FRAMES + 2 * PCM_SINC_RADIUS + 2) * 2) }
    private val mixed = FloatArray(PCM_BLOCK_FRAMES * 2)
    private val block = ByteBuffer.allocate(PCM_BLOCK_FRAMES * 8).order(ByteOrder.LITTLE_ENDIAN)
    private var frame = firstFrame(position)
    private var skip = ((position - HEADER).coerceAtLeast(0) % 8).toInt()

    init {
        require(voices.size in 2..StackPlayback.MAX_TRACKS && voices.all { it.rate <= rate })
        require(position in 0..(HEADER + end * 8))
        if (position < HEADER) {
            block.put(stackWavHeader(rate, end)).flip()
            block.position(position.toInt())
        } else block.limit(0)
    }

    suspend fun read(destination: ByteArray, offset: Int, size: Int): Int {
        if (size == 0) return 0
        if (!block.hasRemaining()) {
            if (frame == end) return -1
            val frames = minOf(end - frame, PCM_BLOCK_FRAMES.toLong()).toInt()
            for (i in voices.indices) {
                val voice = voices[i]
                val first = floor(pcmSourceFrame(frame, rate, voice)).toLong() - PCM_SINC_RADIUS
                val last = ceil(pcmSourceFrame(frame + frames - 1, rate, voice)).toLong() + PCM_SINC_RADIUS
                starts[i] = first
                val count = (last - first + 1).toInt()
                fill(i, first, count, windows[i])
                placeStackSamples(windows[i], count, voice.side)
            }
            mixer.mix(frame, rate, voices, frames, mixed, gains, windows, starts)
            block.clear()
            block.asFloatBuffer().put(mixed, 0, frames * 2)
            block.limit(frames * 8).position(skip)
            skip = 0
            frame += frames
        }
        val n = minOf(size, block.remaining())
        block.get(destination, offset, n)
        return n
    }

    companion object {
        const val HEADER = 58L
        fun firstFrame(byte: Long): Long = (byte - HEADER).coerceAtLeast(0) / 8
    }
}
