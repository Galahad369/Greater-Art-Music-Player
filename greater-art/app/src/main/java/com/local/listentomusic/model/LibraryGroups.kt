package com.local.listentomusic.model

internal data class BrowseAlbum(val title: String, val artist: String)
internal const val UNREPORTED_BROWSE_FOLDER = "\u0000"

internal fun MediaFile.browseAlbum() = BrowseAlbum(album.trim(), albumArtist.ifBlank { artist }.trim())

internal fun MediaFile.browseFolder(): String {
    // A provider document ID need not be a path. Use the discovered relative path when known.
    val location = relativePath ?: sourcePath.takeIf { it.startsWith("/") } ?: return UNREPORTED_BROWSE_FOLDER
    return location.replace('\\', '/').substringBeforeLast('/', "")
}

internal fun albumTrackOrder(files: List<MediaFile>): List<MediaFile> = files.sortedWith(
    compareBy<MediaFile> { it.discNumber ?: 1 }.thenBy { it.trackNumber ?: Int.MAX_VALUE }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }.thenBy { it.id },
)
