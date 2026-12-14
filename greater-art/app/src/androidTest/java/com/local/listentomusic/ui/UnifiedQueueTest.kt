package com.local.listentomusic.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.playback.StackSession
import com.local.listentomusic.playback.StackSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class UnifiedQueueTest {
    @get:Rule val compose = createComposeRule()

    @Test fun companionsAreIndentedPromotableAndNeverBecomeTransportIndices() {
        fun song(name: String) = MediaFile("/music/$name.mp4", "$name.mp4", 10000, 10, 0, MediaKind.VIDEO)
        val rows = listOf("Before", "Lead", "After").map(::song) + (1..25).map { song("Song $it") }
        val mix = mutableStateOf(StackSession(listOf(StackSlot(rows[1]), StackSlot(song("Harmony"))), rows[1].path))
        val locked = mutableStateOf(false)
        val choices = mutableListOf<Int>()
        val promoted = mutableListOf<String>()
        val added = mutableListOf<String>()
        compose.setContent {
            MaterialTheme {
                NowPlayingQueue(
                    searchOpen = false, onCloseSearch = {}, queue = rows, currentQueueIndex = 1,
                    playing = true, language = AppLanguage.ENGLISH, lyrics = null, showFileDetails = false,
                    editableQueue = true, positionMs = 0L, onPlay = { choices.add(it) }, onSeek = {},
                    onLoadThumbnail = { null }, onMoveQueueItem = { _, _ -> error("Cannot edit a live group") },
                    onRemoveQueueItem = { error("Cannot remove a voice here") },
                    onAddQueueItemToList = { added.add(it.path) }, modifier = Modifier.fillMaxSize(),
                    queueListState = rememberLazyListState(), locateTrigger = 0, onLocateCurrent = {},
                    stackState = mix, onPromote = { promoted.add(it) }, locked = locked.value,
                )
            }
        }
        compose.onNodeWithText("Primary visual").assertIsDisplayed()
        compose.onNodeWithTag("QUEUE_CURRENT_MARKER", useUnmergedTree = true).assertIsDisplayed()
        val bounds = listOf("Before", "Lead", "Harmony", "After").map {
            compose.onNodeWithText(it, useUnmergedTree = true).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        }
        assertTrue(bounds.zipWithNext().all { (a, b) -> a.bottom <= b.top })
        assertEquals(bounds.first().left, bounds.last().left, 1f)
        assertTrue(bounds[2].left > bounds[1].left)
        val initial = mix.value
        compose.runOnIdle {
            mix.value = initial.copy(slots = listOf(initial.slots.first(), initial.slots.last().copy(offsetMs = -500)))
        }
        compose.onNodeWithText("Harmony").assertIsNotEnabled()
        compose.runOnIdle { mix.value = mix.value.copy(positionMs = 501) }
        compose.onNodeWithText("Lead").performClick()
        compose.onNodeWithText("Harmony").performClick()
        compose.onNodeWithText("After").performClick()
        compose.onNodeWithText("Before").performClick()
        compose.onAllNodesWithContentDescription("Actions")[2].performClick()
        compose.onAllNodesWithContentDescription("Add to list")[0].performClick()
        compose.runOnIdle {
            assertEquals(listOf(2, 0), choices)
            assertEquals(listOf("/music/Harmony.mp4"), promoted)
            assertEquals(promoted, added)
            locked.value = true
        }
        compose.onNodeWithText("Harmony").assertIsNotEnabled()
        compose.onNodeWithText("After").assertIsNotEnabled()
        compose.onNodeWithTag("NOW_PLAYING_QUEUE_LIST").performScrollToIndex(22)
        compose.onNodeWithText("Song 19").assertIsDisplayed()
    }
}
