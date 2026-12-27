package com.local.listentomusic.ui

import android.content.Intent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import kotlin.math.roundToInt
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

    @Test fun pagerFollowsTheFingerAndReturnsToTheSamePixels() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use {
            val root = compose.onRoot()
            val labels = listOf("Stack", "All songs", "Nodes")
            val tabs = labels.map { label ->
                compose.onNode(hasContentDescription(label) and (isSelected() or isNotSelected()))
            }
            compose.waitUntil(10_000) { compose.onNodeWithText("Choose a music folder").isDisplayed() }
            val initial = tabs.map { it.assertIsDisplayed().fetchSemanticsNode().boundsInRoot }
            val mid = initial[1]
            val samples = mutableListOf<Int>()
            val returns = mutableListOf<Int>()
            var baseline: IntArray? = null

            fun sample(expectedPage: Int? = null) {
                compose.waitForIdle()
                val boxes = tabs.map { it.fetchSemanticsNode().boundsInRoot }
                assertEquals("Drag must not move the tabs", initial, boxes)
                val frame = root.captureToImage().asAndroidBitmap()
                val width = frame.width
                val height = mid.height.roundToInt()
                val pixels = IntArray(width * height)
                try {
                    frame.getPixels(pixels, 0, width, 0, mid.top.roundToInt(), width, height)
                } finally {
                    frame.recycle()
                }
                // Measure the painted underline independently of the pager's selected state.
                val line = (height - 2) * width
                val lit = (0 until width).filter { android.graphics.Color.green(pixels[line + it]) > 120 }
                check(lit.size in (mid.width * .12f).roundToInt()..(mid.width * .5f).roundToInt()) {
                    "Unexpected underline width: ${lit.size} of ${mid.width}"
                }
                check(lit.last() - lit.first() + 1 == lit.size) { "Disconnected underline" }
                val center = (lit.first() + lit.last() + 1) / 2
                samples += center
                if (expectedPage == null) return
                tabs.forEachIndexed { index, tab ->
                    if (index == expectedPage) tab.assertIsSelected() else tab.assertIsNotSelected()
                }
                assertEquals("Underline on ${labels[expectedPage]}", boxes[expectedPage].center.x, center.toFloat(), 2f)
                if (expectedPage == 1) {
                    val first = baseline
                    if (first == null) baseline = pixels else {
                        val changed = pixels.indices.count { pixels[it] != first[it] }
                        returns += changed
                        assertEquals("Resting Library tab strip changed", 0, changed)
                    }
                }
            }

            fun library() = compose.onNodeWithText("Choose a music folder").assertIsDisplayed()
            fun swipeTo(index: Int, left: Boolean) {
                root.performTouchInput {
                    val a = percentOffset(.18f, .65f)
                    val b = percentOffset(.82f, .65f)
                    if (left) swipe(b, a, 350L) else swipe(a, b, 350L)
                }
                sample(index)
            }

            sample(1)
            root.performTouchInput { down(percentOffset(.8f, .65f)) }
            for (x in listOf(.62f, .42f, .62f)) {
                root.performTouchInput { moveTo(percentOffset(x, .65f), delayMillis = 80L) }
                sample()
            }
            root.performTouchInput {
                moveTo(percentOffset(.8f, .65f), delayMillis = 80L)
                advanceEventTime(200L)
                up()
            }
            sample(1)
            library()
            check(samples[0] < samples[1] && samples[1] < samples[2] &&
                samples[2] > samples[3] && samples[3] > samples[4]) { "Drag reversal: $samples" }
            swipeTo(2, left = true)
            compose.waitUntil(10_000) { compose.onNodeWithText(
                "Your library is empty. Add media in Download, then refresh Library.").isDisplayed() }
            swipeTo(1, left = false)
            library()
            swipeTo(0, left = false)
            compose.onNodeWithContentDescription("Saved Stacks").assertIsDisplayed()
            swipeTo(1, left = true)
            library()

            compose.onNodeWithContentDescription("Settings").performClick()
            compose.onNodeWithText("Playback").performScrollTo().performClick()
            compose.waitForIdle()
            val axis = SemanticsProperties.VerticalScrollAxisRange
            val list = compose.onNode(SemanticsMatcher.keyIsDefined(axis))
            fun scroll() = list.fetchSemanticsNode().config[axis].value()
            val top = scroll()
            list.performTouchInput { swipeUp() }
            compose.waitForIdle()
            val bottom = scroll()
            check(bottom > top) { "Playback settings did not scroll up" }
            list.performTouchInput { swipeDown() }
            compose.waitForIdle()
            check(scroll() < bottom) { "Playback settings did not scroll down" }
            compose.onNodeWithText("ReplayGain").assertIsDisplayed()
            InstrumentationRegistry.getArguments().getString("gaReceipt")?.let { id ->
                android.util.Log.i("GreaterArtMotion", id + " " + (samples + returns).joinToString(" "))
            }
        }
    }

    @androidx.test.filters.SdkSuppress(minSdkVersion = 30)
    @Test fun cancelRealFolderPickerKeepsSettingsAndNoGrants() {
        org.junit.Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("gaDisposableFolders") == "true")
        val instrument = InstrumentationRegistry.getInstrumentation()
        val context = instrument.targetContext
        val prefs = AppPreferences(context)
        fun noFolderAccess() {
            check(!android.os.Environment.isExternalStorageManager())
            check(context.contentResolver.persistedUriPermissions.isEmpty())
            check(runBlocking { prefs.current().scopedMediaTreeUri } == null)
        }
        fun foreground() = instrument.uiAutomation.rootInActiveWindow?.packageName?.toString()
        val pickers = setOf("com.android.documentsui", "com.google.android.documentsui")
        noFolderAccess()
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use { scenario ->
            compose.onNodeWithContentDescription("Settings").performClick()
            compose.onNodeWithText("Media folders").performScrollTo().performClick()
            compose.onNodeWithText("No folder selected").assertIsDisplayed()
            val tree = instrument.addMonitor(android.content.IntentFilter(Intent.ACTION_OPEN_DOCUMENT_TREE), null, false)
            try {
                compose.onNodeWithText("Choose folder").assertIsDisplayed().performClick()
                compose.waitUntil(15_000) { foreground() in pickers }
                assertEquals("Open the system tree picker once", 1, tree.hits)
                check(foreground() in pickers)
                check(instrument.uiAutomation.performGlobalAction(
                    android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK,
                )) { "Android Files did not accept Back" }
            } finally {
                instrument.removeMonitor(tree)
            }
            compose.waitUntil(15_000) {
                scenario.state == androidx.lifecycle.Lifecycle.State.RESUMED && foreground() == context.packageName
            }
            compose.onNodeWithText("Media folders").assertIsDisplayed()
            compose.onNodeWithText("No folder selected").assertIsDisplayed()
            compose.onNodeWithText("Choose folder").assertIsDisplayed()
            compose.onNodeWithText("Preview").assertDoesNotExist()
            compose.onNodeWithText("Revoke").assertDoesNotExist()
            noFolderAccess()
        }
    }

    @androidx.test.filters.SdkSuppress(minSdkVersion = 30)
    @Test fun exclusionsRejectTraversalSaveRelativeNamesAndUndoFromTheRow() {
        org.junit.Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("gaDisposableFolders") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = AppPreferences(context)
        fun exclusions() = runBlocking { prefs.current().excludedFolders }
        check(exclusions().isEmpty())
        check(!android.os.Environment.isExternalStorageManager())
        check(context.contentResolver.persistedUriPermissions.isEmpty())
        val canonical = "QA/Artist"
        try {
            ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use {
                compose.onNodeWithContentDescription("Settings").performClick()
                compose.onNodeWithText("Media folders").performScrollTo().performClick()
                val field = compose.onNode(hasSetTextAction())
                val exclude = compose.onNodeWithText("Exclude folder")
                field.performScrollTo().performTextReplacement("QA/../Artist")
                compose.onNodeWithText("Use a relative folder path without . or .. or :")
                    .performScrollTo().assertIsDisplayed()
                exclude.performScrollTo().assertIsNotEnabled()
                check(exclusions().isEmpty())
                field.performScrollTo().performTextReplacement(" QA\\Artist/ ")
                exclude.performScrollTo().assertIsEnabled().performClick()
                compose.waitUntil(10_000) { exclusions() == listOf(canonical) }
                compose.onNodeWithContentDescription("Back").performClick()
                compose.onNodeWithText("Media folders").performScrollTo().performClick()
                val row = compose.onNodeWithText(canonical)
                row.performScrollTo().assertIsOn().performClick()
                compose.waitUntil(10_000) { exclusions().isEmpty() }
                compose.waitUntil(10_000) { compose.onAllNodesWithText(canonical).fetchSemanticsNodes().isEmpty() }
                row.assertDoesNotExist()
                check(!android.os.Environment.isExternalStorageManager())
                check(context.contentResolver.persistedUriPermissions.isEmpty())
            }
        } finally {
            if (canonical in exclusions()) runBlocking { prefs.setFolderExcluded(canonical, false) }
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
