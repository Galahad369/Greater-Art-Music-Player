package com.local.listentomusic.ui

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.local.listentomusic.PlaybackUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PlayFeedbackTest {
    @get:Rule val compose = createComposeRule()

    @Test fun holdCancelAndRapidTapsKeepTheSamePlayTarget() {
        var calls = 0
        compose.setContent {
            PlayerBottomControls(PlaybackUiState(), {}, {}, { calls++ }, {}, {}, { false }, {})
        }
        val play = compose.onNodeWithTag("PLAY_PAUSE_BUTTON").assertHasClickAction()
        val initial = play.fetchSemanticsNode().boundsInRoot
        play.performTouchInput { down(center) }
        compose.waitForIdle()
        assertEquals(initial, play.fetchSemanticsNode().boundsInRoot)
        compose.runOnIdle { assertEquals(0, calls) }
        play.performTouchInput { cancel() }
        compose.runOnIdle { assertEquals(0, calls) }
        play.performTouchInput { repeat(3) { click() } }
        compose.runOnIdle { assertEquals(3, calls) }
        assertEquals(initial, play.fetchSemanticsNode().boundsInRoot)
    }
}
