package com.local.listentomusic.ui

import android.graphics.Bitmap
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.LibraryRowSize
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.UNREPORTED_BROWSE_FOLDER
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext

/** Keep the original playlist and its search intact while browsing the whole collection. */
@Composable
internal fun LibraryExplorer(
    files: List<MediaFile>,
    root: String,
    preferences: UserPreferences,
    history: List<PlayHistoryEntry>,
    current: String?,
    playing: Boolean,
    onFavorite: (String) -> Unit,
    load: suspend (MediaFile) -> Bitmap?,
    peek: (MediaFile) -> Bitmap?,
    viewport: (String, List<MediaFile>, List<MediaFile>, Boolean) -> Unit,
    onReadTags: (Boolean) -> Unit,
    onPlay: (MediaFile, List<MediaFile>) -> Unit,
    onStack: (List<MediaFile>) -> Boolean,
    onAdd: (String, List<String>) -> Unit,
    onCreate: (String, List<String>) -> Unit,
    onShare: (List<MediaFile>) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = preferences.appLanguage
    var scope by rememberSaveable { mutableStateOf(ExplorerScope.ALL) }
    var folder by rememberSaveable { mutableStateOf("") }
    var grid by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by remember { mutableStateOf(ExplorerFilter()) }
    var showFilters by remember { mutableStateOf(false) }
    var byArtist by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val favorites = remember(preferences.favouritePaths) { preferences.favouritePaths.toHashSet() }
    val recent = remember(history, preferences.playHistoryEnabled) {
        if (preferences.playHistoryEnabled) history.map { it.path } else emptyList()
    }
    // Build search keys once per collection, never on a scroll or a playback tick.
    val generation = remember(files, root) { Any() }
    val index = key(generation) {
        if (files.size < 100) remember { ExplorerIndex(files, root) }
        else produceState<ExplorerIndex?>(null) {
            value = withContext(Dispatchers.Default) { ExplorerIndex(files, root) }
        }.value
    }
    val page = remember(index, scope, folder, query, filter, favorites, recent) {
        index?.page(scope, folder, query, filter, favorites, recent, System.currentTimeMillis())
    }
    val tracks = page?.files.orEmpty()
    var selectedIds by remember(scope, folder, query, filter) { mutableStateOf(emptySet<String>()) }
    // A tag refresh can replace every MediaFile without changing any ID. Never
    // turn selection taps into playback while the replacement index is loading.
    LaunchedEffect(page) {
        if (page != null && selectedIds.isNotEmpty()) {
            selectedIds = selectedIds.intersect(tracks.mapTo(hashSetOf()) { it.path })
        }
    }
    val selection = remember(tracks, selectedIds) {
        if (selectedIds.isEmpty()) emptyList() else tracks.filter { it.path in selectedIds }
    }
    fun back() {
        when {
            selectedIds.isNotEmpty() -> selectedIds = emptySet()
            searching -> { query = ""; searching = false }
            folder.isNotEmpty() -> folder = folder.substringBeforeLast('/', "")
            else -> onDismiss()
        }
    }
    fun toggle(file: MediaFile) {
        selectedIds = if (file.path in selectedIds) selectedIds - file.path else selectedIds + file.path
    }
    val filtering = filter != ExplorerFilter()
    Dialog(onDismissRequest = ::back, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.safeDrawingPadding().imePadding()) {
                if (selection.isNotEmpty()) {
                    ExplorerSelection(preferences, selection, tracks.size, { selectedIds = emptySet() },
                        { selectedIds = tracks.mapTo(hashSetOf()) { it.path } }, onStack, onAdd, onCreate, onShare)
                } else {
                    ExplorerHeader(lang, scope, folder, grid, filtering, searching, query, ::back,
                        onQuery = { query = it }, onSearch = { searching = true },
                        onFilter = { showFilters = true }, onGrid = { grid = !grid },
                        onGroup = { byArtist = it }, onSelect = {
                            selectedIds = tracks.mapTo(hashSetOf()) { it.path }
                        }, canSelect = tracks.isNotEmpty())
                    ExplorerTabs(scope, lang) { scope = it; folder = "" }
                }
                when {
                    page == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    page.folders.isEmpty() && tracks.isEmpty() -> {
                        val constrained = query.isNotBlank() || filtering
                        val message = when {
                            constrained -> uiText(lang, "No matches", "沒有相符項目")
                            scope == ExplorerScope.RECENT && !preferences.playHistoryEnabled ->
                                scopedText(lang, "Play history is off", "播放紀錄已關閉", "再生履歴はオフです",
                                    "Wiedergabeverlauf ist aus", "Historique désactivé", "播放紀錄已閂")
                            scope == ExplorerScope.RECENT && recent.isNotEmpty() -> scopedText(lang,
                                "Recent songs are not in this library.", "最近播放的歌曲不在這個媒體庫中。",
                                "最近再生した曲はこのライブラリにありません。", "Zuletzt gespielte Titel fehlen in dieser Mediathek.",
                                "Les titres récents sont absents de cette bibliothèque.", "最近播過嘅歌唔喺呢個歌庫。")
                            scope == ExplorerScope.RECENT -> scopedText(lang, "No play history yet", "尚無播放紀錄",
                                "再生履歴はまだありません", "Noch kein Wiedergabeverlauf", "Aucun historique de lecture", "未有播放紀錄")
                            scope == ExplorerScope.FAVORITES -> scopedText(lang,
                                "Tap a heart to save a favorite.", "點按愛心加入最愛。", "ハートでお気に入りに追加できます。",
                                "Tippe auf ein Herz, um einen Favoriten zu speichern.",
                                "Touchez un cœur pour ajouter un favori.", "撳心形加入心水歌。")
                            else -> uiText(lang, "No matches", "沒有相符項目")
                        }
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(GaSpacing.lg),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(message, style = MaterialTheme.typography.bodyLarge)
                            TextButton(onClick = {
                                if (constrained) { query = ""; filter = ExplorerFilter(); searching = false }
                                else { scope = ExplorerScope.ALL; folder = "" }
                            }) { Text(if (constrained) uiText(lang, "Clear filter", "清除篩選")
                                else uiText(lang, "All songs", "全部歌曲")) }
                        }
                    }
                    else -> key(scope, folder, query, filter) {
                        ExplorerRows(page, grid, lang, preferences, current, playing, favorites, selectedIds,
                            onFolder = { folder = it }, onSelect = ::toggle,
                            onPlay = { if (selectedIds.isEmpty()) onPlay(it, tracks) else toggle(it) },
                            onFavorite = onFavorite, load = load, peek = peek, viewport = viewport)
                    }
                }
            }
        }
        if (showFilters && index != null) ExplorerFilters(lang, filter, index, files.size,
            { filter = it; showFilters = false }, { showFilters = false })
        byArtist?.let { artists ->
            LibraryBrowseSheet(page?.groupFiles.orEmpty(), lang, onReadTags, onPlay, { byArtist = null }, byArtist = artists)
        }
    }
}

