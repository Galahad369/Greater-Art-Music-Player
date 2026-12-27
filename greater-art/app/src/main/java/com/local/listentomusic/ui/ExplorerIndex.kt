package com.local.listentomusic.ui

import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.UNREPORTED_BROWSE_FOLDER
import com.local.listentomusic.model.naturalNames
import com.local.listentomusic.model.searchText

internal enum class ExplorerScope { ALL, FOLDERS, FAVORITES, RECENT }
internal enum class LengthFilter { ANY, SHORT, MEDIUM, LONG }

internal data class ExplorerFilter(
    val kind: MediaKind? = null,
    val extension: String = "",
    val length: LengthFilter = LengthFilter.ANY,
    val modifiedWithinDays: Int = 0,
)

internal data class ExplorerPage(
    val folders: List<ExplorerFolder>,
    val files: List<MediaFile>,
    // Artist/album groups include matching descendants; playback and selection use direct rows.
    val groupFiles: List<MediaFile> = files,
)
internal data class ExplorerFolder(val path: String, val count: Int)

/** A snapshot of already-discovered rows. Provider IDs are identities, never folder paths. */
internal class ExplorerIndex(files: List<MediaFile>, root: String) {
    private class Entry(val file: MediaFile, rootPrefix: String?) {
        private val relative = (file.relativePath?.replace('\\', '/') ?: file.sourcePath.takeIf {
            rootPrefix != null && it.startsWith(rootPrefix)
        }?.removePrefix(rootPrefix.orEmpty()))?.takeIf { path ->
            ':' !in path && '\u0000' !in path && path.split('/').none { it.isBlank() || it == "." || it == ".." }
        }
        val folder = relative?.substringBeforeLast('/', "") ?: UNREPORTED_BROWSE_FOLDER
        private val name = file.name.takeUnless { it.startsWith("content://", ignoreCase = true) }.orEmpty()
        val extension = (relative?.substringAfterLast('/') ?: name.takeUnless { file.hasLocalTitle })
            ?.substringAfterLast('.', "")?.lowercase().orEmpty()
        val text = searchText(listOf(name, file.artist, file.album, relative.orEmpty()).joinToString("\u0000"))
        val length = when {
            file.durationMs <= 0 -> LengthFilter.ANY
            file.durationMs < 180_000 -> LengthFilter.SHORT
            file.durationMs < 600_000 -> LengthFilter.MEDIUM
            else -> LengthFilter.LONG
        }
    }

    private val rootPrefix = root.takeIf { it.startsWith('/') }?.let { it.trimEnd('/') + "/" }
    private val entries = files.map { Entry(it, rootPrefix) }
    val knownDurations = entries.count { it.file.durationMs > 0 }
    val knownDates = entries.count { it.file.modifiedMs > 0 }
    private val formats = MediaKind.entries.associateWith { kind ->
        entries.asSequence().filter { it.file.kind == kind }.map { it.extension }
            .filter { it.isNotEmpty() }.distinct().sorted().toList()
    }
    val extensions = formats.values.flatten().distinct().sorted()

    fun extensionsFor(kind: MediaKind?): List<String> = if (kind == null) extensions else formats.getValue(kind)

    fun withKind(filter: ExplorerFilter, kind: MediaKind?): ExplorerFilter {
        val extension = filter.extension.trim().removePrefix(".").lowercase()
        return filter.copy(kind = kind, extension = if (extension in extensionsFor(kind)) extension else "")
    }

    // Sort each directory once. Filtering can then omit empty branches without re-sorting names.
    private val children = buildSet {
        for (entry in entries) {
            var path = entry.folder
            while (path.isNotEmpty() && add(path)) path = path.substringBeforeLast('/', "")
        }
    }.sortedWith(naturalNames).groupBy { it.substringBeforeLast('/', "") }

    fun page(
        scope: ExplorerScope,
        folder: String,
        query: String,
        filter: ExplorerFilter,
        favorites: Set<String>,
        recent: List<String>,
        nowMs: Long,
    ): ExplorerPage {
        val needle = searchText(query.trim())
        val extension = filter.extension.trim().removePrefix(".").lowercase()
        val earliest = (nowMs - filter.modifiedWithinDays * 86_400_000L).coerceAtLeast(1L)
        val prefix = if (folder.isEmpty()) "" else "$folder/"
        val counts = mutableMapOf<String, Int>()
        val matches = mutableListOf<MediaFile>()
        val groupFiles = if (scope == ExplorerScope.FOLDERS) mutableListOf<MediaFile>() else null
        val rows = if (scope == ExplorerScope.RECENT) {
            resolveHistoryFiles(recent, entries) { it.file }.filterNotNull().distinctBy { it.file.path }
        } else entries
        for (entry in rows) {
            val file = entry.file
            if (scope == ExplorerScope.FAVORITES && file.path !in favorites) continue
            if (filter.kind != null && filter.kind != file.kind) continue
            if (extension.isNotEmpty() && extension != entry.extension) continue
            if (filter.length != LengthFilter.ANY && filter.length != entry.length) continue
            if (filter.modifiedWithinDays > 0 && file.modifiedMs !in earliest..nowMs) continue
            if (needle.isNotEmpty() && needle !in entry.text) continue
            if (scope != ExplorerScope.FOLDERS || entry.folder == folder) {
                matches.add(file)
            } else if (entry.folder.startsWith(prefix)) {
                val end = entry.folder.indexOf('/', prefix.length)
                val child = if (end < 0) entry.folder else entry.folder.substring(0, end)
                counts[child] = counts.getOrDefault(child, 0) + 1
            } else continue
            groupFiles?.add(file)
        }
        val folders = if (counts.isEmpty()) emptyList() else children[folder].orEmpty().mapNotNull { path ->
            counts[path]?.let { ExplorerFolder(path, it) }
        }
        return ExplorerPage(folders, matches, groupFiles ?: matches)
    }
}
