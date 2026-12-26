package com.local.listentomusic.data

import com.local.listentomusic.model.LegacyMediaMigration
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaSource
import com.local.listentomusic.model.cueBounds
import com.local.listentomusic.model.migrateLegacyMediaId
import java.util.Locale

internal enum class RelinkFailure {
    /** Not an absolute path, or not on a storage volume the app knows (so it cannot map to a document). */
    NOT_A_KNOWN_VOLUME_PATH,

    /** Maps to a document, but that document is not in the scoped library right now (other folder, deleted, no grant). */
    NOT_IN_SCOPED_LIBRARY,

    /** A cue segment: scoped discovery lists the audio file, not its tracks, so there is nothing to relink it to yet. */
    CUE_TRACK_NOT_EXPANDED,

    UNSUPPORTED_ID,
}

internal data class LegacyRelinkResult(
    val relinked: Map<String, MediaFile>,
    val unresolved: Map<String, RelinkFailure>,
)

/**
 * Answers "which scoped item is this stored legacy id?" for playlists, history, Stack slots and custom order, using the
 * fixed ExternalStorageProvider rule path <-> document id. It never opens a file, never rewrites anything, and never
 * guesses: an id that cannot be matched is reported with the reason and left untouched.
 *
 * Matching compares (authority, document id) parsed from both sides, so it does not depend on how a provider happened to
 * percent-encode the id. If no document matches exactly, a case-insensitive match is accepted only when it is unique
 * (Android's emulated storage is case-insensitive; two different documents differing only by case are never merged).
 */
internal fun relinkLegacyMediaIds(
    legacyIds: Collection<String>,
    scoped: Collection<MediaFile>,
    volumes: List<StorageVolumeRoot>,
    allowCaseFold: Boolean = true,
): LegacyRelinkResult {
    val exact = HashMap<DocumentRef, MediaFile>()
    val caseFolded = HashMap<Pair<String, String>, LinkedHashMap<DocumentRef, MediaFile>>()
    val byId = HashMap<String, MediaFile>()
    for (file in scoped) {
        byId.putIfAbsent(file.id, file)
        // A cue segment is not a candidate for a whole-file legacy reference.
        if (cueBounds(file.id) != null) continue
        val ref = parseStableDocumentKey(file.id) ?: continue
        exact.putIfAbsent(ref, file)
        if (allowCaseFold) caseFolded.getOrPut(ref.authority to ref.documentId.lowercase(Locale.ROOT)) { LinkedHashMap() }
            .putIfAbsent(ref, file)
    }
    val relinked = LinkedHashMap<String, MediaFile>()
    val unresolved = LinkedHashMap<String, RelinkFailure>()
    for (id in legacyIds.distinct()) {
        if (cueBounds(id) != null) {
            val key = migrateLegacyMediaKey(id, volumes)
            val match = byId[id] ?: key?.let { byId[it] }
            if (match != null) relinked[id] = match else unresolved[id] = RelinkFailure.CUE_TRACK_NOT_EXPANDED
            continue
        }
        val migration = migrateLegacyMediaId(id)
        if (migration is LegacyMediaMigration.Unsupported) { unresolved[id] = RelinkFailure.UNSUPPORTED_ID; continue }
        val source = (migration as LegacyMediaMigration.Migrated).reference.source
        if (source is MediaSource.ContentUri) {
            // Already a scoped identity (stored while a folder was selected).
            val match = byId[id] ?: parseStableDocumentKey(folderDocumentKey(id))?.let { exact[it] }
            if (match != null) relinked[id] = match else unresolved[id] = RelinkFailure.NOT_IN_SCOPED_LIBRARY
            continue
        }
        val documentId = documentIdForLegacyPath(source.value, volumes)
        if (documentId == null) { unresolved[id] = RelinkFailure.NOT_A_KNOWN_VOLUME_PATH; continue }
        val ref = DocumentRef(EXTERNAL_STORAGE_AUTHORITY, documentId)
        val match = exact[ref]
            ?: caseFolded[EXTERNAL_STORAGE_AUTHORITY to documentId.lowercase(Locale.ROOT)]?.values?.singleOrNull()
        if (match != null) relinked[id] = match else unresolved[id] = RelinkFailure.NOT_IN_SCOPED_LIBRARY
    }
    return LegacyRelinkResult(relinked, unresolved)
}

