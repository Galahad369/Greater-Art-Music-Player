package com.local.listentomusic.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.playback.StackSlot
import com.local.listentomusic.playback.exportStackMix
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal data class StackExportSelection(val slots: List<StackSlot>, val primary: String)

@Composable
internal fun StackExportDialog(selection: StackExportSelection, language: AppLanguage, close: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var job by remember { mutableStateOf<Job?>(null) }
    var percent by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { destination ->
        if (destination != null) job = scope.launch {
            try {
                exportStackMix(context, selection.slots, selection.primary, destination) { percent = it }
                result = uiText(language, "Your WAV file is ready.", "WAV 檔已儲存。")
            } catch (cancel: CancellationException) {
                result = uiText(language, "Export cancelled.", "已取消匯出。")
                throw cancel
            } catch (failure: Exception) {
                result = uiText(language, "Could not export this mix.", "無法匯出混音。") +
                    (failure.localizedMessage?.let { " " + it.take(180) } ?: "")
            } finally { job = null }
        }
    }
    AlertDialog(
        onDismissRequest = { if (job == null) close() },
        title = { Text(uiText(language, "Export mix as WAV", "匯出混音 WAV")) },
        text = {
            when {
                result != null -> Text(result.orEmpty())
                job == null -> Text(uiText(language,
                    "Save one pass, from the start to the end of the primary track. The stereo WAV keeps your levels and timing. Your source files stay unchanged.",
                    "從開頭匯出至主歌曲結束。立體聲 WAV 會保留疊播音量與時間設定，不會更改來源檔。"))
                else -> Column {
                    Text(uiText(language, "Writing WAV", "正在寫入 WAV") + " · " + percent + "%")
                    LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        dismissButton = {
            if (result == null && job == null) TextButton(onClick = close) { Text(uiText(language, "Cancel", "取消")) }
        },
        confirmButton = {
            when {
                result != null -> TextButton(onClick = close) { Text(uiText(language, "Done", "完成")) }
                job != null -> TextButton(onClick = { job?.cancel() }) { Text(uiText(language, "Cancel export", "取消匯出")) }
                else -> TextButton(onClick = {
                    try { picker.launch("Greater Art Mix.wav") }
                    catch (_: ActivityNotFoundException) {
                        result = uiText(language, "A file picker is not available.", "沒有可用的檔案選擇器。")
                    }
                }) { Text(uiText(language, "Choose destination", "選擇儲存位置")) }
            }
        },
    )
}
