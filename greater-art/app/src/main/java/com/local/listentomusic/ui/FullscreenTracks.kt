package com.local.listentomusic.ui

import android.app.Activity
import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.text.Cue
import androidx.media3.common.util.UnstableApi
import androidx.media3.extractor.text.DefaultSubtitleParserFactory
import androidx.media3.extractor.text.Subtitle
import androidx.media3.ui.SubtitleView
import com.local.listentomusic.data.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.Locale

@androidx.annotation.OptIn(UnstableApi::class)
internal class FullscreenTracks(val open: () -> Unit, val external: Subtitle?)
internal val LocalFullscreenTracks = staticCompositionLocalOf<FullscreenTracks?> { null }

private const val MAX_CAPTION_BYTES = 2 * 1024 * 1024

internal fun selectFullscreenTrack(previous: TrackSelectionParameters, group: TrackGroup, index: Int): TrackSelectionParameters {
    require(group.type == C.TRACK_TYPE_AUDIO || group.type == C.TRACK_TYPE_TEXT)
    return previous.buildUpon().setTrackTypeDisabled(group.type, false)
        .setOverrideForType(TrackSelectionOverride(group, index)).build()
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun readCaption(stream: InputStream, name: String, mime: String?): Subtitle {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = stream.read(buffer)
        if (count < 0) break
        require(count > 0 && count <= MAX_CAPTION_BYTES - out.size())
        out.write(buffer, 0, count)
    }
    val data = out.toByteArray()
    val type = when {
        name.endsWith(".vtt", true) || mime == MimeTypes.TEXT_VTT ||
            String(data, 0, minOf(data.size, 12), Charsets.UTF_8).removePrefix("\uFEFF").startsWith("WEBVTT") -> MimeTypes.TEXT_VTT
        name.endsWith(".srt", true) || mime == MimeTypes.APPLICATION_SUBRIP -> MimeTypes.APPLICATION_SUBRIP
        else -> throw IllegalArgumentException("Unsupported caption type")
    }
    return DefaultSubtitleParserFactory().create(Format.Builder().setSampleMimeType(type).build())
        .parseToLegacySubtitle(data, 0, data.size).also { require(it.eventTimeCount > 0) }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun FullscreenTrackHost(
    player: Player?, mediaId: String?, language: AppLanguage, onPicking: (Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentPlayer by rememberUpdatedState(player)
    val currentMedia by rememberUpdatedState(mediaId)
    var menu by remember(mediaId, player) { mutableStateOf(false) }
    var external by remember(mediaId, player) { mutableStateOf<Subtitle?>(null) }
    var fileName by remember(mediaId, player) { mutableStateOf("") }
    var failed by remember(mediaId, player) { mutableStateOf(false) }
    var loading by remember(mediaId, player) { mutableStateOf(false) }
    var pendingFor by rememberSaveable { mutableStateOf<String?>(null) }
    val chooser = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        onPicking(false)
        val target = pendingFor
        pendingFor = null
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && target != null && target == currentMedia && uri?.scheme == "content") {
            loading = true
            scope.launch {
                try {
                    val (name, parsed) = withContext(Dispatchers.IO) {
                        val resolver = context.contentResolver
                        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                            if (it.moveToFirst()) it.getString(0) else null
                        }.orEmpty()
                        name to (resolver.openInputStream(uri)?.use { readCaption(it, name, resolver.getType(uri)) }
                            ?: throw IOException("No caption stream"))
                    }
                    if (currentMedia == target && currentPlayer?.currentMediaItem?.mediaId == target) {
                        external = parsed
                        fileName = name.ifBlank { uiText(language, "Subtitle file", "字幕檔") }
                        menu = false
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    if (currentMedia == target) failed = true
                } finally {
                    if (currentMedia == target) loading = false
                }
            }
        }
    }
    val actions = remember(player, mediaId, external) { if (player != null && mediaId != null)
        FullscreenTracks(open = { failed = false; menu = true }, external = external) else null
    }
    CompositionLocalProvider(LocalFullscreenTracks provides actions, content = content)
    if (menu && player != null && mediaId != null) {
        var tracks by remember(player) { mutableStateOf(player.currentTracks) }
        var canSelect by remember(player) { mutableStateOf(player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) }
        DisposableEffect(player) {
            val listener = object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    tracks = player.currentTracks
                    canSelect = player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)
                }
            }
            player.addListener(listener)
            onDispose { player.removeListener(listener) }
        }
        val title = uiText(language, "Audio and subtitles", "音軌與字幕")
        AlertDialog(onDismissRequest = { menu = false }, title = { Text(title) }, text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                for (type in listOf(C.TRACK_TYPE_AUDIO, C.TRACK_TYPE_TEXT)) {
                    val audio = type == C.TRACK_TYPE_AUDIO
                    val groups = tracks.groups.filter { it.type == type }
                    Text(if (audio) uiText(language, "Audio", "音軌") else uiText(language, "Subtitles", "字幕"),
                        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    if (!audio) TrackOption(uiText(language, "Off", "關閉"), external == null && groups.none { it.isSelected }, canSelect) {
                        if (player.currentMediaItem?.mediaId == mediaId) {
                            external = null
                            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                                .setTrackTypeDisabled(type, true).build()
                        }
                    }
                    var number = 0
                    groups.forEach { group ->
                        for (i in 0 until group.length) {
                            number++
                            val format = group.getTrackFormat(i)
                            val lang = format.language?.takeUnless { it == "und" }?.let {
                                Locale.forLanguageTag(it).displayName
                            }.orEmpty()
                            val detail = listOfNotNull(format.labels.firstOrNull()?.value?.takeIf { it.isNotBlank() },
                                lang.takeIf { it.isNotBlank() }).distinct().joinToString(" · ")
                            val label = if (detail.isEmpty()) "#$number" else "$number · $detail"
                            TrackOption(label, group.isTrackSelected(i) && (audio || external == null),
                                canSelect && group.isTrackSupported(i)) {
                                if (player.currentMediaItem?.mediaId == mediaId && player.currentTracks.groups.any { it.mediaTrackGroup == group.mediaTrackGroup }) {
                                    if (!audio) external = null
                                    player.trackSelectionParameters = selectFullscreenTrack(
                                        player.trackSelectionParameters, group.mediaTrackGroup, i)
                                }
                            }
                        }
                    }
                    if (audio && groups.isEmpty()) Text(uiText(language, "No audio tracks", "沒有音軌"))
                }
                if (external != null) Text("✓  $fileName")
                if (failed) Text(uiText(language, "Could not read captions. Choose an SRT or VTT under 2 MiB.", "無法讀取字幕。請選擇小於 2 MiB 的 SRT 或 VTT。"),
                    color = MaterialTheme.colorScheme.error)
                TextButton(enabled = !loading, onClick = {
                    failed = false
                    pendingFor = mediaId
                    onPicking(true)
                    try {
                        // The file is consumed now. Do not request a persistent document or folder grant.
                        chooser.launch(Intent(Intent.ACTION_GET_CONTENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                            putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        })
                    } catch (_: android.content.ActivityNotFoundException) {
                        onPicking(false)
                        pendingFor = null
                        failed = true
                    }
                }) { Text(uiText(language, "Open subtitle file…", "開啟字幕檔…")) }
            }
        }, confirmButton = { TextButton(onClick = { menu = false }) { Text(uiText(language, "Done", "完成")) } })
    }
}