/** References stored by older versions. A partial grant is not a request to delete missing rows. */
internal data class FolderReferences(
    val playlists: List<LocalPlaylist>,
    val stacks: List<SavedStack>,
    val favourites: List<String> = emptyList(),
    val order: List<String> = emptyList(),
    val lastPath: String? = null,
    val overridePaths: List<String> = emptyList(),
    val queue: List<String> = emptyList(),
    val history: List<PlayHistoryEntry> = emptyList(),
) {
    fun relink(files: List<MediaFile>, volumes: List<StorageVolumeRoot>): FolderReferences {
        val paths = buildSet {
            playlists.forEach { addAll(it.paths) }
            stacks.forEach { stack -> stack.tracks.forEach { add(it.path) } }
            addAll(favourites)
            addAll(order)
            addAll(overridePaths)
            addAll(queue)
            history.forEach { add(it.path) }
            lastPath?.let { add(it) }
        }.filter { it.startsWith("/") || it.startsWith("content://$EXTERNAL_STORAGE_AUTHORITY/tree/") }
        if (paths.isEmpty() || files.isEmpty()) return this
        // A partial grant cannot prove a differently cased name is the same document.
        val matches = relinkLegacyMediaIds(paths, files, volumes, allowCaseFold = false).relinked
        if (matches.isEmpty()) return this
        fun resolve(path: String) = matches[path]?.id ?: path

        // The storage codecs deduplicate by identity. Never collapse two saved entries into one.
        fun unique(paths: List<String>): List<String> {
            val mapped = paths.map(::resolve)
            val counts = mapped.groupingBy { it }.eachCount()
            return mapped.mapIndexed { i, id -> if (counts[id] == 1) id else paths[i] }
        }
        val mappedHistory = history.map { it.copy(path = resolve(it.path)) }
        val duplicates = mappedHistory.groupingBy { it }.eachCount()
        return copy(
            history = mappedHistory.mapIndexed { i, entry -> if (duplicates[entry] == 1) entry else history[i] },
            playlists = playlists.map { it.copy(paths = unique(it.paths)) },
            stacks = stacks.map { stack ->
                val mapped = unique(stack.tracks.map { it.path })
                val primary = stack.tracks.indexOfFirst { it.path == stack.primaryPath }
                stack.copy(
                    tracks = stack.tracks.mapIndexed { i, slot -> slot.copy(path = mapped[i]) },
                    primaryPath = mapped.getOrNull(primary) ?: stack.primaryPath,
                )
            },
            favourites = unique(favourites),
            order = unique(order),
            lastPath = lastPath?.let(::resolve),
            overridePaths = unique(overridePaths),
            // Queue entries are occurrences. Repeating the same song is intentional.
            queue = queue.map(::resolve),
        )
    }
}

/** Bookmark IDs are hashes. Move only proven links and never overwrite a newer position. */
internal fun FolderReferences.relinkBookmarks(updated: FolderReferences, raw: String): String {
    if (raw.isBlank() || this == updated) return raw
    fun FolderReferences.keys() = sequence {
        yieldAll(history.map { it.path })
        yieldAll(queue)
        yieldAll(favourites)
        yieldAll(order)
        yieldAll(overridePaths)
        playlists.forEach { yieldAll(it.paths) }
        stacks.forEach { saved -> saved.tracks.forEach { yield(it.path) } }
        lastPath?.let { yield(it) }
    }
    val marks = com.local.listentomusic.model.RecordingResume.read(raw)
    val links = keys().zip(updated.keys()).filter { (from, to) -> from != to }.distinct()
        .mapNotNull { (from, to) ->
            val key = com.local.listentomusic.model.RecordingResume.key(from)
            if (key !in marks) return@mapNotNull null
            val target = com.local.listentomusic.model.RecordingResume.key(to)
            if (target in marks) null else key to target
        }.toList()
    val count = links.groupingBy { it.second }.eachCount()
    val moves = links.filter { count[it.second] == 1 }.toMap()
    if (moves.isEmpty()) return raw
    return raw.split('\n').joinToString("\n") { line ->
        val key = line.substringBefore(':')
        val target = moves[key]
        if (target != null && line == "$key:${marks[key]}") "$target:${marks[key]}" else line
    }
}

/** Use the exact occurrence if one was saved. Older versions only stored the active list and song. */
internal data class FolderQueue(val files: List<MediaFile>, val index: Int, val partial: Boolean = false)

internal fun folderQueue(
    current: MediaFile,
    library: List<MediaFile>,
    ordered: List<MediaFile>,
    savedIds: List<String>,
    savedIndex: Int,
): FolderQueue {
    if (savedIds.getOrNull(savedIndex) == current.id) {
        val byId = library.associateBy { it.id }
        // A narrower grant must never cause the next song to take the current song's place.
        val files = savedIds.map { byId[it] ?: return FolderQueue(listOf(current), 0, partial = true) }
        return FolderQueue(files, savedIndex)
    }
    val index = ordered.indexOfFirst { it.id == current.id }
    return if (index >= 0) FolderQueue(ordered, index) else FolderQueue(listOf(current), 0)
}
