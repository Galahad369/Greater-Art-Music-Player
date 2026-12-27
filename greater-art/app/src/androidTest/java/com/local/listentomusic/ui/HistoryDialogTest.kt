package com.local.listentomusic.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.local.listentomusic.LibraryStatus
import com.local.listentomusic.LibraryUiState
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.PlayHistoryEntry
import com.local.listentomusic.data.ThemeMode
import com.local.listentomusic.data.UserPreferences
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.ui.theme.GreaterArtTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HistoryDialogTest {
    @get:Rule val compose = createComposeRule()

    private val song = MediaFile(
        "/folder/old.mp3", "Edited.v2", 20_000, 1, 0, MediaKind.AUDIO,
        artist = "Quartet", hasLocalTitle = true,
    )
    private val history = mutableStateOf(listOf(PlayHistoryEntry(song.path, 1_700_000_000_000)))
    private val recording = mutableStateOf(false)
    private var cleared = 0

    private fun showHeader(scale: Float = 1f) {
        compose.setContent {
            val density = Density(LocalDensity.current.density, scale)
            CompositionLocalProvider(LocalDensity provides density) {
                GreaterArtTheme(ThemeMode.DARK) {
                    Box(Modifier.width(320.dp)) {
                        LibraryTopBar(
                            appName = "Greater Art",
                            state = LibraryUiState(LibraryStatus.READY, emptyList(), query = "zzz", targetPath = "/"),
                            preferences = UserPreferences(appLanguage = AppLanguage.ENGLISH, playHistoryEnabled = recording.value),
                            playHistory = history.value,
                            onRefresh = {},
                            onPlayHistoryEnabled = { recording.value = it },
                            onClearPlayHistory = { cleared++; history.value = emptyList() },
                            onSortChange = {},
                            onOpenSettings = {},
                            fullLibrary = listOf(song),
                        )
                    }
                }
            }
        }
    }

    @Test fun largeTextKeepsAllActionsBelowTheIdentityAndRecordingIsOptIn() {
        history.value = emptyList()
        showHeader(scale = 1.6f)
        val count = compose.onNodeWithText("0 files • offline").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        listOf("Settings", "Play history", "Scan again", "Sort").forEach {
            val button = compose.onNodeWithContentDescription(it).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue(button.top >= count.bottom)
        }
        compose.onNodeWithContentDescription("Play history").performClick()
        compose.onNodeWithText("Record locally").assertIsOff().performClick().assertIsOn()
        compose.onNodeWithText("No local play history").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Burn history").assertDoesNotExist()
    }

    @Test fun searchUsesFullLibraryAndOnlyConfirmCanEraseHistory() {
        showHeader()
        compose.onNodeWithContentDescription("Play history").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Edited.v2").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Search").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("folder")
        compose.onNodeWithText("No matches").assertIsDisplayed()
        compose.onNodeWithContentDescription("Burn history").assertDoesNotExist()
        compose.onNodeWithContentDescription("Clear filter").performClick()
        compose.onNodeWithText("Edited.v2").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Burn history").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { assertEquals(0, cleared) }
        compose.onNodeWithContentDescription("Burn history").performClick()
        compose.onNodeWithText("Burn history").performClick()
        compose.runOnIdle { assertEquals(1, cleared) }
        compose.onNodeWithText("No local play history").assertIsDisplayed()
    }
}
