package com.local.listentomusic.ui

import android.graphics.Bitmap
import kotlinx.coroutines.flow.onEach
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.MyLocation
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.produceState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import com.local.listentomusic.LibraryStatus
import com.local.listentomusic.LibraryUiState
import com.local.listentomusic.data.StorageVolumeRoot
import com.local.listentomusic.data.storageVolumeRoots
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.LibraryRowSize
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.MiniWindowMetrics
import com.local.listentomusic.model.SortMode
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.components.LiquidMetalSurface
import com.local.listentomusic.ui.theme.GaAlpha
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaMotion
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.gaChromeColor
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    appName: String,
    state: LibraryUiState,
    preferences: UserPreferences,
    playHistory: List<PlayHistoryEntry>,
    currentPath: String?,
    contentPadding: PaddingValues,
    onChooseScopedFolder: () -> Unit,
    onRefresh: () -> Unit,
    onPlayHistoryEnabled: (Boolean) -> Unit,
    onClearPlayHistory: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSortChange: (SortMode) -> Unit,
    onMoveItem: (String, String) -> Unit,
    onSelectPlaylist: (String?) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onCreatePlaylistAndSeed: (String, String?, String?) -> Unit,
    onPlayPlaylist: (String) -> Unit,
    onAddToPlaylist: (String, String) -> Unit,
    onRemoveFromPlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onDeleteFile: suspend (MediaFile) -> String?,
    onShareMedia: (MediaFile) -> Unit,
    onShareCurrentList: () -> Unit,
    onShareSelectedFiles: (List<MediaFile>) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    onOpenSettings: () -> Unit,
    onStackTogether: (List<MediaFile>) -> Boolean,
    onPlay: (MediaFile) -> Unit,
    onEditDisplay: (MediaFile) -> Unit,
    onCreateRule: () -> Unit,
    onAddSelected: (String, List<String>) -> Unit,
    onCreateSelected: (String, List<String>) -> Unit,
    showTopBar: Boolean = true,
    isPlaying: Boolean = false,
    onThumbnailViewport: (String, List<MediaFile>, List<MediaFile>, Boolean) -> Unit = { _, _, _, _ -> },
    onPeekThumbnail: (MediaFile) -> Bitmap? = { null },
    onRequestScopedDelete: ((MediaFile) -> Boolean)? = null,
    onReadBrowseTags: (Boolean) -> Unit = {},
    onPlayChoice: (MediaFile, List<MediaFile>?, Long?) -> Unit = { file, _, _ -> onPlay(file) },
    fullLibrary: List<MediaFile> = state.files,
    previewState: MutableState<Boolean> = remember(state.query, preferences.activePlaylistId, preferences.scopedMediaTreeUri) {
        mutableStateOf(false)
    },
) {
    val language = preferences.appLanguage
    val focus = LocalFocusManager.current
    val resultList = rememberLazyListState()
    val completeList = rememberLazyListState()
    var preview by previewState
    val context = LocalContext.current
    // Only aliases need a volume lookup. Normal indexed identities already match by ID.
    val needsRoots = remember(currentPath, fullLibrary) {
        currentPath != null && fullLibrary.isNotEmpty() && fullLibrary.none { it.path == currentPath }
    }
    val roots by produceState<List<StorageVolumeRoot>>(emptyList(), needsRoots, preferences.scopedMediaTreeUri) {
        value = if (needsRoots) withContext(Dispatchers.IO) { storageVolumeRoots(context) } else emptyList()
    }
    val visiblePath = remember(currentPath, fullLibrary, roots) { libraryCurrentPath(currentPath, fullLibrary, roots) }
    var locatePrompt by remember(currentPath) { mutableStateOf(false) }
    var locateRequest by remember { mutableStateOf<String?>(null) }
    var flash by remember { mutableStateOf<String?>(null) }
    val rows = if (preview) fullLibrary else state.files
    val listState = if (preview) completeList else resultList
    fun closePreview() {
        preview = false
        locateRequest = null
        flash = null
    }
    BackHandler(enabled = preview) { closePreview() }
    if (locatePrompt && visiblePath != null) {
        val available = fullLibrary.any { it.path == visiblePath }
        AlertDialog(
            onDismissRequest = { locatePrompt = false },
            title = { Text(uiText(language, "Locate current song", "定位當前播放")) },
            text = { Text(if (available) uiText(language, "This song is outside the current list.", "這首歌不在目前的清單中。")
                else uiText(language, "This song is not in the Library. It may have moved or be outside your folder.",
                    "音樂庫沒有這首歌。檔案可能已移動，或不在所選資料夾內。")) },
            confirmButton = {
                if (available) TextButton(onClick = {
                    locatePrompt = false
                    preview = true
                    locateRequest = visiblePath
                }) { Text(uiText(language, "Show in Library", "在音樂庫顯示")) }
            },
            dismissButton = { TextButton(onClick = { locatePrompt = false }) { Text(uiText(language, "Close", "關閉")) } },
        )
    }
    var browseOpen by androidx.compose.runtime.saveable.rememberSaveable(preferences.scopedMediaTreeUri) {
        mutableStateOf(false)
    }
    LaunchedEffect(state.status) {
        if (state.status != LibraryStatus.READY && state.status != LibraryStatus.SCANNING) browseOpen = false
    }
    var resumeChoice by remember(state.query, preferences.activePlaylistId, preferences.scopedMediaTreeUri) {
        mutableStateOf<Triple<MediaFile, List<MediaFile>?, Long>?>(null)
    }
    fun chooseTrack(file: MediaFile, group: List<MediaFile>? = null) {
        if (file.path == visiblePath && isPlaying) return
        val position = if (file.kind == MediaKind.VIDEO && preferences.resumePlayback)
            preferences.recordingPositions[com.local.listentomusic.model.RecordingResume.key(file.path)] else null
        if (position != null) resumeChoice = Triple(file, group, position)
        else if (group != null) onPlayChoice(file, group, null) else onPlay(file)
    }
    val thumbnailBrush = rememberThumbnailBrush()
    val activePlaylist = preferences.playlists.firstOrNull { it.id == preferences.activePlaylistId }
    val favouritesActive = preferences.activePlaylistId == com.local.listentomusic.data.FAVOURITES_PLAYLIST_ID
    var playlistMenuOpen by remember { mutableStateOf(false) }
    val tree = preferences.scopedMediaTreeUri
    val listId = preferences.activePlaylistId
    var createPlaylistOpen by remember(tree, listId, preview) { mutableStateOf(false) }
    var seedFile by remember(tree, listId, preview) { mutableStateOf<MediaFile?>(null) }
    var playlistName by remember(tree, listId, preview) { mutableStateOf("") }
    var seedKeyword by remember(tree, listId, preview) { mutableStateOf("") }
    var songListFile by remember(tree, listId, preview) { mutableStateOf<MediaFile?>(null) }
    var openRowActionsPath by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    var deleteCandidate by remember(tree, listId, preview) { mutableStateOf<MediaFile?>(null) }
    var deleteStep by remember { mutableStateOf(0) }
    var deletePlaylistCandidate by remember { mutableStateOf<com.local.listentomusic.data.LocalPlaylist?>(null) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf(false) }
    val actionScope = rememberCoroutineScope()
    fun canAskToDelete(file: MediaFile) = file.reference.source is com.local.listentomusic.model.MediaSource.LocalFile ||
        (!preview && onRequestScopedDelete != null && !file.relativePath.isNullOrBlank() && preferences.scopedMediaTreeUri != null)
    // Selection belongs to this result set. A changed filter must not leave a
    // count for hidden files while actions operate only on visible results.
    val selectionResultKey = remember(state.files) { state.files.map { it.path } }
    var selected by androidx.compose.runtime.saveable.rememberSaveable(
        state.query, preferences.activePlaylistId, selectionResultKey,
    ) { mutableStateOf(emptyList<String>()) }
    val selectedPaths = remember(selected) { selected.toHashSet() }
    var selectionMenu by remember(state.query, preferences.activePlaylistId, selectionResultKey) { mutableStateOf(false) }
    var selectionNameDialog by remember(state.query, preferences.activePlaylistId, selectionResultKey) { mutableStateOf(false) }
    var selectionName by remember { mutableStateOf("") }
    var pendingShare by remember(tree, listId, state.query, selectionResultKey) {
        mutableStateOf<List<MediaFile>?>(null)
    }
    val canReorder = !preview && !favouritesActive && selected.isEmpty() && rows.size > 1 &&
        activePlaylist?.rule == null && activePlaylist?.stackKeyword.isNullOrBlank() &&
        state.query.isBlank() && (activePlaylist != null || state.sortMode == SortMode.CUSTOM)
    Scaffold(
        modifier = Modifier.padding(contentPadding).inspectElement("LIBRARY_SCREEN", "Scrollable local media library"),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            if (showTopBar) LibraryTopBar(appName, state, preferences, playHistory,
                onRefresh, onPlayHistoryEnabled, onClearPlayHistory, onSortChange, onOpenSettings,
                visibleCount = rows.size, fullLibrary = fullLibrary)
        },
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            if (!preview && selected.isNotEmpty()) Column(Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${selected.size}", style = MaterialTheme.typography.labelLarge)
                    TextButton(onClick = { selected = (selected + state.files.map { it.path }).distinct() }) { Text(uiText(language, "Select matches", "選取搜尋結果")) }
                    TextButton(onClick = { selected = emptyList() }) { Text(uiText(language, "Clear", "清除")) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(enabled = selected.size in 2..com.local.listentomusic.playback.StackPlayback.MAX_TRACKS,
                    onClick = {
                        if (onStackTogether(state.files.filter { it.path in selected })) selected = emptyList()
                    }, modifier = Modifier.inspectElement("STACK_TOGETHER_BUTTON", "Play 2–8 selected files simultaneously")) {
                        Text(uiText(language, "Stack together", "一齊播放"))
                    }
                    Box {
                    TextButton(onClick = { selectionMenu = true }) { Text(uiText(language, "Add to…", "加入…")) }
                    DropdownMenu(selectionMenu, { selectionMenu = false }) {
                        preferences.playlists.filter { it.rule == null }.forEach { playlist ->
                            DropdownMenuItem(text = { Text(playlist.name) }, onClick = { onAddSelected(playlist.id, selected); selected = emptyList(); selectionMenu = false })
                        }
                        DropdownMenuItem(text = { Text(uiText(language, "Create playlist", "建立播放清單")) }, onClick = { selectionMenu = false; selectionNameDialog = true })
                        DropdownMenuItem(
                            text = { Text(uiText(language, "Share selected media files", "分享已選媒體檔案")) },
                            leadingIcon = { Icon(Icons.Rounded.Share, null) },
                            onClick = {
                                selectionMenu = false
                                pendingShare = state.files.filter { it.path in selectedPaths }
                            },
                        )
                    }
                    }
                }
            }
            val searchInteraction = remember { MutableInteractionSource() }
            val searchFocused by searchInteraction.collectIsFocusedAsState()
            val searchGlow by animateColorAsState(
                if (searchFocused) MaterialTheme.colorScheme.secondary.copy(alpha = GaAlpha.secondary)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = GaAlpha.divider),
                animationSpec = androidx.compose.animation.core.tween(GaMotion.standardMs),
                label = "library-filter-glow",
            )
            if (preview) Row(
                Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg, vertical = GaSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(uiText(language, "All songs", "全部歌曲"), Modifier.weight(1f))
                TextButton(onClick = { closePreview() }) {
                    Text(uiText(language, "Back to results", "返回搜尋結果"))
                }
            } else Row(
                Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg, vertical = GaSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(GaSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    val playlistName = when {
                        favouritesActive -> uiText(language, "Favorites", "我的最愛")
                        activePlaylist != null -> activePlaylist.name
                        else -> uiText(language, "All songs", "所有歌曲")
                    }
                    GaIconAction(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = uiText(language, "Playlists", "播放清單"),
                        onClick = { playlistMenuOpen = true },
                        modifier = Modifier.semantics { stateDescription = playlistName }
                            .inspectElement("PLAYLIST_BUTTON", "Selects or manages a playlist"),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    DropdownMenu(playlistMenuOpen, { playlistMenuOpen = false }) {
                        val activeMark: @Composable () -> Unit = { Icon(Icons.Rounded.Check, null) }
                        DropdownMenuItem(
                            text = { Text(uiText(language, "All songs", "所有歌曲")) },
                            onClick = { playlistMenuOpen = false; onSelectPlaylist(null) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.QueueMusic, null) },
                            trailingIcon = if (activePlaylist == null && !favouritesActive) activeMark else null,
                        )
                        DropdownMenuItem(
                            text = { Text(uiText(language, "Favorites", "我的最愛")) },
                            onClick = { playlistMenuOpen = false; onSelectPlaylist(com.local.listentomusic.data.FAVOURITES_PLAYLIST_ID) },
                            leadingIcon = { Icon(Icons.Rounded.Favorite, null) },
                            trailingIcon = if (favouritesActive) activeMark else null,
                        )
                        preferences.playlists.forEach { playlist ->
                            DropdownMenuItem(
                                text = { Text("${playlist.name}  (${playlist.paths.size})") },
                                onClick = { playlistMenuOpen = false; onSelectPlaylist(playlist.id) },
                                trailingIcon = if (playlist.id == activePlaylist?.id) activeMark else null,
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(uiText(language, "Play this list", "播放此清單")) },
                            leadingIcon = { Icon(Icons.Rounded.PlayArrow, null) },
                            onClick = {
                                playlistMenuOpen = false
                                when {
                                    favouritesActive -> onPlayPlaylist(com.local.listentomusic.data.FAVOURITES_PLAYLIST_ID)
                                    activePlaylist != null -> onPlayPlaylist(activePlaylist.id)
                                }
                            },
                            enabled = if (favouritesActive) state.files.isNotEmpty()
                                else activePlaylist != null && state.files.isNotEmpty(),
                        )
                        DropdownMenuItem(
                            text = { Text(uiText(language, "Create playlist", "建立播放清單")) },
                            onClick = { playlistMenuOpen = false; seedFile = null; createPlaylistOpen = true },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, null) },
                        )
                        DropdownMenuItem(
                            text = { Text(when {
                                favouritesActive -> uiText(language, "Share Favorites", "分享我的最愛")
                                activePlaylist == null -> uiText(language, "Share current Library list", "分享目前音樂庫清單")
                                else -> uiText(language, "Share playlist", "分享播放清單")
                            }) },
                            leadingIcon = { Icon(Icons.Rounded.Share, null) },
                            enabled = state.files.isNotEmpty(),
                            onClick = { playlistMenuOpen = false; onShareCurrentList() },
                        )
                        activePlaylist?.let { pl ->
                            DropdownMenuItem(
                                text = { Text(uiText(language, "Delete list", "刪除清單")) },
                                onClick = { playlistMenuOpen = false; deletePlaylistCandidate = pl },
                                leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                                modifier = Modifier.inspectElement("DELETE_LIST_BUTTON", "Opens playlist deletion confirmation"),
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(GaRadius.chrome))
                        .background(gaChromeColor())
                        .border(1.dp, searchGlow, RoundedCornerShape(GaRadius.chrome))
                        .inspectElement("LIBRARY_FILTER", "Sharp local filename search and clear control"),
                ) {
                    OutlinedTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        interactionSource = searchInteraction,
                        shape = RoundedCornerShape(GaRadius.chrome),
                        singleLine = true,
                        leadingIcon = {
                            GaIconAction(Icons.Rounded.MyLocation, uiText(language, "Locate current song", "定位當前播放"),
                                enabled = visiblePath != null, onClick = {
                                    focus.clearFocus()
                                    openRowActionsPath = null
                                    if (rows.any { it.path == visiblePath }) locateRequest = visiblePath
                                    else locatePrompt = true
                                }, modifier = Modifier.inspectElement("LIBRARY_LOCATE", "Find current song without playing it"))
                        },
                        trailingIcon = if (state.query.isNotEmpty()) {
                            {
                                GaIconAction(Icons.Rounded.Clear, uiText(language, "Clear filter", "清除篩選"),
                                    onClick = { onQueryChange("") })
                            }
                        } else null,
                        placeholder = { Text(uiText(language, "Filter library", "篩選音樂庫")) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                    )
                }
                GaIconAction(Icons.Rounded.FolderOpen, uiText(language, "Browse by", "瀏覽方式"),
                    { focus.clearFocus(); browseOpen = true },
                    enabled = state.status == LibraryStatus.READY && fullLibrary.isNotEmpty(),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.inspectElement("LIBRARY_BROWSE", "Browse the complete local collection"))
            }
            if (!preview && (activePlaylist != null || favouritesActive) && state.status == LibraryStatus.READY) {
                val name = activePlaylist?.name ?: uiText(language, "Favorites", "我的最愛")
                Text(if (canReorder) "$name  ·  " + uiText(language, "Hold + drag to reorder", "長按拖曳排序") else name,
                    Modifier.padding(start = GaSpacing.lg, end = GaSpacing.lg, bottom = GaSpacing.xs),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            val scopedFolderSelected = preferences.scopedMediaTreeUri != null
            if (state.status == LibraryStatus.READY) state.scopedIssue?.let { issue ->
                Text(issue, Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            when (state.status) {
                LibraryStatus.NEEDS_PERMISSION -> MessageState(
                    scopedText(language, "Choose a music folder", "選擇音樂資料夾", "音楽フォルダを選択",
                        "Musikordner auswählen", "Choisir un dossier de musique", "揀個音樂資料夾"),
                    scopedText(language, "Give the Library access to the folder you choose.", "授權音樂庫讀取你選擇的資料夾。",
                        "選択したフォルダの読み取りを許可します。", "Gib der Bibliothek Zugriff auf den gewählten Ordner.",
                        "Autorisez la bibliothèque à lire le dossier choisi.", "畀歌庫讀取你揀嘅資料夾。"),
                    scopedChooseFolderLabel(language),
                    onChooseScopedFolder,
                )
                LibraryStatus.SCANNING -> Box(Modifier.fillMaxSize().inspectElement("LIBRARY_LOADING", "Initial local media scan"), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LiquidMetalSurface(
                            modifier = Modifier.size(92.dp),
                            shape = RoundedCornerShape(26.dp),
                            baseColor = androidx.compose.ui.res.colorResource(com.local.listentomusic.R.color.ga_brand_canvas),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                androidx.compose.ui.res.painterResource(com.local.listentomusic.R.drawable.ic_launcher_foreground),
                                null,
                                Modifier.size(62.dp),
                                contentScale = ContentScale.Fit,
                            )
                        }
                        Text(uiText(language, "Opening your library", "正在開啟音樂庫"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(Modifier.width(112.dp).height(2.dp), color = MaterialTheme.colorScheme.secondary)
                        Text(if (com.local.listentomusic.BuildConfig.FOLDER_ONLY && !scopedFolderSelected)
                                scopedChooseFolderLabel(language)
                            else if (scopedFolderSelected) uiText(language, "Reading your selected folder locally", "正在本機讀取所選資料夾")
                            else uiText(language, "Reading Download locally", "正在本機讀取 Download"),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                LibraryStatus.FOLDER_MISSING -> MessageState(
                    uiText(language, "Download folder unavailable", "無法使用 Download 資料夾"),
                    uiText(language, "The app could not open:\n${state.targetPath}", "應用程式無法開啟：\n${state.targetPath}"),
                    uiText(language, "Scan again", "重新掃描"),
                    onRefresh,
                )
                LibraryStatus.CANNOT_READ -> MessageState(
                    uiText(language, "Folder access was lost", "資料夾存取權已失效"),
                    state.scopedIssue ?: scopedChooseFolderLabel(language),
                    if (scopedFolderSelected) uiText(language, "Choose folder again", "重新選擇資料夾")
                    else scopedChooseFolderLabel(language),
                    onChooseScopedFolder,
                )
                LibraryStatus.READY -> if (rows.isEmpty()) {
                    val message = libraryEmptyState(
                        language, query = if (preview) "" else state.query,
                        playlist = activePlaylist.takeUnless { preview },
                        favoriteCount = if (!preview && favouritesActive) preferences.favouritePaths.size else null,
                        hasMedia = fullLibrary.isNotEmpty(), hasExclusions = preferences.excludedFolders.isNotEmpty(),
                        downloadPath = state.targetPath.takeUnless { scopedFolderSelected },
                    )
                    MessageState(message.title, message.body, message.button) {
                        focus.clearFocus()
                        when (message.action) {
                            EmptyLibraryAction.CLEAR -> onQueryChange("")
                            EmptyLibraryAction.BROWSE -> browseOpen = true
                            EmptyLibraryAction.SETTINGS -> onOpenSettings()
                            EmptyLibraryAction.RESCAN -> onRefresh()
                        }
                    }
                } else {
                    LaunchedEffect(listState, locateRequest, rows) {
                        val path = locateRequest ?: return@LaunchedEffect
                        val index = rows.indexOfFirst { it.path == path }
                        try {
                            if (index < 0) return@LaunchedEffect
                            listState.scrollToItem(index)
                            val layout = listState.layoutInfo
                            val row = layout.visibleItemsInfo.firstOrNull { it.key == rows[index].id } ?: return@LaunchedEffect
                            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2f
                            listState.animateScrollBy(row.offset + row.size / 2f - center)
                            flash = path
                            kotlinx.coroutines.delay(1100)
                        } finally {
                            flash = null
                            if (locateRequest == path) locateRequest = null
                        }
                    }
                    LaunchedEffect(listState, rows, preferences.showThumbnails) {
                        var previousFirst = listState.firstVisibleItemIndex
                        try {
                            // Observe a compact range, not a fresh list allocation on
                            // every animated scroll frame. snapshotFlow suppresses
                            // unchanged (scrolling, first, last) triples.
                            snapshotFlow {
                                val visible = listState.layoutInfo.visibleItemsInfo
                                Triple(
                                    listState.isScrollInProgress,
                                    visible.firstOrNull()?.index ?: 0,
                                    visible.lastOrNull()?.index ?: -1,
                                )
                            }.onEach { (scrolling, _, _) ->
                                // Budget edges must never wait for viewport pacing.
                                ListScrollBudget.set("library", scrolling)
                                if (scrolling) openRowActionsPath = null
                            }.pacedThumbnailViewports().collect { (scrolling, first, last) ->
                                val next = if (first >= previousFirst) listOf(last + 1, last + 2)
                                    else listOf(first - 1, first - 2)
                                previousFirst = first
                                onThumbnailViewport("library",
                                    if (preferences.showThumbnails && last >= first)
                                        (first..last).mapNotNull(rows::getOrNull) else emptyList(),
                                    if (preferences.showThumbnails && !scrolling) next.mapNotNull(rows::getOrNull) else emptyList(),
                                    scrolling,
                                )
                            }
                        } finally {
                            ListScrollBudget.set("library", false)
                            onThumbnailViewport("library", emptyList(), emptyList(), false)
                        }
                    }
                    LazyColumn(
                        state = listState,
                        overscrollEffect = null,
                        modifier = Modifier.fillMaxSize().inspectElement("LIBRARY_LIST", "Virtualized ordered media rows"),
                        contentPadding = PaddingValues(
                            top = 4.dp,
                            // The parent Scaffold owns the dock/IME reservation.
                            bottom = 4.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        itemsIndexed(
                            rows,
                            key = { _, item -> item.id },
                            contentType = { _, item -> item.kind },
                        ) { index, item ->
                            MediaFileRow(
                                file = item,
                                isCurrent = item.path == visiblePath,
                                isPlaying = isPlaying && item.path == visiblePath,
                                isSelected = !preview && item.path in selectedPaths,
                                selectionMode = !preview && selected.isNotEmpty(),
                                located = flash == item.path,
                                index = index,
                                itemCount = rows.size,
                                dragEnabled = canReorder,
                                onMove = { from, to ->
                                    val source = state.files.getOrNull(from)
                                    val target = state.files.getOrNull(to)
                                    if (source != null && target != null) onMoveItem(source.path, target.path)
                                },
                                onLoadThumbnail = onLoadThumbnail,
                                onPeekThumbnail = onPeekThumbnail,
                                thumbnailBrush = thumbnailBrush,
                                rowSize = preferences.libraryRowSize,
                                miniSize = preferences.miniWindowSize,
                                showThumbnails = preferences.showThumbnails,
                                showFileDetails = preferences.showFileDetails,
                                language = language,
                                actionsOpen = openRowActionsPath == item.path,
                                onPlay = {
                                    if (preview) chooseTrack(item, rows)
                                    else if (selected.isEmpty()) chooseTrack(item)
                                    else selected = if (item.path in selected) selected - item.path else selected + item.path
                                },
                                onToggleActions = {
                                    openRowActionsPath = if (openRowActionsPath == item.path) null else item.path
                                },
                                onAddToList = {
                                    openRowActionsPath = null
                                    songListFile = item
                                },
                                onDelete = if (canAskToDelete(item)) ({
                                    openRowActionsPath = null
                                    deleteCandidate = item
                                    deleteStep = 1
                                }) else null,
                                moreDescription = uiText(language, "Actions", "操作"),
                            )
                            // Spacing between outlined cards replaces full-width dividers.
                        }
                    }
                }
            }
        }
    }

    // The main query can have no results while Browse still shows a folder.
    // A refresh of this same library must not unmount the browser and reset its queue.
    if (browseOpen && (state.status == LibraryStatus.READY || state.status == LibraryStatus.SCANNING)) {
        LibraryExplorer(fullLibrary, state.targetPath, preferences, playHistory, visiblePath, isPlaying,
            onToggleFavourite, onLoadThumbnail, onPeekThumbnail, onThumbnailViewport, onReadBrowseTags,
            onPlay = { file, group ->
                if (!isPlaying || file.path != visiblePath) {
                    browseOpen = false
                    chooseTrack(file, group)
                }
            },
            onStack = { group -> onStackTogether(group).also { if (it) browseOpen = false } },
            onAdd = onAddSelected, onCreate = { name, paths ->
                onCreateSelected(name, paths)
                browseOpen = false
            },
            onShare = onShareSelectedFiles,
            onDismiss = { browseOpen = false })
    }
    resumeChoice?.let { (requested, requestedGroup, position) ->
        // Browse can play a folder outside the current filter. Validate all of its entries.
        val available = if (requestedGroup == null) state.files else fullLibrary
        val file = remember(available, requested) { available.currentLibraryItem(requested) }
        val group = remember(available, requestedGroup) {
            requestedGroup?.let { available.currentLibraryGroup(it) }
        }
        if (file == null || (requestedGroup != null && group == null)) {
            androidx.compose.runtime.SideEffect { resumeChoice = null }
            return@let
        }
        AlertDialog(onDismissRequest = { resumeChoice = null },
            title = { Text(file.name, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            confirmButton = { TextButton(onClick = { resumeChoice = null; onPlayChoice(file, group, position) }) {
                Text(uiText(language, "Continue at", "接續播放於") + " " + formatPlaybackTime(position))
            } },
            dismissButton = { TextButton(onClick = { resumeChoice = null; onPlayChoice(file, group, 0L) }) {
                Text(uiText(language, "Start over", "從頭播放"))
            } })
    }
    deletePlaylistCandidate?.let { playlist ->
        AlertDialog(
            onDismissRequest = { deletePlaylistCandidate = null },
            title = { Text(uiText(language, "Delete playlist?", "刪除播放清單？")) },
            text = { Text(playlistRemovalMessage(language, playlist.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePlaylist(playlist.id)
                        deletePlaylistCandidate = null
                    },
                    modifier = Modifier.inspectElement("DELETE_LIST_CONFIRM_BUTTON", "Confirms local playlist deletion without deleting media"),
                ) { Text(uiText(language, "Delete", "刪除")) }
            },
            dismissButton = {
                TextButton(onClick = { deletePlaylistCandidate = null }) {
                    Text(uiText(language, "Cancel", "取消"))
                }
            },
        )
    }


    if (selectionNameDialog) AlertDialog(onDismissRequest = { selectionNameDialog = false }, title = { Text(uiText(language, "Create playlist", "建立播放清單")) },
        text = { OutlinedTextField(selectionName, { selectionName = it.take(60) }, singleLine = true) },
        confirmButton = { TextButton(enabled = selectionName.isNotBlank(), onClick = { onCreateSelected(selectionName, selected); selected = emptyList(); selectionName = ""; selectionNameDialog = false }) { Text(uiText(language, "Create", "建立")) } },
        dismissButton = { TextButton(onClick = { selectionNameDialog = false }) { Text(uiText(language, "Cancel", "取消")) } })
    pendingShare?.let { requested ->
        val files = remember(state.files, requested) {
            state.files.currentLibraryGroup(requested)?.distinctBy { it.sourcePath }
        }
        if (files.isNullOrEmpty()) {
            androidx.compose.runtime.SideEffect { pendingShare = null }
            return@let
        }
        val total = files.sumOf { it.sizeBytes.coerceAtLeast(0L) }
        AlertDialog(
            onDismissRequest = { pendingShare = null },
            title = { Text(uiText(language, "Share original media files?", "分享原始媒體檔案？")) },
            text = { Text(shareBatchMessage(language, files.size, formatBytes(total))) },
            confirmButton = { TextButton(enabled = files.isNotEmpty(), onClick = {
                pendingShare = null; onShareSelectedFiles(files)
            }) { Text(uiText(language, "Share files", "分享檔案")) } },
            dismissButton = { TextButton(onClick = { pendingShare = null }) { Text(uiText(language, "Cancel", "取消")) } },
        )
    }
    val currentSeed = remember(rows, seedFile) { rows.currentLibraryItem(seedFile) }
    val currentMenu = remember(rows, songListFile) { rows.currentLibraryItem(songListFile) }
    val currentDelete = remember(rows, deleteCandidate) { rows.currentLibraryItem(deleteCandidate) }
    fun dismissCreation() {
        createPlaylistOpen = false
        playlistName = ""
        seedKeyword = ""
        seedFile = null
    }
    // A path can be reused by another file. Never transfer an open action to it.
    androidx.compose.runtime.SideEffect {
        if (seedFile != null && currentSeed == null) dismissCreation()
        if (songListFile != null && currentMenu == null) songListFile = null
        if (!deleting && deleteCandidate != null && currentDelete == null) {
            deleteCandidate = null
            deleteStep = 0
        }
    }
    if (createPlaylistOpen && (seedFile == null || currentSeed != null)) CreatePlaylistDialog(
        language = language,
        name = playlistName,
        onName = { playlistName = it.take(60) },
        seedPath = currentSeed?.path,
        keyword = seedKeyword,
        onKeyword = { seedKeyword = it },
        onDismiss = ::dismissCreation,
        onCreate = {
            onCreatePlaylistAndSeed(playlistName, currentSeed?.path, null)
            dismissCreation()
        },
        onCreateWithKeyword = {
            onCreatePlaylistAndSeed(playlistName, currentSeed?.path, seedKeyword.ifBlank { null })
            dismissCreation()
        },
    )
    currentMenu?.let { file ->
        AlertDialog(
            onDismissRequest = { songListFile = null },
            title = { Text(uiText(language, "Song list", "歌曲清單")) },
            text = {
                Column {
                    TextButton(onClick = { songListFile = null; onEditDisplay(file) }) { Text(uiText(language, "Local title & cover", "本機標題與封面")) }
                    val favourite = file.path in preferences.favouritePaths
                    TextButton(onClick = { onToggleFavourite(file.path); songListFile = null }) {
                        Icon(if (favourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, null)
                        Text("  ${uiText(language, if (favourite) "Remove from Favorites" else "Add to Favorites", if (favourite) "從我的最愛移除" else "加入我的最愛")}")
                    }
                    TextButton(onClick = { songListFile = null; onShareMedia(file) }) {
                        Icon(Icons.Rounded.Share, null)
                        Text("  ${uiText(language, "Share media file", "分享媒體檔案")}")
                    }
                    if (!preview) {
                        TextButton(onClick = { selected = (selected + file.path).distinct(); songListFile = null }) {
                            Text(uiText(language, "Select multiple", "選取多首"))
                        }
                    }
                    TextButton(onClick = { songListFile = null; onCreateRule() }) { Text(uiText(language, "Rule-based playlist", "規則播放清單")) }
                    if (activePlaylist != null && activePlaylist.rule == null && file.path in activePlaylist.paths) {
                        TextButton(onClick = { onRemoveFromPlaylist(file.path); songListFile = null }) {
                            Text(uiText(language, "Remove from ${activePlaylist.name}", "從「${activePlaylist.name}」移除"))
                        }
                    }
                    preferences.playlists.filter { it.rule == null }.forEach { playlist ->
                        val added = file.path in playlist.paths
                        TextButton(
                            enabled = !added,
                            onClick = { onAddToPlaylist(playlist.id, file.path); songListFile = null },
                        ) { Text(if (added) "✓  ${playlist.name}" else playlist.name) }
                    }
                    TextButton(onClick = { songListFile = null; seedFile = file; createPlaylistOpen = true }) {
                        Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, null)
                        Text("  ${uiText(language, "Create playlist", "建立播放清單")}")
                    }
                    if (canAskToDelete(file)) TextButton(
                        onClick = { songListFile = null; deleteCandidate = file; deleteStep = 1 },
                        modifier = Modifier.inspectElement("DELETE_FILE_ACTION", "Starts confirmation for the selected original"),
                    ) {
                        Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.error)
                        Text("  ${uiText(language, "Delete original file", "刪除原始檔案")}", color = MaterialTheme.colorScheme.error)
                    } else Text(uiText(language, "Manage or delete this original in Android Files.", "請在 Android 檔案管理員管理或刪除原始檔案。"),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = { songListFile = null }) { Text(uiText(language, "Done", "完成")) } },
        )
    }
    currentDelete?.let { file ->
        if (file.reference.source is com.local.listentomusic.model.MediaSource.ContentUri) {
            AlertDialog(onDismissRequest = { deleteCandidate = null },
                title = { Text(uiText(language, "Choose the original file", "選取原始檔案")) },
                text = { Text(file.relativePath.orEmpty() + "\n\n" + uiText(language,
                    "Pick this exact file in Android Files. Greater Art will ask before deleting it.",
                    "請在 Android 檔案管理員選取此檔案。Greater Art 將在刪除前再次確認。")) },
                dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text(uiText(language, "Cancel", "取消")) } },
                confirmButton = { TextButton(onClick = {
                    deleteCandidate = null
                    if (onRequestScopedDelete?.invoke(file) != true) deleteError = uiText(language,
                        "File unavailable or in use. Check playback and the selected folder.", "檔案無法使用或正在使用中。請檢查播放狀態和所選資料夾。")
                }) { Text(uiText(language, "Choose file", "選取檔案")) } })
            return@let
        }
        val title = when (deleteStep) {
            1 -> uiText(language, "Delete this file?", "要刪除此檔案嗎？")
            2 -> uiText(language, "This removes the original", "這會刪除原始檔案")
            else -> uiText(language, "Final confirmation", "最後確認")
        }
        val message = when (deleteStep) {
            1 -> file.name
            2 -> uiText(language,
                "This is not playlist removal. The media file itself will be permanently removed from Download.",
                "這不是從播放清單移除。Download 裡的媒體原始檔案將永久刪除。")
            else -> "${file.name}\n\n${file.sourcePath}\n\n${uiText(language, "There is no undo inside Greater Art.", "Greater Art 內無法復原。")}"
        }
        AlertDialog(
            modifier = Modifier.inspectElement("DELETE_CONFIRM_$deleteStep", "Deletion confirmation $deleteStep of 3 for ${file.name}"),
            onDismissRequest = { if (!deleting) { deleteCandidate = null; deleteStep = 0 } },
            title = { Text(title, color = if (deleteStep == 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface) },
            text = { Text(message) },
            dismissButton = { TextButton(enabled = !deleting, onClick = { deleteCandidate = null; deleteStep = 0 }) { Text(uiText(language, "Cancel", "取消")) } },
            confirmButton = {
                if (deleteStep < 3) TextButton(onClick = { deleteStep += 1 }) {
                    Text(if (deleteStep == 1) uiText(language, "Continue", "繼續") else uiText(language, "I understand", "我明白"))
                } else Button(
                    enabled = !deleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
                    onClick = {
                        deleting = true
                        actionScope.launch {
                            val error = onDeleteFile(file)
                            deleting = false; deleteCandidate = null; deleteStep = 0
                            deleteError = error
                        }
                    },
                    modifier = Modifier.inspectElement("DELETE_FILE_FINAL_BUTTON", "Permanently deletes ${file.name}"),
                ) { Text(if (deleting) uiText(language, "Deleting…", "正在刪除…") else uiText(language, "DELETE FILE", "刪除檔案")) }
            },
        )
    }
    deleteError?.let { error ->
        AlertDialog(onDismissRequest = { deleteError = null }, title = { Text(uiText(language, "File was not deleted", "檔案未刪除")) },
            text = { Text(error) }, confirmButton = { TextButton(onClick = { deleteError = null }) { Text("OK") } })
    }
}

@Composable
private fun CreatePlaylistDialog(
    language: com.local.listentomusic.data.AppLanguage,
    name: String,
    onName: (String) -> Unit,
    seedPath: String?,
    keyword: String,
    onKeyword: (String) -> Unit,
    onDismiss: () -> Unit,
    onCreate: () -> Unit,
    onCreateWithKeyword: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiText(language, "Create playlist", "建立播放清單")) },
        text = {
            Column {
                OutlinedTextField(
                    name, onName, singleLine = true,
                    label = { Text(uiText(language, "Playlist name", "播放清單名稱")) },
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    keyword, onKeyword, singleLine = true,
                    label = { Text(uiText(language, "Add all songs containing (optional)", "加入含此關鍵字的所有歌曲（選填）")) },
                    placeholder = { Text(uiText(language, "e.g. example", "例如：example")) },
                )
                if (seedPath != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        uiText(language, "Also adds the song you opened.", "同時加入你開啟的歌曲。"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = if (keyword.isBlank()) onCreate else onCreateWithKeyword,
            ) { Text(if (keyword.isBlank()) uiText(language, "Create", "建立") else uiText(language, "Create + add matches", "建立並加入")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText(language, "Cancel", "取消")) } },
    )
}

@Composable
internal fun MediaFileRow(
    file: MediaFile,
    isCurrent: Boolean,
    isPlaying: Boolean = false,
    isSelected: Boolean,
    index: Int,
    itemCount: Int,
    dragEnabled: Boolean,
    onMove: (Int, Int) -> Unit,
    onLoadThumbnail: suspend (MediaFile) -> Bitmap?,
    thumbnailBrush: Brush,
    rowSize: LibraryRowSize,
    miniSize: LibraryRowSize,
    showThumbnails: Boolean,
    showFileDetails: Boolean,
    language: AppLanguage,
    actionsOpen: Boolean,
    onPlay: () -> Unit,
    onToggleActions: () -> Unit,
    onAddToList: () -> Unit,
    onDelete: (() -> Unit)?,
    moreDescription: String,
    onPeekThumbnail: (MediaFile) -> Bitmap? = { null },
    located: Boolean = false,
    selectionMode: Boolean = isSelected,
) {
    var accumulatedDrag by remember(index, file.path) { mutableFloatStateOf(0f) }
    var thumbnail by remember(file.path, file.sourcePath, file.sizeBytes, file.modifiedMs, file.coverUri, showThumbnails) {
        mutableStateOf(if (showThumbnails) onPeekThumbnail(file) else null)
    }
    if (showThumbnails && thumbnail == null) {
        LaunchedEffect(file.path, file.sourcePath, file.sizeBytes, file.modifiedMs, file.coverUri) {
            // Only misses enter the suspend pipeline; the repository retains its
            // existing disk/generation/scroll policy and cancellation ownership.
            thumbnail = onLoadThumbnail(file)
        }
    }
    val rowColor = animateColorAsState(
        if (isCurrent || isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.66f)
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.42f),
        animationSpec = androidx.compose.animation.core.tween(190),
        label = "library-row-active",
    )
    val dragModifier = if (dragEnabled) Modifier.pointerInput(index, itemCount) {
        val threshold = 54.dp.toPx()
        detectDragGesturesAfterLongPress(
            onDragStart = { accumulatedDrag = 0f },
            onDragEnd = { accumulatedDrag = 0f },
            onDragCancel = { accumulatedDrag = 0f },
            onDrag = { change, amount ->
                change.consume()
                accumulatedDrag += amount.y
                if (abs(accumulatedDrag) >= threshold) {
                    val target = if (accumulatedDrag > 0) index + 1 else index - 1
                    if (target in 0 until itemCount) onMove(index, target)
                    accumulatedDrag = 0f
                }
            },
        )
    } else Modifier
    val actionsTransition = updateTransition(actionsOpen, label = "library-row-actions")
    val revealProgress = actionsTransition.animateFloat(
        transitionSpec = { androidx.compose.animation.core.tween(durationMillis = GaMotion.standardMs) },
        label = "library-row-actions-reveal",
    ) { open -> if (open) 1f else 0f }
    val density = LocalDensity.current
    val addActionSize = 48.dp
    val deleteActionSize = if (onDelete != null) 48.dp else 0.dp
    val actionWidth = addActionSize + deleteActionSize
    val actionWidthPx = with(density) { actionWidth.toPx() }
    val rowShape = RoundedCornerShape(GaSpacing.sm)
    val outline = when {
        located -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, rowShape)
        isSelected -> Modifier.border(1.dp, MaterialTheme.colorScheme.secondary, rowShape)
        else -> Modifier
    }
    val playbackState = if (isCurrent) {
        if (isPlaying) uiText(language, "Now playing", "正在播放") else uiText(language, "Paused", "已暫停")
    } else null
    Box(
        Modifier.fillMaxWidth()
            .padding(horizontal = GaSpacing.sm)
            .clip(rowShape)
            .then(outline)
            .inspectElement("LIBRARY_MEDIA_ROW", file.name),
    ) {
        // Keep the underlay through the closing animation, then remove its layout,
        // inspector entries and hidden accessibility actions from ordinary rows.
        if (actionsTransition.currentState || actionsTransition.targetState) Row(
            modifier = Modifier.align(Alignment.CenterEnd).width(actionWidth)
                .drawWithContent content@{
                    // Keep the action underlay fixed. Only draw the portion physically
                    // uncovered by the translated foreground; no width/height animation.
                    clipRect(left = size.width * (1f - revealProgress.value)) {
                        this@content.drawContent()
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onAddToList,
                enabled = actionsOpen,
                modifier = Modifier.size(addActionSize).inspectElement("LIBRARY_ADD_TO_LIST", "Add ${file.name} to a song list"),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.PlaylistAdd,
                    uiText(language, "Add to list", "加入列表"),
                    Modifier.size(22.dp),
                )
            }
            if (onDelete != null) IconButton(
                onClick = onDelete,
                enabled = actionsOpen,
                modifier = Modifier.size(deleteActionSize).inspectElement("LIBRARY_DELETE_INLINE", "Delete ${file.name}"),
            ) {
                Icon(Icons.Rounded.Delete, uiText(language, "Delete", "刪除"), Modifier.size(18.dp))
            }
        }
        Row(
            Modifier.fillMaxWidth()
                .graphicsLayer { translationX = -actionWidthPx * revealProgress.value }
                .drawBehind { drawRect(rowColor.value) }
                .clickable(
                    interactionSource = null,
                    indication = androidx.compose.material3.ripple(),
                    onClick = { if (actionsOpen) onToggleActions() else onPlay() },
                )
                .testTag("LIBRARY_MEDIA_FOREGROUND")
                .semantics {
                    playbackState?.let { stateDescription = it }
                    if (selectionMode) selected = isSelected
                }
                .then(if (!actionsOpen) dragModifier else Modifier)
                .then(if (rowSize == LibraryRowSize.SMALL) Modifier.heightIn(min = com.local.listentomusic.model.CompactPlayerMetrics.HEIGHT_DP.dp) else Modifier)
                .padding(start = 14.dp, end = GaSpacing.xs, top = rowSize.verticalPadding, bottom = rowSize.verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Compact ordinary artwork by 8dp, but reserve that space at the
            // slot's end so titles/actions stay put when the current song changes.
            Spacer(Modifier.width(if (showThumbnails) 4.dp else 12.dp))
            if (showThumbnails) {
                Box(Modifier.padding(end = 8.dp)) {
                    Box(Modifier.offset(x = if (isCurrent) 8.dp else 0.dp)) {
                        MediaThumbnail(file, thumbnail, rowSize, miniSize, thumbnailBrush, dragEnabled)
                    }
                    if (isCurrent) {
                        LibraryCurrentIndicator(isPlaying,
                            Modifier.align(Alignment.CenterStart))
                    }
                }
                Spacer(Modifier.width(rowSize.textSpacing))
            }
            Box(Modifier.weight(1f)) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center) {
                    Text(
                        file.displayTitle,
                        style = when (rowSize) {
                            LibraryRowSize.SMALL -> MaterialTheme.typography.bodyLarge
                            LibraryRowSize.MEDIUM -> MaterialTheme.typography.titleMedium
                            LibraryRowSize.LARGE -> MaterialTheme.typography.titleLarge
                        },
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("LIBRARY_MEDIA_TITLE"),
                    )
                    val details = if (showFileDetails) remember(file) { mediaDetails(file) } else null
                    if (details != null) {
                        Spacer(Modifier.height(if (rowSize == LibraryRowSize.SMALL) 2.dp else 4.dp))
                        Text(
                            details,
                            style = if (rowSize == LibraryRowSize.LARGE) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (!showThumbnails && isCurrent) {
                    LibraryCurrentIndicator(isPlaying,
                        Modifier.align(Alignment.CenterStart).offset(x = -10.dp))
                }
            }
            if (dragEnabled) Icon(Icons.Rounded.DragHandle, uiText(language, "Hold + drag to reorder", "長按拖曳排序"),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
            IconButton(
                onClick = onToggleActions,
                modifier = Modifier.size(GaControl.touchTarget).inspectElement("MEDIA_MORE_BUTTON", "Actions for ${file.name}"),
            ) {
                Icon(Icons.Rounded.MoreVert, moreDescription)
            }
        }
    }
}

/** A status mark, not another control. The enclosing row announces playback state. */
@Composable
internal fun LibraryCurrentIndicator(isPlaying: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.size(6.dp).testTag("LIBRARY_CURRENT_INDICATOR")) {
        Box(Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isPlaying) 1f else .45f), CircleShape)
            .testTag(if (isPlaying) "LIBRARY_CURRENT_PLAY_DOT" else "LIBRARY_CURRENT_PAUSED_DOT"))
    }
}

@Composable
private fun rememberThumbnailBrush(): Brush {
    val surface = MaterialTheme.colorScheme.surfaceVariant
    val accent = MaterialTheme.colorScheme.primaryContainer
    return remember(surface, accent) { Brush.linearGradient(listOf(surface, accent)) }
}

internal fun libraryThumbnailSizeDp(
    rowSize: LibraryRowSize,
    miniSize: LibraryRowSize = LibraryRowSize.SMALL,
): Pair<Int, Int> {
    // Small follows the chosen Mini footprint; larger rows enlarge both dimensions equally.
    val factor = MiniWindowMetrics.scale(miniSize) * when (rowSize) {
        LibraryRowSize.SMALL -> 1f
        LibraryRowSize.MEDIUM -> 1.2f
        LibraryRowSize.LARGE -> 1.4f
    }
    return (MiniWindowMetrics.WIDTH_DP * factor).toInt() to (MiniWindowMetrics.HEIGHT_DP * factor).toInt()
}

@Composable
private fun MediaThumbnail(file: MediaFile, bitmap: Bitmap?, rowSize: LibraryRowSize, miniSize: LibraryRowSize,
    brush: Brush, dragEnabled: Boolean) {
    val shape = RoundedCornerShape(GaSpacing.xs)
    val image = remember(bitmap) { bitmap?.asImageBitmap() }
    val (widthDp, heightDp) = libraryThumbnailSizeDp(rowSize, miniSize)
    Box(
        Modifier.layout { measurable, constraints ->
            // Row measures artwork before weighted text. Give the menu, handle and title space first.
            val trailing = GaControl.touchTarget + rowSize.textSpacing + if (dragEnabled) 24.dp else 0.dp
            val usable = (constraints.maxWidth - trailing.roundToPx()).coerceAtLeast(0)
            val title = (128.dp * fontScale.coerceIn(1f, 1.5f)).roundToPx()
            val limit = maxOf(usable / 4, usable - title)
            val width = minOf(widthDp.dp.roundToPx(), limit)
            val height = (width.toFloat() * heightDp / widthDp).roundToInt()
            val content = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(width, height))
            layout(width, height) { content.placeRelative(0, 0) }
        }.clip(shape).background(brush).testTag("LIBRARY_THUMBNAIL"),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            // Artwork is decorative. The enclosing row draws its playback status badge.
        } else {
            Icon(
                if (file.kind == MediaKind.VIDEO) Icons.Rounded.SmartDisplay else Icons.Rounded.MusicNote,
                null,
                Modifier.size(rowSize.placeholderIconSize),
                MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MessageState(title: String, body: String, buttonText: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onClick) { Text(buttonText, textAlign = TextAlign.Center) }
    }
}

internal fun shareBatchMessage(language: AppLanguage, count: Int, size: String): String = when (language) {
    AppLanguage.TRADITIONAL_CHINESE -> "$count 個檔案 • $size。接收應用程式可能拒絕過大的批次。"
    AppLanguage.CANTONESE -> "$count 個檔案 • $size。一次過太多檔，對面個 App 可能唔收。"
    AppLanguage.JAPANESE -> "$count ファイル • $size。大量のファイルは受信先アプリで拒否される場合があります。"
    AppLanguage.GERMAN -> if (count == 1) "1 Datei • $size" else "$count Dateien • $size. Empfangende Apps können sehr große Stapel ablehnen."
    AppLanguage.FRENCH -> if (count == 1) "1 fichier • $size" else "$count fichiers • $size. Les applications de destination peuvent refuser un lot très volumineux."
    AppLanguage.ENGLISH -> if (count == 1) "1 file • $size" else "$count files • $size. Receiving apps may reject a very large batch."
}

private val LibraryRowSize.verticalPadding get() = when (this) { LibraryRowSize.SMALL -> 2.75.dp; LibraryRowSize.MEDIUM -> 6.dp; LibraryRowSize.LARGE -> 8.dp }
private val LibraryRowSize.textSpacing get() = when (this) { LibraryRowSize.SMALL -> 10.dp; LibraryRowSize.MEDIUM -> 12.dp; LibraryRowSize.LARGE -> 14.dp }
private val LibraryRowSize.accentHeight get() = when (this) { LibraryRowSize.SMALL -> 34.dp; LibraryRowSize.MEDIUM -> 46.dp; LibraryRowSize.LARGE -> 58.dp }
private val LibraryRowSize.playIconSize get() = when (this) { LibraryRowSize.SMALL -> 14.dp; LibraryRowSize.MEDIUM -> 17.dp; LibraryRowSize.LARGE -> 20.dp }
private val LibraryRowSize.placeholderIconSize get() = when (this) { LibraryRowSize.SMALL -> 22.dp; LibraryRowSize.MEDIUM -> 27.dp; LibraryRowSize.LARGE -> 32.dp }
