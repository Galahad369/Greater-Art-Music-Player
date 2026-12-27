package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.cueBounds
import com.local.listentomusic.model.mediaLeaf
import com.local.listentomusic.model.searchText
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal data class HistoryRow(
    val title: String,
    val artist: String,
    val day: String,
    val time: String,
) {
    val searchable = searchText("$title $artist")
}

/** Preserve play order and gaps. History shows missing rows; Recent lists only playable matches. */
internal fun <T : Any> resolveHistoryFiles(
    paths: List<String>,
    library: List<T>,
    media: (T) -> MediaFile,
): List<T?> {
    if (paths.isEmpty()) return emptyList()
    // Bound both indexes by history. Never guess between aliases or show one cue
    // segment as the title of the whole source file.
    val wanted = paths.toHashSet()
    val matches = HashMap<String, T>()
    val aliases = HashMap<String, T?>()
    for (row in library) {
        val file = media(row)
        if (file.path in wanted) matches[file.path] = row
        if (file.sourcePath in wanted && file.path != file.sourcePath && cueBounds(file.path) == null) {
            aliases[file.sourcePath] = if (file.sourcePath in aliases) null else row
        }
    }
    return paths.map { matches[it] ?: aliases[it] }
}

internal fun historyRows(
    history: List<PlayHistoryEntry>,
    library: List<MediaFile>,
    language: AppLanguage,
    locale: Locale = Locale.getDefault(),
    zone: TimeZone = TimeZone.getDefault(),
): List<HistoryRow> {
    if (history.isEmpty()) return emptyList()
    val files = resolveHistoryFiles(history.map { it.path }, library) { it }
    val day = DateFormat.getDateInstance(DateFormat.MEDIUM, locale).apply { timeZone = zone }
    val time = DateFormat.getTimeInstance(DateFormat.SHORT, locale).apply { timeZone = zone }
    return history.mapIndexed { index, entry ->
        val file = files[index]
        val date = Date(entry.playedAtEpochMs)
        HistoryRow(
            title = file?.displayTitle?.takeIf { it.isNotBlank() } ?: missingTitle(entry.path, language),
            artist = file?.artist.orEmpty().trim(),
            day = day.format(date),
            time = time.format(date),
        )
    }
}

internal fun List<HistoryRow>.matchingHistory(query: String): List<HistoryRow> {
    val needle = searchText(query.trim())
    return if (needle.isEmpty()) this else filter { needle in it.searchable }
}

private fun missingTitle(path: String, language: AppLanguage): String {
    // A provider's last path segment may be an opaque document ID, not a filename.
    if (!path.startsWith("content://", ignoreCase = true)) {
        mediaLeaf(path).substringBeforeLast('.').takeIf { it.isNotBlank() }?.let { return it }
    }
    return when (language) {
        AppLanguage.ENGLISH -> "Not in your library"
        AppLanguage.TRADITIONAL_CHINESE -> "不在媒體庫中"
        AppLanguage.CANTONESE -> "唔喺歌庫入面"
        AppLanguage.JAPANESE -> "ライブラリにありません"
        AppLanguage.GERMAN -> "Nicht in der Mediathek"
        AppLanguage.FRENCH -> "Absent de la bibliothèque"
    }
}
