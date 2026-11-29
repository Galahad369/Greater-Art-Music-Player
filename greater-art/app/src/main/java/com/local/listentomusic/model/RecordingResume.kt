package com.local.listentomusic.model

import java.security.MessageDigest

/** Local-only bookmarks. Keep at most 200, without storing a second list of filenames or URIs. */
internal object RecordingResume {
    const val MIN_DURATION_MS = 10 * 60_000L

    fun key(mediaId: String): String = MessageDigest.getInstance("SHA-256").digest(mediaId.toByteArray(Charsets.UTF_8))
        .joinToString("") { ((it.toInt() and 255) + 256).toString(16).substring(1) }

    // null: not enough evidence to save; zero: finished or deliberately restarted.
    fun point(durationMs: Long, positionMs: Long): Long? = when {
        durationMs < MIN_DURATION_MS || positionMs < 0 -> null
        positionMs >= durationMs - 15_000 -> 0L
        positionMs < 10_000 -> null
        else -> positionMs
    }

    fun read(raw: String): Map<String, Long> = buildMap {
        raw.lineSequence().take(200).forEach { line ->
            val id = line.substringBefore(':')
            val ms = line.substringAfter(':', "").toLongOrNull()
            if (id.length == 64 && ms != null && ms > 0) put(id, ms)
        }
    }

    fun update(raw: String, key: String, ms: Long): String = buildList {
        if (ms > 0) add("$key:$ms")
        addAll(raw.lineSequence().filter { it.isNotBlank() && it.substringBefore(':') != key }.take(200 - size).toList())
    }.joinToString("\n")
}
