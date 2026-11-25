package com.local.listentomusic.data

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnavailablePlaybackResumeTest {
    @Test fun emptyStartupSaveKeepsResumeButAnExplicitQueueClearDoesNot() = runBlocking {
        // Use the test package's storage. Do not read or replace production preferences.
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val fixture = instrumentation.context.applicationContext ?: instrumentation.context
        require(fixture.packageName != instrumentation.targetContext.packageName)
        val prefs = AppPreferences(fixture)
        val before = prefs.current()
        try {
            prefs.savePlayback("content://fixture/document/only", 1_234L, 1f, 0)
            prefs.savePlayback(null, 0L, 1.25f, 2, keepResume = true)
            val kept = prefs.current()
            assertEquals("content://fixture/document/only", kept.lastPath)
            assertEquals(1_234L, kept.lastPositionMs)
            assertEquals(1.25f, kept.playbackSpeed, 0f)
            assertEquals(2, kept.repeatMode)
            prefs.savePlayback(null, 0L, 1f, 0, keepResume = false)
            assertNull(prefs.current().lastPath)
            assertEquals(0L, prefs.current().lastPositionMs)
        } finally {
            prefs.savePlayback(before.lastPath, before.lastPositionMs, before.playbackSpeed, before.repeatMode)
        }
    }
}
