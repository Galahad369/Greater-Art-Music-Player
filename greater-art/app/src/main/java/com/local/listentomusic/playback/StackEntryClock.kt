package com.local.listentomusic.playback

import kotlin.math.abs
import kotlin.math.roundToLong

/** Native presentation-time sample from the playback thread; consumed only for late entry. */
internal class StackEntryClock {
    @Volatile var requested = false
    data class Sample(val mediaUs: Long, val atNs: Long)
    @Volatile var last: Sample? = null
        private set

    fun record(mediaUs: Long, atNs: Long) {
        if (requested && mediaUs >= 0 && last?.mediaUs != mediaUs) last = Sample(mediaUs, atNs)
    }

    fun clear() { last = null }

    fun position(reportedMs: Long, fallbackMs: Long, nowNs: Long, sinceNs: Long, speed: Float): Long {
        val maxDifference = 400 * speed.toDouble()
        val sample = last
        if (requested && sample != null && sample.atNs >= sinceNs && nowNs - sample.atNs in 0L..400_000_000L) {
            val estimate = (sample.mediaUs / 1000.0 + (nowNs - sample.atNs) * speed.toDouble() / 1e6).roundToLong()
            if (abs(estimate - reportedMs) <= maxDifference) return estimate
        }
        // Video-only primaries have no audio-sink timestamp. Use the running group anchor
        // only within one reporting interval of the player, never across a timeline jump.
        return if (abs(fallbackMs - reportedMs) <= maxDifference) fallbackMs else reportedMs
    }
}
