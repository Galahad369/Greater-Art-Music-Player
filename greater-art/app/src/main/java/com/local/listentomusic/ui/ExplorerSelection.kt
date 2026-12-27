package com.local.listentomusic.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.playback.StackPlayback
import com.local.listentomusic.ui.components.GaChromeSurface
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaSpacing

private enum class SelectionPrompt { ADD, CREATE, SHARE }

@Composable
internal fun ExplorerSelection(
    preferences: UserPreferences,
    selected: List<MediaFile>,
    total: Int,
    onCancel: () -> Unit,
    onSelectAll: () -> Unit,
    onStack: (List<MediaFile>) -> Boolean,
    onAdd: (String, List<String>) -> Unit,
    onCreate: (String, List<String>) -> Unit,
    onShare: (List<MediaFile>) -> Unit,
) {
    val language = preferences.appLanguage
    val count = selected.size
    val all = count > 0 && count == total
    val selectedLabel = scopedText(language, "$count selected", "已選取 $count 項", "$count 件を選択中",
        "$count ausgewählt", "Sélection : $count", "已揀 $count 項")
    val create = scopedText(language, "Create playlist", "建立播放清單", "プレイリストを作成",
        "Playlist erstellen", "Créer une playlist", "建立播放清單")
    val cancel = scopedText(language, "Cancel", "取消", "キャンセル", "Abbrechen", "Annuler", "取消")
    val touch = Modifier.heightIn(min = GaControl.touchTarget)
    // A refresh must not silently change the files behind a confirmation.
    var prompt by remember(selected) { mutableStateOf<SelectionPrompt?>(null) }

    GaChromeSurface(Modifier.fillMaxWidth()) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            Row(Modifier.horizontalScroll(rememberScrollState()).widthIn(min = maxWidth),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GaIconAction(Icons.Rounded.Close, scopedText(language, "Clear selection", "清除選取", "選択を解除",
                        "Auswahl aufheben", "Effacer la sélection", "取消選取"), onCancel)
                    Text(count.toString(), Modifier.padding(end = GaSpacing.sm)
                        .clearAndSetSemantics { contentDescription = selectedLabel }, style = MaterialTheme.typography.titleMedium)
                }
                Row {
                    GaIconAction(if (all) Icons.Rounded.Deselect else Icons.Rounded.SelectAll,
                        if (all) scopedText(language, "Deselect all", "全部取消選取", "すべて選択解除",
                            "Alle abwählen", "Tout désélectionner", "全部取消選取")
                        else scopedText(language, "Select all", "全選", "すべて選択", "Alle auswählen", "Tout sélectionner", "全選"),
                        if (all) onCancel else onSelectAll, enabled = total > 0)
                    GaIconAction(Icons.Rounded.Layers, scopedText(language, "Stack together (2–8 files)", "疊播（2–8 個檔案）",
                        "同時再生（2～8 ファイル）", "Zusammen abspielen (2–8 Dateien)", "Lecture simultanée (2 à 8 fichiers)", "一齊播放（2–8 個檔案）"),
                        onClick = { if (onStack(selected)) onCancel() }, enabled = count in 2..StackPlayback.MAX_TRACKS,
                        modifier = Modifier.inspectElement("STACK_TOGETHER_BUTTON", "Play 2–8 selected files simultaneously"))
                    Box {
                        GaIconAction(Icons.AutoMirrored.Rounded.PlaylistAdd, scopedText(language, "Add to playlist", "加入播放清單",
                            "プレイリストに追加", "Zur Playlist hinzufügen", "Ajouter à une playlist", "加入播放清單"),
                            onClick = { prompt = SelectionPrompt.ADD }, enabled = count > 0)
                        DropdownMenu(prompt == SelectionPrompt.ADD, { prompt = null }, modifier = Modifier.heightIn(max = 264.dp)) {
                            DropdownMenuItem(text = { Text(create) }, leadingIcon = { Icon(Icons.Rounded.Add, null) },
                                modifier = touch, onClick = { prompt = SelectionPrompt.CREATE })
                            preferences.playlists.filter { it.rule == null }.forEach { playlist ->
                                DropdownMenuItem(text = { Text(playlist.name) }, modifier = touch, onClick = {
                                    prompt = null
                                    onAdd(playlist.id, selected.map { it.path })
                                    onCancel()
                                })
                            }
                        }
                    }
                    GaIconAction(Icons.Rounded.Share, scopedText(language, "Share selected files", "分享已選檔案", "選択したファイルを共有",
                        "Auswahl teilen", "Partager la sélection", "分享揀咗嘅檔案"),
                        onClick = { prompt = SelectionPrompt.SHARE }, enabled = count > 0)
                }
            }
        }
    }
    if (prompt == SelectionPrompt.CREATE || prompt == SelectionPrompt.SHARE) {
        val sharing = prompt == SelectionPrompt.SHARE
        val originals = remember(selected) { selected.distinctBy { it.sourcePath } }
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { prompt = null },
            title = { Text(if (sharing) scopedText(language, "Share original files?", "分享原始檔案？", "元のファイルを共有しますか？",
                "Originaldateien teilen?", "Partager les fichiers originaux ?", "分享原始檔案？") else create) },
            text = {
                if (sharing) {
                    val size = originals.sumOf { it.sizeBytes.coerceAtLeast(0L) }
                    Text(shareBatchMessage(language, originals.size, formatBytes(size)), Modifier.verticalScroll(rememberScrollState()))
                } else {
                    OutlinedTextField(name, { name = it.take(60) }, singleLine = true, label = {
                        Text(scopedText(language, "Playlist name", "播放清單名稱", "プレイリスト名", "Playlistname", "Nom de la playlist", "播放清單名"))
                    })
                }
            },
            confirmButton = {
                TextButton(enabled = count > 0 && (sharing || name.isNotBlank()), modifier = touch, onClick = {
                    prompt = null
                    if (sharing) onShare(originals) else {
                        onCreate(name.trim(), selected.map { it.path })
                        onCancel()
                    }
                }) {
                    Text(if (sharing) scopedText(language, "Share files", "分享檔案", "共有", "Dateien teilen", "Partager", "分享檔案")
                        else scopedText(language, "Create", "建立", "作成", "Erstellen", "Créer", "建立"))
                }
            },
            dismissButton = { TextButton(onClick = { prompt = null }, modifier = touch) { Text(cancel) } },
        )
    }
}
