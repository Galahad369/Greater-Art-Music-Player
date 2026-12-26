package com.local.listentomusic.data

import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.SortMode

/** The restored queue and the Library must use the same order, without the transient search filter. */
internal fun libraryOrder(
    raw: List<MediaFile>,
    prefs: UserPreferences,
): Pair<List<MediaFile>, List<MediaFile>> {
    val decorated = raw.map { file -> prefs.localOverrides[file.path]?.let { override ->
        file.copy(name = override.title.ifBlank { file.name }, coverUri = override.coverUri,
            hasLocalTitle = override.title.isNotBlank())
    } ?: file }
    val names = Comparator<MediaFile> { a, b -> com.local.listentomusic.model.naturalNames.compare(a.name, b.name) }
    val sortedLibrary = when (prefs.sortMode) {
        SortMode.CUSTOM -> {
            val rank = prefs.customOrder.withIndex().associate { it.value to it.index }
            decorated.sortedWith(
                compareBy<MediaFile> { rank[it.path] ?: Int.MAX_VALUE }
                    .then(names)
            )
        }
        SortMode.NAME_ASC -> decorated.sortedWith(names)
        SortMode.NAME_DESC -> decorated.sortedWith(names.reversed())
        SortMode.DATE_DESC -> decorated.sortedWith(compareByDescending<MediaFile> { it.modifiedMs }.then(names))
        SortMode.DATE_ASC -> decorated.sortedWith(compareBy<MediaFile> { it.modifiedMs }.then(names))
    }
    val ordered = if (prefs.activePlaylistId == FAVOURITES_PLAYLIST_ID) {
        val favourites = prefs.favouritePaths.toHashSet()
        sortedLibrary.filter { it.path in favourites }
    } else prefs.activePlaylistId
        ?.let { id -> prefs.playlists.firstOrNull { it.id == id } }
        ?.let { playlist ->
            playlist.rule?.let { rule -> sortedLibrary.filter { rule.matches(it, MediaScanner.targetFolder().path) } }
                ?: com.local.listentomusic.model.expandStackKeyword(
                    explicitPaths = playlist.paths,
                    library = sortedLibrary,
                    keyword = playlist.stackKeyword,
                )
        }
        ?: sortedLibrary
    return sortedLibrary to ordered
}

/** The first grant can race the migration write. Resolve the current item and its queue in one scan. */
internal fun UserPreferences.folderPlaybackQueue(rows: List<MediaFile>, volumes: List<StorageVolumeRoot>): FolderQueue? {
    val refs = FolderReferences(playlists, emptyList(), favouritePaths, customOrder, lastPath = lastPath,
        overridePaths = localOverrides.keys.toList(), queue = StoredPathListCodec.decode(encodedQueue))
        .relink(rows, volumes)
    val current = playbackLibraryScope().savedRow(refs.lastPath ?: return null, rows, volumes) ?: return null
    val (all, ordered) = libraryOrder(rows, copy(playlists = refs.playlists,
        favouritePaths = refs.favourites, customOrder = refs.order,
        localOverrides = refs.overridePaths.zip(localOverrides.values).toMap()))
    return folderQueue(all.firstOrNull { it.id == current.id } ?: current, all, ordered, refs.queue, queueIndex)
}
