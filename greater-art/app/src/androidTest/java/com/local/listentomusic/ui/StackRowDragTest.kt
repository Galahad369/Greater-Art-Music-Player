package com.local.listentomusic.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.ThemeMode
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.playback.StackPlayback
import com.local.listentomusic.ui.theme.GreaterArtTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class StackRowDragTest {
    @get:Rule val compose = createComposeRule()
    private val lead = "First track with a long title that wraps onto the next line"
    private val other = "Second track"
    private val shortViewport = mutableStateOf(false)
    private val narrowViewport = mutableStateOf(false)
    private var startRequested = false
    private var started: com.local.listentomusic.playback.StackSession? = null

    @Before fun addTwoTracks() {
        assertFalse("This fixture needs an idle Stack", StackPlayback.state.value.active)
        val files = listOf(lead, other).mapIndexed { index, name ->
            MediaFile("/track$index.mp3", "$name.mp3", 60000, 1, 0, MediaKind.AUDIO)
        }
        compose.setContent {
            GreaterArtTheme(ThemeMode.DARK) {
                val short = shortViewport.value
                Box(when {
                    short -> Modifier.heightIn(max = 390.dp)
                    narrowViewport.value -> Modifier.widthIn(max = 280.dp)
                    else -> Modifier
                }) {
                    StackScreen(
                        files = files, language = AppLanguage.ENGLISH,
                        contentPadding = PaddingValues(bottom = if (short) 64.dp else 0.dp),
                        nowPlayingPath = null, playHistory = emptyList(), onLoadThumbnail = { null },
                        savedStacks = emptyList(), onSaveStack = { _, _, _, _, _ -> }, onDeleteStack = {},
                        onLocateStackFile = { _, _, _ -> false },
                        onOpenPlayer = {},
                        onStartStack = {
                            check(startRequested) { "Reordering must not start playback" }
                            started = it
                            false
                        },
                    )
                    if (short) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(64.dp).testTag("Dock"))
                }
            }
        }
        compose.onNodeWithText("Add").performClick()
        compose.onNodeWithText("Select visible").performClick()
        compose.onNodeWithText("Add 2").performClick()
        assertBefore(lead, other)
    }

    private fun title(name: String) = compose.onNodeWithText(name, useUnmergedTree = true)

    private fun assertBefore(first: String, second: String) {
        val firstBounds = title(first).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val secondBounds = title(second).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("$first should precede $second", firstBounds.bottom < secondBounds.top)
    }

    private fun dragTo(source: SemanticsNodeInteraction, target: String, grip: Boolean = false) {
        val targetBounds = compose.onNodeWithText(target).fetchSemanticsNode().boundsInRoot
        val sourceY = source.fetchSemanticsNode().boundsInRoot.center.y
        source.performTouchInput {
            // A drop just inside the next header catches assumptions about a fixed grip inset.
            val targetY = if (grip) targetBounds.top + 1.dp.toPx() else targetBounds.center.y
            val start = if (grip) Offset(21.dp.toPx(), center.y) else center
            down(start)
            advanceEventTime(700)
            moveTo(start + Offset(0f, targetY - sourceY))
            up()
        }
    }

    @Test fun titleLongPressMovesTheTrackButTapStillExpandsControls() {
        dragTo(title(lead), other)
        assertBefore(other, lead)
        compose.onNodeWithText("Move up").assertDoesNotExist()
        compose.onNodeWithText("Undo").performClick()
        assertBefore(lead, other)
        title(lead).performTouchInput { click(center) }
        compose.onNodeWithText("Move down").assertIsDisplayed()
    }

    @Test fun expandedReorderControlsClearThePlayerOnShortScreens() {
        compose.runOnIdle { shortViewport.value = true }
        title(other).assertIsDisplayed().performTouchInput { click(center) }
        val dockTop = compose.onNodeWithTag("Dock").fetchSemanticsNode().boundsInRoot.top
        val right = compose.onNodeWithText("Move down")
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Reorder buttons must have clearance above the player", right.bottom < dockTop)
    }

    @Test fun cancelledPortraitDragRestoresTheOriginalOrder() {
        val destination = title(other).fetchSemanticsNode().boundsInRoot.center
        val origin = title(lead).fetchSemanticsNode().boundsInRoot.center
        title(lead).performTouchInput {
            down(center)
            advanceEventTime(700)
            moveTo(center + Offset(0f, destination.y - origin.y))
            cancel()
        }
        assertBefore(lead, other)
        compose.onNodeWithText("Undo").assertDoesNotExist()
    }

    @Test fun visualOrderDoesNotChangeTheMixOrItsPrimary() {
        dragTo(title(lead), other)
        assertBefore(other, lead)
        compose.runOnIdle { startRequested = true }
        compose.onNodeWithText("Play together").performClick()
        compose.runOnIdle {
            val mix = requireNotNull(started)
            assertEquals(listOf("/track0.mp3", "/track1.mp3"), mix.slots.map { it.file.path })
            assertEquals("/track0.mp3", mix.primaryPath)
        }
    }

    @Test fun gripStillMovesTheTrack() {
        // Use the merged clickable header; the grip is 12dp inset and 18dp wide.
        dragTo(compose.onNodeWithText(lead), other, grip = true)
        assertBefore(other, lead)
    }

    @Test fun twoTrailingButtonsDoNotShiftTheDragOrigin() {
        dragTo(title(lead), other)
        compose.runOnIdle { narrowViewport.value = true }
        assertBefore(other, lead)
        val edit = compose.onNodeWithContentDescription("Manual offset").fetchSemanticsNode().boundsInRoot
        val remove = compose.onAllNodesWithContentDescription("Remove track")[0].fetchSemanticsNode().boundsInRoot
        assertTrue("The edit and remove controls must be stacked", edit.bottom <= remove.top + 1f)
        // Drop the short companion just inside the next row, not in its middle.
        dragTo(compose.onNodeWithText(other), lead, grip = true)
        assertBefore(lead, other)
    }

    @Test fun trailingActionsDoNotStartReorders() {
        dragTo(compose.onNodeWithContentDescription("Manual offset"), lead)
        assertBefore(lead, other)
        dragTo(compose.onAllNodesWithContentDescription("Remove track")[1], lead)
        assertBefore(lead, other)
        compose.onNodeWithText("Undo").assertDoesNotExist()
    }
}
