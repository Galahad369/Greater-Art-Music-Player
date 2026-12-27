package com.local.listentomusic.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isDialog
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

    private fun openResults(indexed: Boolean = true, count: Int = 1, scoped: Boolean = false,
        hidden: Boolean = false, startStack: (List<MediaFile>) -> Boolean = { false },
        update: (LibraryUiState) -> LibraryUiState = { it },
        bookmarks: Map<String, Long> = emptyMap(),
        play: (MediaFile, List<MediaFile>?, Long?) -> Unit = { _, _, _ ->
            error("Browsing or locating must not start playback")
        }) {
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
        val results = LibraryUiState(LibraryStatus.READY, if (hidden) emptyList() else matches,
            query = if (hidden) "no-such-song" else "oth", targetPath = "/")
        compose.setContent {
            val shown = update(results)
            GreaterArtTheme(ThemeMode.DARK) {
                LibraryScreen(
                    appName = "Greater Art", state = shown,
                    preferences = UserPreferences(showThumbnails = false, recordingPositions = bookmarks,
                        scopedMediaTreeUri = if (scoped) tree else null,
                        playlists = if (hidden) listOf(com.local.listentomusic.data.LocalPlaylist("p", "Practice",
                            listOf(match.path))) else emptyList(), activePlaylistId = if (hidden) "p" else null),
                    playHistory = emptyList(), currentPath = current.sourcePath, contentPadding = PaddingValues(0.dp),
                    isPlaying = scoped, onRequestScopedDelete = { error("Preview must not delete") },
                    onChooseScopedFolder = {}, onRefresh = { error("Locate must not scan") },
                    onPlayHistoryEnabled = {}, onClearPlayHistory = {},
                    onQueryChange = { error("Locate must preserve the filter") }, onSortChange = {},
                    onMoveItem = { _, _ -> }, onSelectPlaylist = {}, onCreatePlaylist = {},
                    onCreatePlaylistAndSeed = { _, _, _ -> }, onPlayPlaylist = {}, onAddToPlaylist = { _, _ -> },
                    onRemoveFromPlaylist = {}, onDeletePlaylist = {}, onDeleteFile = { null }, onShareMedia = {},
                    onShareCurrentList = {}, onShareSelectedFiles = {}, onToggleFavourite = {}, onLoadThumbnail = { null },
                    onOpenSettings = {}, onStackTogether = startStack, onPlay = { error("Locate must not start playback") },
                    onEditDisplay = {}, onCreateRule = {}, onAddSelected = { _, _ -> }, onCreateSelected = { _, _ -> },
                    showTopBar = scoped, onPlayChoice = play,
                    fullLibrary = if (hidden) listOf(current.copy(relativePath = "Covers/Studio/Current.mp3"),
                        match.copy(relativePath = "Covers/Studio/Other.mp3"), song("Outside"))
                        else if (indexed) listOf(current) + shown.files else shown.files,
                )
            }
        }
    }

    @Test fun browseEscapesEmptyResultsAndBackPreservesPlaylistAndQuery() {
        openResults(scoped = true, hidden = true)
        compose.onNodeWithContentDescription("Browse by").performClick()
        compose.onNodeWithText("Outside").assertIsDisplayed()
        compose.onNodeWithText("Folders").performClick()
        compose.onNodeWithText("Covers").performClick()
        compose.onNodeWithText("Studio").performClick()
        compose.onNodeWithText("Current").performClick()
        Espresso.pressBack()
        compose.onNodeWithText("Studio").assertIsDisplayed()
        Espresso.pressBack()
        compose.onNodeWithText("Covers").assertIsDisplayed()
        Espresso.pressBack()
        compose.onNodeWithText("no-such-song").assertIsDisplayed()
        compose.onNodeWithText("Practice").assertIsDisplayed()
    }

    @Test fun nestedFolderStartsOnlyItsOwnQueue() {
        val results = mutableListOf<Pair<String,List<String>>>()
        openResults(scoped = true, hidden = true) { track, queue, _ ->
            results.add(track.displayTitle to requireNotNull(queue).map { it.displayTitle })
        }
        compose.onNodeWithContentDescription("Browse by").performClick()
        compose.onNodeWithText("Folders").performClick()
        compose.onNodeWithText("Covers").performClick()
        compose.onNodeWithText("Studio").performClick()
        compose.onNodeWithText("Other").performClick()
        compose.runOnIdle { assertEquals(listOf("Other" to listOf("Current", "Other")), results) }
    }

    @Test fun selectAllInStudioSendsOnlyItsTracksToStack() {
        val requests = mutableListOf<List<String>>()
        openResults(scoped = true, hidden = true, startStack = { group ->
            requests.add(group.map { it.displayTitle })
            true
        })
        compose.onNodeWithContentDescription("Browse by").performClick()
        compose.onNodeWithText("Folders").performClick()
        compose.onNodeWithText("Covers").performClick()
        compose.onNodeWithText("Studio").performClick()
        compose.onNodeWithContentDescription("Actions").performClick()
        compose.onNodeWithText("Select all").performClick()
        compose.onNodeWithContentDescription("Stack together (2–8 files)").performClick()
        compose.runOnIdle { assertEquals(listOf(listOf("Current", "Other")), requests) }
        compose.onNodeWithText("no-such-song").assertIsDisplayed()
    }

    @Test fun searchAcrossFoldersDoesNotReplaceTheLibraryQuery() {
        openResults(scoped = true, hidden = true)
        compose.onNodeWithContentDescription("Browse by").performClick()
        compose.onNodeWithContentDescription("Search songs and folders").performClick()
        compose.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextInput("Studio")
        compose.onNodeWithText("Current").assertIsDisplayed()
        compose.onNodeWithText("Outside").assertDoesNotExist()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Outside").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("no-such-song").assertIsDisplayed()
    }

    @Test fun unavailableDatesAreNotOfferedAndDurationCanBeCancelled() {
        openResults(scoped = true, hidden = true)
        compose.onNodeWithContentDescription("Browse by").performClick()
        compose.onNodeWithContentDescription("Filters").performClick()
        compose.onNodeWithText("Date · Available for 0 of 3").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("7 days").assertDoesNotExist()
        compose.onNodeWithText("Under 3 min").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performScrollTo().performClick()
        compose.onNodeWithText("Outside").assertIsDisplayed()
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

    @Test fun browsingFolderSurvivesSameLibraryRefreshWithEmptySearchResults() {
        val scanning = androidx.compose.runtime.mutableStateOf(false)
        openResults(scoped = true, hidden = true, update = {
            if (scanning.value) it.copy(status = LibraryStatus.SCANNING) else it
        })
        compose.onNodeWithContentDescription("Browse by").performClick()
        compose.onNodeWithText("Folders").performClick()
        compose.onNodeWithText("Covers").performClick()
        compose.onNodeWithText("Studio").performClick()
        compose.onNodeWithText("Other").assertIsDisplayed()
        compose.runOnIdle { scanning.value = true }
        compose.waitForIdle()
        compose.runOnIdle { scanning.value = false }
        compose.onNodeWithText("Studio").assertIsDisplayed()
        compose.onNodeWithText("Other").assertIsDisplayed()
        compose.onNodeWithText("Outside").assertDoesNotExist()
    }

    @Test fun aNewFileCannotInheritAnOpenResumeChoice() {
        val video = MediaFile("/other.mp4", "Other.mp4", 660_000L, 2048, 10L, MediaKind.VIDEO)
        val rows = androidx.compose.runtime.mutableStateOf(listOf(video))
        openResults(
            update = { it.copy(files = rows.value) },
            bookmarks = mapOf(com.local.listentomusic.model.RecordingResume.key(video.path) to 60_000L),
        )
        compose.onNodeWithText("Other").performClick()
        val resume = compose.onNodeWithText("Continue at 1:00")
        resume.assertIsDisplayed()
        compose.runOnIdle { rows.value = listOf(video.copy(artist = "Credits")) }
        resume.assertIsDisplayed()
        compose.runOnIdle { rows.value = listOf(video.copy(modifiedMs = 11L)) }
        resume.assertDoesNotExist()
        compose.runOnIdle { rows.value = listOf(video) }
        resume.assertDoesNotExist()
    }

    @Test fun confirmationCannotShareAReplacementAtTheSamePath() {
        val revision = androidx.compose.runtime.mutableLongStateOf(10L)
        openResults(update = { result ->
            result.copy(files = result.files.map { it.copy(modifiedMs = revision.longValue) })
        })
        compose.onNodeWithContentDescription("Actions").performClick()
        compose.onNodeWithContentDescription("Add to list").performClick()
        compose.onNodeWithText("Select multiple").performClick()
        compose.onNodeWithText("Add to…").performClick()
        compose.onNodeWithText("Share selected media files").performClick()
        val confirm = compose.onNodeWithText("Share files")
        confirm.assertIsDisplayed()
        compose.runOnIdle { revision.longValue = 11L }
        confirm.assertDoesNotExist()
        compose.runOnIdle { revision.longValue = 10L }
        confirm.assertDoesNotExist()
    }

    @Test fun staleMenuDoesNotFollowAReplacementOrReopenWhenOriginalReturns() {
        val delta = androidx.compose.runtime.mutableIntStateOf(0)
        openResults(update = { list ->
            list.copy(files = list.files.map { it.copy(sizeBytes = it.sizeBytes + delta.intValue) })
        })
        compose.onAllNodesWithContentDescription("Actions")[0].performClick()
        compose.onNodeWithContentDescription("Add to list").performClick()
        compose.onNodeWithText("Song list").assertIsDisplayed()
        compose.runOnIdle { delta.intValue = 1 }
        compose.onNodeWithText("Song list").assertDoesNotExist()
        compose.runOnIdle { delta.intValue = 0 }
        compose.onNodeWithText("Song list").assertDoesNotExist()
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
