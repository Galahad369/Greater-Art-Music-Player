package com.local.listentomusic.playback

import org.junit.Assert.*
import org.junit.Test

class StackLateJoinTest {
    @Test fun oneMissedBarrierCannotStopTheOtherFiveAgain() {
        val voices = List(6) { StackLateJoin() }
        voices.forEachIndexed { i, v -> v.onGroupRelease(i != 5) }
        val sixth = voices.last()
        assertTrue(sixth.pending)
        for (now in listOf(3000L, 4000L, 8000L)) {
            assertFalse(sixth.requiresGroupWait(now, 100L, 0L))
        }
        // An independent stall on a different track still gets a barrier.
        assertTrue(voices.first().requiresGroupWait(8000L, 7000L, 0L))
        sixth.joined()
        assertTrue(sixth.requiresGroupWait(12000L, 11000L, 0L))
        assertFalse(sixth.requiresGroupWait(12000L, 11900L, 0L))
    }

    @Test fun neverStartAudiblyFromAStaleBeat() {
        val v = StackLateJoin().also { it.onGroupRelease(false) }
        for (late in listOf(11L, 24L, 90L, 399L, 3500L)) {
            val a = v.next(7000L-late, 7000L, 1.0, 100L, 30000L)
            assertTrue("late by $late: $a", a is StackLateJoin.Action.Seek && a.toMs > 7000L)
        }
    }

    @Test fun waitsForTheMappedMediaPositionAtTheActualSpeed() {
        val v = StackLateJoin().also { it.onGroupRelease(false) }
        for (speed in listOf(0.5, 1.0, 2.0)) {
            val a = v.next(7220L, 7100L, speed, 100L, 30000L)
            assertTrue(a is StackLateJoin.Action.Wait)
            assertTrue(kotlin.math.abs((a as StackLateJoin.Action.Wait).wallMs * speed - 120.0) <= 8.0)
            assertEquals(StackLateJoin.Action.Play, v.next(7220L, 7220L, speed, 100L, 30000L))
        }
    }

    @Test fun noEarlySoundBeforeTheTrackStartsAndNoSeekPastTheEnd() {
        val v = StackLateJoin().also { it.onGroupRelease(false) }
        assertTrue(v.next(0L, -3L, 1.0, 150L, 10000L) is StackLateJoin.Action.Wait)
        val end = v.next(8000L, 9990L, 2.0, 150L, 10000L)
        assertTrue(end is StackLateJoin.Action.Seek && end.toMs in 9990L..9999L)
    }
}
