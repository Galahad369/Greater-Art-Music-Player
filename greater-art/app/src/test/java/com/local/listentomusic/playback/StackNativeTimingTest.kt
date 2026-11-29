package com.local.listentomusic.playback

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StackNativeTimingTest {
    @Test fun continuousRepeatingAttacksCannotEstablishOneOffset() {
        val rate = 44_100
        fun attacks(shift: Int) = stackNativeAttack(FloatArray(rate * 2 / 5) { i ->
            when (Math.floorMod(i - shift, 704)) {
                0 -> 1f
                1 -> -1f
                else -> 0f
            }
        }, rate)
        // +191 and -513 native samples both describe this continuous pulse train.
        assertNull(stackNativeLagUs(attacks(0), attacks(191), rate))
    }

    @Test fun distinctAttacksKeepSignedNativeSampleTiming() {
        val rate = 44_100
        val random = Random(148)
        val pcm = FloatArray(rate * 2 / 5) { if (random.nextFloat() < .007f) random.nextFloat() * 2f - 1f else 0f }
        val primary = stackNativeAttack(pcm, rate)
        for (shift in listOf(-191, 191)) {
            val companion = FloatArray(pcm.size) { i -> if (i - shift in pcm.indices) pcm[i - shift] else 0f }
            val lag = requireNotNull(stackNativeLagUs(primary, stackNativeAttack(companion, rate), rate))
            assertEquals(shift * 1e6 / rate, lag, 1e6 / rate)
        }
    }
}
