package com.local.listentomusic.playback

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.audio.AudioSink
import com.local.listentomusic.model.StackAudioSide
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Proxy
import java.nio.ByteBuffer
import java.nio.ByteOrder

class StackSideSinkTest {
    @Test fun splitWritesKeepTheOriginalPayloadAndMedia3BufferOrder() {
        val route = StackSideRoute(StackAudioSide.LEFT)
        val bytes = mutableListOf<Byte>()
        var previous: ByteBuffer? = null
        val receiver = Proxy.newProxyInstance(AudioSink::class.java.classLoader, arrayOf(AudioSink::class.java)) { _, method, args ->
            if (method.name != "handleBuffer") null else {
                val block = args[0] as ByteBuffer
                // DefaultAudioSink requires a little-endian ByteBuffer even when
                // its PCM encoding identifies big-endian sample bytes.
                assertEquals(ByteOrder.LITTLE_ENDIAN, block.order())
                previous?.let { assertSame(it, block) }
                previous = block
                repeat(minOf(2, block.remaining())) { bytes += block.get() }
                !block.hasRemaining()
            }
        } as AudioSink
        val router = StackSideAudioSink(receiver, route)
        router.configure(AudioSink.AudioSinkConfig.Builder(Format.Builder().setSampleMimeType(MimeTypes.AUDIO_RAW)
            .setSampleRate(48_000).setChannelCount(2).setPcmEncoding(C.ENCODING_PCM_16BIT_BIG_ENDIAN).build()).build())
        val original = ByteBuffer.wrap(byteArrayOf(0, 0, 0x40, 0)).order(ByteOrder.LITTLE_ENDIAN)
        assertFalse(router.handleBuffer(original, 1234, 1))
        route.position = StackAudioSide.RIGHT
        assertTrue(router.handleBuffer(original, 1234, 1))
        assertFalse(original.hasRemaining())
        assertArrayEquals(byteArrayOf(0x20, 0, 0, 0), bytes.toByteArray())
    }

    @Test fun nativeSinkGetsRealSamplesAndTimeWithNoReconfigureOnSideChanges() {
        val configs = mutableListOf<Format>()
        val output = mutableListOf<Float>()
        val times = mutableListOf<Long>()
        val sink = Proxy.newProxyInstance(AudioSink::class.java.classLoader, arrayOf(AudioSink::class.java)) { _, method, args ->
            when (method.name) {
                "configure" -> { configs += (args[0] as AudioSink.AudioSinkConfig).format; null }
                "handleBuffer" -> { val b = args[0] as ByteBuffer
                    while (b.hasRemaining()) output += b.float
                    times += args[1] as Long
                    true
                }
                else -> null
            }
        } as AudioSink
        val route = StackSideRoute(StackAudioSide.LEFT)
        val router = StackSideAudioSink(sink, route)
        val format = Format.Builder().setSampleMimeType(MimeTypes.AUDIO_RAW).setSampleRate(96_000)
            .setPcmEncoding(C.ENCODING_PCM_FLOAT).setChannelCount(1).build()
        router.configure(AudioSink.AudioSinkConfig.Builder(format).build())
        fun input(vararg values: Float) = ByteBuffer.allocateDirect(values.size * 4).order(ByteOrder.nativeOrder()).apply {
            values.forEach { putFloat(it) }; flip()
        }
        assertTrue(router.handleBuffer(input(.75f), 5000, 1))
        route.position = StackAudioSide.RIGHT
        assertTrue(router.handleBuffer(input(.25f), 6000, 1))
        route.position = StackAudioSide.STEREO
        assertTrue(router.handleBuffer(input(-.5f), 7000, 1))
        assertEquals(listOf(.75f, 0f, 0f, .25f, -.5f, -.5f), output)
        assertEquals(listOf(5000L, 6000L, 7000L), times)
        assertEquals(2, configs.single().channelCount)
        assertEquals(96_000, configs.single().sampleRate)
        assertEquals(C.ENCODING_PCM_FLOAT, configs.single().pcmEncoding)
        route.position = null
        assertTrue(router.handleBuffer(input(.0625f), 8000, 1))
        assertEquals(listOf(2, 1), configs.map { it.channelCount })
        assertEquals(.0625f, output.last(), 0f)
    }
}
