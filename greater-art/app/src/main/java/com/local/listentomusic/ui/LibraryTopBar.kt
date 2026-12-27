package com.local.listentomusic.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.local.listentomusic.LibraryUiState
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.SortMode
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.components.LiquidMetalSurface
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.gaChromeColor

/** Common actions for all three Library-family pages. */
@Composable
internal fun LibraryTopBar(
    appName: String,
    state: LibraryUiState,
    preferences: UserPreferences,
    playHistory: List<PlayHistoryEntry>,
    onRefresh: () -> Unit,
    onPlayHistoryEnabled: (Boolean) -> Unit,
    onClearPlayHistory: () -> Unit,
    onSortChange: (SortMode) -> Unit,
    onOpenSettings: () -> Unit,
    visibleCount: Int = state.files.size,
    fullLibrary: List<MediaFile> = state.files,
    navigation: (@Composable () -> Unit)? = null,
) {
    val language = preferences.appLanguage
    val activePlaylist = preferences.playlists.firstOrNull { it.id == preferences.activePlaylistId }
    var sortMenuOpen by remember(activePlaylist?.id) { mutableStateOf(false) }
    var historyOpen by remember { mutableStateOf(false) }
    val actions: @Composable () -> Unit = {
        GaIconAction(
            icon = Icons.Rounded.Settings,
            contentDescription = uiText(language, "Settings", "設定"),
            onClick = onOpenSettings,
            modifier = Modifier.inspectElement("SETTINGS_BUTTON", "Opens Greater Art settings"),
        )
        GaIconAction(
            icon = Icons.Rounded.History,
            contentDescription = uiText(language, "Play history", "播放紀錄"),
            onClick = { historyOpen = true },
            tint = if (preferences.playHistoryEnabled) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.inspectElement("PLAY_HISTORY_BUTTON", "Opens optional local playback history"),
        )
        GaIconAction(
            icon = Icons.Rounded.Refresh,
            contentDescription = uiText(language, "Scan again", "重新掃描"),
            onClick = onRefresh,
            modifier = Modifier.inspectElement("REFRESH_LIBRARY_BUTTON", "Rescans Download for supported media"),
        )
        if (activePlaylist == null) Box {
            GaIconAction(
                icon = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = uiText(language, "Sort", "排序"),
                onClick = { sortMenuOpen = true },
                modifier = Modifier.inspectElement("SORT_BUTTON", "Opens Library order choices"),
            )
            DropdownMenu(sortMenuOpen, { sortMenuOpen = false }) {
                SortMode.entries.forEach { mode ->
                    val label = when (mode) {
                        SortMode.CUSTOM -> uiText(language, "Custom order", "自訂排序")
                        SortMode.NAME_ASC -> uiText(language, "Name A–Z", "名稱 A–Z")
                        SortMode.NAME_DESC -> uiText(language, "Name Z–A", "名稱 Z–A")
                        SortMode.DATE_DESC -> uiText(language, "Newest first", "最新優先")
                        SortMode.DATE_ASC -> uiText(language, "Oldest first", "最舊優先")
                    }
                    DropdownMenuItem(
                        text = { Text(if (mode == state.sortMode) "✓  $label" else label) },
                        onClick = { sortMenuOpen = false; onSortChange(mode) },
                    )
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth()
            .inspectElement("LIBRARY_TOP_BAR", "App title, settings, history, refresh, and sort"),
        color = gaChromeColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        val bar = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.md)
        if (navigation != null) {
            Row(bar, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { navigation() }
                actions()
            }
        } else {
            val summary = uiText(language, "$visibleCount files • offline", "$visibleCount 個檔案 • 離線")
            BoxWithConstraints(bar.padding(vertical = GaSpacing.xs)) {
                val measurer = rememberTextMeasurer()
                val titleStyle = MaterialTheme.typography.titleMedium
                val titleWidth = remember(measurer, appName, titleStyle) {
                    measurer.measure(appName, style = titleStyle, maxLines = 1).size.width
                }
                // Keep the mark and every action at full size. Wrap the bar, never the app name alone.
                val actionWidth = GaControl.touchTarget * (if (activePlaylist == null) 4 else 3)
                val fixed = actionWidth + LibraryMarkSize + GaSpacing.sm + GaSpacing.xs
                if (titleWidth + with(LocalDensity.current) { fixed.roundToPx() } <= constraints.maxWidth) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        LibraryIdentity(appName, summary, Modifier.weight(1f).padding(end = GaSpacing.xs))
                        actions()
                    }
                } else {
                    Column {
                        LibraryIdentity(appName, summary, Modifier.fillMaxWidth().padding(top = GaSpacing.xs))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            actions()
                        }
                    }
                }
            }
        }
    }

    if (historyOpen) {
        HistoryDialog(
            language = language,
            history = playHistory,
            library = fullLibrary,
            recording = preferences.playHistoryEnabled,
            onRecordingChange = onPlayHistoryEnabled,
            onClear = onClearPlayHistory,
            onClose = { historyOpen = false },
        )
    }
}

private val LibraryMarkSize = 36.dp

@Composable
private fun LibraryIdentity(appName: String, summary: String, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        val markShape = RoundedCornerShape(GaRadius.compact)
        LiquidMetalSurface(
            modifier = Modifier.size(LibraryMarkSize)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, markShape),
            shape = markShape,
            baseColor = colorResource(com.local.listentomusic.R.color.ga_brand_canvas),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(com.local.listentomusic.R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding(3.dp),
                contentScale = ContentScale.Fit,
            )
        }
        Spacer(Modifier.width(GaSpacing.sm))
        Column {
            Text(appName, style = MaterialTheme.typography.titleMedium)
            Text(
                summary,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
