package com.local.listentomusic.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.*
import kotlinx.coroutines.launch

@Composable
internal fun DisplayOverrideDialog(file: MediaFile, saved: LocalOverride?, language: AppLanguage,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?, onSave: suspend (String, String, Boolean) -> Boolean, onDismiss: () -> Unit) {
    var title by remember(file.path) { mutableStateOf(saved?.title.orEmpty()) }
    var cover by remember(file.path) { mutableStateOf(saved?.coverUri.orEmpty()) }
    var pickedCover by remember(file.path) { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { cover = uri.toString(); pickedCover = true; error = null }
    }
    AlertDialog(onDismissRequest = { if (!saving) onDismiss() }, title = { Text(uiText(language, "Local title & cover", "本機標題與封面")) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(uiText(language, "Only changes this app. Your original file stays untouched.", "只更改此應用程式內的顯示，不會修改原始檔案。"))
            OutlinedTextField(title, { title = it.take(300) }, enabled = !saving, label = { Text(uiText(language, "Display title (blank = original)", "顯示標題（空白＝原始標題）")) }, modifier = Modifier.fillMaxWidth())
            QueueThumbnail(file.copy(coverUri = cover), onLoadThumbnail)
            TextButton(enabled = !saving, onClick = { picker.launch(arrayOf("image/*")) }) { Text(uiText(language, "Choose image", "選擇圖片")) }
            TextButton(enabled = !saving, onClick = { title = ""; cover = ""; pickedCover = false }) { Text(uiText(language, "Use original title and artwork", "使用原始標題及封面")) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(enabled = !saving, onClick = {
        if (!saving) {
            saving = true
            scope.launch {
                try {
                    if (onSave(title, cover, pickedCover)) onDismiss()
                    else error = uiText(language, "Not saved. Try again or choose another image.", "尚未儲存。請重試或選擇其他圖片。")
                } finally { saving = false }
            }
        }
    }) { Text(uiText(language, "Save", "儲存")) } },
        dismissButton = { TextButton(enabled = !saving, onClick = onDismiss) { Text(uiText(language, "Cancel", "取消")) } })
}

@Composable
internal fun RulePlaylistDialog(language: AppLanguage, onCreate: (String, PlaylistRule) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }; var folder by remember { mutableStateOf("") }
    var extension by remember { mutableStateOf("") }; var text by remember { mutableStateOf("") }
    val valid = name.isNotBlank() && folder.replace('\\', '/').split('/').none { it == ".." }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(uiText(language, "Rule-based playlist", "規則播放清單")) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(uiText(language, "Updates after scanning. All filled rules must match. No listening history is used.", "掃描後自動更新，所有已填規則都須符合，不使用播放紀錄。"), style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(name, { name = it.take(60) }, label = { Text(uiText(language, "Playlist name", "播放清單名稱")) }, singleLine = true)
            OutlinedTextField(folder, { folder = it.take(300) }, label = { Text(uiText(language, "Folder inside Download (optional)", "Download 內的資料夾（選填）")) }, placeholder = { Text("Concerts") }, singleLine = true)
            OutlinedTextField(extension, { extension = it.take(12) }, label = { Text(uiText(language, "Format (optional)", "格式（選填）")) }, placeholder = { Text("flac") }, singleLine = true)
            OutlinedTextField(text, { text = it.take(100) }, label = { Text(uiText(language, "Title contains (optional)", "標題包含（選填）")) }, singleLine = true)
        }
    }, confirmButton = { TextButton(enabled = valid, onClick = { onCreate(name, PlaylistRule(folder.trim(), extension.trim(), text.trim())); onDismiss() }) { Text(uiText(language, "Create", "建立")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText(language, "Cancel", "取消")) } })
}
