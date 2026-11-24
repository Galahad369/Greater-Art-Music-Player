package com.local.listentomusic.diagnostics

import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.data.WaveformDiagnostics
import com.local.listentomusic.model.MediaKind

internal fun mediaReportFacts(playback: PlaybackUiState, waveform: WaveformDiagnostics): String {
    val media = when {
        !playback.hasMedia -> "none"
        playback.isVideo -> "video"
        playback.mediaKind == MediaKind.AUDIO -> "audio"
        else -> "unknown"
    }
    return "media=$media\n" +
        "waveform=${waveform.status}\nwaveformError=${if (waveform.error == null) "none" else "present"}"
}

// A container can supply arbitrary text in format fields. Only reproduce known
// technical identifiers in the bug report; this never changes decoder input.
private val knownAudioMime = setOf(
    "audio/raw", "audio/mpeg", "audio/mpeg-L1", "audio/mpeg-L2", "audio/mp4a-latm", "audio/flac",
    "audio/opus", "audio/vorbis", "audio/alac", "audio/wav", "audio/g711-alaw", "audio/g711-mlaw",
    "audio/ac3", "audio/eac3", "audio/eac3-joc", "audio/ac4", "audio/true-hd", "audio/vnd.dts",
    "audio/vnd.dts.hd", "audio/vnd.dts.uhd", "audio/3gpp", "audio/amr-wb", "audio/mha1", "audio/mhm1",
)
private val standardCodec = Regex("""mp4a\.[0-9a-fA-F]{2}(?:\.[0-9]{1,2})?|opus|flac|fLaC|alac|vorbis|ac-3|ec-3|ac-4|dts[cehl]|mha1|mhm1|mp3""")

internal fun audioFormatReport(mime: String?, codec: String?): String {
    val mimeLabel = if (mime == null) "unknown" else mime.takeIf(knownAudioMime::contains) ?: "other"
    val codecLabel = if (codec == null) "unknown" else codec.takeIf { it.length <= 32 && standardCodec.matches(it) } ?: "other"
    return "audio mime=$mimeLabel codec=$codecLabel"
}