private fun folderName(path: String, lang: AppLanguage) =
    if (path == UNREPORTED_BROWSE_FOLDER) scopedText(lang, "Folder not reported", "未提供資料夾",
        "フォルダ情報なし", "Ordner unbekannt", "Dossier inconnu", "未有資料夾資料")
    else path.substringAfterLast('/')

@Composable
private fun ExplorerHeader(
    lang: AppLanguage, scope: ExplorerScope, folder: String, grid: Boolean, filtering: Boolean, searching: Boolean, query: String,
    back: () -> Unit, onQuery: (String) -> Unit, onSearch: () -> Unit, onFilter: () -> Unit,
    onGrid: () -> Unit, onGroup: (Boolean) -> Unit, onSelect: () -> Unit, canSelect: Boolean,
) {
    val search = scopedText(lang, "Search songs and folders", "搜尋歌曲及資料夾", "曲とフォルダを検索",
        "Titel und Ordner suchen", "Rechercher titres et dossiers", "搵歌曲同資料夾")
    val filters = scopedText(lang, "Filters", "篩選條件", "フィルター", "Filter", "Filtres", "篩選條件")
    val title = if (folder.isEmpty()) scopedText(lang, "Library", "音樂庫", "ライブラリ",
        "Mediathek", "Bibliothèque", "歌庫") else folderName(folder, lang)
    val titleSpace = LocalConfiguration.current.screenWidthDp.dp - GaControl.touchTarget * 5 - GaSpacing.md
    val ownLine = titleSpace < 96.dp * LocalDensity.current.fontScale
    Row(Modifier.fillMaxWidth().padding(horizontal = GaSpacing.xs, vertical = GaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically) {
        GaIconAction(Icons.AutoMirrored.Rounded.ArrowBack, uiText(lang, "Back", "返回"), back)
        if (searching) {
            val focus = remember { FocusRequester() }
            OutlinedTextField(query, onQuery, modifier = Modifier.weight(1f).focusRequester(focus),
                singleLine = true, shape = RoundedCornerShape(GaRadius.chrome),
                placeholder = { Text(search, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingIcon = if (query.isEmpty()) null else { {
                    GaIconAction(Icons.Rounded.Clear, uiText(lang, "Clear filter", "清除篩選"), { onQuery("") })
                } })
            LaunchedEffect(Unit) { focus.requestFocus() }
        } else {
            if (ownLine) Spacer(Modifier.weight(1f))
            else Text(title, Modifier.weight(1f).padding(start = GaSpacing.xs).semantics { heading() },
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            GaIconAction(Icons.Rounded.Search, search, onSearch)
        }
        GaIconAction(if (filtering) Icons.Rounded.FilterAlt else Icons.Rounded.Tune, filters,
            onFilter, Modifier.semantics { selected = filtering },
            tint = if (filtering) MaterialTheme.colorScheme.primary else LocalContentColor.current,
            containerColor = if (filtering) MaterialTheme.colorScheme.secondaryContainer
                else androidx.compose.ui.graphics.Color.Transparent)
        if (!searching) {
            GaIconAction(if (grid) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                if (grid) scopedText(lang, "List view", "列表", "リスト表示", "Liste", "Liste", "列表")
                else scopedText(lang, "Grid view", "格狀檢視", "グリッド表示", "Raster", "Grille", "格仔檢視"), onGrid)
            Box {
                var open by remember { mutableStateOf(false) }
                GaIconAction(Icons.Rounded.MoreVert, scopedText(lang, "Actions", "操作", "操作", "Aktionen",
                    "Actions", "操作"), { open = true })
                DropdownMenu(open, { open = false }) {
                    DropdownMenuItem(text = { Text(scopedText(lang, "Select all", "全選", "すべて選択",
                        "Alle auswählen", "Tout sélectionner", "全選")) },
                        leadingIcon = { Icon(Icons.Rounded.SelectAll, null) },
                        enabled = canSelect, onClick = { open = false; onSelect() })
                    DropdownMenuItem(text = { Text(uiText(lang, "Artists", "演出者")) },
                        leadingIcon = { Icon(Icons.Rounded.Person, null) }, onClick = { open = false; onGroup(true) })
                    DropdownMenuItem(text = { Text(uiText(lang, "Albums", "專輯")) },
                        leadingIcon = { Icon(Icons.Rounded.Album, null) }, onClick = { open = false; onGroup(false) })
                }
            }
        }
    }
    if (ownLine && !searching) {
        val headingTitle = if (folder.isEmpty()) tabName(scope, lang) else title
        Text(headingTitle, Modifier.padding(horizontal = GaSpacing.lg).semantics { heading() },
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private fun tabName(item: ExplorerScope, lang: AppLanguage) = when (item) {
    ExplorerScope.ALL -> uiText(lang, "All songs", "全部歌曲")
    ExplorerScope.FOLDERS -> uiText(lang, "Folders", "資料夾")
    ExplorerScope.FAVORITES -> uiText(lang, "Favorites", "我的最愛")
    ExplorerScope.RECENT -> scopedText(lang, "Recent", "最近播放", "最近再生", "Zuletzt", "Récents", "最近播放")
}

@Composable
private fun ExplorerTabs(active: ExplorerScope, lang: AppLanguage, open: (ExplorerScope) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup()
        .padding(horizontal = GaSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
        ExplorerScope.entries.forEach { item ->
            val label = if (item == ExplorerScope.ALL) scopedText(lang, "All", "全部", "すべて", "Alle", "Tous", "全部")
                else tabName(item, lang)
            val activeTab = item == active
            Box(Modifier.sizeIn(minHeight = GaControl.touchTarget, minWidth = GaControl.touchTarget)
                .selectable(activeTab, role = Role.Tab) { open(item) }
                .padding(horizontal = GaSpacing.md, vertical = GaSpacing.xs), contentAlignment = Alignment.Center) {
                Text(label, Modifier.padding(vertical = GaSpacing.xs), maxLines = 1, style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (activeTab) FontWeight.Bold else FontWeight.Medium,
                    color = if (activeTab) colors.primary else colors.onSurfaceVariant)
                if (activeTab) Spacer(Modifier.align(Alignment.BottomCenter).width(22.dp).height(2.dp)
                    .background(colors.primary, RoundedCornerShape(GaSpacing.xs)))
            }
        }
    }
}

@Composable
private fun ExplorerRows(
    page: ExplorerPage, grid: Boolean, lang: AppLanguage, preferences: UserPreferences,
    current: String?, playing: Boolean, favorites: Set<String>, selection: Set<String>,
    onFolder: (String) -> Unit, onSelect: (MediaFile) -> Unit, onPlay: (MediaFile) -> Unit,
    onFavorite: (String) -> Unit, load: suspend (MediaFile) -> Bitmap?, peek: (MediaFile) -> Bitmap?,
    viewport: (String, List<MediaFile>, List<MediaFile>, Boolean) -> Unit,
) {
    val state = rememberLazyGridState()
    val art = preferences.showThumbnails
    val offset = page.folders.size
    val publish by rememberUpdatedState(viewport)
    LaunchedEffect(state, page, art) {
        try {
            snapshotFlow {
                val items = state.layoutInfo.visibleItemsInfo
                Triple(state.isScrollInProgress, (items.firstOrNull()?.index ?: 0) - offset,
                    (items.lastOrNull()?.index ?: -1) - offset)
            }.onEach { (moving, _, _) -> ListScrollBudget.set("explorer", moving) }
                .pacedThumbnailViewports().collect { (moving, first, last) ->
                    publish("explorer",
                        if (art) (first.coerceAtLeast(0)..last).mapNotNull(page.files::getOrNull) else emptyList(),
                        if (art && !moving && last >= 0) (last + 1..last + 2).mapNotNull(page.files::getOrNull)
                        else emptyList(), moving)
                }
        } finally {
            ListScrollBudget.set("explorer", false)
            publish("explorer", emptyList(), emptyList(), false)
        }
    }
    val colors = MaterialTheme.colorScheme
    val size = if (grid) LibraryRowSize.SMALL else preferences.libraryRowSize
    val artSize = libraryThumbnailSizeDp(size, preferences.miniWindowSize).second.dp
    val rowHeight = if (art || grid) artSize else libraryThumbnailSizeDp(size).second.dp
    val titleStyle = when (size) {
        LibraryRowSize.SMALL -> MaterialTheme.typography.titleSmall
        LibraryRowSize.MEDIUM -> MaterialTheme.typography.titleMedium
        LibraryRowSize.LARGE -> MaterialTheme.typography.titleLarge
    }
    val leading = if (art) artSize + GaSpacing.sm else GaSpacing.sm
    val cellWidth = (96 * LocalDensity.current.fontScale.coerceAtLeast(1f)).dp + GaControl.touchTarget
    LazyVerticalGrid(
        columns = if (grid) GridCells.Adaptive(cellWidth) else GridCells.Fixed(1),
        state = state, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(GaSpacing.md),
        verticalArrangement = Arrangement.spacedBy(if (grid) GaSpacing.md else GaSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(GaSpacing.md),
    ) {
        items(page.folders, key = { "dir:" + it.path }, contentType = { "folder" },
            span = { GridItemSpan(if (it == page.folders.last()) maxCurrentLineSpan else 1) }) { item ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(GaRadius.compact))
                .background(colors.surfaceContainer)
                .clickable(enabled = selection.isEmpty()) { onFolder(item.path) }
                .heightIn(min = if (grid) 60.dp else rowHeight + GaSpacing.sm).padding(start = if (grid) GaSpacing.md else GaSpacing.xs,
                    end = GaSpacing.md, top = GaSpacing.sm, bottom = GaSpacing.sm),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm)) {
                if (grid || !art) Icon(Icons.Rounded.Folder, null, tint = colors.primary)
                else Box(Modifier.width(leading).padding(end = GaSpacing.sm), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Folder, null, tint = colors.primary)
                }
                Text(folderName(item.path, lang), Modifier.weight(1f), style = titleStyle,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(item.count.toString(), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                if (!grid) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = colors.onSurfaceVariant)
            }
        }
        items(page.files, key = { it.path }, contentType = { "track" }) { file ->
            val chosen = file.path in selection
            val live = current == file.path
            val favorite = file.path in favorites
            val selecting = selection.isNotEmpty()
            val status = when {
                !live -> null
                playing -> uiText(lang, "Playing", "播放中")
                else -> scopedText(lang, "Paused", "已暫停", "一時停止中", "Pausiert", "En pause", "已暫停")
            }
            val row = Modifier.fillMaxWidth().clip(RoundedCornerShape(GaRadius.compact))
                .then(if (chosen || live) Modifier.background(colors.primaryContainer.copy(alpha = .48f)) else Modifier)
                .semantics {
                    if (selecting) selected = chosen
                    if (status != null) stateDescription = status
                }.combinedClickable(
                    onClick = { onPlay(file) },
                    onLongClickLabel = uiText(lang, "Select multiple", "選取多首"),
                    onLongClick = { onSelect(file) },
                ).padding(horizontal = GaSpacing.xs, vertical = GaSpacing.xs)
            val label: @Composable RowScope.() -> Unit = {
                Column(Modifier.weight(1f).padding(start = GaSpacing.sm)
                    .align(if (grid) Alignment.Top else Alignment.CenterVertically)) {
                    Text(file.displayTitle, style = titleStyle,
                        fontWeight = if (live) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val info = remember(file, preferences.showFileDetails, grid) {
                        if (preferences.showFileDetails) mediaDetails(file)
                        else if (grid) formatDuration(file.durationMs)
                        else listOfNotNull(formatDuration(file.durationMs), file.artist.takeIf { it.isNotBlank() })
                            .joinToString(" · ")
                    }
                    if (grid && !preferences.showFileDetails && file.artist.isNotBlank()) {
                        Text(file.artist, style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (info != null) Text(info, style = if (size == LibraryRowSize.LARGE)
                        MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant, maxLines = if (grid) 2 else 1, overflow = TextOverflow.Ellipsis)
                }
                if (selecting) {
                    Box(Modifier.size(GaControl.touchTarget), contentAlignment = Alignment.Center) {
                        Icon(if (chosen) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            null, tint = if (chosen) colors.primary else colors.onSurfaceVariant)
                    }
                } else {
                    val action = if (favorite) uiText(lang, "Remove from Favorites", "從我的最愛移除")
                        else uiText(lang, "Add to Favorites", "加入我的最愛")
                    GaIconAction(if (favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        action + ": " + file.displayTitle, { onFavorite(file.path) },
                        tint = if (favorite) colors.primary else colors.onSurfaceVariant)
                }
            }
            if (grid) {
                Column(row) {
                    if (art) ExplorerArt(file, Modifier.fillMaxWidth().aspectRatio(1.55f), peek, load)
                    Row(Modifier.fillMaxWidth().padding(top = GaSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
                        if (live) LibraryCurrentIndicator(playing)
                        label()
                    }
                }
            } else {
                Row(row.heightIn(min = rowHeight), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(leading), contentAlignment = Alignment.CenterStart) {
                        if (live) LibraryCurrentIndicator(playing)
                        if (art) ExplorerArt(file, Modifier.align(if (live) Alignment.CenterEnd else Alignment.CenterStart)
                            .size(artSize), peek, load)
                    }
                    label()
                }
            }
        }
    }
}

@Composable
private fun ExplorerArt(file: MediaFile, modifier: Modifier, peek: (MediaFile) -> Bitmap?, load: suspend (MediaFile) -> Bitmap?) {
    var image by remember(file.thumbnailRequestId) { mutableStateOf(peek(file)?.asImageBitmap()) }
    if (image == null) LaunchedEffect(file.thumbnailRequestId) { image = load(file)?.asImageBitmap() }
    Box(modifier.clip(RoundedCornerShape(GaRadius.compact)).background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center) {
        val art = image
        if (art != null) Image(art, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(if (file.kind == MediaKind.AUDIO) Icons.Rounded.MusicNote else Icons.Rounded.SmartDisplay,
            null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
