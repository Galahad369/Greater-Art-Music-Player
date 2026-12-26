package com.local.listentomusic.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import com.local.listentomusic.BuildConfig
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaSource
import com.local.listentomusic.model.cueBounds
import com.local.listentomusic.model.sourceMediaPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun hasLegacyLibraryAccess(context: Context): Boolean =
    when {
        BuildConfig.FOLDER_ONLY -> false
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> Environment.isExternalStorageManager()
        else -> context.checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    }

internal data class PlaybackLibraryScope(val tree: String?, val excluded: Set<String>, val grantRevision: Long = 0L) {
    suspend fun hasAccess(context: Context): Boolean = withContext(Dispatchers.IO) {
        tree?.let { AndroidScopedDiscoveryAccess(context.contentResolver).hasReadGrant(it) }
            ?: hasLegacyLibraryAccess(context)
    }

    suspend fun rows(context: Context): List<MediaFile>? {
        if (!hasAccess(context)) return null
        if (tree == null) return (MediaScanner.scan(excluded) as? ScanResult.Success)?.files
        val found = ScopedMediaDiscovery(AndroidScopedDiscoveryAccess(context.contentResolver))
            .scan(listOf(tree), includeMediaStore = false, excludedFolders = excluded)
        return if (found.records.isEmpty() && found.issues.isNotEmpty()) null else found.records.map { it.media }
    }

    fun savedRow(id: String, rows: List<MediaFile>, volumes: List<StorageVolumeRoot>): MediaFile? {
        val base = sourceMediaPath(id)
        val source = MediaSource.parse(base) ?: return null
        if (tree == null) return if (source is MediaSource.LocalFile) rows.find { it.path == id } else null
        val key = when (source) {
            is MediaSource.LocalFile -> migrateLegacyMediaKey(base, volumes) ?: return null
            is MediaSource.ContentUri -> folderDocumentKey(base)
        }
        // The index proves membership even when a provider uses opaque, non-hierarchical IDs.
        // Never guess from a basename and never use the saved URI itself to open the document.
        val row = rows.find { it.path == key || it.sourcePath == key } ?: return null
        if (base == id) return row
        val clip = cueBounds(id) ?: return null
        return row.copy(path = row.path + id.removePrefix(base), clipStartMs = clip.first, clipEndMs = clip.second)
    }
}

internal fun UserPreferences.playbackLibraryScope() =
    PlaybackLibraryScope(scopedMediaTreeUri, excludedFolders.toSet(), folderGrantRevision)
