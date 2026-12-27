package com.local.listentomusic.ui

import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.local.listentomusic.MainActivity
import com.local.listentomusic.data.AppBackgroundMode
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.AppPreferences
import com.local.listentomusic.data.BackgroundScaleMode
import com.local.listentomusic.data.LibraryRowSize
import com.local.listentomusic.data.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Uses production navigation and persisted preferences; never resets or rewrites user lists. */
class SettingsNavigationTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun categoryJourneyThemePersistenceLanguageAndBackStayPredictable(): Unit = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val preferences = AppPreferences(context)
        val old = preferences.current()
        preferences.setAppLanguage(AppLanguage.ENGLISH)
        preferences.setThemeMode(ThemeMode.DARK)
        val main = ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
        try {
            compose.onNodeWithContentDescription("Settings").performClick()
            for (section in SettingsSection.entries) {
                compose.onNodeWithText(section.title(AppLanguage.ENGLISH)).performScrollTo().assertIsDisplayed()
            }
            compose.onNodeWithText("Tap to expand").assertDoesNotExist()
            capture("index")
            compose.onNodeWithText("Language & appearance").performScrollTo().performClick()
            compose.onNodeWithText("Theme").assertIsDisplayed().performClick()
            compose.onNodeWithText("Light").performClick()
            compose.waitUntil(10_000) { runBlocking { preferences.current().themeMode == ThemeMode.LIGHT } }
            compose.onNodeWithText("Light").assertIsDisplayed()
            capture("appearance-light")
            compose.onNodeWithText("Language").performScrollTo().performClick()
            compose.onNodeWithText("日本語").performClick()
            compose.waitUntil(10_000) { runBlocking { preferences.current().appLanguage == AppLanguage.JAPANESE } }
            compose.onNodeWithText(SettingsSection.APPEARANCE.title(AppLanguage.JAPANESE)).assertIsDisplayed()
            compose.onNodeWithContentDescription(uiText(AppLanguage.JAPANESE, "Back", "返回")).performClick()
            compose.onNodeWithText(SettingsSection.FOLDERS.title(AppLanguage.JAPANESE)).performScrollTo().assertIsDisplayed()
            preferences.setAppLanguage(AppLanguage.ENGLISH)
            compose.onNodeWithText("Playback").performScrollTo().performClick()
            compose.onNodeWithText("ReplayGain").assertIsDisplayed()
            compose.onNodeWithText("Mini window size").performScrollTo().assertIsDisplayed()
            compose.onNodeWithContentDescription("Back").performClick()
            compose.onNodeWithText("Library & lists").performScrollTo().performClick()
            compose.onNodeWithText("Library row size").assertIsDisplayed()
            compose.onNodeWithText("Show thumbnails").assertIsDisplayed()
            capture("library")
            // Android Back returns to the category list, not out of Settings.
            main.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.onNodeWithText("Media folders").performScrollTo().performClick()
            compose.onNodeWithText("Choose folder").assertIsDisplayed()
            compose.onNodeWithContentDescription("Back").performClick()
            compose.onNodeWithText("Privacy & data").performScrollTo().performClick()
            compose.onNodeWithText("Reset app settings").performScrollTo().performClick()
            compose.onNodeWithText("Keep settings").performClick()
            assertEquals(ThemeMode.LIGHT, preferences.current().themeMode)
            compose.onNodeWithContentDescription("Back").performClick()
            compose.onNodeWithText("Developer").performScrollTo().performClick()
            compose.onNodeWithText("Developer diagnostics").assertIsDisplayed()
        } finally {
            main.close()
            preferences.setAppLanguage(old.appLanguage)
            preferences.setThemeMode(old.themeMode)
        }
    }

    @Test fun rowMiniAndBackgroundChoicesSurviveReopeningIndependently(): Unit = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferences = AppPreferences(context)
        val old = preferences.current()
        fun row(label: String) = compose.onNodeWithText(label).performScrollTo().assertIsDisplayed()
        fun choose(label: String, option: String) {
            row(label).performClick()
            compose.onNode(hasText(option) and isNotSelected()).assertIsDisplayed().performClick()
        }
        fun back() { compose.onNodeWithContentDescription("Back").performClick() }
        fun verifyChoices() {
            row("Playback").performClick()
            row("ReplayGain").assertIsOn()
            row("Mini window size").assert(hasText("Medium"))
            back()
            row("Library & lists").performClick()
            row("Library row size").assert(hasText("Large"))
            row("Show thumbnails").assertIsOff()
            row("Show file details").assertIsOn()
            back()
            row("Background").performClick()
            row("App background").assert(hasText("Liquid metal"))
            row("Background fit").assert(hasText("Fit"))
            compose.onNodeWithText("Background dimming").assertDoesNotExist()
            back()
            row("Language & appearance").performClick()
            row("Theme").assert(hasText("System"))
            back()
        }

        try {
            preferences.setAppLanguage(AppLanguage.ENGLISH)
            preferences.setThemeMode(ThemeMode.DARK)
            preferences.setLibraryRowSize(LibraryRowSize.SMALL)
            preferences.setMiniWindowSize(LibraryRowSize.SMALL)
            preferences.setReplayGainEnabled(false)
            preferences.setShowThumbnails(true)
            preferences.setShowFileDetails(false)
            preferences.setBackgroundMode(AppBackgroundMode.CURRENT_VIDEO)
            preferences.setBackgroundScaleMode(BackgroundScaleMode.CROP)
            ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use {
                compose.onNodeWithContentDescription("Settings").performClick()
                row("Playback").performClick()
                row("ReplayGain").assertIsOff().performClick()
                choose("Mini window size", "Medium")
                back()
                row("Library & lists").performClick()
                row("Library row size").assert(hasText("Small"))
                choose("Library row size", "Large")
                row("Show thumbnails").assertIsOn().performClick()
                row("Show file details").assertIsOff().performClick()
                back()
                row("Background").performClick()
                row("Background dimming")
                choose("Background fit", "Fit")
                choose("App background", "Liquid metal")
                back()
                row("Language & appearance").performClick()
                choose("Theme", "System")
                back()
                compose.waitUntil(10_000) {
                    val saved = runBlocking { preferences.current() }
                    saved.replayGainEnabled && saved.miniWindowSize == LibraryRowSize.MEDIUM &&
                        saved.libraryRowSize == LibraryRowSize.LARGE && !saved.showThumbnails &&
                        saved.showFileDetails && saved.backgroundMode == AppBackgroundMode.DEFAULT &&
                        saved.backgroundScaleMode == BackgroundScaleMode.FIT && saved.themeMode == ThemeMode.SYSTEM
                }
                verifyChoices()
            }
            // New Activity, same process: verify the rendered choices, not just DataStore.
            ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use {
                compose.onNodeWithContentDescription("Settings").performClick()
                verifyChoices()
            }
        } finally {
            preferences.setThemeMode(old.themeMode)
            preferences.setMiniWindowSize(old.miniWindowSize)
            preferences.setLibraryRowSize(old.libraryRowSize)
            preferences.setReplayGainEnabled(old.replayGainEnabled)
            preferences.setShowThumbnails(old.showThumbnails)
            preferences.setShowFileDetails(old.showFileDetails)
            preferences.setBackgroundMode(old.backgroundMode)
            preferences.setBackgroundScaleMode(old.backgroundScaleMode)
            preferences.setAppLanguage(old.appLanguage)
        }
    }

    private fun capture(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
        try {
            File(instrumentation.targetContext.getExternalFilesDir(null), "settings-$name.png")
                .outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }
}
