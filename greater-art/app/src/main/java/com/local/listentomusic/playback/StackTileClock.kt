package com.local.listentomusic.playback

import kotlin.math.abs
import kotlin.math.roundToInt

/** Only the silent, visible video lane uses this clock. Never feed it back to the audio players. */
internal class StackTileClock {
    private var mediaUs = -1L
    private var releaseNs = 0L

    @Synchronized
    fun clear() {
        mediaUs = -1L
        releaseNs = 0L
    }

    @Synchronized
    fun frame(ptsUs: Long, atNs: Long) {
        if (ptsUs >= 0 && atNs > 0) {
            mediaUs = ptsUs
            releaseNs = atNs
        }
    }

    @Synchronized
    fun positionMs(nowNs: Long, speed: Float, reportedMs: Long): Long? {
        // Media3 can tell us about a frame shortly before its scheduled display time.
        // Do not project old frames through stalls, seeks or media-item changes.
        val ageNs = nowNs - releaseNs
        if (mediaUs < 0L || ageNs !in -75_000_000L..175_000_000L) return null
        val frameMs = (mediaUs / 1000.0 + ageNs / 1_000_000.0 * speed).toLong()
        return frameMs.takeIf { it >= 0 && abs(it - reportedMs) < 1_000L }
    }
}

/** Offset already includes the user's chosen mapping. A voice's audio trim is NOT a video clock. */
internal fun stackTileSpeed(base: Float, targetMs: Long, shownMs: Long, fps: Float): Float {
    val gap = (targetMs - shownMs).toDouble()
    val halfFrameMs = 500.0 / (fps.takeIf { it.isFinite() && it in 1f..240f } ?: 30f)
    if (abs(gap) <= halfFrameMs) return base
    val correction = ((gap / (700.0 * base)).coerceIn(-.10, .10) * 500).roundToInt() / 500f
    return base * (1f + correction)
}
