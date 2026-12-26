package com.local.listentomusic.playback

import com.local.listentomusic.model.StackAudioSide
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class StackLiveMixTest {
    private val rate = 44100
    private val end = 17213L
    private val lead = PcmVoice(rate, side = StackAudioSide.LEFT)
    private val other = PcmVoice(rate, 100000.0, side = StackAudioSide.RIGHT)

    private fun render(voices: List<PcmVoice>, byte: Long, size: Int) = runBlocking {
        val reader = StackLiveMix(rate, end, voices, byte) { index, start, count, target ->
            for (i in 0 until count) {
                val at = start + i
                val click = if (index == 0) 3001 else 7411
                val value = when {
                    at < 0 -> 0f
                    at == click.toLong() -> 1f
                    else -> ((at * 31 + 47L * index) % 97).toFloat() / 2048f
                }
                target[i * 2] = value
                target[i * 2 + 1] = value
            }
        }
        val out = ByteArray(size)
        var used = 0
        while (used < size) {
            val n = reader.read(out, used, minOf(size - used, 1 + used % 6503))
            if (n < 0) break
            assertTrue(n > 0)
            used += n
        }
        out.copyOf(used)
    }

    private fun floats(b: ByteArray): FloatArray {
        val fb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
        return FloatArray(fb.remaining()).also { fb.get(it) }
    }

    @Test fun oneDrumHitOnOneFrameAndPerturbedOffsetsAreDetected() {
        for (error in listOf(0, 1, -1, 2573, 5460)) {
            val companion = other.copy(offsetUs = (4410L + error) * 1e6 / rate)
            val pcm = floats(render(listOf(lead, companion), 58, 8192 * 8))
            val left = (0 until 8192).single { pcm[2 * it] > .45f }
            val right = (0 until 8192).singleOrNull { pcm[2 * it + 1] > .45f }
            assertEquals(3001, left)
            assertEquals(error == 0, left == right)
            if (error <= left) assertEquals(left - error, right)
        }
    }

    @Test fun arbitraryReopensAreBitIdenticalToSequentialReadIncludingFractionalTiming() {
        val voices = listOf(lead, other.copy(offsetUs = 30534.0), other.copy(offsetUs = -100055.0))
        val full = render(voices, 0, 58 + 8 * end.toInt() + 100)
        assertEquals(58 + end.toInt() * 8, full.size)
        assertEquals("RIFF", String(full, 0, 4))
        for (position in listOf(0, 55, 58, 59, 12071, 58 + 8 * 4410, full.size - 1, full.size)) {
            val tail = render(voices, position.toLong(), full.size + 10)
            assertArrayEquals(full.copyOfRange(position, full.size), tail)
        }
    }

    @Test fun earlierBlocksDoNotLeakAcrossQuietSectionsSoloOrMute() {
        val six = listOf(lead) + List(5) { other }
        val both = floats(render(six, 58, 4000 * 8))
        assertEquals(1f / 6, both[6002], 0f)
        assertEquals(5f / 6, both[6003], 0f)
        val solo = floats(render(listOf(lead.copy(solo = true)) + six.drop(1), 58, 4000 * 8))
        assertEquals(1f, solo[6002], 0f)
        assertTrue(solo.indices.filter { it % 2 == 1 }.all { solo[it] == 0f })
        val muted = floats(render(six.map { it.copy(muted = true) }, 58, 4000 * 8))
        assertTrue(muted.all { it == 0f })
        val later = floats(render(listOf(lead, other.copy(offsetUs = -100000.0)), 58, 4411 * 8))
        assertTrue((0 until 4410).all { later[it * 2 + 1] == 0f })
        assertTrue(abs(later.last()) > 0)
    }
}
