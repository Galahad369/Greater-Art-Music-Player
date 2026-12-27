package com.local.listentomusic.ui

import java.util.Locale
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import org.junit.Assert.*
import org.junit.Test

class MediaFormattersTest {
    @Test fun trackDetailsFollowTheMediaNotTheProviderOrUserTitle() {
        val file = MediaFile("content://example.music/tracks/123", "Dawn.mp4", 61000, 1536L, 0L,
            MediaKind.VIDEO, artist = "  River  ")
        assertEquals("1:01  ·  River  ·  MP4  ·  1.5 KB", mediaDetails(file))
        assertEquals("River\n1:01 · MP4 · 1.5 KB", mediaDetails(file, wrapArtist = true))
        assertEquals("River  ·  MP4  ·  1.5 KB", mediaDetails(file.copy(durationMs = 0), wrapArtist = true))
        val renamed = file.copy(name = "Part.II", hasLocalTitle = true, durationMs = 0, artist = "<unknown>")
        assertEquals("1.5 KB", mediaDetails(renamed))
        assertEquals("MP4  ·  1.5 KB", mediaDetails(renamed.copy(relativePath = "Album/Dawn.mp4")))
        assertNull(mediaDetails(renamed.copy(sizeBytes = -1)))
    }

    @Test fun hourLongDurationIsConsistentAndDoesNotOverflowInt() {
        assertEquals("1:10:00", formatDuration(70L * 60 * 1000))
        assertEquals("1:10:00", formatPlaybackTime(70L * 60 * 1000))
        assertEquals("1000:00:00", formatDuration(1000L * 3600 * 1000))
    }
    @Test fun unknownMetadataIsNotElapsedZero() {
        assertEquals("--:--", formatDuration(0))
        assertEquals("--:--", formatDuration(-1))
        assertEquals("0:00", formatPlaybackTime(0))
        assertEquals("0:00", formatPlaybackTime(-1))
        assertEquals("1:01", formatPlaybackTime(61000))
    }
    @Test fun displayDoesNotDependOnProcessLocale() {
        val prior = Locale.getDefault()
        try {
            for (locale in listOf(Locale.GERMANY, Locale.FRANCE, Locale.forLanguageTag("ar"))) {
                Locale.setDefault(locale)
                assertEquals("1:10:00", formatDuration(4_200_000))
                assertEquals("1.5 MB", formatBytes(1_572_864))
                assertEquals("1.0 GB", formatBytes(1_073_741_824))
                assertEquals("1.0 KB", formatBytes(1024))
                assertEquals("0 B", formatBytes(-1))
            }
        } finally { Locale.setDefault(prior) }
    }
}
