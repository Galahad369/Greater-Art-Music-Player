package com.local.listentomusic.model

/** Preserve session order and every entry, including duplicates and not-yet-scanned files. */
internal fun <T> reconcileSessionQueue(ids: List<String>, known: Map<String, T>, fallback: (Int) -> T): List<T> =
    ids.mapIndexed { index, id -> known[id] ?: fallback(index) }


/** Queue rows need identity that is unique even when one media ID appears repeatedly. */
internal data class QueueEntry(
    val index: Int,
    val file: MediaFile,
    val stableKey: String,
    val isCompanion: Boolean = false,
)

internal fun queueEntries(files: List<MediaFile>): List<QueueEntry> {
    val occurrences = HashMap<String, Int>()
    return files.mapIndexed { index, file ->
        val occurrence = occurrences[file.id] ?: 0
        occurrences[file.id] = occurrence + 1
        QueueEntry(index, file, "${file.id}\u0000$occurrence")
    }
}

/** Children are display rows only. A matching child keeps its parent in the search results. */
internal fun visibleQueueRows(entries: List<QueueEntry>, current: Int, companions: List<MediaFile>, query: String): List<QueueEntry> {
    val term = query.trim()
    if (term.isEmpty() && companions.isEmpty()) return entries
    fun matches(file: MediaFile) = term.isEmpty() || file.name.contains(term, true) ||
        file.artist.contains(term, true) || file.album.contains(term, true)
    return buildList {
        for (entry in entries) {
            val show = matches(entry.file)
            if (entry.index != current || companions.isEmpty()) {
                if (show) add(entry)
                continue
            }
            val children = if (show) companions else companions.filter(::matches)
            if (show || children.isNotEmpty()) add(entry)
            for (file in children) add(QueueEntry(entry.index, file, "child\u0000${file.id}", isCompanion = true))
        }
    }
}
