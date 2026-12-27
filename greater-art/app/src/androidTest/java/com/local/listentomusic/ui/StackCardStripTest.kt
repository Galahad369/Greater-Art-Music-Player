package com.local.listentomusic.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.DpSize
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

class StackCardStripTest {
    @get:Rule val compose = createComposeRule()

    @Before fun openDraft() {
        assertFalse(StackPlayback.state.value.active)
        val files = (1..8).map {
            MediaFile("/track$it.mp3", "Track $it.mp3", 60000, 1, 0, MediaKind.AUDIO)
        }
        compose.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(784.dp, 192.dp))) {
                GreaterArtTheme(ThemeMode.DARK) {
                    HorizontalPager(rememberPagerState(pageCount = { 2 })) { page ->
                        if (page == 0) {
                            StackScreen(
                                files = files, language = AppLanguage.ENGLISH, contentPadding = PaddingValues(0.dp),
                                nowPlayingPath = null, playHistory = emptyList(), onLoadThumbnail = { null },
                                savedStacks = emptyList(), onSaveStack = { _, _, _, _, _ -> }, onDeleteStack = {},
                                onLocateStackFile = { _, _, _ -> false },
                                onOpenPlayer = {}, onStartStack = { error("Reorder must not start playback") },
                                wideMixer = true,
                            )
                        } else Text("Library page")
                    }
                }
            }
        }
        compose.onNodeWithContentDescription("Add").performClick()
        compose.onNodeWithText("Select visible").performClick()
        compose.onNodeWithText("Add 8").performClick()
    }

    private fun track(n: Int) = compose.onNodeWithText("Track $n").assertIsDisplayed()
    private fun bounds(n: Int) = track(n).fetchSemanticsNode().boundsInRoot

    @Test fun stripEdgeDoesNotChangePagesButAHeaderSwipeDoes() {
        val start = bounds(4).center
        val end = bounds(1).center
        val root = compose.onRoot()
        repeat(3) {
            root.performTouchInput { swipe(start, end, durationMillis = 280L) }
            compose.waitForIdle()
        }
        track(8)
        val headerY = compose.onNode(hasText("Play together") or hasContentDescription("Play together"))
            .fetchSemanticsNode().boundsInRoot.center.y
        root.performTouchInput { swipe(start.copy(y = headerY), end.copy(y = headerY), durationMillis = 230L) }
        compose.onNodeWithText("Library page").assertIsDisplayed()
    }

    @Test fun heldCardTracksOffCenterGrabAndMovesNeighborBeforeRelease() {
        val origin = bounds(3)
        val pitch = bounds(4).left - origin.left
        val grab = origin.center.copy(x = origin.left + origin.width * .32f)
        val root = compose.onRoot()
        for (sign in listOf(-1, 1)) {
            root.performTouchInput {
                down(grab)
                advanceEventTime(700)
                moveTo(grab.copy(x = grab.x + sign * .72f * pitch))
            }
            compose.waitForIdle()
            val held = bounds(3)
            assertEquals(grab.x + sign * .72f * pitch, held.left + held.width * .32f, 2f)
            assertEquals(origin.left, bounds(3 + sign).left, 2f)
            compose.onNode(hasText("Undo") or hasContentDescription("Undo")).assertDoesNotExist()
            root.performTouchInput { cancel() }
            compose.waitForIdle()
            assertEquals(origin, bounds(3))
            assertEquals(origin.left + sign * pitch, bounds(3 + sign).left, 2f)
        }
    }

    @Test fun quickMiddleDropsFinishThePreviewInBothDirectionsAndUndo() {
        val root = compose.onRoot()
        val origin = bounds(3)
        val pitch = bounds(4).left - origin.left
        val undo = compose.onNode(hasText("Undo") or hasContentDescription("Undo"))
        for (sign in listOf(-1, 1)) {
            val neighbor = 3 + sign
            val destination = bounds(neighbor).left
            compose.mainClock.autoAdvance = false
            try {
                root.performTouchInput {
                    down(origin.center)
                    advanceEventTime(700)
                    moveTo(origin.center.copy(x = origin.center.x + sign * .72f * pitch))
                }
                compose.mainClock.advanceTimeBy(32)
                assertEquals(origin.left + sign * .72f * pitch, bounds(3).left, 2f)
                undo.assertDoesNotExist()
                root.performTouchInput { up() }
                compose.mainClock.advanceTimeBy(32)
                val remaining = sign * (bounds(neighbor).left - origin.left)
                assertTrue("The neighbor must not jump to its final slot", remaining > 1f && remaining < pitch)
                compose.mainClock.advanceTimeBy(240)
                assertEquals(destination, bounds(3).left, 2f)
                assertEquals(origin.left, bounds(neighbor).left, 2f)
            } finally {
                compose.mainClock.autoAdvance = true
            }
            undo.assertIsDisplayed().performClick()
            assertEquals(origin.left, bounds(3).left, 2f)
            assertEquals(destination, bounds(neighbor).left, 2f)
        }
    }

    @Test fun cancelledMiddleDragSettlesBackWithoutCommitting() {
        val root = compose.onRoot()
        val origin = bounds(3)
        val pitch = bounds(4).left - origin.left
        compose.mainClock.autoAdvance = false
        try {
            root.performTouchInput {
                down(origin.center)
                advanceEventTime(700)
                moveTo(origin.center.copy(x = origin.center.x + .72f * pitch))
            }
            compose.mainClock.advanceTimeBy(180)
            assertEquals(origin.left, bounds(4).left, 2f)
            val held = bounds(3).left
            assertEquals(origin.left + .72f * pitch, held, 2f)
            root.performTouchInput { cancel() }
            compose.mainClock.advanceTimeBy(80)
            val returning = bounds(3).left
            assertTrue("Cancel must animate back, not snap", returning > origin.left + 1f && returning < held - 1f)
            compose.mainClock.advanceTimeBy(240)
            assertEquals(origin.left, bounds(3).left, 2f)
            assertEquals(origin.left + pitch, bounds(4).left, 2f)
            compose.onNode(hasText("Undo") or hasContentDescription("Undo")).assertDoesNotExist()
        } finally {
            compose.mainClock.autoAdvance = true
        }
    }

    @Test fun cancellingAfterEdgeScrollReturnsThePrimaryToItsOriginalSlot() {
        val root = compose.onRoot()
        val first = bounds(1)
        val second = bounds(2)
        // The 784 dp draft shows five cards. Hold just inside the far edge.
        val edge = first.center.copy(x = bounds(5).right - 2f)
        val undo = compose.onNode(hasText("Undo") or hasContentDescription("Undo"))
        compose.mainClock.autoAdvance = false
        try {
            root.performTouchInput {
                down(first.center)
                advanceEventTime(700)
                moveTo(edge)
            }
            val heldLeft = try {
                compose.mainClock.advanceTimeBy(1_400)
                track(8) // Prove the strip actually scrolled beyond the original viewport.
                bounds(1).left
            } finally {
                root.performTouchInput { cancel() }
            }
            compose.mainClock.advanceTimeBy(80)
            val returning = bounds(1).left
            assertTrue("The lifted primary must travel back, not snap or disappear",
                returning > first.left + 1f && returning < heldLeft - 1f)
            compose.mainClock.advanceTimeBy(240)
            assertEquals(first.left, bounds(1).left, 2f)
            assertEquals(second.left, bounds(2).left, 2f)
            val marker = compose.onNodeWithContentDescription("Primary visual", useUnmergedTree = true)
            assertTrue(bounds(1).contains(marker.fetchSemanticsNode().boundsInRoot.center))
            undo.assertDoesNotExist()
        } finally {
            compose.mainClock.autoAdvance = true
        }
        // The lifted copy has no click action. Verify the real card is back.
        track(1).performClick()
        compose.onNodeWithText("Move left").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Close").performClick()
        undo.assertDoesNotExist()
    }

    @Test fun squareCardsKeepThePrimaryWhenDraggingOrUndoing() {
        val first = bounds(1)
        assertEquals(first.width, first.height, 1f)
        assertTrue(bounds(3).left > bounds(2).right && bounds(2).left > first.right)
        val distance = bounds(2).center.x - first.center.x
        val playControl = compose.onNode(hasText("Play together") or hasContentDescription("Play together"))
        val play = playControl.fetchSemanticsNode().boundsInRoot
        track(1).performTouchInput {
            down(center)
            advanceEventTime(700)
            moveTo(center.copy(x = center.x + 2 * distance))
            up()
        }
        assertTrue(bounds(1).left > bounds(2).right)
        assertEquals(first.left, bounds(2).left, 1f)
        assertTrue(bounds(1).left > bounds(3).right)
        val marker = compose.onNodeWithContentDescription("Primary visual", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue(bounds(1).contains(marker.boundsInRoot.center))
        val undo = compose.onNode(hasText("Undo") or hasContentDescription("Undo")).assertIsDisplayed()
        val undoBounds = undo.fetchSemanticsNode().boundsInRoot
        assertTrue(undoBounds.left >= play.right && undoBounds.bottom <= first.top)
        assertEquals(play, playControl.fetchSemanticsNode().boundsInRoot)
        undo.performClick()
        assertTrue(bounds(1).right < bounds(2).left)
    }

    @Test fun moveButtonsPreserveThePrimaryTrack() {
        track(1).performClick()
        compose.onNodeWithText("Move left").assertIsNotEnabled()
        compose.onNodeWithText("Move right").performClick()
        compose.onNodeWithText("Move left").assertIsDisplayed()
        compose.onNodeWithContentDescription("Undo").assertIsDisplayed().performClick()
        compose.onNodeWithText("Move left").assertIsNotEnabled()
        compose.onNodeWithText("Move right").performClick()
        compose.onNodeWithContentDescription("Close").performClick()
        assertTrue(bounds(1).left > bounds(2).right)
        val marker = compose.onNodeWithContentDescription("Primary visual", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue(bounds(1).contains(marker.boundsInRoot.center))
    }
}
