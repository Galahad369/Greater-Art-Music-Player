package com.local.listentomusic.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.gaDividerColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun HistoryDialog(
    language: AppLanguage,
    history: List<PlayHistoryEntry>,
    library: List<MediaFile>,
    recording: Boolean,
    onRecordingChange: (Boolean) -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
) {
    val hasHistory = history.isNotEmpty()
    // Null closes search. Never save the query or history in a state bundle.
    var query by remember(hasHistory) { mutableStateOf<String?>(null) }
    var confirming by remember(hasHistory) { mutableStateOf(false) }
    val back = { if (query != null) query = null else onClose() }
    val rows by produceState<List<HistoryRow>?>(null, history, library, language) {
        value = withContext(Dispatchers.Default) { historyRows(history, library, language) }
    }
    val matches = remember(rows, query) { rows?.matchingHistory(query.orEmpty()) }
    val burn = uiText(language, "Burn history", "燒毀紀錄")
    Dialog(
        onDismissRequest = back,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 680.dp).fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(GaSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (query != null) {
                            GaIconAction(Icons.AutoMirrored.Rounded.ArrowBack, uiText(language, "Back", "返回"), back)
                            val focus = remember { FocusRequester() }
                            OutlinedTextField(
                                value = query.orEmpty(),
                                onValueChange = { query = it },
                                modifier = Modifier.weight(1f).padding(end = GaSpacing.md).focusRequester(focus),
                                singleLine = true,
                                placeholder = { Text(uiText(language, "Search", "搜尋")) },
                                trailingIcon = {
                                    if (!query.isNullOrEmpty()) GaIconAction(
                                        Icons.Rounded.Close,
                                        uiText(language, "Clear filter", "清除篩選"),
                                        { query = "" },
                                    )
                                },
                            )
                            LaunchedEffect(Unit) { focus.requestFocus() }
                        } else {
                            GaIconAction(Icons.Rounded.Close, uiText(language, "Close", "關閉"), back)
                            Text(
                                uiText(language, "Play history", "播放紀錄"),
                                Modifier.weight(1f).padding(horizontal = GaSpacing.xs).semantics { heading() },
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (hasHistory) {
                                GaIconAction(Icons.Rounded.Search, uiText(language, "Search", "搜尋"), { query = "" })
                                GaIconAction(
                                    Icons.Rounded.LocalFireDepartment, burn, { confirming = true },
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = gaDividerColor())
                    HistoryTimeline(
                        language = language,
                        rows = if (hasHistory) matches else emptyList(),
                        query = query,
                        recording = recording,
                        onRecordingChange = onRecordingChange,
                    )
                }
            }
        }
        if (confirming) {
            AlertDialog(
                onDismissRequest = { confirming = false },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            uiText(language, "Burn all play history?", "燒毀所有播放紀錄？"),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(GaSpacing.md))
                        Text(uiText(language,
                            "This permanently removes the local record. Media files and playlists are unchanged.",
                            "這會永久移除本機紀錄，媒體檔案與播放清單不會變更。",
                        ))
                    }
                },
                confirmButton = {
                    TextButton(onClick = { confirming = false; onClear() }) {
                        Text(burn, color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirming = false }) { Text(uiText(language, "Cancel", "取消")) }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryTimeline(
    language: AppLanguage,
    rows: List<HistoryRow>?,
    query: String?,
    recording: Boolean,
    onRecordingChange: (Boolean) -> Unit,
) {
    val timeline = rememberLazyListState()
    val results = rememberLazyListState()
    LaunchedEffect(query) {
        if (query != null) results.scrollToItem(0)
    }
    val stackTime = LocalDensity.current.fontScale > 1.3f
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = if (query == null) timeline else results,
        contentPadding = PaddingValues(horizontal = GaSpacing.lg, vertical = GaSpacing.sm),
    ) {
        if (query == null) item {
            Row(
                Modifier.fillMaxWidth()
                    .toggleable(value = recording, role = Role.Switch, onValueChange = onRecordingChange)
                    .padding(vertical = GaSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(GaSpacing.lg),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GaSpacing.xs)) {
                    Text(uiText(language, "Record locally", "只在本機記錄"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        uiText(language,
                            "Disabled by default. History is never exported in settings backups.",
                            "預設關閉，播放紀錄永遠不會匯出到設定備份。",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = recording, onCheckedChange = null)
            }
        }
        if (rows == null) {
            item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        } else if (rows.isEmpty()) {
            item {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = GaSpacing.xxl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(GaSpacing.sm),
                ) {
                    Icon(
                        if (query == null) Icons.Rounded.History else Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(GaControl.prominentIcon),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        if (query == null) uiText(language, "No local play history", "尚無本機播放紀錄")
                        else uiText(language, "No matches", "沒有相符結果"),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    if (query != null) Text(
                        uiText(language, "Try a different search.", "請嘗試其他搜尋字詞。"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            // Keep the recorded order even across clock changes. Duplicate plays can
            // have the same path and timestamp, so neither is a unique list key.
            var next = 0
            while (next < rows.size) {
                val first = next
                val day = rows[first].day
                while (next < rows.size && rows[next].day == day) next++
                stickyHeader {
                    Row(
                        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
                            .padding(vertical = GaSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(GaSpacing.md),
                    ) {
                        Text(
                            day,
                            Modifier.semantics { heading() },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        HorizontalDivider(Modifier.weight(1f), color = gaDividerColor())
                    }
                }
                items(next - first) { offset ->
                    HistoryTrack(rows[first + offset], stackTime)
                }
            }
        }
    }
}

@Composable
private fun HistoryTrack(row: HistoryRow, stackTime: Boolean) {
    val detailColor = MaterialTheme.colorScheme.onSurfaceVariant
    val time: @Composable () -> Unit = {
        Text(row.time, style = MaterialTheme.typography.bodySmall, color = detailColor)
    }
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(vertical = GaSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(GaSpacing.lg),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GaSpacing.micro)) {
            Text(row.title, style = MaterialTheme.typography.titleMedium)
            if (row.artist.isNotEmpty()) {
                Text(row.artist, style = MaterialTheme.typography.bodyMedium, color = detailColor)
            }
            if (stackTime) time()
        }
        if (!stackTime) Box(Modifier.padding(top = GaSpacing.micro)) { time() }
    }
}
