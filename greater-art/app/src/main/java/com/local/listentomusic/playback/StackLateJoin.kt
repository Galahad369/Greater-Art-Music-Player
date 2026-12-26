package com.local.listentomusic.playback

import kotlin.math.roundToLong

/** One state per companion, never a second master clock. All calls are on the player looper. */
internal class StackLateJoin {
    var pending = false
        private set

    fun onGroupRelease(ready: Boolean) { pending = !ready }
    fun joined() { pending = false }

    fun requiresGroupWait(nowMs: Long, sinceMs: Long, seekGraceMs: Long): Boolean =
        !pending && stackBufferRequiresGate(nowMs, sinceMs, seekGraceMs)

    sealed interface Action {
        data object Play : Action
        data class Seek(val toMs: Long) : Action
        data class Wait(val wallMs: Long) : Action
    }

    fun next(currentMs: Long, targetMs: Long, speed: Double, leadMs: Long, durationMs: Long): Action {
        val gap = currentMs - targetMs
        if (targetMs < 0L) return Action.Wait((-targetMs / speed).roundToLong().coerceAtLeast(1L))
        // A paused decoder does not advance. Seek *ahead*, then let the live beat approach it.
        // The tolerance is symmetric: 90 ms late is not a reason to turn audio on.
        if (gap < -ENTRY_TOLERANCE_MS || gap > maxOf(STACK_HARD_RESYNC_MS.toDouble(), leadMs * speed * 2)) {
            val last = if (durationMs > 0L) durationMs - 1L else Long.MAX_VALUE
            return Action.Seek((targetMs + (leadMs * speed).roundToLong()).coerceIn(0L, last))
        }
        if (gap > ENTRY_TOLERANCE_MS) return Action.Wait((gap / speed).roundToLong().coerceAtLeast(1L))
        return Action.Play
    }

    private companion object { const val ENTRY_TOLERANCE_MS = 5L }
}
