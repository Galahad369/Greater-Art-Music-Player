package com.local.listentomusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.*

private enum class BrowseBy { ARTIST, ALBUM, FOLDER }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryBrowseSheet(files: List<MediaFile>, language: AppLanguage, onReadTags: (Boolean) -> Unit,
    onPlay: (MediaFile, List<MediaFile>) -> Unit, onDismiss: () -> Unit) {
    var mode by rememberSaveable { mutableStateOf<BrowseBy?>(null) }
    var artist by rememberSaveable { mutableStateOf<String?>(null) }
    var album by rememberSaveable { mutableStateOf<String?>(null) }
    var albumArtist by rememberSaveable { mutableStateOf<String?>(null) }
    var folder by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedMode = mode
    val artistLabel = uiText(language, "Artists", "演出者")
    val albumLabel = uiText(language, "Albums", "專輯")
    val folderLabel = uiText(language, "Folders", "資料夾")
    val unknownArtist = uiText(language, "Unknown artist", "未知演出者")
    val unknownAlbum = uiText(language, "Unknown album", "未知專輯")
    val rootFolder = uiText(language, "Library root", "音樂庫根目錄")
    val unknownFolder = uiText(language, "Folder not reported", "未提供資料夾")
    fun folderName(key: String) = if (key == UNREPORTED_BROWSE_FOLDER) unknownFolder else key.ifBlank { rootFolder }
    val chosenArtist = artist
    val chosenAlbum = album
    val chosenFolder = folder
    val readTags by rememberUpdatedState(onReadTags)
    val needsTags = selectedMode == BrowseBy.ARTIST || selectedMode == BrowseBy.ALBUM
    DisposableEffect(needsTags) {
        if (needsTags) readTags(true)
        onDispose { if (needsTags) readTags(false) }
    }
    val artistFiles = remember(files, chosenArtist) {
        if (chosenArtist == null) files else files.filter { it.artist.trim() == chosenArtist }
    }
    val pageTitle = chosenAlbum?.ifBlank { unknownAlbum } ?: chosenFolder?.let(::folderName)
        ?: chosenArtist?.ifBlank { unknownArtist } ?: when (selectedMode) {
            BrowseBy.ARTIST -> artistLabel; BrowseBy.ALBUM -> albumLabel; BrowseBy.FOLDER -> folderLabel
            null -> uiText(language, "Browse by", "瀏覽方式")
        }
    fun back() {
        when {
            album != null -> { album = null; albumArtist = null }
            folder != null -> folder = null
            artist != null -> artist = null
            mode != null -> mode = null
            else -> onDismiss()
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            if (selectedMode != null) TextButton(onClick = ::back) { Text(uiText(language, "Back", "返回")) }
            Text(pageTitle, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            TextButton(onClick = onDismiss) { Text(uiText(language, "Close", "關閉")) }
        }
        key(selectedMode, chosenArtist, chosenAlbum, albumArtist, chosenFolder) {
            when {
                selectedMode == null -> {
                    listOf(BrowseBy.ARTIST to artistLabel, BrowseBy.ALBUM to albumLabel, BrowseBy.FOLDER to folderLabel).forEach { (type, label) ->
                        ListItem(headlineContent = { Text(label) }, modifier = Modifier.clickable { mode = type })
                    }
                }
                chosenAlbum != null || chosenFolder != null -> {
                    val tracks = remember(artistFiles, chosenAlbum, albumArtist, chosenFolder) {
                        if (chosenFolder != null) files.filter { it.browseFolder() == chosenFolder }
                        else albumTrackOrder(artistFiles.filter { it.browseAlbum() == BrowseAlbum(chosenAlbum.orEmpty(), albumArtist.orEmpty()) })
                    }
                    if (tracks.isEmpty()) Text(uiText(language, "No matches", "沒有相符項目"), Modifier.padding(16.dp))
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                        items(tracks, key = { it.id }) { file ->
                            ListItem(headlineContent = { Text(file.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                supportingContent = { Text(file.artist.ifBlank { unknownArtist }) },
                                modifier = Modifier.clickable { onPlay(file, tracks) })
                        }
                    }
                }
                selectedMode == BrowseBy.ALBUM || chosenArtist != null -> {
                    val albums = remember(artistFiles) { artistFiles.groupingBy { it.browseAlbum() }.eachCount().entries
                        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { x: Map.Entry<BrowseAlbum, Int> -> x.key.title }
                            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.key.artist }) }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                        items(albums) { (entry, count) ->
                            ListItem(headlineContent = { Text(entry.title.ifBlank { unknownAlbum }) },
                                supportingContent = { Text(entry.artist.ifBlank { unknownArtist }) }, trailingContent = { Text(count.toString()) },
                                modifier = Modifier.clickable { album = entry.title; albumArtist = entry.artist })
                        }
                    }
                }
                else -> {
                    val artists = selectedMode == BrowseBy.ARTIST
                    val groups = remember(files, artists) { files.groupingBy { if (artists) it.artist.trim() else it.browseFolder() }
                        .eachCount().toSortedMap(compareBy<String> { it.lowercase(java.util.Locale.ROOT) }.thenBy { it }).entries.toList() }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                        items(groups) { (name, count) ->
                            ListItem(headlineContent = { Text(if (artists) name.ifBlank { unknownArtist } else folderName(name)) },
                                trailingContent = { Text(count.toString()) },
                                modifier = Modifier.clickable { if (artists) artist = name else folder = name })
                        }
                    }
                }
            }
        }
    }
}
