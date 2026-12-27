package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import java.time.Instant
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryEntriesTest {
    private val song = MediaFile(
        "/folder/old.mp3", "Résumé.v2", 10_000, 1, 0, MediaKind.AUDIO,
        artist = "Café", hasLocalTitle = true,
    )
    private val midnight = Instant.parse("2026-01-01T16:00:00Z").toEpochMilli()
    private val entry = PlayHistoryEntry(song.path, midnight)

    @Test fun localDayBoundaryPreservesOrderAndRepeatedPlays() {
        val rows = historyRows(
            listOf(entry, entry, entry.copy(playedAtEpochMs = midnight - 1)),
            listOf(song), AppLanguage.ENGLISH, Locale.US, TimeZone.getTimeZone("Asia/Hong_Kong"),
        )
        assertEquals(listOf("Jan 2, 2026", "Jan 2, 2026", "Jan 1, 2026"), rows.map { it.day })
        assertEquals(rows[0], rows[1])
        assertNotEquals(rows[1].time, rows[2].time)
    }

    @Test fun exactIdWinsAndSearchUsesOnlyVisibleNames() {
        val alias = song.copy(path = "/alias", name = "Alias")
        val rows = historyRows(listOf(entry), listOf(alias, song), AppLanguage.ENGLISH)
        assertEquals("Résumé.v2", rows.single().title)
        assertEquals(rows, rows.matchingHistory("  RESUME "))
        assertEquals(rows, rows.matchingHistory("cafe"))
        assertTrue(rows.matchingHistory("folder").isEmpty())
        assertTrue(rows.matchingHistory("old").isEmpty())
    }

    @Test fun unambiguousSourceAliasResolvesButCueAndConflictingAliasesDoNot() {
        val alias = song.copy(path = "/alias")
        val cue = song.copy(path = "/folder/old.mp3#ga-cue=0:500")
        fun label(vararg files: MediaFile) =
            historyRows(listOf(entry), files.toList(), AppLanguage.ENGLISH).single().title
        assertEquals("Résumé.v2", label(alias))
        assertEquals("old", label(alias, alias.copy(path = "/other")))
        assertEquals("old", label(cue))
    }

    @Test fun missingProviderDocumentNeverShowsOrMatchesItsId() {
        val missing = entry.copy(path = "content://provider/document/secret-id")
        AppLanguage.entries.forEach { language ->
            val rows = historyRows(listOf(missing), emptyList(), language)
            assertTrue(rows.single().title.isNotBlank())
            assertTrue(rows.matchingHistory("secret-id").isEmpty())
        }
    }
}