@Composable
private fun TrackOption(label: String, selected: Boolean, enabled: Boolean, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = action),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected, onClick = null, enabled = enabled)
        Text("  $label")
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun ExternalCaptions(subtitle: Subtitle, player: Player?, modifier: Modifier) {
    var cues by remember(subtitle, player) { mutableStateOf<List<Cue>>(emptyList()) }
    androidx.compose.runtime.LaunchedEffect(subtitle, player) {
        if (player == null) return@LaunchedEffect
        val refresh = Channel<Unit>(Channel.CONFLATED)
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) { refresh.trySend(Unit) }
        }
        player.addListener(listener)
        try {
            while (true) {
                val now = player.currentPosition.coerceAtLeast(0) * 1000
                cues = subtitle.getCues(now)
                val next = subtitle.getNextEventTimeIndex(now)
                if (!player.isPlaying || next == C.INDEX_UNSET) refresh.receive() else {
                    val waitMs = ((subtitle.getEventTime(next) - now) /
                        (1000.0 * player.playbackParameters.speed)).toLong().coerceAtLeast(1L)
                    withTimeoutOrNull(waitMs) { refresh.receive() }
                }
            }
        } finally { player.removeListener(listener); refresh.close() }
    }
    AndroidView(factory = { SubtitleView(it).apply { setUserDefaultStyle(); setUserDefaultTextSize() } },
        modifier = modifier, update = { it.setCues(cues) })
}
