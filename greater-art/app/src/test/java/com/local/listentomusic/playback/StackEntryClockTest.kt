package com.local.listentomusic.playback

import org.junit.Assert.*
import org.junit.Test

class StackEntryClockTest {
    @Test fun parkedTrackCanStartBetweenQuarterSecondPrimaryUpdates() {
        val clock=StackEntryClock().also { it.requested=true }
        val entry=StackLateJoin().also { it.onGroupRelease(false) }
        val base=1_000_000_000L
        clock.record(10_000_000L,base)
        val projected=clock.position(10000,10145,base+150_000_000,base-1,1f)
        assertEquals(10150L,projected)
        assertEquals(StackLateJoin.Action.Play,entry.next(10150,projected,1.0,150,50000))
    }
    @Test fun usesActualPlaybackRateAndRejectsAnOldOrWrongMediaTimestamp() {
        val c=StackEntryClock().also { it.requested=true }
        val base=6_000_000_000L
        c.record(8000000,base)
        assertEquals(8050,c.position(8000,8030,base+100_000_000,base-1,.5f))
        assertEquals(8200,c.position(8000,8180,base+100_000_000,base-1,2f))
        assertEquals(0,c.position(0,0,base+100_000_000,base+1,1f))
        c.record(100_000_000,base)
        assertEquals(8200,c.position(8000,8200,base+200_000_000,base-1,1f))
        c.clear()
        assertEquals(8200,c.position(8000,8200,base+200_000_000,base-1,1f))
        assertEquals(1500,c.position(1500,9400,base+2_000_000_000,base-1,1f))
    }
}
