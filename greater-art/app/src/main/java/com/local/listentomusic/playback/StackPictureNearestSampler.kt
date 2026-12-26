package com.local.listentomusic.playback

/**
 * Select existing pictures nearest a window-local target grid. Never retime them.
 * One previous luma buffer supplies look-ahead without holding a codec buffer.
 * The consumer must copy pixels if it retains them beyond the callback.
 */
internal class StackPictureNearestSampler(
    private val fps: Int,
    private val endTimeUs: Long,
    private val onFrame: (Long, FloatArray, Long?) -> Unit,
) {
    constructor(fps: Int, endTimeUs: Long, emit: (Long, FloatArray) -> Unit) :
        this(fps, endTimeUs, { time, pixels, _ -> emit(time, pixels) })
    private var started = false
    private var originUs = 0L
    private var tick = 0L
    private var previousTimeUs = 0L
    private var previousPredecessorUs: Long? = null
    private lateinit var previousPixels: FloatArray
    private var lastEmittedUs = Long.MIN_VALUE

    private fun targetUs(): Long = originUs + (tick * 1_000_000L + fps / 2) / fps

    private fun emit(timeUs: Long, pixels: FloatArray, predecessorUs: Long?) {
        if (timeUs == lastEmittedUs) return
        onFrame(timeUs, pixels, predecessorUs)
        lastEmittedUs = timeUs
    }

    fun offer(timeUs: Long, pixels: FloatArray) {
        val predecessor = if (started) previousTimeUs else null
        if (!started) {
            originUs = timeUs
            previousTimeUs = timeUs
            previousPixels = pixels.copyOf()
            started = true
        }
        while (targetUs() <= timeUs) {
            val target = targetUs()
            if (target - previousTimeUs <= timeUs - target) emit(previousTimeUs, previousPixels, previousPredecessorUs)
            else emit(timeUs, pixels, predecessor)
            tick++
        }
        previousTimeUs = timeUs
        previousPredecessorUs = predecessor
        pixels.copyInto(previousPixels)
    }

    fun finish() {
        if (started && targetUs() < endTimeUs) emit(previousTimeUs, previousPixels, previousPredecessorUs)
    }
}
