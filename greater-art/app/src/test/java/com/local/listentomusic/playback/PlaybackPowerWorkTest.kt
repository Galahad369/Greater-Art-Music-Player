package com.local.listentomusic.playback

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaybackPowerWorkTest {
    @Test fun unpluggedLibraryDoesNotStartSpeculativeWaveforms() {
        assertFalse("unplugged Library requested waveform decoding", waveformWarmupAllowed(false, false, false))
        assertTrue(waveformWarmupAllowed(true, false, false))
        assertFalse(waveformWarmupAllowed(true, true, false))
        assertFalse(waveformWarmupAllowed(true, false, true))
    }

    @Test fun onlyVisibleAdvancingProgressUsesAClock() {
        assertTrue(progressClockNeeded(true, true, true))
        assertFalse(progressClockNeeded(true, true, false))
        assertFalse(progressClockNeeded(false, true, true))
        assertFalse(progressClockNeeded(true, false, true))
    }

    @Test fun hiddenOrPausedProgressHasNoTicksAndReturningRefreshesImmediately() = runTest {
        val demand = MutableStateFlow(false)
        var paints = 0
        val job = backgroundScope.launch { demand.runPlaybackTicks(500, immediate = true) { paints++ } }
        runCurrent()
        advanceTimeBy(10_000); runCurrent()
        assertEquals("hidden screen repainted", 0, paints)
        demand.value = true; runCurrent()
        assertEquals(1, paints)
        advanceTimeBy(500); runCurrent()
        assertEquals(2, paints)
        demand.value = false; runCurrent()
        advanceTimeBy(10_000); runCurrent()
        assertEquals(2, paints)
        demand.value = true; runCurrent()
        assertEquals(3, paints)
        job.cancel()
    }

    @Test fun fiveSecondSafetySaveRunsOnlyWhileAdvancing() = runTest {
        val playing = MutableStateFlow(false)
        var writes = 0
        backgroundScope.launch { playing.runPlaybackTicks(5_000) { writes++ } }
        runCurrent()
        advanceTimeBy(60_000); runCurrent()
        assertEquals("unchanged paused position saved on a timer", 0, writes)
        playing.value = true; runCurrent()
        advanceTimeBy(10_001); runCurrent()
        assertEquals(2, writes)
        playing.value = false; runCurrent()
        advanceTimeBy(60_000); runCurrent()
        assertEquals(2, writes)
        playing.value = true; runCurrent()
        advanceTimeBy(5_000); runCurrent()
        assertEquals(3, writes)
    }

    @Test fun pausedStackWaitsForCommandAndActiveSyncStillUsesFiftyMilliseconds() = runTest {
        val commands = Channel<Unit>(Channel.CONFLATED)
        val idle = backgroundScope.launch { awaitStackTick(false, commands) }
        runCurrent()
        advanceTimeBy(60_000); runCurrent()
        assertFalse("paused Stack polled without a command", idle.isCompleted)
        commands.trySend(Unit); runCurrent()
        assertTrue(idle.isCompleted)
        val active = backgroundScope.launch { awaitStackTick(true, commands) }
        runCurrent()
        advanceTimeBy(49); runCurrent()
        assertFalse(active.isCompleted)
        advanceTimeBy(1); runCurrent()
        assertTrue(active.isCompleted)
    }
}
