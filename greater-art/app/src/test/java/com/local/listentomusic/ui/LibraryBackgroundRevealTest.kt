package com.local.listentomusic.ui

import com.local.listentomusic.data.BackgroundScaleMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryBackgroundRevealTest {
    @Test fun chosenCropSurvivesReversalAcrossThePagerMidpoint() {
        val pan = WallpaperPanState(1)
        pan.setPosition(.78f)
        assertEquals(.89f, pan.positionAt(1, .5f), .001f)
        assertEquals(.89f, pan.positionAt(2, -.5f), .001f)
        assertEquals(.78f, pan.positionAt(1, 0f), .001f)
        assertEquals(0f, pan.positionAt(0, 0f), .001f)
        assertEquals(1f, pan.positionAt(2, 0f), .001f)
        assertEquals(.5f, WallpaperPanState(1).position, .001f)
    }

    @Test fun partialRevealAllowsHorizontalDragWithoutChangingFitMode() {
        org.junit.Assert.assertFalse(canPanRevealedWallpaper(0f))
        assertTrue(canPanRevealedWallpaper(.1f))
        assertTrue(canPanRevealedWallpaper(1f))
        val state = WallpaperPanState()
        state.dragBy(100f, 400f, BackgroundScaleMode.FIT)
        assertEquals(.75f, state.position, .001f)
        state.dragBy(-200f, 400f, BackgroundScaleMode.FIT)
        assertEquals(.25f, state.position, .001f)
    }
    @Test
    fun snapThresholdFavorsEasyRevealWithoutAccidentalTinyPulls() {
        assertEquals(0f, libraryBackgroundRevealTarget(0f), 0f)
        assertEquals(0f, libraryBackgroundRevealTarget(0.179f), 0f)
        assertEquals(1f, libraryBackgroundRevealTarget(0.18f), 0f)
        assertEquals(1f, libraryBackgroundRevealTarget(1f), 0f)
    }

    @Test
    fun upwardWallpaperDragAlwaysChoosesCollapse() {
        assertEquals(0f, libraryBackgroundRecoveryTarget(-1f, 0.95f), 0f)
        assertEquals(0f, libraryBackgroundRecoveryTarget(-200f, 0.80f), 0f)
        assertEquals(1f, libraryBackgroundRecoveryTarget(1f, 0.80f), 0f)
        assertEquals(1f, libraryBackgroundRecoveryTarget(1f, 0.20f), 0f)
    }

    @Test
    fun flingDirectionWinsOverCurrentFraction() {
        assertEquals(0f, libraryBackgroundFlingTarget(-20f, 0.95f), 0f)
        assertEquals(1f, libraryBackgroundFlingTarget(20f, 0.05f), 0f)
        assertEquals(0f, libraryBackgroundFlingTarget(0f, 0.10f), 0f)
        assertEquals(1f, libraryBackgroundFlingTarget(0f, 0.50f), 0f)
    }

    @Test
    fun wallpaperGestureLocksToTheDominantAxisAfterTouchSlop() {
        assertNull(wallpaperGestureAxis(2f, 3f, 8f))
        assertEquals(WallpaperGestureAxis.HORIZONTAL, wallpaperGestureAxis(12f, 4f, 8f))
        assertEquals(WallpaperGestureAxis.VERTICAL, wallpaperGestureAxis(4f, -12f, 8f))
    }

    @Test
    fun closedSheetFollowsPagerButAnyRevealFreezesWallpaperFraming() {
        assertTrue(shouldSyncWallpaperPanToPager(0f))
        assertTrue(shouldSyncWallpaperPanToPager(0.001f))
        org.junit.Assert.assertFalse(shouldSyncWallpaperPanToPager(0.002f))

        val state = WallpaperPanState()
        state.setPosition(-2f)
        assertEquals(0f, state.position, 0f)
        state.setPosition(2f)
        assertEquals(1f, state.position, 0f)
    }

    @Test
    fun wallpaperPanDirectionMatchesCropAndFitInteraction() {
        val crop = WallpaperPanState()
        crop.dragBy(-100f, 400f, BackgroundScaleMode.CROP)
        assertEquals(0.75f, crop.position, 0.001f)
        crop.center()
        assertEquals(0.5f, crop.position, 0f)
        val fit = WallpaperPanState()
        fit.dragBy(-100f, 400f, BackgroundScaleMode.FIT)
        assertEquals(0.25f, fit.position, 0.001f)
    }

    @Test
    fun revealTranslatesContentWithoutResizingBackground() {
        assertEquals(0f, libraryBackgroundRevealOffsetPx(0f, 1000f), 0f)
        assertEquals(500f, libraryBackgroundRevealOffsetPx(0.5f, 1000f), 0f)
        assertEquals(1000f, libraryBackgroundRevealOffsetPx(1f, 1000f), 0f)
        assertEquals(1000f, libraryBackgroundRevealOffsetPx(2f, 1000f), 0f)
        assertEquals(0f, libraryBackgroundRevealOffsetPx(-1f, 1000f), 0f)
        assertEquals(0f, libraryBackgroundRevealOffsetPx(0.5f, -1f), 0f)
    }

    @Test
    fun revealCanMoveTheEntireSheetOffScreenOnEveryViewport() {
        assertEquals(1000f, libraryBackgroundRevealMaxPx(1000f, 240f), 0f)
        assertEquals(500f, libraryBackgroundRevealMaxPx(500f, 240f), 0f)
        assertEquals(300f, libraryBackgroundRevealMaxPx(300f, 240f), 0f)
        assertEquals(0f, libraryBackgroundRevealMaxPx(0f, 240f), 0f)
    }

    @Test
    fun revealGeometryAndLightScrimStayBounded() {
        assertTrue(LIBRARY_BACKGROUND_REVEAL_MIN_DP > 0f)
        assertTrue(LIBRARY_BACKGROUND_REVEAL_VIEWPORT_FRACTION in 0f..1f)
        assertTrue(LIBRARY_BACKGROUND_REVEAL_VIEWPORT_CAP_FRACTION in 0f..1f)
        assertTrue(LIBRARY_BACKGROUND_REVEAL_VIEWPORT_CAP_FRACTION >= LIBRARY_BACKGROUND_REVEAL_VIEWPORT_FRACTION)
        assertTrue(LIBRARY_BACKGROUND_REVEAL_SNAP_THRESHOLD in 0f..1f)
        assertEquals(0.94f, libraryBackgroundContentAlpha(lightPalette = true), 0f)
        assertEquals(0f, libraryBackgroundContentAlpha(lightPalette = false), 0f)
    }
}
