package com.local.listentomusic

import com.local.listentomusic.model.*
import org.junit.Assert.*
import org.junit.Test

class LibraryBrowseResumeTest {
    private fun file(id: String, name: String = id, track: Int? = null, disc: Int? = null) =
        MediaFile(id, name, 0, 0, 0, MediaKind.AUDIO, trackNumber = track, discNumber = disc)

    @Test fun albumOrderUsesDiscAndTrackNumbersBeforeName() {
        val first = file("z", track = 1, disc = 1)
        val second = file("a", track = 2, disc = 1)
        val last = file("0", track = 1, disc = 2)
        assertEquals(listOf(first, second, last), albumTrackOrder(listOf(last, second, first)))
        assertNotEquals(file("1").copy(album = "Live", artist = "A").browseAlbum(),
            file("2").copy(album = "Live", artist = "B").browseAlbum())
    }

    @Test fun folderUsesTheDiscoveredPathNotOpaqueProviderIds() {
        val f = file("content://provider/id/opaque")
        assertEquals(UNREPORTED_BROWSE_FOLDER, f.browseFolder())
        assertNotEquals(f.browseFolder(), f.copy(relativePath = "孤独毒毒.mp4").browseFolder())
        assertEquals("Concerts/2025", f.copy(relativePath = "Concerts/2025/孤独毒毒.mp4").browseFolder())
        assertEquals("", f.copy(relativePath = "孤独毒毒.mp4").browseFolder())
    }

    @Test fun twoRecordingsKeepSeparatePointsAndFinishingClearsOnlyOne() {
        val concertA = RecordingResume.key("孤独毒毒-A"); val concertB = RecordingResume.key("孤独毒毒-B")
        val first = RecordingResume.update("", concertA, 48 * 60_000L)
        val both = RecordingResume.update(first, concertB, 10 * 60_000L)
        assertEquals(mapOf(concertA to 48 * 60_000L, concertB to 10 * 60_000L), RecordingResume.read(both))
        assertEquals(mapOf(concertB to 10 * 60_000L), RecordingResume.read(RecordingResume.update(both, concertA, 0)))
        assertNull(RecordingResume.point(3 * 60_000, 50_000))
        assertNull(RecordingResume.point(60 * 60_000, 2_000))
        assertEquals(48 * 60_000L, RecordingResume.point(60 * 60_000, 48 * 60_000))
        assertEquals(0L, RecordingResume.point(60 * 60_000, 60 * 60_000 - 3_000))
    }
}
