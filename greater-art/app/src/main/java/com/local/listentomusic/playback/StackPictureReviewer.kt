package com.local.listentomusic.playback

import kotlin.math.abs
import kotlin.math.roundToLong

/** Optional timings are not members of the default Apply set. */
data class StackPictureAlternative(val timing: StackAlignment, val transitionOffsetUs: Double)

internal data class StackPictureSuggestion(val timing: StackAlignment, val optional: Boolean,
    val transitionOffsetUs: Double)

/** Confirm a global picture match using the old AND new image of unique cuts in three sections. */
internal class StackPictureReviewer(
    primary: List<StackPictureFrame>,
    windows: List<StackPictureWindow>,
    private val search: StackPictureSearch,
    private val checkpoint: () -> Unit,
) {
    private data class Cut(val before: StackPictureFrame, val after: StackPictureFrame, val similarity: Float)
    private val global = prepareStackPictureReference(primary, checkpoint)
    val hasReference get() = global != null
    private val sections = if (windows.size == 1) stackPictureWindows(windows.single().endUs, StackPictureSearch.QUICK) else windows
    private val cuts = if (sections.size != 3) emptyList() else sections.map { window ->
        val from = lowerPictureBound(primary, window.startUs)
        val to = lowerPictureBound(primary, window.endUs)
        val candidates = (from + 1 until to).mapNotNull { i ->
            val old = primary[i - 1]; val new = primary[i]
            if (!adjacent(old, new)) return@mapNotNull null
            val similarity = pictureSimilarity(old, new)
            if (similarity <= .86f) Cut(old, new, similarity) else null
        }
        val selected = mutableListOf<Cut>()
        for (cut in candidates.sortedBy { it.similarity }) {
            if (selected.none { abs(it.after.timeUs - cut.after.timeUs) < 350_000L }) selected += cut
            if (selected.size == 8) break
        }
        selected.sortedBy { it.after.timeUs }
    }

    private fun adjacent(old: StackPictureFrame, new: StackPictureFrame) =
        new.previousNativeUs == old.timeUs && new.timeUs - old.timeUs in 1L..125_000L

    fun review(companion: List<StackPictureFrame>): StackPictureSuggestion? {
        // Preserve the global rival/coverage veto. Strong local cuts must never turn a
        // duplicated, partial, or unrelated movie into an accepted global match.
        val legacy = estimateStackPictureOffset(global ?: return null, companion, search, checkpoint) ?: return null
        fun suggestion(us: Double, optional: Boolean = false) = StackPictureSuggestion(
            legacy.copy(offsetMs = (us / 1_000.0).roundToLong(), offsetUs = us), optional, legacy.offsetUs)
        // Short clips, slow fades and subsampled inputs may have no suitably adjacent
        // cuts. They keep the existing matcher; do not infer native adjacency from a list index.
        if (cuts.size != 3 || cuts.any { it.size < 2 }) return suggestion(legacy.offsetUs)
        var displayLo = Long.MIN_VALUE; var displayHi = Long.MAX_VALUE
        var copyLo = Long.MIN_VALUE; var copyHi = Long.MAX_VALUE
        val deltas = mutableListOf<Long>()
        for ((region, group) in cuts.withIndex()) {
            var matched = 0
            var previousIndex = -1
            var sawAdjacent = false
            for ((old, new) in group) {
                checkpoint()
                val radius = search.maxShiftUs
                val lower = lowerPictureBound(companion, maxOf(new.timeUs - radius, sections[region].startUs - radius))
                val upper = lowerPictureBound(companion, new.timeUs + radius + 1)
                var rank = -2f; var rival = -2f; var chosen = -1; var eligible = false
                for (i in maxOf(1, lower) until upper) {
                    if (i % 128 == 0) checkpoint()
                    val a = companion[i - 1]; val b = companion[i]
                    if (a.timeUs < sections[region].startUs - radius || !adjacent(a, b)) continue
                    sawAdjacent = true
                    val before = pictureSimilarity(a, old); val after = pictureSimilarity(b, new)
                    val score = (before + after) * .5f
                    if (score > rank) {
                        rival = rank; rank = score; chosen = i
                        eligible = before >= .90f && after >= .90f &&
                            before - pictureSimilarity(b, old) >= .10f && after - pictureSimilarity(a, new) >= .10f
                    } else if (score > rival) rival = score
                }
                if (!eligible || rank - rival < .035f) continue
                if (chosen <= previousIndex) return null
                previousIndex = chosen
                matched++
                val t = companion[chosen].timeUs
                val delta = t - new.timeUs
                deltas += delta
                copyLo = maxOf(copyLo, companion[chosen - 1].timeUs - new.timeUs)
                copyHi = minOf(copyHi, delta)
                // Evaluate phase 0 and half a 60-Hz tick in 1/120-microsecond units.
                // MediaCodec PTS are integral microseconds; allow one microsecond at a tick.
                for (phase in longArrayOf(0L, 1_000_000L)) {
                    val at = new.timeUs * 120 - phase - 120
                    val tick = -Math.floorDiv(-at, 2_000_000L) * 2_000_000L + phase
                    val lo = t * 120 - tick
                    displayLo = maxOf(displayLo, lo)
                    displayHi = minOf(displayHi, lo + 2_000_000L)
                }
            }
            if (!sawAdjacent) return suggestion(legacy.offsetUs)
            if (matched < 2 || matched * 2 < group.size) return null
        }
        deltas.sort()
        if (abs(deltas[deltas.size / 2] - legacy.offsetUs) > 125_000) return null
        if (deltas.last() - deltas.first() <= 2) return suggestion(deltas[deltas.size / 2].toDouble())
        if (displayHi - displayLo > 240) {
            val us = legacy.offsetUs.takeIf { it * 120 >= displayLo && it * 120 < displayHi }
                ?: (displayLo + displayHi) / 240.0
            return suggestion(us)
        }
        // A true edit can make both intervals empty. Only offer an approximate time
        // when the same held-picture timeline is still plausible across all three sections.
        if (copyHi - copyLo <= 2) return null
        val approximate = if (copyLo < 0 && copyHi >= 0) 0.0 else (copyLo + copyHi) / 2.0
        return suggestion(approximate, optional = true)
    }
}
