package com.local.listentomusic.diagnostics

import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.data.WaveformDiagnostics
import com.local.listentomusic.data.WaveformStatus
import com.local.listentomusic.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaReportFactsTest {
    @Test fun extensionlessReferenceTitleAndProviderMessageStayOutOfTheReport() {
        val media = PlaybackUiState(currentPath = "content://fixture/document/SYNTHETIC_REF",
            title = "SYNTHETIC_TITLE", mediaKind = MediaKind.VIDEO)
        val waveform = WaveformDiagnostics(WaveformStatus.FAILED, "SYNTHETIC_FILENAME", "SYNTHETIC_PROVIDER_ERROR")
        assertEquals("media=video\nwaveform=FAILED\nwaveformError=present", mediaReportFacts(media, waveform))
        assertEquals("media=audio\nwaveform=READY\nwaveformError=none",
            mediaReportFacts(media.copy(mediaKind = MediaKind.AUDIO), WaveformDiagnostics(WaveformStatus.READY)))
        assertEquals("media=none\nwaveform=IDLE\nwaveformError=none",
            mediaReportFacts(PlaybackUiState(), WaveformDiagnostics()))
        assertEquals("media=unknown\nwaveform=IDLE\nwaveformError=none",
            mediaReportFacts(media.copy(mediaKind = null), WaveformDiagnostics()))
    }

    @Test fun formatIdentifiersRemainUsefulWithoutPassingThroughUnknownMetadata() {
        assertEquals("audio mime=audio/mp4a-latm codec=mp4a.40.2", audioFormatReport("audio/mp4a-latm", "mp4a.40.2"))
        assertEquals("audio mime=audio/flac codec=flac", audioFormatReport("audio/flac", "flac"))
        assertEquals("audio mime=unknown codec=unknown", audioFormatReport(null, null))
        assertEquals("audio mime=other codec=other",
            audioFormatReport("audio/SYNTHETIC_TITLE", "mp4a.40.2\nSYNTHETIC_NAME"))
    }
}
