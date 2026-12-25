package com.local.listentomusic.playback

import org.junit.Assert.*
import org.junit.Test

class StackClockPairsTest {
    @Test fun aSlowEarlierVoiceCannotCreateOrHideDriftInALaterVoice() {
        for (actual in listOf(-10L, 0L, 10L)) {
            var elapsed = 12_000L
            val drift = mutableListOf<Long>()
            visitStackClockPairs(listOf(0, 1, 2), { elapsed * 1_000_000 }, { elapsed },
                { voice -> elapsed + if (voice == 0) 0 else actual }, { throw it }) { _, main, peer, span ->
                assertTrue(stackClockPairReliable(span, 1.0))
                drift += peer - main
                elapsed += 10 // a slow call while servicing a previous voice; both clocks advance
            }
            assertEquals("A delayed read must not become audio drift", listOf(0L, actual, actual), drift)
        }
    }

    @Test fun anInterruptionInsideTheReadIsNotATimingObservation() {
        var ns = 0L
        val accepted = mutableListOf<Int>()
        visitStackClockPairs(listOf(0, 1, 2), { ns }, { ns / 1_000_000 },
            { voice -> if (voice == 1) ns += 10_000_000; ns / 1_000_000 }, { throw it }) { voice, _, _, span ->
            if (stackClockPairReliable(span, 1.0)) accepted += voice
        }
        assertEquals("Reject the interrupted pair, not the next voice", listOf(0, 2), accepted)
        assertTrue(stackClockPairReliable(1_500_000, 1.0))
        assertFalse(stackClockPairReliable(1_500_000, 2.0))
    }

    @Test fun delayedBatchPreservesMappedOffsetsAndIsolatesUnreadablePeers() {
        var elapsed = 20_000L
        val errors = mutableListOf<String>()
        val result = mutableListOf<Long>()
        // A known 125 ms offset and a 1.01 rate fit are already correct.
        fun mapped(t: Long) = Math.round(t * 1.01 + 125.0)
        visitStackClockPairs(listOf(0, 1, 2), { elapsed * 1_000_000 }, { elapsed },
            { i -> if (i == 1) error("unavailable") else mapped(elapsed) },
            { e -> errors += e.message.orEmpty() }) { _, primary, companion, _ ->
            result += companion - mapped(primary)
            elapsed += 12
        }
        assertEquals(listOf("unavailable"), errors)
        assertEquals(listOf(0L, 0L), result)
    }
}
