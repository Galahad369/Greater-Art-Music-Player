package com.local.listentomusic.playback

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class StackPictureReviewerTest {
    private val duration = 72_000_000L
    private val windows = stackPictureWindows(duration, StackPictureSearch.QUICK)
    private fun film(fps: Int, shiftUs: Long = 0, commonCuts: Boolean = false, seed: Int = 23,
        changeMiddle: Boolean = false): List<StackPictureFrame> {
        val cache = mutableMapOf<Int, FloatArray>()
        return List(72 * fps) { i ->
            val time = i * 1_000_000L / fps
            val index = (i * 24 / fps) / if (commonCuts) 8 else 7
            val key = if (changeMiddle && time in 24_000_000L until 48_000_000L) index + 5000 else index
            val image = cache.getOrPut(key) {
                val r = Random(seed * 1009 + key)
                FloatArray(256) { r.nextInt(24, 225).toFloat() }
            }
            stackPictureFrame(time + shiftUs, image, if (i == 0) null else ((i - 1) * 1_000_000L / fps + shiftUs))!!
        }
    }

    private fun review(leader: List<StackPictureFrame>, other: List<StackPictureFrame>): StackPictureSuggestion? {
        fun within(frames: List<StackPictureFrame>, ranges: List<StackPictureWindow>) =
            frames.filter { f -> ranges.any { f.timeUs >= it.startUs && f.timeUs < it.endUs } }
        val reviewer = StackPictureReviewer(within(leader, windows), windows, StackPictureSearch.QUICK) {}
        return reviewer.review(within(other, stackPictureCompanionWindows(windows, duration, StackPictureSearch.QUICK)))
    }

    @Test fun samePicturesAtDifferentCadencesOfferOnlyApproximateTiming() {
        val match = requireNotNull(review(film(24), film(30)))
        assertTrue(match.optional)
        assertEquals(0.0, match.timing.offsetUs, 1.0)
        assertNull(review(film(24), film(30, seed = 941)))
        assertNull(review(film(24), film(30, changeMiddle = true)))
    }

    @Test fun mixedFrameRatesCanHaveARealOffsetInEitherDirection() {
        for (shift in listOf(-233_333L, 433_333L)) {
            val match = requireNotNull(review(film(24, commonCuts = true), film(30, shift, commonCuts = true)))
            assertFalse(match.optional)
            assertEquals(shift.toDouble(), match.timing.offsetUs, 2.0)
        }
    }

    @Test fun samplerReportsRealPredecessorEvenWhenAFrameIsDropped() {
        val seen = mutableListOf<Pair<Long, Long?>>()
        val sampler = StackPictureNearestSampler(30, 90_000L) { time, _, previous -> seen += time to previous }
        for (i in 0..5) sampler.offer(i * 1_000_000L / 60, floatArrayOf(i.toFloat()))
        sampler.finish()
        assertEquals(listOf(0L to null, 33_333L to 16_666L, 66_666L to 50_000L), seen)
    }

    @Test fun defaultApplyCannotIncludeAnAlternativeOrAnUnknownPath() {
        val regular = StackAlignment(211, 1.0, true)
        val approx = StackAlignment(0, 1.0, true)
        val pending = StackAlignmentProgress(method = StackAlignmentMethod.PICTURE, proposal = mapOf("a" to regular),
            pictureAlternatives = mapOf("b" to StackPictureAlternative(approx, 12_500.0)))
        assertEquals(mapOf("a" to regular), pending.timingsForApply(emptySet()))
        assertEquals(mapOf("a" to regular), pending.timingsForApply(setOf("missing")))
        assertEquals(mapOf("a" to regular, "b" to approx), pending.timingsForApply(setOf("b", "missing")))
        assertEquals(mapOf("a" to regular), pending.copy(method = StackAlignmentMethod.SOUND).timingsForApply(setOf("b")))
        assertTrue(pending.copy(applied = true).timingsForApply(setOf("b")).isEmpty())
    }
}
