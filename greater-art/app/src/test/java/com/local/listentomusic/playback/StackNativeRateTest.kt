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
            val fit = stackRefineShortRate(coarse, validated, times, deltas, 4, 30_000)
            assertEquals(63230.25, fit.offsetUs, 1e-5)
            assertEquals(1.0 + ppm / 1e6, fit.timeScale, 1e-12)
            assertEquals(validated.correlation, fit.correlation, 0.0)
        }
    }

    @Test fun doesNotRescueARejectionOrIgnoreContradictoryOrMissingEvidence() {
        val d = corrections(0.0)
        fun unchanged(value: StackAlignment = coarse, t: List<Long> = times, shifts: List<Double> = d) =
            assertSame(value, stackRefineShortRate(coarse, value, t, shifts, 4, 30_000))
        unchanged(coarse.copy(confident = false))
        unchanged(shifts = d.dropLast(1))
        unchanged(shifts = d.dropLast(1) + (d.last() + 80))
        unchanged(shifts = d.dropLast(1) + Double.NaN)
        unchanged(t = times.map { it / 2 })
        unchanged(shifts = corrections(40.0))
    }
}
