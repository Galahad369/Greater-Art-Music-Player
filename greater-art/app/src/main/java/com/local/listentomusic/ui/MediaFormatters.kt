package com.local.listentomusic.ui

import com.local.listentomusic.model.MediaFile
import java.util.Locale

/** Show the same useful details in the Library and the queue. Never parse a content URI as a title. */
internal fun mediaDetails(file: MediaFile, wrapArtist: Boolean = false): String? {
    val filename = file.relativePath?.substringAfterLast('/')?.takeIf { '.' in it }
        ?: file.name.takeUnless { file.hasLocalTitle }
        ?: file.sourcePath.takeUnless { it.startsWith("content:", ignoreCase = true) }
    val artist = file.artist.trim().takeUnless { it.isBlank() || it == "<unknown>" }
    val duration = file.durationMs.takeIf { it > 0 }?.let(::formatDuration)
    val extension = filename?.substringAfterLast('.', "")?.takeIf { it.length in 1..6 && it.all(Char::isLetterOrDigit) }
        ?.uppercase(Locale.ROOT)
    val bytes = file.sizeBytes.takeIf { it > 0 }?.let(::formatBytes)
    if (wrapArtist && artist != null && duration != null) {
        return artist + "\n" + listOfNotNull(duration, extension, bytes).joinToString(" · ")
    }
    return listOfNotNull(duration, artist, extension, bytes).joinToString("  ·  ").ifEmpty { null }
}

/** Metadata duration may be unknown; a playback position of zero is not. */
internal fun formatDuration(milliseconds: Long): String =
    if (milliseconds <= 0L) "--:--" else formatPlaybackTime(milliseconds)

internal fun formatPlaybackTime(milliseconds: Long): String {
    val seconds = milliseconds.coerceAtLeast(0L) / 1000L
    val hours = seconds / 3600L
    val minutes = seconds % 3600L / 60L
    return if (hours > 0L) String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds % 60L)
    else String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60L)
}

internal fun formatBytes(bytes: Long): String = when {
    bytes >= 1_073_741_824L -> String.format(Locale.ROOT, "%.1f GB", bytes / 1_073_741_824.0)
    bytes >= 1_048_576L -> String.format(Locale.ROOT, "%.1f MB", bytes / 1_048_576.0)
    bytes >= 1024L -> String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0)
    else -> "${bytes.coerceAtLeast(0L)} B"
}
