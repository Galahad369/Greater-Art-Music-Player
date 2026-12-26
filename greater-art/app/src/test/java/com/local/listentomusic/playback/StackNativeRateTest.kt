package com.local.listentomusic.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class StackNativeRateTest {
    private val times = listOf(2_000L, 11_000L, 17_000L, 26_000L)
    private val coarse = StackAlignment(63, .98, true, 1.000015, 63000.0, 4, .2)
    private fun corrections(ppm: Double) = times.map { 230.25 + (ppm - 15) * it / 1000.0 }

    @Test fun recoversConstantAndRealSmallRateOfEitherSign() {
        for (ppm in listOf(0.0, -8.25, 16.0)) {
            val deltas = corrections(ppm)
            val validated = stackValidateNativeCorrections(coarse, deltas, false, 4)
            val fit = stackRefineNativeRate(coarse, validated, times, deltas, 4, 30_000, mono = coarse)
            assertEquals(63230.25, fit.offsetUs, 1e-5)
            assertEquals(1.0 + ppm / 1e6, fit.timeScale, 1e-12)
            assertEquals(validated.correlation, fit.correlation, 0.0)
        }
    }

    @Test fun doesNotRescueARejectionOrIgnoreContradictoryOrMissingEvidence() {
        val d = corrections(0.0)
        fun unchanged(value: StackAlignment = coarse, t: List<Long> = times, shifts: List<Double> = d) =
            assertSame(value, stackRefineNativeRate(coarse, value, t, shifts, 4, 30_000, mono = coarse))
        unchanged(coarse.copy(confident = false))
        unchanged(shifts = d.dropLast(1))
        unchanged(shifts = d.dropLast(1) + (d.last() + 80))
        unchanged(shifts = d.dropLast(1) + Double.NaN)
        unchanged(t = times.map { it / 2 })
        unchanged(shifts = corrections(40.0))
    }

    private val longDuration = 206_000L // six 6 s regions, spaced 40 s apart
    private val centers = stackRegionStarts(longDuration).map { it + STACK_REGION_MS / 2 }

    // Start at the matcher boundary: one slightly asymmetric 20 ms peak,
    // then independent native attack measurements on the true backing clock.
    private fun longClock(
        ppm: Double, monoOnly: Boolean = false, complete: Boolean = true,
        change: (List<Double>) -> List<Double> = { it },
    ): Pair<StackAlignment, StackAlignment> {
        val lastBias = STACK_INSTRUMENT_HOP_MS * stackRefinePeak(doubleArrayOf(.75, .90, .55), 1)
        assertEquals(-4.0, lastBias, 1e-9)
        fun delayMs(time: Long) = 60.0 + time * ppm / 1e6
        val regions = centers.map { time ->
            val bias = if (time == centers.last()) lastBias else 0.0
            listOf(StackInstrumentAnchor(time.toDouble(), time + delayMs(time) + bias, .90, 0))
        }
        val mono = stackFitInstrumentCandidates(regions, longDuration)
        val side = if (monoOnly) null else stackFitInstrumentCandidates(regions, longDuration)
        val evidence = requireNotNull(stackSelectInstrumentEvidence(mono, side, longDuration))
        assertEquals(monoOnly, evidence.nativeMonoRequired)
        val map = evidence.alignment
        assertEquals(6, map.anchorCount)
        val deltas = change(centers.map { time ->
            1000.0 * (delayMs(time) - time * (map.timeScale - 1.0)) - map.offsetUs
        })
        val validated = stackValidateNativeCorrections(map, deltas, evidence.nativeMonoRequired, centers.size)
        // Require an independent side map before replacing either clock.
        val result = stackRefineNativeRate(map, validated, centers, deltas, centers.size, longDuration,
            mono = if (evidence.nativeMonoRequired) null else mono, complete = complete)
        return validated to result
    }

    private fun checkLongClock(ppm: Double) {
        val (validated, fit) = longClock(ppm)
        assertEquals(true, fit.confident)
        assertEquals(validated.correlation, fit.correlation, 0.0)
        for (time in listOf(0L) + centers + longDuration) {
            val observedUs = fit.offsetUs + time * (fit.timeScale - 1.0) * 1000
            assertEquals("backing delay at $time ms for $ppm ppm", 60_000.0 + time * ppm / 1000, observedUs, 1.0)
        }
        assertEquals(1.0 + ppm / 1e6, fit.timeScale, 1e-12)
    }

    @Test fun lastCoarsePeakCannotInventLongTrackDrift() = checkLongClock(0.0)
    @Test fun lastCoarsePeakCannotReverseRealLongTrackDrift() = checkLongClock(8.0)
    @Test fun lastCoarsePeakCannotExaggerateRealLongTrackDrift() = checkLongClock(-8.0)

    @Test fun longClockDoesNotRefitMonoOrIncompleteOrContradictoryAttacks() {
        fun unchanged(pair: Pair<StackAlignment, StackAlignment>) = assertSame(pair.first, pair.second)
        unchanged(longClock(0.0, monoOnly = true))
        unchanged(longClock(0.0, complete = false))
        unchanged(longClock(0.0) { it.dropLast(1) })
        unchanged(longClock(0.0) { it.dropLast(1) + (it.last() + 80.0) })
        unchanged(longClock(0.0) { it.dropLast(1) + Double.NaN })
    }

    @Test fun nativeClockCannotCrossTheMonoDriftLimit() {
        // All six mono hits lie within 15 ms of side. Their fitted rate is
        // 39.73 ms from side over this track, but 42.82 ms from the native fit.
        fun fit(biasMs: Double) = stackFitInstrumentCandidates(centers.map { time ->
            val bias = if (time < longDuration / 2) -biasMs else biasMs
            listOf(StackInstrumentAnchor(time.toDouble(), time * 1.000015 + 60.0 + bias, .90, 0))
        }, longDuration)
        val mono = fit(15.0)
        val coarse = fit(0.0)
        val evidence = requireNotNull(stackSelectInstrumentEvidence(mono, coarse, longDuration))
        assertSame(coarse, evidence.alignment)
        assertEquals(39.729, (mono.timeScale - coarse.timeScale) * longDuration, .001)

        val deltas = centers.map { 60_000.0 - coarse.offsetUs - it * (coarse.timeScale - 1.0) * 1000 }
        val validated = stackValidateNativeCorrections(coarse, deltas, false, centers.size)
        // Same six corrections must work when a second view agrees.
        val control = stackRefineNativeRate(coarse, validated, centers, deltas, centers.size, longDuration, mono = coarse)
        assertEquals(1.0, control.timeScale, 1e-12)
        assertEquals(42.819, (mono.timeScale - control.timeScale) * longDuration, .001)
        assertEquals(null, stackSelectInstrumentEvidence(mono, control, longDuration))
        val disputed = stackRefineNativeRate(coarse, validated, centers, deltas, centers.size, longDuration, mono = mono)
        assertSame(validated, disputed)
    }
}
