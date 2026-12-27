package com.local.listentomusic.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.BrowseAlbum
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.albumTrackOrder
import com.local.listentomusic.model.browseAlbum
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.theme.GaSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryBrowseSheet(
    files: List<MediaFile>,
    language: AppLanguage,
    onReadTags: (Boolean) -> Unit,
    onPlay: (MediaFile, List<MediaFile>) -> Unit,
    onDismiss: () -> Unit,
    byArtist: Boolean,
) {
    var artist by rememberSaveable(byArtist) { mutableStateOf<String?>(null) }
    var album by rememberSaveable(byArtist) { mutableStateOf<String?>(null) }
    var albumArtist by rememberSaveable(byArtist) { mutableStateOf<String?>(null) }
    val unknownArtist = uiText(language, "Unknown artist", "未知演出者")
    val unknownAlbum = uiText(language, "Unknown album", "未知專輯")
    val chosenArtist = artist
    val chosenAlbum = album
    val readTags by rememberUpdatedState(onReadTags)
    DisposableEffect(Unit) {
        readTags(true)
        onDispose { readTags(false) }
    }
    val artistFiles = remember(files, chosenArtist) {
        if (chosenArtist == null) files else files.filter { it.artist.trim() == chosenArtist }
    }
    val pageTitle = chosenAlbum?.ifBlank { unknownAlbum } ?: chosenArtist?.ifBlank { unknownArtist }
        ?: if (byArtist) uiText(language, "Artists", "演出者") else uiText(language, "Albums", "專輯")
    fun back() {
        if (album != null) {
            album = null
            albumArtist = null
        } else artist = null
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Row(Modifier.fillMaxWidth().padding(horizontal = GaSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
            if (chosenArtist != null || chosenAlbum != null) {
                GaIconAction(Icons.AutoMirrored.Rounded.ArrowBack, uiText(language, "Back", "返回"), ::back)
            }
            Text(pageTitle, Modifier.weight(1f).padding(horizontal = GaSpacing.sm).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            GaIconAction(Icons.Rounded.Close, uiText(language, "Close", "關閉"), onDismiss)
        }
        key(byArtist, chosenArtist, chosenAlbum, albumArtist) {
            when {
                chosenAlbum != null -> {
                    val tracks = remember(artistFiles, chosenAlbum, albumArtist) {
                        val selected = BrowseAlbum(chosenAlbum, albumArtist.orEmpty())
                        albumTrackOrder(artistFiles.filter { it.browseAlbum() == selected })
                    }
                    if (tracks.isEmpty()) Text(uiText(language, "No matches", "沒有相符項目"), Modifier.padding(GaSpacing.lg))
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                        items(tracks, key = { it.id }) { file ->
                            ListItem(headlineContent = { Text(file.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                supportingContent = { Text(file.artist.ifBlank { unknownArtist }) },
                                modifier = Modifier.clickable { onPlay(file, tracks) })
                        }
                    }
                }
                artistFiles.isEmpty() -> Text(uiText(language, "No matches", "沒有相符項目"), Modifier.padding(GaSpacing.lg))
                !byArtist || chosenArtist != null -> {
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
                    val groups = remember(files) { files.groupingBy { it.artist.trim() }
                        .eachCount().toSortedMap(compareBy<String> { it.lowercase(java.util.Locale.ROOT) }.thenBy { it }).entries.toList() }
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 440.dp)) {
                        items(groups) { (name, count) ->
                            ListItem(headlineContent = { Text(name.ifBlank { unknownArtist }) },
                                trailingContent = { Text(count.toString()) },
                                modifier = Modifier.clickable { artist = name })
                        }
                    }
                }
            }
        }
    }
}
