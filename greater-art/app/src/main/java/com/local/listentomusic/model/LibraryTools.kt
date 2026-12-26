package com.local.listentomusic.model

import java.text.Normalizer
import java.util.Locale

/** Local display changes only. The source file is never rewritten. */
data class LocalOverride(val title: String = "", val coverUri: String = "")

data class PlaylistRule(val folder: String = "", val extension: String = "", val text: String = "") {
    fun matches(file: MediaFile, root: String): Boolean {
        val content = MediaSource.parse(file.sourcePath) is MediaSource.ContentUri
        val relative = file.relativePath ?: if (content) "" else file.sourcePath.removePrefix(root.trimEnd('/') + "/")
        val filename = file.relativePath ?: if (content) file.name else file.sourcePath
        val wanted = folder.trim().trim('/').replace('\\', '/')
        return (wanted.isEmpty() || relative.startsWith("$wanted/", true)) &&
            (extension.isBlank() || filename.substringAfterLast('.').equals(extension.trim().removePrefix("."), true)) &&
            (text.isBlank() || searchText(file.name).contains(searchText(text.trim())))
    }
}

// Strip Latin accents for search, not Japanese voicing marks (カ and ガ are different).
private val latinAccents = Regex("(\\p{IsLatin})\\p{M}+")
fun searchText(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
    .replace(latinAccents, "$1").lowercase(Locale.ROOT)

/** Display only. Never decode a filesystem name, or use the display label as an ID. */
internal fun mediaLeaf(id: String): String {
    val path = sourceMediaPath(id)
    return if (path.startsWith("content://")) {
        runCatching { java.net.URI(path).path.substringAfterLast('/') }.getOrNull()
            ?.takeIf { it.isNotBlank() } ?: "Media"
    } else path.substringAfterLast('/').substringAfterLast('\\')
}

/** Matches a user-owned Stack keyword against local title or source path only. */
fun matchesStackKeyword(file: MediaFile, keyword: String): Boolean {
    val wanted = searchText(keyword.trim())
    if (wanted.isEmpty()) return false
    val location = file.relativePath ?: file.sourcePath.takeIf { it.startsWith('/') }
    return searchText(file.name).contains(wanted) || (location != null && searchText(location).contains(wanted))
}

/**
 * Pinned Stack tracks keep their saved order; current local keyword matches are appended
 * in library order. Missing pinned files are skipped and duplicates collapse by media path.
 */
fun expandStackKeyword(
    explicitPaths: List<String>,
    library: List<MediaFile>,
    keyword: String,
): List<MediaFile> {
    val byPath = library.associateBy(MediaFile::path)
    val pinned = explicitPaths.mapNotNull(byPath::get)
    val matches = if (keyword.isBlank()) emptyList() else library.filter { matchesStackKeyword(it, keyword) }
    return (pinned + matches).distinctBy(MediaFile::path)
}

fun mediaTitle(title: String, path: String?): String {
    val extension = path?.let(::sourceMediaPath)?.substringAfterLast('.', "").orEmpty()
    return if (extension.isNotBlank() && title.endsWith(".$extension", true)) title.dropLast(extension.length + 1) else title
}

/** Number runs compare without integer conversion, so very long filenames cannot overflow. */
val naturalNames: Comparator<String> = Comparator { left, right ->
    val a = searchText(left); val b = searchText(right)
    var i = 0; var j = 0; var result = 0
    while (i < a.length && j < b.length && result == 0) {
        if (a[i] in '0'..'9' && b[j] in '0'..'9') {
            val ai = i; val bj = j
            while (i < a.length && a[i] in '0'..'9') i++
            while (j < b.length && b[j] in '0'..'9') j++
            val x = a.substring(ai, i).trimStart('0').ifEmpty { "0" }
            val y = b.substring(bj, j).trimStart('0').ifEmpty { "0" }
            result = x.length.compareTo(y.length).takeIf { it != 0 } ?: x.compareTo(y)
        } else { result = a[i++].compareTo(b[j++]) }
    }
    if (result != 0) result else (a.length - i).compareTo(b.length - j).takeIf { it != 0 }
        ?: left.compareTo(right)
}
