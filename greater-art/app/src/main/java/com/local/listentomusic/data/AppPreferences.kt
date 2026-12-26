package com.local.listentomusic.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.media3.common.Player
import com.local.listentomusic.model.SortMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "listen_to_music_preferences")
private val documentChanges = Mutex()

const val FAVOURITES_PLAYLIST_ID = "__greater_art_favourites__"

data class UserPreferences(
    val graphOptions: com.local.listentomusic.graph.GraphOptions = com.local.listentomusic.graph.GraphOptions(),
    val sortMode: SortMode = SortMode.DATE_DESC,
    val customOrder: List<String> = emptyList(),
    val lastPath: String? = null,
    val lastPositionMs: Long = 0L,
    val encodedQueue: String = "",
    val queueIndex: Int = -1,
    val recordingPositions: Map<String, Long> = emptyMap(),
    val playbackSpeed: Float = 1f,
    val repeatMode: Int = Player.REPEAT_MODE_ONE,
    val libraryRowSize: LibraryRowSize = LibraryRowSize.SMALL,
    val miniWindowSize: LibraryRowSize = LibraryRowSize.SMALL,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val colorTheme: ColorTheme = ColorTheme.VOID,
    val showThumbnails: Boolean = true,
    val showFileDetails: Boolean = false,
    val resumePlayback: Boolean = true,
    val autoPictureInPicture: Boolean = true,
    val floatingWindowMode: FloatingWindowMode = FloatingWindowMode.MINI_WINDOW,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val backgroundMode: AppBackgroundMode = AppBackgroundMode.CURRENT_VIDEO,
    val customBackgroundImageUri: String? = null,
    val customBackgroundVideoUri: String? = null,
    val backgroundDim: Float = 0.35f,
    val adaptiveIntensity: Float = .5f,
    val adaptiveReactToVideo: Boolean = true,
    val adaptiveMotion: AmbientMotion = AmbientMotion.SUBTLE,
        val backgroundScaleMode: BackgroundScaleMode = BackgroundScaleMode.CROP,
        val playlists: List<LocalPlaylist> = emptyList(),
    val savedStacks: List<SavedStack> = emptyList(),
    val activePlaylistId: String? = null,
    val seekOffsetMs: Long = 5_000L,
    val appFont: AppFont = AppFont.SYSTEM,
    val developerMode: Boolean = false,
    val editableQueue: Boolean = false,
    val silianRail: Boolean = false,
    val showSleepControl: Boolean = false,
    val showAbRepeat: Boolean = false,
    val extendedSearch: Boolean = false,
    val localOverrides: Map<String, com.local.listentomusic.model.LocalOverride> = emptyMap(),
    val replayGainEnabled: Boolean = false,
    val bluetoothOnlyListening: Boolean = false,
    val blackDiscMode: Boolean = false,
    val playHistoryEnabled: Boolean = false,
    val favouritePaths: List<String> = emptyList(),
    val excludedFolders: List<String> = emptyList(),
    val scopedMediaTreeUri: String? = null,
    val hasPendingDocumentRelease: Boolean = false,
    val jokeAdsEnabled: Boolean = false,
    val folderGrantRevision: Long = 0L,
)

enum class LibraryRowSize(val label: String) { SMALL("Small"), MEDIUM("Medium"), LARGE("Large") }
enum class ThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }
enum class ColorTheme(val label: String) {
    FOREST("Luna"),
    SLATE("Orbit"),
    AMBER("Sol"),
    INDIGO("Astra"),
    ROSE("Nova"),
    MONOCHROME("Space Black"),
    VOID("Black OLED"),
    HIGH_CONTRAST("High Contrast"),
    VIDEO("Follow video colors"),
}
enum class FloatingWindowMode { COMPACT, FOLLOW_VIDEO, MINI_WINDOW, NONE }

/** COMPACT survives in stored backups; the user-facing cycle always has three modes. */
fun FloatingWindowMode.nextFloatingMode(): FloatingWindowMode = when (this) {
    FloatingWindowMode.MINI_WINDOW -> FloatingWindowMode.FOLLOW_VIDEO
    FloatingWindowMode.FOLLOW_VIDEO, FloatingWindowMode.COMPACT -> FloatingWindowMode.NONE
    FloatingWindowMode.NONE -> FloatingWindowMode.MINI_WINDOW
}

fun FloatingWindowMode.usesAndroidPip(): Boolean =
    this == FloatingWindowMode.FOLLOW_VIDEO || this == FloatingWindowMode.COMPACT

enum class AppLanguage(val label: String) {
    ENGLISH("English"), TRADITIONAL_CHINESE("繁體中文"), JAPANESE("日本語"),
    GERMAN("Deutsch"), FRENCH("Français"), CANTONESE("廣東話"),
}
enum class AppBackgroundMode { DEFAULT, CUSTOM_IMAGE, CUSTOM_VIDEO, CURRENT_VIDEO, AMBIENT, ADAPTIVE_DYNAMIC }
enum class BackgroundScaleMode(val label: String) {
    CROP("Cut to screen size"),
    FIT("Fit"),
}

/** Old STRETCH values and unknown imports safely migrate to aspect-preserving Crop. */
internal fun backgroundScaleModeFromStorage(value: String?): BackgroundScaleMode =
    BackgroundScaleMode.entries.firstOrNull { it.name == value } ?: BackgroundScaleMode.CROP
enum class AppFont(val label: String) {
    SYSTEM("System"), SANS_SERIF("Sans serif"), SERIF("Serif"), MONOSPACE("Monospace"),
    CURSIVE("Cursive"), INTER("Inter"), NUNITO("Nunito"), OSWALD("Oswald"),
    SILIAN_RAIL("Silian Rail"), PLAYFAIR_DISPLAY("Playfair Display"), ROBOTO_SLAB("Roboto Slab"), SOURCE_CODE_PRO("Source Code Pro")
}

data class LocalPlaylist(
    val id: String,
    val name: String,
    val paths: List<String>,
    val rule: com.local.listentomusic.model.PlaylistRule? = null,
    /** Optional persistent keyword created from Stack. Explicit paths remain pinned. */
    val stackKeyword: String = "",
)

