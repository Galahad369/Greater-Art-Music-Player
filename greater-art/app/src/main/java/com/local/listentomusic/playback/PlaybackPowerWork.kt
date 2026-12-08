package com.local.listentomusic.playback

import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive

internal fun waveformWarmupAllowed(charging: Boolean, expanded: Boolean, stackActive: Boolean) =
    charging && !expanded && !stackActive

internal fun progressClockNeeded(visible: Boolean, interactive: Boolean, playing: Boolean) =
    visible && interactive && playing

internal suspend fun Flow<Boolean>.runPlaybackTicks(periodMs: Long, immediate: Boolean = false, tick: () -> Unit) {
    distinctUntilChanged().collectLatest { enabled ->
        if (enabled) {
            if (immediate) tick()
            while (currentCoroutineContext().isActive) {
                delay(periodMs)
                tick()
            }
        }
    }
}

internal suspend fun awaitStackTick(advancing: Boolean, commands: ReceiveChannel<Unit>) {
    if (advancing) delay(STACK_SYNC_TICK_MS) else commands.receive()
}
