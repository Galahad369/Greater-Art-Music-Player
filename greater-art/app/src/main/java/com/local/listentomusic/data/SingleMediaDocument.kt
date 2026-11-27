package com.local.listentomusic.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Process
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaSource

/** One local content item. Never accept our own provider as an external read request. */
internal fun singleMediaUri(context: Context, uri: Uri): Boolean {
    if (MediaSource.parse(uri.toString()) !is MediaSource.ContentUri) return false
    val parts = uri.pathSegments
    if (parts.firstOrNull() == "tree" && (parts.size != 4 || parts[2] != "document")) return false
    val authority = uri.authority ?: return false
    return authority != context.packageName && !authority.startsWith(context.packageName + ".") &&
        context.packageManager.resolveContentProvider(authority, 0)?.applicationInfo?.uid != Process.myUid()
}

/** Blocking IO. The original bytes stay with their provider; nothing is copied or transcoded. */
internal fun readSingleMedia(context: Context, uri: Uri, hint: String? = null): MediaFile? {
    if (!singleMediaUri(context, uri)) return null
    return try {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: hint
        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) return null
        var name = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "Media"
        var bytes = 0L
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val title = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (title >= 0) cursor.getString(title)?.takeIf { it.isNotBlank() }?.let { name = it }
                val size = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (size >= 0 && !cursor.isNull(size)) bytes = cursor.getLong(size)
            }
        }
        val kind = scopedMediaKind(name, mime) ?: return null
        resolver.openAssetFileDescriptor(uri, "r")?.use { fd ->
            val reader = MediaMetadataRetriever()
            val duration = try {
                if (fd.declaredLength >= 0) reader.setDataSource(fd.fileDescriptor, fd.startOffset, fd.declaredLength)
                else reader.setDataSource(fd.fileDescriptor)
                reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } catch (_: RuntimeException) { 0L } finally { reader.release() }
            MediaFile(uri.toString(), name, duration, bytes.coerceAtLeast(0), 0, kind)
        }
    } catch (_: SecurityException) { null }
      catch (_: java.io.IOException) { null }
      catch (_: RuntimeException) { null }
}
