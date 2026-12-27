package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.LocalPlaylist
import com.local.listentomusic.model.PlaylistRule
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryEmptyStateTest {
    @Test fun actionFollowsFreshTagsButNotOtherSongsOrReusedPaths() {
        val old = MediaFile("cue-1", "A", 300, 400, 500, MediaKind.AUDIO, sourcePath = "/album.flac")
        val current = old.copy(name = "New title", artist = "Artist")
        val otherCue = old.copy(path = "cue-2")
        assertEquals(current, listOf(otherCue, current).currentLibraryItem(old))
        assertEquals(null, emptyList<MediaFile>().currentLibraryItem(old))
        for (replacement in listOf(otherCue, old.copy(sourcePath = "/other.flac"),
            old.copy(modifiedMs = 501), old.copy(sizeBytes = 401))) {
            assertEquals(null, listOf(replacement).currentLibraryItem(old))
        }
    }

    private val saved = LocalPlaylist("id", "Saved", listOf("A/song.mp3"))
    private fun message(
        playlist: LocalPlaylist? = null,
        favorites: Int? = null,
        query: String = "",
        hasMedia: Boolean = true,
        excluded: Boolean = false,
        language: AppLanguage = AppLanguage.ENGLISH,
    ) = libraryEmptyState(language, query, playlist, favorites, hasMedia, excluded, null)

    @Test fun searchCanBeClearedWithoutChangingTheListOrRescanning() {
        val result = message(saved, query = "missing", excluded = true)
        assertEquals(EmptyLibraryAction.CLEAR, result.action)
        assertEquals("Clear filter", result.button)
        assertEquals(EmptyLibraryAction.BROWSE, message(saved, query = "  ").action)
    }

    @Test fun savedButUnavailableDoesNotMeanEmpty() {
        val unavailable = message(saved, excluded = true)
        assertEquals("Playlist songs unavailable", unavailable.title)
        assertEquals("Favorites unavailable", message(favorites = 2).title)
        assertEquals("No favorites yet", message(favorites = 0).title)
        assertEquals("This playlist is empty", message(saved.copy(paths = emptyList())).title)
        for (result in listOf(unavailable, message(favorites = 2), message(favorites = 0),
            message(saved.copy(paths = emptyList())))) {
            assertEquals(EmptyLibraryAction.BROWSE, result.action)
            assertEquals("Browse library", result.button)
        }
    }

    @Test fun dynamicListsWithNoMatchesAreNotEmptyManualLists() {
        val rule = message(saved.copy(rule = PlaylistRule(extension = "ogg")))
        val keyword = message(saved.copy(stackKeyword = "concert"))
        assertTrue("rule" in rule.body)
        assertTrue("keyword" in keyword.body)
        assertEquals(EmptyLibraryAction.BROWSE, rule.action)
        assertEquals(EmptyLibraryAction.BROWSE, keyword.action)
    }

    @Test fun excludedRootsLeadToSettingsAndTrulyEmptyFoldersCanBeRescanned() {
        for (playlist in listOf(null, saved)) {
            val excluded = message(playlist, hasMedia = false, excluded = true)
            assertEquals(EmptyLibraryAction.SETTINGS, excluded.action)
            assertTrue("Media folders" in excluded.body)
        }
        val empty = message(hasMedia = false)
        assertEquals(EmptyLibraryAction.RESCAN, empty.action)
        assertEquals("Scan again", empty.button)
    }

    @Test fun savedListGuidanceIsLocalizedInEachLanguage() {
        val english = message(saved)
        for (language in AppLanguage.entries.filterNot { it == AppLanguage.ENGLISH }) {
            val translated = message(saved, language = language)
            assertNotEquals(english.title, translated.title)
            assertNotEquals(english.body, translated.body)
            assertNotEquals(english.button, translated.button)
        }
    }
}
