package com.local.listentomusic.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaSpacing

@Composable
internal fun ExplorerFilters(
    language: AppLanguage,
    current: ExplorerFilter,
    index: ExplorerIndex,
    total: Int,
    onApply: (ExplorerFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember(current) { mutableStateOf(current) }
    val extensions = index.extensionsFor(draft.kind)
    val knownDates = index.knownDates
    val knownDurations = index.knownDurations
    var menuOpen by remember { mutableStateOf(false) }
    val any = scopedText(language, "Any", "不限", "指定なし", "Alle", "Tous", "不限")
    val format = scopedText(language, "File format", "檔案格式", "ファイル形式", "Dateiformat", "Format", "檔案格式")
    val touch = Modifier.sizeIn(minWidth = GaControl.touchTarget, minHeight = GaControl.touchTarget)
    fun days(n: Int) = scopedText(language, "$n days", "$n 天", "$n 日", "$n Tage", "$n jours", "$n 日")

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(GaSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(GaSpacing.md)) {
                Text(scopedText(language, "Filters", "篩選條件", "フィルター", "Filter", "Filtres", "篩選條件"),
                    style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                FilterChoices(scopedText(language, "Type", "類型", "種類", "Typ", "Type", "類型"), draft.kind,
                    listOf(
                        null to scopedText(language, "All", "全部", "すべて", "Alle", "Tous", "全部"),
                        MediaKind.AUDIO to scopedText(language, "Audio", "音訊", "音声", "Audio", "Audio", "音訊"),
                        MediaKind.VIDEO to scopedText(language, "Video", "影片", "動画", "Video", "Vidéo", "影片"),
                    )) { kind ->
                    draft = index.withKind(draft, kind)
                }
                val duration = scopedText(language, "Duration", "長度", "再生時間", "Dauer", "Durée", "長度")
                if (knownDurations < total) MetadataCoverage(duration, knownDurations, total, language)
                if (knownDurations > 0 || draft.length != LengthFilter.ANY) FilterChoices(duration, draft.length,
                    listOf(
                        LengthFilter.ANY to any,
                        LengthFilter.SHORT to scopedText(language, "Under 3 min", "少於 3 分鐘", "3 分未満",
                            "Unter 3 Min.", "Moins de 3 min", "少過 3 分鐘"),
                        LengthFilter.MEDIUM to scopedText(language, "3 to under 10 min", "3 至未滿 10 分鐘", "3 分以上 10 分未満",
                            "3 bis unter 10 Min.", "De 3 à moins de 10 min", "3 分鐘至少過 10 分鐘"),
                        LengthFilter.LONG to scopedText(language, "10+ min", "10 分鐘以上", "10 分以上",
                            "Ab 10 Min.", "10 min ou plus", "10 分鐘或以上"),
                    )) { draft = draft.copy(length = it) }
                if (knownDates < total) MetadataCoverage(scopedText(language, "Date", "日期", "日付", "Datum", "Date", "日期"),
                    knownDates, total, language)
                if (knownDates > 0 || draft.modifiedWithinDays != 0) FilterChoices(scopedText(language, "Modified within", "修改時間", "更新日", "Geändert in den letzten",
                    "Modifié depuis", "修改時間"), draft.modifiedWithinDays,
                    listOf(0 to any, 7 to days(7), 30 to days(30), 365 to days(365))) {
                    draft = draft.copy(modifiedWithinDays = it)
                }
                Box {
                    OutlinedButton(onClick = { menuOpen = true }, modifier = touch.fillMaxWidth(),
                        enabled = extensions.isNotEmpty() || draft.extension.isNotEmpty()) {
                        Text("$format: " + draft.extension.ifEmpty { any }, Modifier.weight(1f))
                        Icon(Icons.Rounded.ExpandMore, null)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false },
                        modifier = Modifier.heightIn(max = 264.dp)) {
                        for (ext in listOf("") + extensions) {
                            DropdownMenuItem(text = { Text(ext.ifEmpty { any }) }, modifier = touch,
                                trailingIcon = { if (draft.extension == ext) Icon(Icons.Rounded.Check, null) },
                                onClick = {
                                    draft = draft.copy(extension = ext)
                                    menuOpen = false
                                })
                        }
                    }
                }
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GaSpacing.xs, Alignment.End)) {
                    TextButton(onClick = { draft = ExplorerFilter() }, modifier = touch, enabled = draft != ExplorerFilter()) {
                        Text(scopedText(language, "Reset all", "全部重設", "すべてリセット", "Zurücksetzen", "Réinitialiser", "全部重設"))
                    }
                    TextButton(onClick = onDismiss, modifier = touch) {
                        Text(scopedText(language, "Cancel", "取消", "キャンセル", "Abbrechen", "Annuler", "取消"))
                    }
                    Button(onClick = { onApply(draft) }, modifier = touch) {
                        Text(scopedText(language, "Apply", "套用", "適用", "Anwenden", "Appliquer", "套用"))
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataCoverage(name: String, known: Int, total: Int, lang: AppLanguage) {
    val message = scopedText(lang, "Available for $known of $total", "$total 項中有 $known 項提供",
        "$total 件中 $known 件で利用可能", "Für $known von $total verfügbar", "Disponible pour $known sur $total", "$total 項有 $known 項提供")
    Text("$name · $message", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun <T> FilterChoices(title: String, current: T, options: List<Pair<T, String>>, onSelect: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(GaSpacing.xs)) {
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
        FlowRow(horizontalArrangement = Arrangement.spacedBy(GaSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(GaSpacing.xs)) {
            options.forEach { (value, label) ->
                val active = current == value
                FilterChip(selected = active, onClick = { onSelect(value) }, label = { Text(label) },
                    modifier = Modifier.sizeIn(minWidth = GaControl.touchTarget, minHeight = GaControl.touchTarget),
                    leadingIcon = if (active) { { Icon(Icons.Rounded.Check, null, Modifier.size(18.dp)) } } else null)
            }
        }
    }
}
