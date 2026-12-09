package com.local.listentomusic.playback

import com.local.listentomusic.model.StackAudioSide
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import org.junit.Assert.*
import org.junit.Test

class StackSidePcmTest {
    private fun samples(vararg values: Int): ByteBuffer = ByteBuffer.allocateDirect(values.size * 2)
        .order(ByteOrder.LITTLE_ENDIAN).apply { values.forEach { putShort(it.toShort()) }; flip() }

    @Test fun bothRecordedChannelsReachOnlyTheSelectedEar() {
        for (side in listOf(StackAudioSide.LEFT, StackAudioSide.RIGHT)) {
            val input = samples(8000,0, 0,12000, -20000,-20000, 32767,32767, -32768,-32768)
            val pcm = StackSidePcm()
            val result = pcm.prepare(input, StackSample.S16, 2, side).order(ByteOrder.LITTLE_ENDIAN)
            for (expected in listOf(4000,6000,-20000,32767,-32768)) {
                assertEquals(if (side == StackAudioSide.LEFT) expected else 0, result.short.toInt())
                assertEquals(if (side == StackAudioSide.RIGHT) expected else 0, result.short.toInt())
            }
            pcm.finish(input)
            assertFalse(input.hasRemaining())
        }
    }

    @Test fun stereoPassesOriginalBufferAndRetriesFinishTheSameBlock() {
        val input = samples(3,7,-6,10)
        val pcm = StackSidePcm()
        val passthrough = pcm.prepare(input, StackSample.S16, 2, StackAudioSide.STEREO)
        assertSame(input, passthrough)
        passthrough.position(4)
        assertSame(passthrough, pcm.prepare(input, StackSample.S16, 2, StackAudioSide.LEFT))
        pcm.finish(input)
        input.rewind()
        val moved = pcm.prepare(input, StackSample.S16, 2, StackAudioSide.RIGHT)
        assertNotSame(input, moved)
        moved.position(4)
        assertSame(moved, pcm.prepare(input, StackSample.S16, 2, StackAudioSide.LEFT))
        assertEquals(4,moved.position())
        pcm.flush()
        assertSame(input, pcm.prepare(input, StackSample.S16, 2, StackAudioSide.STEREO))
    }

    @Test fun monoLeftAndRightStayIndependentInMixedOutput() {
        val n = 4800
        val a = ByteBuffer.allocateDirect(n*4).order(ByteOrder.LITTLE_ENDIAN)
        val b = ByteBuffer.allocateDirect(n*4).order(ByteOrder.LITTLE_ENDIAN)
        repeat(n) { i -> a.putFloat((.5*sin(2*PI*440*i/48000)).toFloat()); b.putFloat((.5*sin(2*PI*880*i/48000)).toFloat()) }
        a.flip(); b.flip()
        val left = StackSidePcm().prepare(a, StackSample.F32, 1, StackAudioSide.LEFT).order(ByteOrder.LITTLE_ENDIAN)
        val right = StackSidePcm().prepare(b, StackSample.F32, 1, StackAudioSide.RIGHT).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(n*8,left.remaining()); assertEquals(n*8,right.remaining())
        val energy = DoubleArray(4)
        repeat(n) { i ->
            val l = (left.float + right.float) * .5
            val r = (left.float + right.float) * .5
            for (k in 0..1) {
                val tone = sin(2*PI*(if(k == 0) 440 else 880)*i/48000)
                energy[k] += l*tone*2/n; energy[k+2] += r*tone*2/n
            }
        }
        assertEquals(.25,energy[0],1e-6); assertTrue(abs(energy[1])<1e-7)
        assertTrue(abs(energy[2])<1e-7); assertEquals(.25,energy[3],1e-6)
    }

    @Test fun keepsQuietHighResolutionDetailsAndUnsignedSilence() {
        for (sample in listOf(StackSample.S24,StackSample.S24_BE,StackSample.S32,StackSample.S32_BE,StackSample.F32,StackSample.F32_BE,StackSample.F64,StackSample.F64_BE)) {
            val input = ByteBuffer.allocateDirect(2*sample.bytes).order(sample.order)
            when (sample) {
                StackSample.S24,StackSample.S24_BE -> { input.put(if(sample == StackSample.S24) byteArrayOf(2,0,0,4,0,0) else byteArrayOf(0,0,2,0,0,4)) }
                StackSample.S32,StackSample.S32_BE -> { input.putInt(2); input.putInt(4) }
                StackSample.F32,StackSample.F32_BE -> { input.putFloat(2e-9f); input.putFloat(4e-9f) }
                else -> { input.putDouble(2e-18); input.putDouble(4e-18) }
            }
            input.flip()
            val out = StackSidePcm().prepare(input,sample,2,StackAudioSide.RIGHT).order(sample.order)
            repeat(sample.bytes){assertEquals(0,out.get().toInt())}
            when (sample) {
                StackSample.S24,StackSample.S24_BE -> assertArrayEquals(if(sample == StackSample.S24) byteArrayOf(3,0,0) else byteArrayOf(0,0,3), ByteArray(3).also { out.get(it) })
                StackSample.S32,StackSample.S32_BE -> assertEquals(3,out.int)
                StackSample.F32,StackSample.F32_BE -> assertEquals(3e-9f,out.float,1e-15f)
                else -> assertEquals(3e-18,out.double,1e-30)
            }
        }
        val mono = ByteBuffer.wrap(byteArrayOf(255.toByte(),0))
        val bytes = StackSidePcm().prepare(mono,StackSample.U8,1,StackAudioSide.RIGHT)
        assertArrayEquals(byteArrayOf(128.toByte(),255.toByte(),128.toByte(),0),ByteArray(bytes.remaining()).also { bytes.get(it) })
    }
}
