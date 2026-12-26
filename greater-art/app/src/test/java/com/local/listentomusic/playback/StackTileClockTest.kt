package com.local.listentomusic.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class StackTileClockTest {
    @Test fun distinctAudioTrimDoesNotMoveAnAlreadyAlignedPicture() {
        for (base in listOf(.5f, 1f, 2f)) {
            assertEquals(base, stackTileSpeed(base, 10_000, 10_000, 30f), 0f)
            assertEquals(base, stackTileSpeed(base, 10_000, 10_016, 30f), 0f)
        }
    }

    @Test fun correctsTheObservedHalfSecondErrorInEitherDirectionWithoutASeekLoop() {
        for (start in listOf(-538.0, 538.0)) {
            var time = 10_000L
            var displayed = time + start
            repeat(32) {
                val rate = stackTileSpeed(1f, time, displayed.toLong(), 30f)
                assertTrue(rate in .899f..1.101f)
                displayed += 250 * rate
                time += 250
            }
            assertTrue("Tile still off by ${displayed - time} ms", abs(displayed - time) < 18)
        }
    }

    @Test fun predictsScheduledPresentationButRejectsStaleFramesAndOldSeekPositions() {
        val clock = StackTileClock()
        val now = 2_000_000_000L
        assertNull(clock.positionMs(now, 1f, 400L))
        clock.frame(440_000, now + 40_000_000)
        assertEquals(400L, requireNotNull(clock.positionMs(now, 1f, 380L)))
        assertEquals(520L, requireNotNull(clock.positionMs(now + 80_000_000, 2f, 510L)))
        assertNull(clock.positionMs(now + 300_000_000, 1f, 670L))
        assertNull(clock.positionMs(now, 1f, 70_000L))
        clock.clear()
        assertNull(clock.positionMs(now, 1f, 400L))
    }
}