data class PlayHistoryEntry(val path: String, val playedAtEpochMs: Long)

class AppPreferences(private val context: Context) {
    private object Keys {
        val graphOptions = stringPreferencesKey("graph_options_v1")
        val sortMode = stringPreferencesKey("sort_mode")
        val customOrder = stringPreferencesKey("custom_order")
        val lastPath = stringPreferencesKey("last_path")
        val queueIds = stringPreferencesKey("folder_queue_v1")
        val queueIndex = longPreferencesKey("folder_queue_index_v1")
        val lastPosition = longPreferencesKey("last_position_ms")
        val recordingPositions = stringPreferencesKey("video_resume_v1")
        val speed = floatPreferencesKey("playback_speed")
        val repeatMode = longPreferencesKey("repeat_mode")
        val libraryRowSize = stringPreferencesKey("library_row_size")
        val miniWindowSize = stringPreferencesKey("mini_window_size")
        val themeMode = stringPreferencesKey("theme_mode")
        val colorTheme = stringPreferencesKey("color_theme")
        val showThumbnails = booleanPreferencesKey("show_thumbnails")
        val showFileDetails = booleanPreferencesKey("show_file_details")
        val preloadThumbnails = booleanPreferencesKey("preload_thumbnails")
        val resumePlayback = booleanPreferencesKey("resume_playback")
        val autoPictureInPicture = booleanPreferencesKey("auto_picture_in_picture")
        val floatingWindowMode = stringPreferencesKey("floating_window_mode")
        // Distinguishes a deliberate Compact choice from the pre-1.6.1 Compact default.
        val floatingWindowDefaultV2 = booleanPreferencesKey("floating_window_default_v2")
        val appLanguage = stringPreferencesKey("app_language")
        val backgroundMode = stringPreferencesKey("background_mode")
        val customBackgroundImageUri = stringPreferencesKey("custom_background_image_uri")
        val customBackgroundVideoUri = stringPreferencesKey("custom_background_video_uri")
        val pendingReadReleases = stringSetPreferencesKey("pending_document_read_releases")
        val backgroundDim = floatPreferencesKey("background_dim")
        val adaptiveIntensity = floatPreferencesKey("adaptive_ambient_intensity")
        val adaptiveReact = booleanPreferencesKey("adaptive_ambient_react")
        val adaptiveMotion = stringPreferencesKey("adaptive_ambient_motion")
                val backgroundScaleMode = stringPreferencesKey("background_scale_mode")
                val playlists = stringPreferencesKey("playlists")
        val savedStacks = stringPreferencesKey("saved_stacks_v1")
        val activePlaylistId = stringPreferencesKey("active_playlist_id")
        val seekOffsetMs = longPreferencesKey("seek_offset_ms")
        val appFont = stringPreferencesKey("app_font")
        val developerMode = booleanPreferencesKey("developer_mode")
        val editableQueue = booleanPreferencesKey("editable_queue")
        val silianRail = booleanPreferencesKey("silian_rail")
        val showSleepControl = booleanPreferencesKey("show_sleep_control")
        val showAbRepeat = booleanPreferencesKey("show_ab_repeat")
        val extendedSearch = booleanPreferencesKey("extended_search")
        val localOverrides = stringPreferencesKey("local_overrides")
        val replayGainEnabled = booleanPreferencesKey("replay_gain_enabled")
        val bluetoothOnlyListening = booleanPreferencesKey("bluetooth_only_listening")
        val blackDiscMode = booleanPreferencesKey("black_disc_mode")
        val playHistoryEnabled = booleanPreferencesKey("play_history_enabled")
        val playHistory = stringPreferencesKey("play_history_v1")
        val favouritePaths = stringPreferencesKey("favourite_paths_v1")
        val excludedFolders = stringPreferencesKey("excluded_folders")
        val scopedMediaTreeUri = stringPreferencesKey("scoped_media_tree_uri_v1")
        val folderGrantRevision = longPreferencesKey("folder_grant_revision_v1")
        val jokeAdsEnabled = booleanPreferencesKey("joke_ads_enabled")
    }

