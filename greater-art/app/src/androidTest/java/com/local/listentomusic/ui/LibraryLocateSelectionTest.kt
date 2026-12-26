package com.local.listentomusic.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import com.local.listentomusic.LibraryStatus
import com.local.listentomusic.LibraryUiState
import com.local.listentomusic.data.ThemeMode
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.ui.theme.GreaterArtTheme
import org.junit.Rule
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryLocateSelectionTest {
    @get:Rule val compose = createComposeRule()

    private fun openResults(indexed: Boolean = true, count: Int = 1, scoped: Boolean = false) {
        val provider = "content://com.android.externalstorage.documents"
        val tree = "$provider/tree/primary%3AMusic"
        fun song(name: String): MediaFile {
            val document = "primary%3AMusic%2F$name.mp3"
            val path = if (scoped) "$provider/document/$document" else "/${name.lowercase()}.mp3"
            return MediaFile(path, "$name.mp3", 60000, 1, 0, MediaKind.AUDIO,
                sourcePath = if (scoped) "$tree/document/$document" else path,
                relativePath = if (scoped) "$name.mp3" else null)
        }
        val current = song("Current")
        val match = song("Other")
        val matches = listOf(match) + (2..count).map {
            MediaFile("/other$it.mp3", "Other $it.mp3", 60000, 1, 0, MediaKind.AUDIO)
        }
        val results = LibraryUiState(LibraryStatus.READY, matches, query = "oth", targetPath = "/")
        compose.setContent {
            GreaterArtTheme(ThemeMode.DARK) {
                LibraryScreen(
                    appName = "Greater Art", state = results,
                    preferences = UserPreferences(showThumbnails = false, scopedMediaTreeUri = if (scoped) tree else null),
                    playHistory = emptyList(), currentPath = current.sourcePath, contentPadding = PaddingValues(0.dp),
                    isPlaying = scoped, onRequestScopedDelete = { error("Preview must not delete") },
                    onChooseScopedFolder = {}, onRefresh = { error("Locate must not scan") },
                    onPlayHistoryEnabled = {}, onClearPlayHistory = {},
                    onQueryChange = { error("Locate must preserve the filter") }, onSortChange = {},
                    onMoveItem = { _, _ -> }, onSelectPlaylist = {}, onCreatePlaylist = {},
                    onCreatePlaylistAndSeed = { _, _, _ -> }, onPlayPlaylist = {}, onAddToPlaylist = { _, _ -> },
                    onRemoveFromPlaylist = {}, onDeletePlaylist = {}, onDeleteFile = { null }, onShareMedia = {},
                    onShareCurrentList = {}, onShareSelectedFiles = {}, onToggleFavourite = {}, onLoadThumbnail = { null },
                    onOpenSettings = {}, onStackTogether = { false }, onPlay = { error("Locate must not start playback") },
                    onEditDisplay = {}, onCreateRule = {}, onAddSelected = { _, _ -> }, onCreateSelected = { _, _ -> },
                    showTopBar = scoped, fullLibrary = if (indexed) listOf(current) + matches else matches,
                )
            }
        }
    }

    @Test fun treePlaybackPreviewsTheIndexedSongWithoutReplayOrScopedDelete() {
        openResults(scoped = true)
        compose.onNodeWithText("1 file • offline").assertIsDisplayed()
        compose.onNodeWithContentDescription("Locate current song").performClick()
        compose.onNodeWithText("Show in Library").performClick()
        compose.onNodeWithText("2 files • offline").assertIsDisplayed()
        compose.onNodeWithText("Current").performClick()
        compose.onAllNodesWithContentDescription("Actions")[0].performClick()
        compose.onNodeWithContentDescription("Delete").assertDoesNotExist()
        compose.onNodeWithContentDescription("Add to list").performClick()
        compose.onNodeWithText("Delete original file", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Manage or delete this original in Android Files.").assertIsDisplayed()
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithText("Back to results").performClick()
        compose.onNodeWithText("1 file • offline").assertIsDisplayed()
        compose.onNodeWithContentDescription("Actions").performClick()
        compose.onNodeWithContentDescription("Delete").assertIsDisplayed()
    }

    @Test fun missingSongExplainsAndBackKeepsSearchAndScroll() {
        openResults(indexed = false, count = 40)
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(18)
        val row = compose.onNodeWithText("Other 20")
        val before = row.assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        compose.onNodeWithContentDescription("Locate current song").performClick()
        compose.onNodeWithText("This song is not in the Library.", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Show in Library").assertDoesNotExist()
        Espresso.pressBack()
        compose.onNodeWithText("This song is not in the Library.", substring = true).assertDoesNotExist()
        compose.onNodeWithText("oth").assertIsDisplayed()
        assertEquals(before, row.assertIsDisplayed().fetchSemanticsNode().boundsInRoot)
    }

    @Test fun locatePreviewCannotAddHiddenSongsToAnExistingFilteredSelection() {
        openResults()
        fun songListForFirstRow() {
            compose.onAllNodesWithContentDescription("Actions")[0].performClick()
            compose.onNodeWithContentDescription("Add to list").performClick()
            compose.onNodeWithText("Song list").assertIsDisplayed()
        }
        songListForFirstRow()
        compose.onNodeWithText("Select multiple").performClick()
        compose.onNodeWithContentDescription("Locate current song").performClick()
        compose.onNodeWithText("Show in Library").performClick()
        compose.onNodeWithText("Current").assertIsDisplayed()
        songListForFirstRow()
        compose.onNodeWithText("Select multiple").assertDoesNotExist()
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithText("Back to results").performClick()
        compose.onNodeWithText("oth").assertIsDisplayed()
        compose.onNodeWithText("Current").assertDoesNotExist()
        compose.onNodeWithText("1").assertIsDisplayed()
        compose.onNodeWithText("Stack together").assertIsNotEnabled()
    }
}
