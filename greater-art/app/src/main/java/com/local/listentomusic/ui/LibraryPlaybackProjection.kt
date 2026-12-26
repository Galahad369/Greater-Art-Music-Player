package com.local.listentomusic.ui

import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.data.StorageVolumeRoot
import com.local.listentomusic.data.folderDocumentKey
import com.local.listentomusic.data.legacyPathForStableKey
import com.local.listentomusic.data.migrateLegacyMediaKey
import com.local.listentomusic.data.parseStableDocumentKey
import com.local.listentomusic.data.stableDocumentKey
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.cueBounds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Shell consumers use media/control identity, never this intentionally omitted clock. */
internal fun Flow<PlaybackUiState>.libraryShellPlayback(): Flow<PlaybackUiState> =
    map { it.copy(positionMs = 0L) }.distinctUntilChanged()

/** A running session can keep its old ID after a folder change. Resolve only the row, never the queue. */
internal fun libraryCurrentPath(current: String?, files: List<MediaFile>, roots: List<StorageVolumeRoot>): String? {
    if (current == null || files.any { it.path == current } || cueBounds(current) != null) return current
    val document = if (current.startsWith('/')) {
        migrateLegacyMediaKey(current, roots) ?: return current
    } else {
        parseStableDocumentKey(folderDocumentKey(current))?.let { stableDocumentKey(it.authority, it.documentId) }
    }
    val legacy = document?.let { legacyPathForStableKey(it, roots) }
    return files.singleOrNull {
        (it.path == document || it.path == legacy || it.sourcePath == current) && cueBounds(it.path) == null
    }?.path ?: current
}
