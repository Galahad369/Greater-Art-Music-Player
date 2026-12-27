package com.local.listentomusic.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.LocalPlaylist
import com.local.listentomusic.data.ThemeMode
import com.local.listentomusic.ui.theme.GreaterArtTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsClarityTest {
    @get:Rule val compose = createComposeRule()

    @Test fun stackLoopAndOrdinaryRepeatChoicesDispatchSeparateCommands() {
        val state = mutableStateOf(PlaybackUiState(
            stackCount = 4, isPlaying = false, repeatMode = Player.REPEAT_MODE_ALL,
        ))
        val loops = mutableListOf<Boolean>()
        val cycles = mutableListOf<Pair<Int, Boolean>>()
        compose.setContent { GreaterArtTheme(ThemeMode.DARK) {
            PlaybackCycleSetting(AppLanguage.ENGLISH, state.value,
                onPlaybackCycle = { mode, random ->
                    cycles += mode to random
                    state.value = state.value.copy(repeatMode = mode, shuffleEnabled = random)
                },
                onStackLoop = { enabled ->
                    loops += enabled
                    state.value = state.value.copy(
                        repeatMode = if (enabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF,
                    )
                },
            )
        } }
        compose.onNodeWithText("Repeat").assertDoesNotExist()
        val loop = compose.onNodeWithText("Loop whole Stack")
        compose.onNodeWithText("Restart all tracks when the Stack ends.").assertIsDisplayed()
        loop.assertIsOn().performClick()
        compose.runOnIdle { state.value = state.value.copy(isPlaying = true) }
        loop.assertIsOff().performClick()
        loop.assertIsOn()
        compose.runOnIdle {
            assertEquals(listOf(false, true), loops)
            assertTrue(cycles.isEmpty())
            state.value = state.value.copy(stackCount = 0, repeatMode = Player.REPEAT_MODE_OFF)
        }
        loop.assertDoesNotExist()
        val choices = listOf(
            "Random" to (Player.REPEAT_MODE_ALL to true),
            "Loop all" to (Player.REPEAT_MODE_ALL to false),
            "Loop 1" to (Player.REPEAT_MODE_ONE to false),
            "Off" to (Player.REPEAT_MODE_OFF to false),
        )
        var current = "Off"
        choices.forEach { (label, _) ->
            compose.onNodeWithText("Repeat").performClick()
            compose.onNode(hasText(current) and isSelected()).assertIsDisplayed()
            compose.onNode(hasText(label) and isNotSelected()).performClick()
            compose.onNodeWithText(label).assertIsDisplayed()
            current = label
        }
        compose.runOnIdle {
            assertEquals(choices.map { it.second }, cycles)
            assertEquals(2, loops.size)
        }
    }

    @Test fun choiceShowsCurrentValueAndCancelDoesNotWrite() {
        val selected = mutableStateOf("Dark")
        var writes = 0
        compose.setContent { GreaterArtTheme(ThemeMode.DARK) {
            ChoiceSetting("Theme", "Choose an appearance", listOf("Dark", "Light"), selected.value,
                { it }, { selected.value = it; writes++ })
        } }
        compose.onNodeWithText("Dark").assertIsDisplayed()
        compose.onNodeWithText("Light").assertDoesNotExist()
        compose.onNodeWithText("Theme").assertHasClickAction().assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { assertEquals(0, writes) }
        compose.onNodeWithText("Theme").performClick()
        compose.onNodeWithText("Light").assertIsNotSelected().performClick()
        compose.onNodeWithText("Light").assertIsDisplayed()
        compose.runOnIdle { assertEquals("Light", selected.value); assertEquals(1, writes) }
    }

    @Test fun selectingCurrentChoiceStillInvokesItsExistingActionExactlyOnce() {
        var calls = 0
        compose.setContent { GreaterArtTheme(ThemeMode.DARK) {
            ChoiceSetting("Background", "Custom file", listOf("Image", "Video"), "Image", { it }, { calls++ })
        } }
        compose.onNodeWithText("Background").performClick()
        compose.onNode(hasText("Image") and isSelected()).performClick()
        compose.runOnIdle { assertEquals(1, calls) }
        compose.onNodeWithText("Cancel").assertDoesNotExist()
    }

    @Test fun translatedDialogAndLargeFontKeepSingleAccessibleActions() {
        compose.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(320.dp, 640.dp)) then
                DeviceConfigurationOverride.FontScale(2f)) {
                GreaterArtTheme(ThemeMode.LIGHT) {
                    ChoiceSetting("文字字型", "選擇整個應用程式使用的字型。", listOf("系統", "等寬"), "系統",
                        { it }, {}, language = AppLanguage.TRADITIONAL_CHINESE)
                }
            }
        }
        compose.onNodeWithText("文字字型").assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithText("等寬").assertIsDisplayed().assertHasClickAction().assertHeightIsAtLeast(48.dp)
        compose.onNodeWithText("取消").assertIsDisplayed().performClick()
    }

    @Test fun playlistActionsNoLongerSqueezeItsTitleAndRemain48Dp() {
        val name = "Very long playlist — 很長的播放清單名稱"
        var calls = 0
        compose.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(320.dp, 640.dp)) then
                DeviceConfigurationOverride.FontScale(2f)) {
                GreaterArtTheme(ThemeMode.DARK) { Column {
                    SettingsPlaylistRow(LocalPlaylist(id = "test", name = name, paths = listOf("/one.mp3")),
                        AppLanguage.ENGLISH, { calls++ }, { calls++ }, { calls++ }, { calls++ })
                } }
            }
        }
        val titleBounds = compose.onNodeWithText(name).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        for (action in listOf("Play", "Share playlist", "Rename", "Delete")) {
            val button = compose.onNodeWithContentDescription("$action: $name")
                .assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
            assertTrue(button.fetchSemanticsNode().boundsInRoot.top >= titleBounds.bottom)
            button.performClick()
        }
        compose.runOnIdle { assertEquals(4, calls) }
    }
}
