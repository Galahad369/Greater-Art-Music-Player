package com.local.listentomusic.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TimelineReadoutsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun scrubArtworkNeverPushesEitherTimestampOutOfLine() {
        val seeking = mutableStateOf(false)
        val scale = mutableStateOf(1f)
        val artwork = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888)
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, scale.value)) {
                Box(Modifier.width(288.dp)) {
                    TimelineReadouts("1:04:59", "2:35:11", seeking.value, artwork)
                }
            }
        }
        fun bounds(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot
        for (size in listOf(1f, 1.5f, 2f)) {
            compose.runOnIdle { scale.value = size; seeking.value = false }
            val start = bounds("1:04:59")
            val end = bounds("2:35:11")
            assertTrue(abs(start.center.y - end.center.y) <= 1f)
            assertTrue(start.right < end.left)
            compose.runOnIdle { seeking.value = true }
            assertEquals(start, bounds("1:04:59"))
            assertEquals(end, bounds("2:35:11"))
        }
    }
}