    val values: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val savedFont = enumValueOrDefault(prefs[Keys.appFont], AppFont.SYSTEM)
        // v1.7.5 briefly stored Silian Rail in a second Boolean. Migrate that
        // state into the font picker so typography and identity cannot disagree.
        val effectiveFont = if (prefs[Keys.silianRail] == true) AppFont.SILIAN_RAIL else savedFont
        UserPreferences(
            graphOptions = com.local.listentomusic.graph.GraphOptions.decode(prefs[Keys.graphOptions]),
            sortMode = runCatching {
                SortMode.valueOf(prefs[Keys.sortMode] ?: SortMode.NAME_ASC.name)
            }.getOrDefault(SortMode.NAME_ASC),
            customOrder = decodeOrder(prefs[Keys.customOrder].orEmpty()),
            lastPath = prefs[Keys.lastPath],
            encodedQueue = prefs[Keys.queueIds].orEmpty(),
            queueIndex = prefs[Keys.queueIndex]?.toInt() ?: -1,
            lastPositionMs = prefs[Keys.lastPosition] ?: 0L,
            recordingPositions = com.local.listentomusic.model.RecordingResume.read(prefs[Keys.recordingPositions].orEmpty()),
            playbackSpeed = prefs[Keys.speed] ?: 1f,
            repeatMode = (prefs[Keys.repeatMode] ?: Player.REPEAT_MODE_ONE.toLong()).toInt(),
            miniWindowSize = enumValueOrDefault(prefs[Keys.miniWindowSize], LibraryRowSize.SMALL),
            libraryRowSize = enumValueOrDefault(
                prefs[Keys.libraryRowSize],
                LibraryRowSize.SMALL,
            ),
            themeMode = enumValueOrDefault(prefs[Keys.themeMode], ThemeMode.DARK),
            colorTheme = enumValueOrDefault(prefs[Keys.colorTheme], ColorTheme.VOID),
            showThumbnails = prefs[Keys.showThumbnails] ?: true,
            showFileDetails = prefs[Keys.showFileDetails] ?: false,
            resumePlayback = prefs[Keys.resumePlayback] ?: true,
            autoPictureInPicture = prefs[Keys.autoPictureInPicture] ?: true,
            floatingWindowMode = floatingWindowMode(prefs),
            appLanguage = enumValueOrDefault(prefs[Keys.appLanguage], AppLanguage.ENGLISH),
            backgroundMode = enumValueOrDefault(
                prefs[Keys.backgroundMode],
                AppBackgroundMode.CURRENT_VIDEO,
            ),
            customBackgroundImageUri = prefs[Keys.customBackgroundImageUri],
            customBackgroundVideoUri = prefs[Keys.customBackgroundVideoUri],
            hasPendingDocumentRelease = !prefs[Keys.pendingReadReleases].isNullOrEmpty(),
            backgroundDim = (prefs[Keys.backgroundDim] ?: 0.35f).coerceIn(0.25f, 0.85f),
            adaptiveIntensity = ambientIntensityFromStorage(prefs[Keys.adaptiveIntensity]),
            adaptiveReactToVideo = prefs[Keys.adaptiveReact] ?: true,
            adaptiveMotion = ambientMotionFromStorage(prefs[Keys.adaptiveMotion]),
                        backgroundScaleMode = backgroundScaleModeFromStorage(prefs[Keys.backgroundScaleMode]),
                        playlists = decodePlaylists(prefs[Keys.playlists].orEmpty()),
            savedStacks = SavedStackCodec.decode(prefs[Keys.savedStacks].orEmpty()),
            activePlaylistId = prefs[Keys.activePlaylistId],
            seekOffsetMs = prefs[Keys.seekOffsetMs] ?: 5_000L,
            appFont = effectiveFont,
            developerMode = prefs[Keys.developerMode] ?: false,
            editableQueue = prefs[Keys.editableQueue] ?: false,
            silianRail = effectiveFont == AppFont.SILIAN_RAIL,
            showSleepControl = prefs[Keys.showSleepControl] ?: false,
            showAbRepeat = prefs[Keys.showAbRepeat] ?: false,
            extendedSearch = prefs[Keys.extendedSearch] ?: false,
            localOverrides = decodeOverrides(prefs[Keys.localOverrides].orEmpty()),
            replayGainEnabled = prefs[Keys.replayGainEnabled] ?: false,
            bluetoothOnlyListening = prefs[Keys.bluetoothOnlyListening] ?: false,
            blackDiscMode = prefs[Keys.blackDiscMode] ?: false,
            playHistoryEnabled = prefs[Keys.playHistoryEnabled] ?: false,
            favouritePaths = decodeOrder(prefs[Keys.favouritePaths].orEmpty()),
            excludedFolders = decodeOrder(prefs[Keys.excludedFolders].orEmpty()),
            scopedMediaTreeUri = prefs[Keys.scopedMediaTreeUri],
            folderGrantRevision = prefs[Keys.folderGrantRevision] ?: 0L,
            jokeAdsEnabled = prefs[Keys.jokeAdsEnabled] ?: false,
        )
    }

    suspend fun current(): UserPreferences = values.first()
    val playHistory: Flow<List<PlayHistoryEntry>> = context.dataStore.data.map { prefs ->
        decodePlayHistory(prefs[Keys.playHistory].orEmpty())
    }
    suspend fun setGraphOptions(value: com.local.listentomusic.graph.GraphOptions) = edit { it[Keys.graphOptions] = value.encode() }

    // Explicit portable preference allowlist: no last-played data, private background
    // document grants, diagnostics or joke toggle cross a backup boundary.
    private val backupStrings = listOf(Keys.graphOptions, Keys.sortMode, Keys.customOrder, Keys.libraryRowSize, Keys.miniWindowSize,
        Keys.themeMode, Keys.colorTheme, Keys.floatingWindowMode, Keys.appLanguage, Keys.appFont,
        Keys.playlists, Keys.savedStacks, Keys.activePlaylistId, Keys.excludedFolders, Keys.favouritePaths)
    private val backupBooleans = listOf(Keys.showThumbnails, Keys.showFileDetails,
        Keys.resumePlayback, Keys.autoPictureInPicture,
        Keys.editableQueue, Keys.showSleepControl, Keys.showAbRepeat, Keys.extendedSearch,
        Keys.replayGainEnabled, Keys.blackDiscMode)

    suspend fun exportBackup(): String {
        val prefs = context.dataStore.data.first()
        val json = org.json.JSONObject().put("format", "GreaterArtSettings").put("version", 1)
        backupStrings.forEach { key -> prefs[key]?.let { json.put(key.name, it) } }
        backupBooleans.forEach { key -> prefs[key]?.let { json.put(key.name, it) } }
        json.put(Keys.speed.name, prefs[Keys.speed] ?: 1f)
        json.put(Keys.repeatMode.name, prefs[Keys.repeatMode] ?: 1L)
        json.put(Keys.seekOffsetMs.name, prefs[Keys.seekOffsetMs] ?: 5_000L)
        return json.toString(2)
    }

    suspend fun restoreBackup(text: String) {
        require(text.length <= 5_000_000) { "Backup is too large" }
        val json = org.json.JSONObject(text)
        require(json.optString("format") == "GreaterArtSettings" && json.optInt("version") == 1) { "Not a supported Greater Art backup" }
        val speed = json.optDouble(Keys.speed.name, 1.0)
        require(speed.isFinite() && speed in 0.25..3.0)
        // Validate collections before editing DataStore. The normal readers
        // tolerate old or damaged rows; restore must not replace good data with them.
        val strings = backupStrings.associateWith { key ->
            if (!json.has(key.name)) null else {
                val value = json.opt(key.name) as? String ?: error("Invalid backup value")
                require(value.length <= 4_000_000)
                val rows = value.lineSequence().count { it.isNotBlank() }
                when (key) {
                    Keys.playlists -> {
                        val decoded = decodePlaylists(value, strict = true)
                        require(decoded.size == rows && decoded.distinctBy { it.id }.size == rows)
                    }
                    Keys.savedStacks -> require(SavedStackCodec.decode(value).size == rows)
                    Keys.customOrder, Keys.excludedFolders, Keys.favouritePaths ->
                        require(StoredPathListCodec.decode(value).size == rows)
                }
                value
            }
        }
        val booleans = backupBooleans.associateWith { key ->
            if (!json.has(key.name)) null else json.opt(key.name) as? Boolean ?: error("Invalid backup switch")
        }
        context.dataStore.edit { prefs ->
            strings.forEach { (key, value) ->
                if (value == null) prefs.remove(key) else prefs[key] = value
            }
            booleans.forEach { (key, value) ->
                if (value == null) prefs.remove(key) else prefs[key] = value
            }
            prefs[Keys.speed] = speed.toFloat()
            if (prefs[Keys.resumePlayback] == false) {
                prefs.remove(Keys.recordingPositions)
                prefs.remove(Keys.queueIds)
                prefs.remove(Keys.queueIndex)
            }
            prefs[Keys.repeatMode] = json.optLong(Keys.repeatMode.name, 1).coerceIn(0, 2)
            prefs[Keys.seekOffsetMs] = json.optLong(Keys.seekOffsetMs.name, 5_000).coerceIn(1_000, 60_000)
            prefs[Keys.floatingWindowDefaultV2] = true
            // Bulk thumbnail preload was retired; discard legacy backup/device state.
            prefs.remove(Keys.preloadThumbnails)
            prefs.remove(Keys.silianRail)
        }
    }

    suspend fun setSortMode(mode: SortMode) {
        context.dataStore.edit { it[Keys.sortMode] = mode.name }
    }

    suspend fun setCustomOrder(paths: List<String>) {
        context.dataStore.edit {
            it[Keys.customOrder] = StoredPathListCodec.encode(paths)
            it[Keys.sortMode] = SortMode.CUSTOM.name
        }
    }

    /** Use the current snapshot: a playlist edit or a grant change can race a long scan. */
    internal suspend fun relinkFolder(
        tree: String,
        exclusions: Set<String>,
        files: List<com.local.listentomusic.model.MediaFile>,
    ) {
        if (files.isEmpty()) return
        val volumes = storageVolumeRoots(context)
        edit { prefs ->
            if (prefs[Keys.scopedMediaTreeUri] != tree ||
                decodeOrder(prefs[Keys.excludedFolders].orEmpty()).toSet() != exclusions) return@edit
            val lists = prefs[Keys.playlists].orEmpty()
            val stacks = prefs[Keys.savedStacks].orEmpty()
            val favourites = prefs[Keys.favouritePaths].orEmpty()
            val order = prefs[Keys.customOrder].orEmpty()
            // Tolerant readers can omit damaged rows. Never write a reduced snapshot over the original.
            val playlists = try { decodePlaylists(lists, strict = true) }
                catch (_: IllegalArgumentException) { return@edit }
            val overrides = prefs[Keys.localOverrides]?.takeIf { it.isNotBlank() }?.let {
                try { org.json.JSONObject(it) } catch (_: org.json.JSONException) { null }
            }
            val queue = prefs[Keys.queueIds].orEmpty()
            val history = prefs[Keys.playHistory].orEmpty()
            val old = FolderReferences(playlists, SavedStackCodec.decode(stacks),
                decodeOrder(favourites), decodeOrder(order), prefs[Keys.lastPath],
                overrides?.keys()?.asSequence()?.toList().orEmpty(), StoredPathListCodec.decode(queue),
                decodePlayHistory(history))
            fun String.rows() = lineSequence().count { it.isNotBlank() }
            if (old.stacks.size != stacks.rows() || old.favourites.size != favourites.rows() ||
                old.order.size != order.rows()) return@edit
            val updated = old.relink(files, volumes)
            val movedStacks = if (updated.stacks == old.stacks) stacks else
                SavedStackCodec.relink(stacks, old.stacks, updated.stacks) ?: return@edit
            if (updated.history != old.history && old.history.size == history.rows()) {
                prefs[Keys.playHistory] = encodePlayHistory(updated.history)
            }
            prefs[Keys.recordingPositions]?.let { marks ->
                val moved = old.relinkBookmarks(updated, marks)
                if (moved != marks) prefs[Keys.recordingPositions] = moved
            }
            if (updated.playlists != old.playlists) prefs[Keys.playlists] = encodePlaylists(updated.playlists)
            if (movedStacks != stacks) prefs[Keys.savedStacks] = movedStacks
            if (updated.favourites != old.favourites) prefs[Keys.favouritePaths] = StoredPathListCodec.encode(updated.favourites)
            if (updated.order != old.order) prefs[Keys.customOrder] = StoredPathListCodec.encode(updated.order)
            if (updated.lastPath != null && updated.lastPath != old.lastPath) prefs[Keys.lastPath] = updated.lastPath
            if (overrides != null && updated.overridePaths != old.overridePaths) {
                // Move the entire original object, including unknown fields and cover grants.
                old.overridePaths.zip(updated.overridePaths).forEach { (from, to) ->
                    if (from != to) overrides.put(to, overrides.remove(from))
                }
                prefs[Keys.localOverrides] = overrides.toString()
            }
            if (updated.queue != old.queue && old.queue.size == queue.rows()) {
                prefs[Keys.queueIds] = StoredPathListCodec.encodeQueue(updated.queue)
            }
        }
    }

    suspend fun savePlayback(path: String?, positionMs: Long, speed: Float, repeatMode: Int,
        keepResume: Boolean = false, queue: List<String>? = null, index: Int = -1) {
        context.dataStore.edit { prefs ->
            if (path != null || !keepResume) {
                if (path == null) prefs.remove(Keys.lastPath) else prefs[Keys.lastPath] = path
                prefs[Keys.lastPosition] = positionMs.coerceAtLeast(0L)
                if (queue != null) {
                    if (path != null && prefs[Keys.resumePlayback] != false && queue.getOrNull(index) == path) {
                        prefs[Keys.queueIds] = StoredPathListCodec.encodeQueue(queue)
                        prefs[Keys.queueIndex] = index.toLong()
                    } else {
                        prefs.remove(Keys.queueIds)
                        prefs.remove(Keys.queueIndex)
                    }
                }
            }
            prefs[Keys.speed] = speed
            prefs[Keys.repeatMode] = repeatMode.toLong()
        }
    }

    suspend fun setMiniWindowSize(value: LibraryRowSize) = edit { it[Keys.miniWindowSize] = value.name }
    suspend fun setLibraryRowSize(value: LibraryRowSize) = edit { it[Keys.libraryRowSize] = value.name }
    suspend fun setThemeMode(value: ThemeMode) = edit { it[Keys.themeMode] = value.name }
    suspend fun setColorTheme(value: ColorTheme) = edit { it[Keys.colorTheme] = value.name }
    suspend fun setShowThumbnails(value: Boolean) = edit { it[Keys.showThumbnails] = value }
    suspend fun setShowFileDetails(value: Boolean) = edit { it[Keys.showFileDetails] = value }
    suspend fun setResumePlayback(value: Boolean) = edit {
        it[Keys.resumePlayback] = value
        if (!value) {
            it.remove(Keys.recordingPositions)
            it.remove(Keys.queueIds)
            it.remove(Keys.queueIndex)
        }
    }
    suspend fun rememberRecordingPosition(path: String, positionMs: Long) = edit { prefs ->
        if (prefs[Keys.resumePlayback] != false) {
            val key = com.local.listentomusic.model.RecordingResume.key(path)
            prefs[Keys.recordingPositions] = com.local.listentomusic.model.RecordingResume.update(
                prefs[Keys.recordingPositions].orEmpty(), key, positionMs)
        }
    }
    suspend fun setAutoPictureInPicture(value: Boolean) = edit { it[Keys.autoPictureInPicture] = value }
    suspend fun setFloatingWindowMode(value: FloatingWindowMode) = edit {
        it[Keys.floatingWindowMode] = value.name
        it[Keys.floatingWindowDefaultV2] = true
    }
    suspend fun cycleFloatingWindowMode() = edit {
        // Read and advance in the same transaction. Two taps before the UI's
        // next preference emission must not both write the same stale value.
        it[Keys.floatingWindowMode] = floatingWindowMode(it).nextFloatingMode().name
        it[Keys.floatingWindowDefaultV2] = true
    }
    private fun floatingWindowMode(prefs: androidx.datastore.preferences.core.Preferences): FloatingWindowMode {
        val savedMode = enumValueOrDefault(prefs[Keys.floatingWindowMode], FloatingWindowMode.MINI_WINDOW)
        // Preserve the original one-time migration of the legacy Compact default.
        return if (prefs[Keys.floatingWindowDefaultV2] != true && savedMode == FloatingWindowMode.COMPACT)
            FloatingWindowMode.MINI_WINDOW else savedMode
    }
    suspend fun setAppLanguage(value: AppLanguage) = edit { it[Keys.appLanguage] = value.name }
    suspend fun setBackgroundMode(value: AppBackgroundMode) =
        edit { it[Keys.backgroundMode] = value.name }
    suspend fun setAdaptiveIntensity(value: Float) = edit {
        it[Keys.adaptiveIntensity] = ambientIntensityFromStorage(value)
    }
    suspend fun setAdaptiveReactToVideo(value: Boolean) = edit { it[Keys.adaptiveReact] = value }
    suspend fun setAdaptiveMotion(value: AmbientMotion) = edit { it[Keys.adaptiveMotion] = value.name }
    internal suspend fun selectWallpaper(video: Boolean, value: String?): DocumentChange {
        val key = if (video) Keys.customBackgroundVideoUri else Keys.customBackgroundImageUri
        if (value == null) return if (revokeDocumentRole(key)) DocumentChange.SAVED else DocumentChange.NOT_SAVED
        return selectDocument(value, { it[key] }) { prefs ->
            prefs[key] = value
            prefs[Keys.backgroundMode] = (if (video) AppBackgroundMode.CUSTOM_VIDEO else AppBackgroundMode.CUSTOM_IMAGE).name
        }
    }
    suspend fun setBackgroundDim(value: Float) =
            edit { it[Keys.backgroundDim] = value.coerceIn(0.25f, 0.85f) }
        suspend fun setBackgroundScaleMode(value: BackgroundScaleMode) =
            edit { it[Keys.backgroundScaleMode] = value.name }
        suspend fun setSeekOffsetMs(value: Long) = edit { it[Keys.seekOffsetMs] = value }
    suspend fun setAppFont(value: AppFont) = edit {
        it[Keys.appFont] = value.name
        // One source of truth: this old key is migration-only.
        it.remove(Keys.silianRail)
    }
    suspend fun setDeveloperMode(value: Boolean) = edit { it[Keys.developerMode] = value }
    suspend fun setEditableQueue(value: Boolean) = edit { it[Keys.editableQueue] = value }
    suspend fun setShowSleepControl(value: Boolean) = edit { it[Keys.showSleepControl] = value }
    suspend fun setShowAbRepeat(value: Boolean) = edit { it[Keys.showAbRepeat] = value }
    suspend fun setExtendedSearch(value: Boolean) = edit { it[Keys.extendedSearch] = value }
    internal suspend fun saveLocalOverride(path: String, value: com.local.listentomusic.model.LocalOverride, picked: Boolean): DocumentChange =
        selectDocument(value.coverUri.takeIf(String::isNotBlank), { overridesForGrants(it)[path]?.coverUri }, keepUnchanged = !picked) { prefs ->
            val entries = overridesForGrants(prefs).toMutableMap()
            if (value.title.isBlank() && value.coverUri.isBlank()) entries.remove(path) else entries[path] = value
            val json = org.json.JSONObject()
            entries.forEach { (key, item) -> json.put(key, org.json.JSONObject().put("title", item.title).put("cover", item.coverUri)) }
            prefs[Keys.localOverrides] = json.toString()
        }

    suspend fun createRulePlaylist(name: String, rule: com.local.listentomusic.model.PlaylistRule): String {
        val id = UUID.randomUUID().toString()
        updatePlaylists { it + LocalPlaylist(id, name.trim(), emptyList(), rule) }
        return id
    }

    suspend fun restorePlaylist(playlist: LocalPlaylist) = updatePlaylists { current ->
        if (current.any { it.id == playlist.id }) current else current + playlist
    }
    suspend fun restorePlaylistItem(id: String, path: String, index: Int) = updatePlaylists { current ->
        current.map { playlist ->
            if (playlist.id != id || path in playlist.paths || playlist.rule != null) playlist else
                playlist.copy(paths = playlist.paths.toMutableList().apply { add(index.coerceIn(0, size), path) })
        }
    }
    suspend fun setReplayGainEnabled(value: Boolean) = edit { it[Keys.replayGainEnabled] = value }
    suspend fun setBluetoothOnlyListening(value: Boolean) = edit { it[Keys.bluetoothOnlyListening] = value }
    suspend fun setBlackDiscMode(value: Boolean) = edit { it[Keys.blackDiscMode] = value }
    suspend fun setPlayHistoryEnabled(value: Boolean) = edit { it[Keys.playHistoryEnabled] = value }
    suspend fun toggleFavourite(path: String) = edit { prefs ->
        val values = decodeOrder(prefs[Keys.favouritePaths].orEmpty()).toMutableList()
        if (!values.remove(path)) values.add(path)
        prefs[Keys.favouritePaths] = StoredPathListCodec.encode(values)
    }

    suspend fun recordPlayed(path: String, atEpochMs: Long = System.currentTimeMillis()) {
        if (path.isBlank()) return
        context.dataStore.edit { prefs ->
            if (prefs[Keys.playHistoryEnabled] != true) return@edit
            val existing = decodePlayHistory(prefs[Keys.playHistory].orEmpty())
            val newest = existing.firstOrNull()
            if (newest?.path == path && atEpochMs - newest.playedAtEpochMs < 30_000L) return@edit
            prefs[Keys.playHistory] = encodePlayHistory(
                (listOf(PlayHistoryEntry(path, atEpochMs)) + existing).take(500),
            )
        }
    }

    suspend fun clearPlayHistory() = edit { it.remove(Keys.playHistory) }
    suspend fun setExcludedFolders(value: List<String>) = edit { prefs ->
        prefs[Keys.excludedFolders] = StoredPathListCodec.encode(value.distinct().sorted())
    }
    suspend fun setFolderExcluded(folder: String, excluded: Boolean) = edit { prefs ->
        val current = decodeOrder(prefs[Keys.excludedFolders].orEmpty()).toMutableSet()
        if (excluded) current.add(folder) else current.remove(folder)
        prefs[Keys.excludedFolders] = StoredPathListCodec.encode(current.sorted())
    }
    // OS tree grants are device-specific and never included in portable settings backups.
    internal suspend fun selectScopedMediaTree(value: String) =
        selectDocument(value, { it[Keys.scopedMediaTreeUri] }) { prefs ->
            // The picker can restore access without changing the URI. Publish only after retaining read access.
            prefs[Keys.scopedMediaTreeUri] = value
            prefs[Keys.folderGrantRevision] = (prefs[Keys.folderGrantRevision] ?: 0L) + 1L
        }

    // Set preference only, e.g. test an already-revoked selection without taking a real grant.
    suspend fun setScopedMediaTreeUri(value: String?) = edit { prefs ->
        if (value == null) prefs.remove(Keys.scopedMediaTreeUri)
        else {
            require(value.startsWith("content://"))
            prefs[Keys.scopedMediaTreeUri] = value
        }
    }
    suspend fun setJokeAdsEnabled(value: Boolean) = edit { it[Keys.jokeAdsEnabled] = value }
    suspend fun setActivePlaylist(id: String?) = edit { prefs ->
        if (id == null) prefs.remove(Keys.activePlaylistId) else prefs[Keys.activePlaylistId] = id
    }

    suspend fun createPlaylist(name: String): String {
        val id = UUID.randomUUID().toString()
        updatePlaylists { current -> current + LocalPlaylist(id, name.trim(), emptyList()) }
        return id
    }

    suspend fun createPlaylistWithPaths(
        name: String,
        paths: List<String>,
        stackKeyword: String = "",
    ): String {
        val id = UUID.randomUUID().toString()
        updatePlaylists {
            current -> current + LocalPlaylist(
                id = id,
                name = name.trim(),
                paths = paths.distinct(),
                stackKeyword = stackKeyword.trim().take(80),
            )
        }
        return id
    }

    suspend fun renamePlaylist(id: String, name: String) = updatePlaylists { playlists ->
        playlists.map { if (it.id == id) it.copy(name = name.trim()) else it }
    }

    suspend fun saveStack(stack: SavedStack) {
        val record = SavedStackCodec.encode(listOf(stack))
        require(SavedStackCodec.decode(record).singleOrNull() == stack) { "Invalid Stack timing or tracks" }
        edit { prefs ->
            val others = SavedStackCodec.without(prefs[Keys.savedStacks].orEmpty(), stack.id)
            prefs[Keys.savedStacks] = if (others.isEmpty()) record else "$others\n$record"
        }
    }

    suspend fun replaceStackFile(id: String, oldPath: String, newPath: String): Boolean {
        var changed = false
        edit { prefs ->
            val raw = prefs[Keys.savedStacks].orEmpty()
            val stacks = SavedStackCodec.decode(raw)
            val index = stacks.indexOfFirst { it.id == id }
            val replacement = stacks.getOrNull(index)?.replaceTrackFile(oldPath, newPath) ?: return@edit
            val updated = stacks.toMutableList().apply { set(index, replacement) }
            prefs[Keys.savedStacks] = SavedStackCodec.relink(raw, stacks, updated) ?: return@edit
            changed = true
        }
        return changed
    }

    suspend fun deleteStack(id: String) {
        removeStackForUndo(id)
    }

    internal suspend fun removeStackForUndo(id: String): SavedStackCodec.Removed? {
        var removed: SavedStackCodec.Removed? = null
        edit { prefs ->
            val (remaining, row) = SavedStackCodec.removeForUndo(prefs[Keys.savedStacks].orEmpty(), id) ?: return@edit
            prefs[Keys.savedStacks] = remaining
            removed = row
        }
        return removed
    }

    internal suspend fun restoreStack(removed: SavedStackCodec.Removed) = edit { prefs ->
        prefs[Keys.savedStacks] = removed.restoreInto(prefs[Keys.savedStacks].orEmpty())
    }

    suspend fun deletePlaylist(id: String) {
        context.dataStore.edit { prefs ->
            val updated = decodePlaylists(prefs[Keys.playlists].orEmpty()).filterNot { it.id == id }
            prefs[Keys.playlists] = encodePlaylists(updated)
            if (prefs[Keys.activePlaylistId] == id) prefs.remove(Keys.activePlaylistId)
        }
    }

    suspend fun addToPlaylist(id: String, path: String) = updatePlaylists { playlists ->
        playlists.map { playlist ->
            if (playlist.id != id || path in playlist.paths) playlist
            else playlist.copy(paths = playlist.paths + path)
        }
    }

    suspend fun addAllToPlaylist(id: String, paths: List<String>) = updatePlaylists { playlists ->
        playlists.map { playlist ->
            if (playlist.id != id || paths.isEmpty()) playlist
            else playlist.copy(paths = (playlist.paths + paths).distinct())
        }
    }

    suspend fun removeFromPlaylist(id: String, path: String) = updatePlaylists { playlists ->
        playlists.map { playlist ->
            if (playlist.id == id) playlist.copy(paths = playlist.paths.filterNot { it == path }) else playlist
        }
    }

    suspend fun movePlaylistItem(id: String, fromPath: String, toPath: String) = updatePlaylists { playlists ->
        playlists.map { playlist ->
            val fromIndex = playlist.paths.indexOf(fromPath)
            val toIndex = playlist.paths.indexOf(toPath)
            if (playlist.id != id || fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) {
                playlist
            } else {
                playlist.copy(paths = playlist.paths.toMutableList().apply {
                    add(toIndex, removeAt(fromIndex))
                })
            }
        }
    }

    private val documentRoles = setOf(Keys.scopedMediaTreeUri, Keys.customBackgroundImageUri, Keys.customBackgroundVideoUri)

    private fun overridesForGrants(prefs: Preferences) = prefs[Keys.localOverrides]?.takeIf(String::isNotEmpty)
        ?.let(::readOverrides).orEmpty()

    private fun hasRead(value: String) = context.contentResolver.persistedUriPermissions.any {
        it.uri.toString() == value && it.isReadPermission
    }

    private fun releaseRead(value: String) = com.local.listentomusic.ui.releaseDocumentReadGrant(
        { context.contentResolver.releasePersistableUriPermission(Uri.parse(value), Intent.FLAG_GRANT_READ_URI_PERMISSION) },
        { hasRead(value) },
    )

    private suspend fun selectDocument(value: String?, previous: (Preferences) -> String?, keepUnchanged: Boolean = false,
                                       save: (MutablePreferences) -> Unit): DocumentChange = documentChanges.withLock {
        val before = context.dataStore.data.first()
        val unchanged = keepUnchanged && previous(before) == value
        if (!unchanged && value != null && !value.startsWith("content://")) return@withLock DocumentChange.NOT_SAVED
        replaceOwnedDocument(value.takeUnless { unchanged }, ::hasRead, { candidate ->
            edit { it[Keys.pendingReadReleases] = it[Keys.pendingReadReleases].orEmpty() + candidate }
        }, { candidate ->
            com.local.listentomusic.ui.retainDocumentReadGrant(
                { context.contentResolver.takePersistableUriPermission(Uri.parse(candidate), Intent.FLAG_GRANT_READ_URI_PERMISSION) },
                { hasRead(candidate) },
            )
        }, {
            edit { prefs ->
                val old = previous(prefs)
                save(prefs)
                if (old != null && old != value && old.startsWith("content://"))
                    prefs[Keys.pendingReadReleases] = prefs[Keys.pendingReadReleases].orEmpty() + old
            }
        }, ::reconcileReadReleases)
    }

    private suspend fun reconcileReadReleases(): Boolean {
        var complete = true
        edit { prefs ->
            val pending = prefs[Keys.pendingReadReleases].orEmpty()
            if (pending.isEmpty()) return@edit
            val covers = try { overridesForGrants(prefs) } catch (_: org.json.JSONException) {
                complete = false
                return@edit
            }
            val retained = documentRoles.mapNotNull { prefs[it] }.toSet() + covers.values.map { it.coverUri }
            val failed = remainingReadReleases(pending, retained, ::releaseRead)
            complete = failed.isEmpty()
            if (complete) prefs.remove(Keys.pendingReadReleases) else prefs[Keys.pendingReadReleases] = failed
        }
        return complete
    }

    internal suspend fun retryDocumentReleases() = documentChanges.withLock { reconcileReadReleases() }

    private fun clearDocumentRoles(prefs: MutablePreferences, clearing: Set<Preferences.Key<String>>): Boolean {
        val saved = documentRoles.mapNotNull { key -> prefs[key]?.let { Pair(key, it) } }.toMap()
        if (saved.keys.none { it in clearing }) return true
        // Do not mistake an unreadable override record for proof that no cover uses this grant.
        val covers = try {
            overridesForGrants(prefs).values.map { it.coverUri }.toSet()
        } catch (_: org.json.JSONException) { return false }
        return clearOwnedDocumentRefs(saved, clearing, covers, ::releaseRead, { prefs.remove(it) })
    }

    suspend fun revokeScopedMediaTree() = revokeDocumentRole(Keys.scopedMediaTreeUri)

    private suspend fun revokeDocumentRole(key: Preferences.Key<String>): Boolean = documentChanges.withLock {
        var complete = false
        context.dataStore.edit { complete = clearDocumentRoles(it, setOf(key)) }
        complete
    }

    suspend fun resetAppSettings(): Boolean = documentChanges.withLock {
        val pendingCleared = reconcileReadReleases()
        var complete = false
        context.dataStore.edit {
            complete = clearDocumentRoles(it, documentRoles) && pendingCleared
            if (!complete) return@edit
            it.remove(Keys.graphOptions)
            it.remove(Keys.libraryRowSize)
            it.remove(Keys.miniWindowSize)
            it.remove(Keys.themeMode)
            it.remove(Keys.colorTheme)
            it.remove(Keys.showThumbnails)
            it.remove(Keys.showFileDetails)
            it.remove(Keys.preloadThumbnails)
            it.remove(Keys.resumePlayback)
            it.remove(Keys.recordingPositions)
            it.remove(Keys.queueIds)
            it.remove(Keys.queueIndex)
            it.remove(Keys.autoPictureInPicture)
            it.remove(Keys.floatingWindowMode)
            it.remove(Keys.floatingWindowDefaultV2)
            it.remove(Keys.appLanguage)
            it.remove(Keys.backgroundMode)
            it.remove(Keys.adaptiveIntensity)
            it.remove(Keys.adaptiveReact)
            it.remove(Keys.adaptiveMotion)
                        it.remove(Keys.backgroundDim)
                        it.remove(Keys.backgroundScaleMode)
                        it.remove(Keys.seekOffsetMs)
            it.remove(Keys.appFont)
            it.remove(Keys.developerMode)
            it.remove(Keys.editableQueue)
            it.remove(Keys.silianRail)
            it.remove(Keys.showSleepControl)
            it.remove(Keys.showAbRepeat)
            it.remove(Keys.extendedSearch)
            it.remove(Keys.replayGainEnabled)
            it.remove(Keys.bluetoothOnlyListening)
            it.remove(Keys.blackDiscMode)
            it.remove(Keys.playHistoryEnabled)
            it.remove(Keys.playHistory)
            it.remove(Keys.excludedFolders)
            it.remove(Keys.jokeAdsEnabled)
            it[Keys.speed] = 1f
            it[Keys.repeatMode] = Player.REPEAT_MODE_ONE.toLong()
        }
        complete
    }

    private suspend inline fun edit(crossinline block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit { block(it) }
    }

    private fun decodeOrder(encoded: String): List<String> = StoredPathListCodec.decode(encoded)

    private suspend fun updatePlaylists(transform: (List<LocalPlaylist>) -> List<LocalPlaylist>) {
        context.dataStore.edit { prefs ->
            val current = decodePlaylists(prefs[Keys.playlists].orEmpty())
            prefs[Keys.playlists] = encodePlaylists(transform(current))
        }
    }

    private fun encodePlaylists(playlists: List<LocalPlaylist>): String = playlists.joinToString("\n") { playlist ->
        listOf(
            encode(playlist.id),
            encode(playlist.name),
            playlist.paths.joinToString(",", transform = ::encode),
            playlist.rule?.let { rule -> encode(org.json.JSONObject().put("folder", rule.folder).put("extension", rule.extension).put("text", rule.text).toString()) }.orEmpty(),
            playlist.stackKeyword.takeIf(String::isNotBlank)?.let(::encode).orEmpty(),
        ).joinToString("|")
    }

    private fun decodePlaylists(encoded: String, strict: Boolean = false): List<LocalPlaylist> =
        encoded.lineSequence().filter(String::isNotBlank).mapNotNull { line ->
        fun invalid(): Nothing? {
            require(!strict) { "Invalid playlist in backup" }
            return null
        }
        // Four-field legacy rows remain valid; the fifth field is the optional Stack keyword.
        val parts = line.split('|', limit = 5)
        if (parts.size < 3) return@mapNotNull invalid()
        val id = decode(parts[0])?.takeIf { !strict || it.isNotBlank() } ?: return@mapNotNull invalid()
        val name = decode(parts[1])?.takeIf { it.isNotBlank() } ?: return@mapNotNull invalid()
        val paths = if (parts[2].isBlank()) emptyList() else parts[2].split(',').mapNotNull {
            decode(it)?.takeIf { path -> !strict || path.isNotBlank() } ?: invalid()
        }
        val rule = parts.getOrNull(3)?.takeIf { it.isNotBlank() }?.let { encodedRule -> runCatching {
            val json = org.json.JSONObject(requireNotNull(decode(encodedRule)))
            com.local.listentomusic.model.PlaylistRule(json.optString("folder"), json.optString("extension"), json.optString("text"))
        }.getOrElse { invalid() } }
        val stackKeyword = parts.getOrNull(4)
            ?.takeIf { it.isNotBlank() }
            ?.let { decode(it) ?: invalid() }
            ?.trim()
            ?.take(80)
            .orEmpty()
        LocalPlaylist(id, name, paths.distinct(), rule, stackKeyword)
    }.toList()

    private fun encodePlayHistory(entries: List<PlayHistoryEntry>): String = entries.joinToString("\n") { entry ->
        "${entry.playedAtEpochMs}|${encode(entry.path)}"
    }

    private fun decodePlayHistory(encoded: String): List<PlayHistoryEntry> = encoded
        .lineSequence()
        .take(500)
        .mapNotNull { line ->
            val separator = line.indexOf('|')
            if (separator <= 0) return@mapNotNull null
            val epoch = line.substring(0, separator).toLongOrNull()?.takeIf { it > 0L } ?: return@mapNotNull null
            val path = decode(line.substring(separator + 1))?.takeIf(String::isNotBlank) ?: return@mapNotNull null
            PlayHistoryEntry(path, epoch)
        }
        .toList()

    private fun encode(value: String): String =
        Base64.encodeToString(value.toByteArray(Charsets.UTF_8), Base64.NO_WRAP or Base64.URL_SAFE)

    private fun decodeOverrides(raw: String) = runCatching { readOverrides(raw) }.getOrDefault(emptyMap())

    private fun readOverrides(raw: String): Map<String, com.local.listentomusic.model.LocalOverride> {
        val json = org.json.JSONObject(raw)
        return json.keys().asSequence().associateWith { key ->
            val value = json.getJSONObject(key)
            com.local.listentomusic.model.LocalOverride(value.optString("title"), value.optString("cover"))
        }
    }

    private fun decode(value: String): String? = runCatching {
        Base64.decode(value, Base64.NO_WRAP or Base64.URL_SAFE).toString(Charsets.UTF_8)
    }.getOrNull()

    private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String?, fallback: T): T =
        runCatching { enumValueOf<T>(value ?: fallback.name) }.getOrDefault(fallback)
}
