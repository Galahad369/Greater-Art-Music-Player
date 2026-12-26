package com.local.listentomusic.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.StackAudioSide
import com.local.listentomusic.playback.StackSlot
import org.junit.Rule
import org.junit.Test

class StackAudioPositionTest {
    @get:Rule val compose = createComposeRule()
    private val track = StackSlot(MediaFile("a", "Miku", 1000, 0, 0, MediaKind.AUDIO))

    @Test fun chooseEitherEarAndRestoreStereo() {
        compose.setContent {
            var position by remember { mutableStateOf(StackAudioSide.STEREO) }
            StackAudioPosition(track.copy(side = position), AppLanguage.ENGLISH) { position = it }
        }
        fun option(side: String) = compose.onNodeWithContentDescription("Miku, Audio position: $side")
        option("Stereo").assertIsSelected()
        for (side in listOf("Left", "Right", "Stereo")) option(side).performClick().assertIsSelected()
    }

    @Test fun unsupportedOutputDoesNotPretendItIsPanned() {
        compose.setContent {
            StackAudioPosition(track.copy(side = StackAudioSide.LEFT, sideAvailable = false), AppLanguage.ENGLISH) {}
        }
        compose.onNodeWithContentDescription("Miku, Audio position: Stereo").assertIsSelected()
        compose.onNodeWithContentDescription("Miku, Audio position: Left").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Miku, Audio position: Right").assertIsNotEnabled()
    }
}
