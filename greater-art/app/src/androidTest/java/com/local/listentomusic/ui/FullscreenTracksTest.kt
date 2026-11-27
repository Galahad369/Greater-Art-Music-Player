package com.local.listentomusic.ui

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.util.UnstableApi
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

@androidx.annotation.OptIn(UnstableApi::class)
class FullscreenTracksTest {
    @Test fun srtAndWebvttAppearOnlyWithinTheirCueAndSurviveBackwardSeeks() {
        for ((name, source) in listOf(
            "captions.srt" to "1\n00:00:01,000 --> 00:00:02,500\nEncore\n\n",
            "captions.vtt" to "WEBVTT\n\n00:01.000 --> 00:02.500\nEncore\n\n",
        )) {
            val file = readCaption(source.byteInputStream(), name, null)
            assertTrue(file.getCues(999_999).isEmpty())
            assertEquals("Encore", file.getCues(1_000_000).single().text.toString())
            assertTrue(file.getCues(2_500_000).isEmpty())
            assertEquals("Encore", file.getCues(1_500_000).single().text.toString())
        }
    }

    @Test fun malformedAndOversizedFilesDoNotReplaceCaptions() {
        assertThrows(IllegalArgumentException::class.java) {
            readCaption("not a subtitle".byteInputStream(), "broken.srt", null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            readCaption(ByteArrayInputStream(ByteArray(2 * 1024 * 1024 + 1)), "huge.srt", null)
        }
    }

    @Test fun choosingAudioAndTextPreservesOtherTracksAndVideoQualitySettings() {
        val video = TrackGroup("HDR", Format.Builder().setSampleMimeType(MimeTypes.VIDEO_H265).build())
        val audio = TrackGroup("Japanese", Format.Builder().setSampleMimeType(MimeTypes.AUDIO_AAC).build())
        val captions = TrackGroup("English", Format.Builder().setSampleMimeType(MimeTypes.TEXT_VTT).build())
        val original = TrackSelectionParameters.Builder(InstrumentationRegistry.getInstrumentation().targetContext)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .addOverride(TrackSelectionOverride(video, 0)).build()
        val sound = selectFullscreenTrack(original, audio, 0)
        assertTrue(C.TRACK_TYPE_TEXT in sound.disabledTrackTypes)
        val both = selectFullscreenTrack(sound, captions, 0)
        assertFalse(C.TRACK_TYPE_TEXT in both.disabledTrackTypes)
        assertEquals(sound.overrides[audio], both.overrides[audio])
        assertEquals(original.overrides[video], both.overrides[video])
        assertEquals(original.maxVideoHeight, both.maxVideoHeight)
        assertThrows(IllegalArgumentException::class.java) { selectFullscreenTrack(original, video, 0) }
    }
}
