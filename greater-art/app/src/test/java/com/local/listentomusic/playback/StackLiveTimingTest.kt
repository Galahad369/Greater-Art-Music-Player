package com.local.listentomusic.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.abs

class StackLiveTimingTest {
    @Test fun smallClockFitsAnchorInEitherDirectionAndStayWithinOneMillisecond() {
        for (fit in listOf(.999997, 1.000003)) {
            for (offset in listOf(-83216.0, 650.0)) {
                for (start in listOf(0.0, 90e6, 160e6)) {
                    val anchor = requireNotNull(stackLiveAnchorUs(offset, fit, 190e6, start))
                    assertEquals(start * fit + offset, start + anchor, 1e-6)
                    check(abs((190e6 + anchor) - (190e6 * fit + offset)) < 1000)
                }
            }
        }
    }

    @Test fun declineIfAnUninterruptedPlayCouldLoseTheBeatOrClipTheSavedOffset() {
        assertNull(stackLiveAnchorUs(650.0, 1.000003, 600e6, 599e6))
        assertNull(stackLiveAnchorUs(-100.0, 0.99999, 240e6, 0.0))
        assertNull(stackLiveAnchorUs(0.0, 1.01, 50_000.0, 0.0))
        assertNull(stackLiveAnchorUs(30e6, 1.000003, 90e6, 0.0))
        assertNull(stackLiveAnchorUs(-30e6, .999997, 90e6, 0.0))
        assertNull(stackLiveAnchorUs(0.0, Double.NaN, 90e6, 0.0))
        assertNull(stackLiveAnchorUs(0.0, .999997, 0.0, 0.0))
    }

    @Test fun fixedOffsetsAreUnchangedEvenWhenDurationIsNotYetAvailable() {
        for (us in listOf(-30e6, 0.0, 30534.25, 30e6)) {
            assertEquals(us, requireNotNull(stackLiveAnchorUs(us, 1.0, 0.0, 0.0)), 0.0)
        }
    }
}
