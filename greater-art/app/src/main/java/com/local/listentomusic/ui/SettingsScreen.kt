package com.local.listentomusic.ui

import kotlin.math.roundToInt
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.local.listentomusic.BuildConfig
import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.AndroidScopedDiscoveryAccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import com.local.listentomusic.data.AppFont
import com.local.listentomusic.data.AppBackgroundMode
import com.local.listentomusic.data.BackgroundScaleMode
import com.local.listentomusic.data.ColorTheme
import com.local.listentomusic.data.FloatingWindowMode
import com.local.listentomusic.data.LibraryRowSize
import com.local.listentomusic.data.LocalPlaylist
import com.local.listentomusic.data.ThemeMode
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.ui.components.GaChromeSurface
import com.local.listentomusic.ui.components.GaDivider
import com.local.listentomusic.ui.components.GaIconAction
import com.local.listentomusic.ui.theme.GaSpacing

private val speeds = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f, 2.5f, 3f)
private val seekOffsets = listOf(1000L, 2000L, 3000L, 5000L, 10000L, 20000L, 30000L, 60000L)

private data class PlaybackCycleChoice(
    val repeatMode: Int,
    val random: Boolean,
    val label: String,
)

private suspend fun selectedFolderName(context: android.content.Context, tree: String): String? =
    withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val access = AndroidScopedDiscoveryAccess(resolver)
        try {
            if (!access.hasReadGrant(tree)) return@withContext null
            val document = android.provider.DocumentsContract.buildDocumentUriUsingTree(
                android.net.Uri.parse(tree), access.treeRoot(tree))
            val column = android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME
            resolver.query(document, arrayOf(column), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(cursor.getColumnIndexOrThrow(column)) else null
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // The provider can be offline or the grant revoked. Never fall back to the raw URI.
            null
        }
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appName: String,
    preferences: UserPreferences,
    playback: PlaybackUiState,
    dockInset: androidx.compose.ui.unit.Dp = 0.dp,
    onBack: () -> Unit,
    onRowSize: (LibraryRowSize) -> Unit,
    onMiniWindowSize: (LibraryRowSize) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onColorTheme: (ColorTheme) -> Unit,
    onShowThumbnails: (Boolean) -> Unit,
    onShowFileDetails: (Boolean) -> Unit,
    onResumePlayback: (Boolean) -> Unit,
    onAutoPictureInPicture: (Boolean) -> Unit,
    onFloatingWindowMode: (FloatingWindowMode) -> Unit,
    onAppLanguage: (AppLanguage) -> Unit,
    onAppFont: (AppFont) -> Unit,
    onDeveloperMode: (Boolean) -> Unit,
    onEditableQueue: (Boolean) -> Unit,
    onImportM3u: () -> Unit,
    onExportM3u: () -> Unit,
    onBackgroundMode: (AppBackgroundMode) -> Unit,
    onAdaptiveIntensity: (Float) -> Unit,
    onAdaptiveReact: (Boolean) -> Unit,
    onAdaptiveMotion: (com.local.listentomusic.data.AmbientMotion) -> Unit,
        onBackgroundScaleMode: (BackgroundScaleMode) -> Unit,
        onChooseBackgroundImage: () -> Unit,
    onChooseBackgroundVideo: () -> Unit,
    onClearBackgroundImage: () -> Unit,
    onClearBackgroundVideo: () -> Unit,
    onBackgroundDim: (Float) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onCreatePlaylistAndSeed: (String, String?, String?) -> Unit,
    onPlayPlaylist: (String) -> Unit,
    onRenamePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onSharePlaylist: (LocalPlaylist) -> Unit,
    onSpeed: (Float) -> Unit,
    onPlaybackCycle: (Int, Boolean) -> Unit,
    onClearThumbnailCache: suspend () -> Unit,
    onRescan: () -> Unit,
    onReset: () -> Unit,
    onSeekOffset: (Long) -> Unit,
    onJokeAdsEnabled: (Boolean) -> Unit,
    onShowSleepControl: (Boolean) -> Unit,
    onShowAbRepeat: (Boolean) -> Unit,
    onExtendedSearch: (Boolean) -> Unit,
    onFolderExcluded: (String, Boolean) -> Unit,
    scopedPreview: String,
    scopedDiscoveredMedia: List<com.local.listentomusic.model.MediaFile>,
    onScanScopedDownloads: () -> Unit,
    onChooseScopedFolder: () -> Unit,
    onLegacyStorageAccess: () -> Unit,
    onPreviewScopedFolder: () -> Unit,
    onClearScopedFolder: () -> Unit,
    onRetryDocumentReleases: () -> Unit,
    onReplayGainEnabled: (Boolean) -> Unit,
    onBluetoothOnlyListening: (Boolean) -> Unit,
    onBlackDiscMode: (Boolean) -> Unit,
    onPlayHistoryEnabled: (Boolean) -> Unit,
    onEqualizer: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onDuplicates: () -> Unit,
    onClearPlayHistory: (() -> Unit)? = null,
    readFolderName: suspend (android.content.Context, String) -> String? = ::selectedFolderName,
) {
    val language = preferences.appLanguage
    var activeSection by rememberSaveable { mutableStateOf<SettingsSection?>(null) }
    val categoryListState = rememberLazyListState()
    val sectionListState = rememberLazyListState()
    val listState = if (activeSection == null) categoryListState else sectionListState
    BackHandler(enabled = activeSection != null) { activeSection = null }
    LaunchedEffect(activeSection) { if (activeSection != null) sectionListState.scrollToItem(0) }
    var cacheCleared by remember { mutableStateOf(false) }
    var cacheClearing by remember { mutableStateOf(false) }
    var cacheFailed by remember { mutableStateOf(false) }
    val cacheScope = androidx.compose.runtime.rememberCoroutineScope()
    var createOpen by remember { mutableStateOf(false) }
    var editPlaylist by remember { mutableStateOf<LocalPlaylist?>(null) }
    var deletePlaylist by remember { mutableStateOf<LocalPlaylist?>(null) }
    var playlistName by remember { mutableStateOf("") }
    var resetConfirmOpen by remember { mutableStateOf(false) }
    var folderDraft by remember { mutableStateOf("") }
    val folderSelected = preferences.scopedMediaTreeUri != null

    CompositionLocalProvider(LocalSettingsLanguage provides language) {
    Scaffold(
        modifier = Modifier.fillMaxSize().inspectElement("SETTINGS_SCREEN", "Local preferences; no account or network"),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                modifier = Modifier.inspectElement("SETTINGS_TOP_BAR", "Back button and local app version"),
                title = {
                    Column {
                        Text(activeSection?.title(language) ?: uiText(language, "Settings", "設定"),
                            style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "$appName ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    GaIconAction(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = uiText(language, "Back", "返回"),
                        onClick = { if (activeSection != null) activeSection = null else onBack() },
                    )
                },
                actions = { if (preferences.developerMode) Spacer(Modifier.size(56.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).inspectElement("SETTINGS_LIST", "Scrollable preference controls"),
            state = listState, contentPadding = PaddingValues(bottom = GaSpacing.xxl + dockInset)) {
            if (activeSection == null) items(SettingsSection.entries, key = { it.name }) { section ->
                SettingsCategoryRow(section, preferences, playback) { activeSection = section }
            }
            if (activeSection == SettingsSection.APPEARANCE) item(key = "section_lang_appearance") {
                Column {
                    ChoiceSetting(
                        uiText(language, "Language", "語言"),
                        uiText(language, "English is the default. Changes apply immediately.", "變更會立即套用。預設語言為英文。"),
                        AppLanguage.entries,
                        preferences.appLanguage,
                        { it.label },
                        onAppLanguage,
                    )
                    ChoiceSetting(
                        uiText(language, "Theme", "主題"),
                        uiText(language, "Follow Android or keep one appearance.", "跟隨 Android，或固定使用淺色／深色外觀。"),
                        defaultFirst(ThemeMode.entries, ThemeMode.DARK),
                        preferences.themeMode,
                        {
                            when (it) {
                                ThemeMode.SYSTEM -> uiText(language, "System", "系統")
                                ThemeMode.LIGHT -> uiText(language, "Light", "淺色")
                                ThemeMode.DARK -> uiText(language, "Dark", "深色")
                            }
                        },
                        onThemeMode,
                    )
                    ChoiceSetting(
                        uiText(language, "Color theme", "色彩主題"),
                        uiText(language, "OLED keeps the base black. Video colors adapt controls to the current media; audio uses cover art.", "OLED 保持純黑底色。影片配色讓控制按鈕跟隨目前媒體；音訊使用封面色彩。"),
                        colorThemeOptions(),
                        preferences.colorTheme,
                        {
                            when (it) {
                                ColorTheme.FOREST -> uiText(language, "Forest · green", "森林 · 綠")
                                ColorTheme.SLATE -> uiText(language, "Slate · blue", "岩板 · 藍")
                                ColorTheme.AMBER -> uiText(language, "Amber · gold", "琥珀 · 金")
                                ColorTheme.INDIGO -> uiText(language, "Indigo · violet", "靛藍 · 紫")
                                ColorTheme.ROSE -> uiText(language, "Rose · pink", "玫瑰 · 粉")
                                ColorTheme.MONOCHROME -> uiText(language, "Monochrome", "黑白")
                                ColorTheme.VOID -> uiText(language, "Black OLED", "OLED 純黑")
                                ColorTheme.VIDEO -> uiText(language, "Follow video colors", "跟隨影片色彩")
                                ColorTheme.HIGH_CONTRAST -> when (language) {
                                    AppLanguage.ENGLISH -> "High contrast"
                                    AppLanguage.TRADITIONAL_CHINESE -> "高對比"
                                    AppLanguage.CANTONESE -> "高對比 · 清楚易睇"
                                    AppLanguage.JAPANESE -> "高コントラスト"
                                    AppLanguage.GERMAN -> "Hoher Kontrast"
                                    AppLanguage.FRENCH -> "Contraste élevé"
                                }
                            }
                        },
                        onColorTheme,
                        swatch = { com.local.listentomusic.ui.theme.appColorScheme(it, true).primary },
                    )
                    ChoiceSetting(
                        uiText(language, "Text style", "文字字型"),
                        uiText(language, "Choose the font used throughout the app.", "選擇整個應用程式使用的字型。"),
                        AppFont.entries.filterNot { it == AppFont.SILIAN_RAIL } + AppFont.SILIAN_RAIL,
                        preferences.appFont,
                        { uiText(language, it.label, when (it) {
                            AppFont.SYSTEM -> "系統"
                            AppFont.SANS_SERIF -> "無襯線"
                            AppFont.SERIF -> "襯線"
                            AppFont.MONOSPACE -> "等寬"
                            AppFont.CURSIVE -> "手寫"
                            else -> it.label
                        }) },
                        onAppFont,
                    )
                }
            }
            if (activeSection == SettingsSection.BACKGROUND) item(key = "section_background") {
                Column {
                    ChoiceSetting(
                        uiText(language, "App background", "應用程式背景"),
                        uiText(language, "Choose what appears behind Library, Nodes and Stack.", "選擇音樂庫、節點及疊播頁面的背景。"),
                        defaultFirst(AppBackgroundMode.entries, AppBackgroundMode.CURRENT_VIDEO),
                        preferences.backgroundMode,
                        {
                            when (it) {
                                AppBackgroundMode.DEFAULT -> uiText(language, "Liquid metal", "液態金屬")
                                AppBackgroundMode.CUSTOM_IMAGE -> uiText(language, "Image", "圖片")
                                AppBackgroundMode.CUSTOM_VIDEO -> uiText(language, "Silent MP4", "靜音 MP4")
                                AppBackgroundMode.CURRENT_VIDEO -> uiText(language, "Now-playing video", "播放中影片")
                                AppBackgroundMode.AMBIENT -> classicAmbientLabel(language)
                                AppBackgroundMode.ADAPTIVE_DYNAMIC -> adaptiveLabel(language)
                            }
                        },
                        onBackgroundMode,
                                        )
                                        ChoiceSetting(
                                            uiText(language, "Background fit", "背景適配"),
                                            uiText(language, "Crop fills the screen. Fit keeps the whole frame. Neither stretches.", "裁切會填滿螢幕，完整顯示會保留整個畫面；兩者都不會拉伸。"),
                                            defaultFirst(BackgroundScaleMode.entries, BackgroundScaleMode.CROP),
                                            preferences.backgroundScaleMode,
                                            { uiText(language, it.label, when (it) {
                                                BackgroundScaleMode.FIT -> "完整顯示"
                                                BackgroundScaleMode.CROP -> "裁切填滿"
                                            }) },
                                            onBackgroundScaleMode,
                                        )
                                        when (preferences.backgroundMode) {
                        AppBackgroundMode.ADAPTIVE_DYNAMIC -> AdaptiveAmbientSettings(preferences,
                            onAdaptiveIntensity, onAdaptiveReact, onAdaptiveMotion)
                        AppBackgroundMode.CUSTOM_IMAGE -> BackgroundFileSetting(
                            title = uiText(language, "Custom image", "自訂圖片"),
                            selected = preferences.customBackgroundImageUri != null,
                            chooseLabel = if (preferences.customBackgroundImageUri != null) {
                                uiText(language, "Change image", "更換圖片")
                            } else uiText(language, "Choose image", "選擇圖片"),
                            clearLabel = uiText(language, "Remove", "移除"),
                            onChoose = onChooseBackgroundImage,
                            onClear = onClearBackgroundImage,
                            language = language,
                        )
                        AppBackgroundMode.CUSTOM_VIDEO -> BackgroundFileSetting(
                            title = uiText(language, "Custom background video", "自訂背景影片"),
                            selected = preferences.customBackgroundVideoUri != null,
                            chooseLabel = if (preferences.customBackgroundVideoUri != null) {
                                uiText(language, "Change MP4", "更換 MP4")
                            } else uiText(language, "Choose MP4", "選擇 MP4"),
                            clearLabel = uiText(language, "Remove", "移除"),
                            onChoose = onChooseBackgroundVideo,
                            onClear = onClearBackgroundVideo,
                            language = language,
                        )
                        AppBackgroundMode.CURRENT_VIDEO -> Text(
                            uiText(language, "The playing video fills the background. Fit tiles Stack videos; this needs more device decoder/GPU capacity. Crop is the default. Hidden previews stop; audio keeps playing.", "播放中的影片會顯示在背景。完整顯示會排列疊播影片，需要較多解碼與 GPU 資源。預設為裁切。隱藏的預覽會停止，聲音繼續播放。"),
                            modifier = Modifier.padding(horizontal = GaSpacing.lg, vertical = GaSpacing.sm),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AppBackgroundMode.AMBIENT -> Text(
                            adaptiveText(language,
                                "Rich glow and reflected light from video or artwork colours. Steady geometry, no extra decoder or audio stream.",
                                "影片或封面色彩形成豐富光暈及反射光。光效形狀固定，不增加解碼器或聲音。",
                                "映像やアートワークの色から豊かな光彩と反射光を描きます。形状は固定で、追加のデコーダや音声は使いません。",
                                "Kräftiges Leuchten und Lichtreflexe aus Video- oder Coverfarben. Feste Formen, kein zusätzlicher Decoder oder Audiostream.",
                                "Halo intense et reflets issus des couleurs de la vidéo ou de la pochette. Formes fixes, sans décodeur ni flux audio supplémentaire.",
                                "影片或封面色彩會形成豐富光暈同反光。光效形狀固定，唔會加解碼器或者聲音。"),
                            Modifier.padding(horizontal = GaSpacing.lg, vertical = GaSpacing.sm),
                            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall,
                        )
                        AppBackgroundMode.DEFAULT -> Unit
                    }
                    if (preferences.backgroundMode != AppBackgroundMode.DEFAULT) {
                        DimSliderSetting(
                            uiText(language, "Background dimming", "背景暗度"),
                            uiText(language, "Darkens custom media so titles and controls remain readable.", "調暗自訂媒體，讓標題與控制按鈕保持清晰。"),
                            preferences.backgroundDim,
                            onBackgroundDim,
                            language,
                        )
                    }
                }
            }
            if (activeSection == SettingsSection.PLAYBACK) item(key = "section_playback") {
                Column {
                    SwitchSetting(
                        uiText(language, "ReplayGain", "ReplayGain"),
                        uiText(language, "Use track gain tags with peak protection. Untagged files play unchanged; boosting needs a peak tag and device support.", "使用曲目增益標籤及峰值保護。沒有標籤時保持原音量，增強音量需要峰值標籤和裝置支援。"),
                        preferences.replayGainEnabled,
                        onReplayGainEnabled,
                    )
                    SwitchSetting(
                        uiText(language, "Private listening — Bluetooth only", "私人聆聽 — 僅限藍牙"),
                        uiText(language, "Require a connected Bluetooth audio output for playback. Pause if it disconnects; reconnecting never starts playback automatically.", "必須連接藍牙音訊裝置才能播放。斷線時暫停，重新連線不會自動播放。"),
                        preferences.bluetoothOnlyListening,
                        onBluetoothOnlyListening,
                    )
                    SwitchSetting(
                        uiText(language, "Black disc mode", "黑膠唱片模式"),
                        uiText(language, "Spin a black vinyl display for audio tracks. Off by default.", "音訊曲目顯示平滑旋轉的黑膠唱片，預設關閉。"),
                        preferences.blackDiscMode,
                        onBlackDiscMode,
                    )
                    SwitchSetting(
                        uiText(language, "Offline play history", "離線播放紀錄"),
                        uiText(language, "Off by default. When enabled, played tracks and times stay only on this device and are never included in backups.", "預設關閉。啟用後，播放曲目與時間只會留在此裝置，且永遠不會加入備份。"),
                        preferences.playHistoryEnabled,
                        onPlayHistoryEnabled,
                    )
                    TextButton(onClick = onEqualizer, modifier = Modifier.padding(horizontal = 16.dp)) { Text(uiText(language, "Open system equalizer", "開啟系統等化器")) }
                    SwitchSetting(uiText(language, "Show sleep timer", "顯示睡眠計時器"), uiText(language, "Optional player control. Hidden by default.", "選用播放控制，預設隱藏。"), preferences.showSleepControl, onShowSleepControl)
                    SwitchSetting(uiText(language, "A–B practice controls", "A–B 練習控制"), uiText(language, "Mark a section to repeat. Turning this off clears the markers.", "標記要重複的段落，關閉時會清除標記。"), preferences.showAbRepeat, onShowAbRepeat)
                    SwitchSetting(uiText(language, "Extended local search", "進階本機搜尋"), uiText(language, "Search artist, album and lyrics. Builds a local cache in the background; off by default.", "搜尋歌手、專輯及歌詞，在背景建立本機索引，預設關閉。"), preferences.extendedSearch, onExtendedSearch)
                    ChoiceSetting(uiText(language, "Playback speed", "播放速度"), uiText(language, "Applied immediately and remembered locally.", "立即套用並儲存在本機。"), defaultFirst(speeds, 1f), playback.speed, { "${it}×" }, onSpeed)
                    PlaybackCycleSetting(language, playback, onPlaybackCycle)
                    ChoiceSetting(
                        uiText(language, "Jump back / forward", "快退 / 快進"),
                        uiText(language, "How far the skip buttons move playback.", "快退快進按鈕一次移動的時間。"),
                        defaultFirst(seekOffsets, 5_000L),
                        preferences.seekOffsetMs,
                        { if (it >= 60_000L) "1m" else "${it / 1000}s" },
                        onSeekOffset,
                    )
                    SwitchSetting(uiText(language, "Resume last position", "接續上次位置"), uiText(language, "Resume the last file. Videos of 10 minutes or more also remember their own positions.", "接續上一個檔案。每段達 10 分鐘的影片也會記住各自的播放位置。"), preferences.resumePlayback, onResumePlayback)
                    SwitchSetting(uiText(language, "Automatic floating playback", "自動浮動播放"), uiText(language, "Keep playing in the selected floating mode when leaving the app.", "離開應用程式時，以所選浮動模式繼續播放。"), preferences.autoPictureInPicture, onAutoPictureInPicture)
                    ChoiceSetting(
                        uiText(language, "Floating playback mode", "浮動播放模式"),
                        uiText(language, "The Now Playing mode icon cycles through three choices. Background only never shows an external floating window.", "正在播放畫面的模式圖示循環切換三種選項。僅背景播放不會顯示應用程式外的浮動視窗。"),
                        listOf(FloatingWindowMode.MINI_WINDOW, FloatingWindowMode.FOLLOW_VIDEO, FloatingWindowMode.NONE),
                        if (preferences.floatingWindowMode == FloatingWindowMode.COMPACT) FloatingWindowMode.FOLLOW_VIDEO else preferences.floatingWindowMode,
                        { floatingModeLabel(language, it) },
                        onFloatingWindowMode,
                    )
                    ChoiceSetting(
                        uiText(language, "Mini window size", "迷你視窗大小"),
                        uiText(language, "Sizes the floating player and its docked preview. No invisible border.", "調整浮動播放器及固定預覽大小，不加入隱形邊框。"),
                        LibraryRowSize.entries, preferences.miniWindowSize,
                        { settingsSizeLabel(language, it) }, onMiniWindowSize,
                    )
                }
            }
            if (activeSection == SettingsSection.LIBRARY) item(key = "section_library_lists") {
                Column {
                    ChoiceSetting(uiText(language, "Library row size", "音樂庫列大小"),
                        uiText(language, "Small follows Mini size. Medium and Large enlarge the row and artwork.", "小列跟隨迷你視窗大小。中、大列會放大列與縮圖。"),
                        LibraryRowSize.entries, preferences.libraryRowSize,
                        { settingsSizeLabel(language, it) }, onRowSize)
                    SwitchSetting(uiText(language, "Show thumbnails", "顯示縮圖"), uiText(language, "Turn off previews for the densest list.", "關閉預覽以顯示最緊密的清單。"), preferences.showThumbnails, onShowThumbnails)
                    SwitchSetting(uiText(language, "Show file details", "顯示檔案詳情"), uiText(language, "Display format and file size below the title.", "在標題下顯示格式與檔案大小。"), preferences.showFileDetails, onShowFileDetails)
                    SwitchSetting(
                        uiText(language, "Editable play queue", "可編輯播放佇列"),
                        uiText(language, "Show queue editing controls on the player. Off by default to keep playback clean.", "在播放器顯示佇列編輯控制。預設關閉，保持介面簡潔。"),
                        preferences.editableQueue,
                        onEditableQueue,
                    )
                    Text(
                        uiText(language, "Create local playlists, then add songs with the ⋮ button in the library.", "建立本機播放清單，然後使用音樂庫中的 ⋮ 按鈕加入歌曲。"),
                        modifier = Modifier.padding(horizontal = GaSpacing.lg, vertical = GaSpacing.xs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    preferences.playlists.forEach { playlist ->
                        SettingsPlaylistRow(playlist, language,
                            onPlay = { onPlayPlaylist(playlist.id) },
                            onShare = { onSharePlaylist(playlist) },
                            onRename = { playlistName = playlist.name; editPlaylist = playlist },
                            onDelete = { deletePlaylist = playlist },
                        )
                    }
                    OutlinedButton(onClick = { playlistName = ""; createOpen = true }, modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg, vertical = GaSpacing.sm)) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(GaSpacing.sm))
                        Text(uiText(language, "Create playlist", "建立播放清單"))
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm),
                    ) {
                        OutlinedButton(onClick = onImportM3u, modifier = Modifier.weight(1f)) {
                            Text(uiText(language, "Import M3U", "匯入 M3U"))
                        }
                        OutlinedButton(onClick = onExportM3u, modifier = Modifier.weight(1f)) {
                            Text(uiText(language, "Export list", "匯出清單"))
                        }
                    }
                    TextButton(onClick = onDuplicates, modifier = Modifier.padding(horizontal = GaSpacing.lg)) { Text(uiText(language, "Find duplicate files", "尋找重複檔案")) }
                }
            }
            if (activeSection == SettingsSection.FOLDERS) item(key = "section_scoped_folder_preview") {
                Column {
                Column(Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg, vertical = GaSpacing.md)) {
                    if (!folderSelected) Text(
                        uiText(language,
                            "Grant access to one media folder to use it as your playable Library without All Files Access.",
                            "授權指定媒體資料夾作為可播放音樂庫，毋須授予所有檔案存取權。"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    preferences.scopedMediaTreeUri?.let { tree ->
                        key(tree) {
                            val context = LocalContext.current
                            val name by produceState<String?>(null) {
                                value = safeFolderName(readFolderName(context, tree))
                            }
                            name?.let {
                                Text(it, style = MaterialTheme.typography.titleMedium,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    Text(
                        if (folderSelected) scopedSelectedFolderText(language)
                        else uiText(language, "No folder selected", "尚未選擇資料夾"),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = GaSpacing.sm),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm)) {
                        OutlinedButton(
                            onClick = onChooseScopedFolder,
                            border = if (folderSelected) null else ButtonDefaults.outlinedButtonBorder(enabled = true),
                        ) {
                            Text(scopedChooseFolderLabel(language))
                        }
                        if (!BuildConfig.FOLDER_ONLY && !folderSelected) {
                            TextButton(onClick = onLegacyStorageAccess) {
                                Text(if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R)
                                    scopedText(language, "All files access (optional)", "所有檔案存取權（選用）",
                                        "すべてのファイルへのアクセス（任意）", "Zugriff auf alle Dateien (optional)",
                                        "Accès à tous les fichiers (facultatif)", "存取所有檔案（可選）")
                                else scopedText(language, "Legacy storage access (optional)", "舊版儲存空間權限（選用）",
                                    "従来のストレージアクセス（任意）", "Alter Speicherzugriff (optional)",
                                    "Ancien accès au stockage (facultatif)", "舊式儲存權限（可選）"))
                            }
                        }
                        if (folderSelected) {
                            TextButton(onClick = onPreviewScopedFolder, colors = ButtonDefaults.filledTonalButtonColors()) {
                                Text(uiText(language, "Preview", "預覽"))
                            }
                            TextButton(onClick = onClearScopedFolder) {
                                Text(uiText(language, "Revoke", "撤銷"))
                            }
                        }
                    }
                    if (preferences.hasPendingDocumentRelease) TextButton(onClick = onRetryDocumentReleases) {
                        Text(scopedText(language, "Retry removing old access", "重試移除舊權限", "古いアクセス権の削除を再試行",
                            "Alte Zugriffsrechte erneut entfernen", "Réessayer de retirer les anciens accès", "重試移除舊權限"))
                    }
                    Text(scopedPreview, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(scopedFolderHelp(language, folderSelected, BuildConfig.FOLDER_ONLY),
                        style = MaterialTheme.typography.bodySmall)
                    if (folderSelected) Text(scopedDeletionHelp(language), style = MaterialTheme.typography.bodySmall)
                    if (!BuildConfig.FOLDER_ONLY) TextButton(onClick = onScanScopedDownloads) {
                        Text(scopedScanLabel(language))
                    }
                    scopedDiscoveredMedia.take(5).forEach { media ->
                        Text(media.name, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                    Text(if (folderSelected || BuildConfig.FOLDER_ONLY) uiText(language, "Excluded subfolders", "排除的子資料夾")
                        else uiText(language, "Excluded Download folders", "排除的 Download 資料夾"), Modifier.padding(horizontal = GaSpacing.lg, vertical = GaSpacing.xs), fontWeight = FontWeight.Bold)
                    val normalizedFolder = normalizeExcludedFolderInput(folderDraft)
                    OutlinedTextField(folderDraft, { folderDraft = it }, label = { Text(uiText(language, "Folder / subfolder", "資料夾 / 子資料夾")) },
                        isError = folderDraft.isNotBlank() && normalizedFolder == null,
                        supportingText = {
                            Text(if (folderDraft.isNotBlank() && normalizedFolder == null)
                                uiText(language, "Use a relative folder path without . or .. or :", "請輸入相對資料夾路徑，不可包含 .、.. 或 :")
                            else scopedExclusionHelp(language))
                        },
                        singleLine = true, modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg, vertical = GaSpacing.sm))
                    TextButton(onClick = {
                        normalizedFolder?.let { onFolderExcluded(it, true); folderDraft = "" }
                    }, enabled = normalizedFolder != null, modifier = Modifier.padding(horizontal = GaSpacing.lg)) { Text(uiText(language, "Exclude folder", "排除此資料夾")) }
                    preferences.excludedFolders.forEach { folder ->
                        SwitchSetting(folder, uiText(language, "Turn off to include again. Files remain untouched.", "關閉後重新加入，不會更改檔案。"), true, { onFolderExcluded(folder, false) })
                    }
                }
            }
            if (activeSection == SettingsSection.DATA) item(key = "section_privacy_data") {
                Column {
                    TrustPrivacyContent(preferences, onPlayHistoryEnabled, onClearPlayHistory,
                        onFolders = { activeSection = SettingsSection.FOLDERS })
                    Row(Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg), horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm)) {
                        OutlinedButton(onClick = onBackup, modifier = Modifier.weight(1f)) { Text(uiText(language, "Back up settings", "備份設定")) }
                        OutlinedButton(onClick = onRestore, modifier = Modifier.weight(1f)) { Text(uiText(language, "Restore backup", "還原備份")) }
                    }
                    if (!BuildConfig.FOLDER_ONLY || folderSelected)
                        ActionCard(Icons.Rounded.Cached, if (folderSelected) uiText(language, "Rescan selected folder", "重新掃描所選資料夾")
                            else uiText(language, "Scan Download again", "重新掃描 Download"), uiText(language, "Refresh the recursive local media index.", "重新整理遞迴本機媒體索引。"), uiText(language, "Rescan", "重新掃描")) { onRescan(); onBack() }
                    ActionCard(
                        Icons.Rounded.DeleteSweep,
                        uiText(language, "Thumbnail cache", "縮圖快取"),
                        when {
                            cacheClearing -> uiText(language, "Clearing cache…", "正在清除快取…")
                            cacheFailed -> uiText(language, "Could not clear cache. Please retry.", "無法清除快取，請重試。")
                            cacheCleared -> uiText(language, "Cache cleared. Previews will be recreated when needed.", "快取已清除，預覽會在需要時重新建立。")
                            else -> uiText(language, "Remove generated previews without touching media files.", "移除產生的預覽，不會動到媒體檔案。")
                        },
                        uiText(language, "Clear cache", "清除快取"),
                    ) {
                        if (!cacheClearing) cacheScope.launch {
                            cacheClearing = true; cacheCleared = false; cacheFailed = false
                            try { onClearThumbnailCache(); cacheCleared = true }
                            catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                            catch (_: Exception) { cacheFailed = true }
                            finally { cacheClearing = false }
                        }
                    }
                    OutlinedButton(
                        onClick = { resetConfirmOpen = true },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg),
                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Rounded.RestartAlt, null)
                        Spacer(Modifier.width(GaSpacing.sm))
                        Text(uiText(language, "Reset app settings", "重設應用程式設定"))
                    }
                    Text(uiText(language, "Your playlists, library order, and media files are not changed.", "播放清單、音樂庫排序與媒體檔案不會被更改。"), modifier = Modifier.fillMaxWidth().padding(top = GaSpacing.sm, start = GaSpacing.lg, end = GaSpacing.lg), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (activeSection == SettingsSection.DEVELOPER) item(key = "section_developer") {
                Column {
                    SwitchSetting(
                        uiText(language, "Developer diagnostics", "開發者診斷"),
                        uiText(language, "Local DEV panel for playback status. Nothing is sent.", "本機 DEV 面板，查看播放狀態；不會傳送資料。"),
                        preferences.developerMode,
                        onDeveloperMode,
                    )
                    Spacer(Modifier.height(GaSpacing.sm))
                    SwitchSetting(
                                        uiText(language, "Toggle Ads On", "開啟廣告"),
                                        "",
                                        preferences.jokeAdsEnabled,
                                        onJokeAdsEnabled,
                                    )
                }
            }
                        }
    }

    }
    if (createOpen) NameDialog(language, null, playlistName, { playlistName = it.take(60) }, { createOpen = false }, { onCreatePlaylistAndSeed(playlistName, null, null); createOpen = false })
    editPlaylist?.let { playlist ->
        NameDialog(language, playlist, playlistName, { playlistName = it.take(60) }, { editPlaylist = null }, { onRenamePlaylist(playlist.id, playlistName); editPlaylist = null })
    }
    deletePlaylist?.let { playlist ->
        AlertDialog(
            onDismissRequest = { deletePlaylist = null },
            title = { Text(uiText(language, "Delete playlist?", "刪除播放清單？")) },
            text = { Text(playlistRemovalMessage(language, playlist.name)) },
            confirmButton = { TextButton(onClick = { onDeletePlaylist(playlist.id); deletePlaylist = null }) { Text(uiText(language, "Delete", "刪除")) } },
            dismissButton = { TextButton(onClick = { deletePlaylist = null }) { Text(uiText(language, "Cancel", "取消")) } },
        )
    }
    if (resetConfirmOpen) {
        AlertDialog(
            onDismissRequest = { resetConfirmOpen = false },
            icon = { Icon(Icons.Rounded.RestartAlt, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(uiText(language, "Reset every setting?", "重設所有設定？"), color = MaterialTheme.colorScheme.error) },
            text = {
                Text(
                    uiText(language,
                        "Reset clears listening history, the saved queue and your folder and background choices. Playlists and media files stay.",
                        "重設會清除聆聽記錄、已儲存的播放佇列，以及資料夾和背景選擇。播放清單和媒體檔案會保留。",
                    ),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            },
            confirmButton = {
                Button(
                    onClick = { onReset(); cacheCleared = false; resetConfirmOpen = false },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text(uiText(language, "Yes, reset settings", "確認重設設定")) }
            },
            dismissButton = { TextButton(onClick = { resetConfirmOpen = false }) { Text(uiText(language, "Keep settings", "保留設定")) } },
        )
    }
}

@Composable
private fun NameDialog(language: AppLanguage, playlist: LocalPlaylist?, name: String, onName: (String) -> Unit, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (playlist == null) uiText(language, "Create playlist", "建立播放清單") else uiText(language, "Rename playlist", "重新命名播放清單")) },
        text = { OutlinedTextField(name, onName, singleLine = true, label = { Text(uiText(language, "Playlist name", "播放清單名稱")) }) },
        confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = onConfirm) { Text(uiText(language, "Save", "儲存")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(uiText(language, "Cancel", "取消")) } },
    )
}

@Composable
internal fun PlaybackCycleSetting(
    language: AppLanguage,
    playback: PlaybackUiState,
    onPlaybackCycle: (Int, Boolean) -> Unit,
    onStackLoop: (Boolean) -> Unit = com.local.listentomusic.playback.StackPlayback::setLoop,
) {
    // An active Stack has a single loop, even while paused. Its transport ignores queue repeat.
    if (playback.stackCount > 0) {
        SwitchSetting(
            uiText(language, "Loop whole Stack", "循環整個疊播"),
            uiText(language, "Restart all tracks when the Stack ends.", "疊播結束時，所有音軌會從頭播放。"),
            playback.repeatMode == Player.REPEAT_MODE_ALL,
            onStackLoop,
        )
        return
    }
    val repeatModes = listOf(
        PlaybackCycleChoice(Player.REPEAT_MODE_ONE, false, uiText(language, "Loop 1", "單曲循環")),
        PlaybackCycleChoice(Player.REPEAT_MODE_ALL, false, uiText(language, "Loop all", "全部循環")),
        PlaybackCycleChoice(Player.REPEAT_MODE_ALL, true, uiText(language, "Random", "隨機")),
        PlaybackCycleChoice(Player.REPEAT_MODE_OFF, false, uiText(language, "Off", "關閉")),
    )
    ChoiceSetting(
        uiText(language, "Repeat", "循環"),
        uiText(language, "Choose how playback continues when a track ends.", "選擇曲目結束後如何繼續播放。"),
        repeatModes,
        repeatModes.first {
            it.random == playback.shuffleEnabled &&
                (it.random || it.repeatMode == playback.repeatMode)
        },
        { it.label },
        { onPlaybackCycle(it.repeatMode, it.random) },
    )
}

@Composable
internal fun SwitchSetting(title: String, description: String, checked: Boolean, onChecked: (Boolean) -> Unit, enabled: Boolean = true) {
    ListItem(
        modifier = Modifier.inspectElement("SETTING_SWITCH", title)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChecked),
        headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
        supportingContent = if (description.isBlank()) null else ({
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }),
        trailingContent = { Switch(checked, onCheckedChange = null, enabled = enabled) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
    GaDivider()
}

@Composable
private fun BackgroundFileSetting(
    title: String,
    selected: Boolean,
    chooseLabel: String,
    clearLabel: String,
    onChoose: () -> Unit,
    onClear: () -> Unit,
    language: AppLanguage,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = GaSpacing.lg, vertical = GaSpacing.sm)) {
        Text(title, fontWeight = FontWeight.SemiBold)
        Text(
            if (selected) uiText(language, "File selected — access is saved locally.", "已選擇檔案，存取權限只儲存在本機。")
            else uiText(language, "No file selected; the default background is used.", "尚未選擇檔案，將使用預設背景。"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.padding(top = GaSpacing.sm), horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm)) {
            OutlinedButton(onClick = onChoose) { Text(chooseLabel) }
            if (selected) TextButton(onClick = onClear) { Text(clearLabel) }
        }
    }
    GaDivider()
}

@Composable
internal fun DimSliderSetting(title: String, description: String, value: Float, onValue: (Float) -> Unit, language: AppLanguage = AppLanguage.ENGLISH) {
    var inputOpen by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().inspectElement("SETTING_SLIDER", title).padding(horizontal = GaSpacing.lg, vertical = GaSpacing.md)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(
                onClick = { inputText = "${(value * 100).roundToInt()}"; inputOpen = true },
                modifier = Modifier.padding(start = GaSpacing.md)
                    .sizeIn(minWidth = com.local.listentomusic.ui.theme.GaControl.touchTarget,
                        minHeight = com.local.listentomusic.ui.theme.GaControl.touchTarget)
                    .semantics { contentDescription = "$title: ${(value * 100).roundToInt()}%" },
            ) { Text(
                "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.secondary,
            ) }
        }
        Slider(
            value = value,
            onValueChange = onValue,
            valueRange = 0.25f..0.85f,
            modifier = Modifier.fillMaxWidth().padding(top = GaSpacing.xs),
        )
    }
    if (inputOpen) AlertDialog(
        onDismissRequest = { inputOpen = false },
        title = { Text("$title %") },
        text = { OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it.filter { c -> c.isDigit() }.take(3) },
            label = { Text("25–85%") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        ) },
        confirmButton = { TextButton(enabled = inputText.toIntOrNull() in 25..85, onClick = {
            val pct = inputText.toIntOrNull() ?: return@TextButton
            onValue(pct / 100f)
            inputOpen = false
        }) { Text(uiText(language, "Save", "儲存")) } },
        dismissButton = { TextButton(onClick = { inputOpen = false }) { Text(uiText(language, "Cancel", "取消")) } },
    )
    GaDivider()
}

@Composable
private fun ActionCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String, button: String, onClick: () -> Unit) {
    GaChromeSurface(
        modifier = Modifier.fillMaxWidth().inspectElement("SETTING_ACTION", title)
            .padding(horizontal = GaSpacing.lg, vertical = GaSpacing.sm),
        contentPadding = PaddingValues(GaSpacing.lg),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(GaSpacing.md)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.secondary)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick, Modifier.padding(top = GaSpacing.sm)) { Text(button) }
            }
        }
    }
}
