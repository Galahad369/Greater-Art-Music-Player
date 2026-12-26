package com.local.listentomusic.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class StackClockPcmChallengeTest {
    private val duration = 206_000L
    private val companionDuration = duration + 200L
    private val rate = 48_000
    private val starts = stackRegionStarts(duration)

    // Synthetic 20 ms descriptors, not decoded audio. Only the last region
    // has early shoulders on its four quieter hits; its strongest hit stays put.
    private fun candidates(start: Long): List<StackInstrumentAnchor> {
        val search = (start - STACK_SEARCH_MS).coerceAtLeast(0)
        val end = minOf(companionDuration, start + STACK_REGION_MS + STACK_SEARCH_MS)
        val a = FloatArray((STACK_REGION_MS / STACK_INSTRUMENT_HOP_MS).toInt())
        val b = FloatArray(((end - search) / STACK_INSTRUMENT_HOP_MS).toInt())
        val lag = ((start - search + 60) / STACK_INSTRUMENT_HOP_MS).toInt()
        require(lag > 0 && lag + a.size < b.size) // both neighbors can be scored
        for (hit in listOf(42, 88, 150, 205, 260)) {
            val early = if (start == starts.last() && hit != 150) .36f else 0f
            for (j in hit - 1..hit + 1) {
                val value = (if (hit == 150) 5f else 4f) * (if (j == hit) 2f else 1f)
                a[j] = value
                b[lag + j] += value * (1 - early)
                b[lag + j - 1] += value * early
            }
        }
        fun region(at: Long, values: FloatArray) =
            StackInstrumentRegion(at, values, values, Array(values.size) { FloatArray(12) })
        return stackInstrumentCandidates(region(start, a), region(search, b))
    }

    // Neutral, irregular stereo-difference transients in a native 400 ms window.
    private fun attacks(shift: Int): FloatArray {
        val pcm = FloatArray(rate * 400 / 1000)
        for (frame in listOf(7103, 8307, 9600, 10131, 12347)) {
            pcm[frame + shift] = if (frame == 9600) 1f else .375f
            pcm[frame + shift + 1] = -.25f
        }
        return stackNativeAttack(pcm, rate)
    }

    private fun measure(lastExtraFrames: Int): Pair<StackAlignment, StackAlignment> {
        val regions = starts.map(::candidates)
        val last = regions.last().first()
        assertEquals(56.0, last.companionMs - last.primaryMs, .05)
        val coarse = stackFitInstrumentCandidates(regions, duration)
        assertEquals(6, coarse.anchorCount)
        assertEquals(true, coarse.confident)
        val times = starts.map { it + STACK_REGION_MS / 2 }
        val reference = attacks(0)
        val deltas = times.map { time ->
            val predicted = coarse.timeScale * time + coarse.offsetUs / 1000
            val relativeStart = predicted.toLong() - time
            val extra = if (time == times.last()) lastExtraFrames else 0
            val shift = (60 - relativeStart).toInt() * (rate / 1000) + extra
            val lagUs = requireNotNull(stackNativeLagUs(reference, attacks(shift), rate))
            assertEquals(shift * 1e6 / rate, lagUs, 1.0)
            lagUs + (relativeStart - (predicted - time)) * 1000
        }
        val validated = stackValidateNativeCorrections(coarse, deltas, false, starts.size)
        return validated to stackRefineNativeRate(coarse, validated, times, deltas, starts.size, duration, mono = coarse)
    }

    @Test fun nativeTransientClockCorrectsAsymmetricCoarsePeak() {
        val (_, fit) = measure(lastExtraFrames = 0)
        assertEquals(true, fit.confident)
        assertEquals("opening delay in us", 60_000.0, fit.offsetUs, 1.0)
        assertEquals("ending delay in us", 60_000.0, fit.offsetUs + duration * (fit.timeScale - 1) * 1000, 1.0)
    }

    @Test fun oneConflictingNativeTransientPreventsRefit() {
        val (validated, fit) = measure(lastExtraFrames = 12)
        assertSame(validated, fit)
    }
}
