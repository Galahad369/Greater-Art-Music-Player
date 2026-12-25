package com.local.listentomusic.playback

/** Sample every voice against the session clock. Keep one failed player isolated from the others. */
internal inline fun <V> visitStackClockPairs(
    voices: List<V>,
    nanoTime: () -> Long,
    primaryMs: () -> Long,
    companionMs: (V) -> Long,
    onFailure: (Exception) -> Unit,
    visit: (V, Long, Long, Long) -> Unit,
) {
    for (voice in voices) {
        try {
            // A previous voice can block the main looper. Never carry its primary reading forward.
            val start = nanoTime()
            val master = primaryMs()
            val companion = companionMs(voice)
            val span = nanoTime() - start
            visit(voice, master, companion, span)
        } catch (error: Exception) {
            onFailure(error)
        }
    }
}

/** Stay below the 2.5 ms minimum trim deadband even at faster playback rates. */
internal fun stackClockPairReliable(spanNs: Long, speed: Double): Boolean =
    spanNs >= 0 && speed > 0 && spanNs * speed <= 2_000_000.0
