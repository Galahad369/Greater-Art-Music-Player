package com.local.listentomusic.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.SavedStack
import com.local.listentomusic.data.mediaReadable
import com.local.listentomusic.data.readSingleMedia
import com.local.listentomusic.model.MediaFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal suspend fun resolveSavedStackRows(context: Context, paths: List<String>, library: List<MediaFile>): List<MediaFile> =
    withContext(Dispatchers.IO) {
        if (paths.isEmpty()) return@withContext emptyList()
        val grants = context.contentResolver.persistedUriPermissions.filter { it.isReadPermission }.associateBy { it.uri.toString() }
        paths.mapNotNull { path ->
            library.firstOrNull { it.path == path }?.takeIf { mediaReadable(context, it) }
                ?: grants[path]?.let { readSingleMedia(context, it.uri) }
        }
    }

@Composable
internal fun SavedStackFilesDialog(saved: SavedStack, files: List<MediaFile>, language: AppLanguage,
    onReplace: suspend (String, String, Uri) -> Boolean, onDismiss: () -> Unit, onLoad: (List<MediaFile>) -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var target by rememberSaveable(saved.id) { mutableStateOf<String?>(null) }
    var warning by rememberSaveable(saved.id) { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var generation by remember { mutableIntStateOf(0) }
    var rows by remember(saved, files, generation) { mutableStateOf<List<MediaFile>?>(null) }
    LaunchedEffect(saved, files, generation) {
        val found = resolveSavedStackRows(context, saved.tracks.map { it.path }, files)
        rows = found
        if (found.size == saved.tracks.size) onLoad(found)
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val old = target
        target = null
        if (uri != null && old != null) scope.launch {
            busy = true
            try {
                warning = !onReplace(saved.id, old, uri)
                if (!warning) generation++
            } finally { busy = false }
        }
    }
    AlertDialog(onDismissRequest = { if (!busy) onDismiss() }, title = { Text(saved.name) },
        text = {
            if (rows == null || busy) CircularProgressIndicator()
            else LazyColumn {
                item { Text(uiText(language, "Locate each missing file. Its slot settings stay the same.",
                    "請選擇每首遺失歌曲的替代檔案。原有設定將會保留。")) }
                items(saved.tracks.filter { track -> rows.orEmpty().none { it.path == track.path } }, key = { it.path }) { track ->
                    Column {
                        Text(Uri.decode(track.path.substringAfterLast('/')).substringAfterLast('/'),
                            style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { target = track.path; warning = false; picker.launch(arrayOf("audio/*", "video/*")) }) {
                            Text(uiText(language, "Locate file", "尋找檔案"))
                        }
                    }
                }
                if (warning) item { Text(uiText(language, "Choose a readable media file that is not already in this Stack.",
                    "請選擇可讀取且尚未加入這組疊播的媒體檔案。"), color = MaterialTheme.colorScheme.error) }
            }
        }, confirmButton = {
            if (!rows.isNullOrEmpty() && rows.orEmpty().size < saved.tracks.size) TextButton(enabled = !busy,
                onClick = { onLoad(rows.orEmpty()) }) { Text(uiText(language, "Load available tracks", "載入可用歌曲")) }
        }, dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text(uiText(language, "Back", "返回")) } })
}
