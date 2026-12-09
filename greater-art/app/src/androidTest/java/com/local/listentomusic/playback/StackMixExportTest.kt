package com.local.listentomusic.playback

import android.content.ContentValues
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.StackAudioSide
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import kotlin.math.PI
import kotlin.math.sin

@SdkSuppress(minSdkVersion = 29)
class StackMixExportTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private fun newFile(): Uri = checkNotNull(context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
        ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "ga-export-test-" + UUID.randomUUID() + ".wav")
            put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/GreaterArtMixExportTest/")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }))

    private fun fixture(uri: Uri, rate: Int, frames: Int, sample: (Int, Int) -> Float): MediaFile {
        val buf = ByteBuffer.allocate(58 + frames * 8).order(ByteOrder.LITTLE_ENDIAN)
        buf.put(stackWavHeader(rate, frames.toLong()))
        for (i in 0 until frames) { buf.putFloat(sample(i, 0)); buf.putFloat(sample(i, 1)) }
        checkNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(buf.array()) }
        return MediaFile(uri.toString(), "fixture", frames * 1000L / rate, buf.capacity().toLong(), 0, MediaKind.AUDIO)
    }

    private fun read(uri: Uri) = checkNotNull(context.contentResolver.openInputStream(uri)).use { it.readBytes() }

    @Test fun renderedWavHasTheWholeTakeOnlyInItsChosenEar() = runBlocking {
        val owned = mutableListOf<Uri>()
        fun fresh() = newFile().also(owned::add)
        try {
            val frames = 2048
            val rate = 96_000
            // Both sources contain signal only on the side opposite to the one selected.
            val a = fixture(fresh(), rate, frames) { i, ch -> if (ch == 1) i / 4096f else 0f }
            val b = fixture(fresh(), rate, frames) { i, ch -> if (ch == 0) -i / 8192f else 0f }
            val dst = fresh()
            exportStackMix(context, listOf(StackSlot(a, side = StackAudioSide.LEFT),
                StackSlot(b, side = StackAudioSide.RIGHT)), a.path, dst) {}
            val data = ByteBuffer.wrap(read(dst)).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(rate, data.getInt(24))
            for (i in 0 until frames) {
                assertEquals(i / 16384f, data.getFloat(58 + i * 8), 0f)
                assertEquals(-i / 32768f, data.getFloat(62 + i * 8), 0f)
            }
        } finally { owned.forEach { context.contentResolver.delete(it, null, null) } }
    }

    @Test fun exactFloatSamplesRespectOffsetSoloMuteAndHeadroomAndNeverOverwrite() = runBlocking {
        val owned = mutableListOf<Uri>()
        fun fresh() = newFile().also(owned::add)
        try {
            val a = fresh(); val b = fresh(); val c = fresh(); val dst = fresh()
            val rate = 96_000
            val frames = 4800
            val primary = fixture(a, rate, frames) { i, ch -> if (ch == 0) i / 16384f else -i / 16384f }
            val delayed = fixture(b, rate, frames - 500) { _, ch -> if (ch == 0) .25f else -.25f }
            val excluded = fixture(c, rate, frames) { _, _ -> .9f }
            val slots = listOf(StackSlot(primary, volume = .5f, solo = true),
                StackSlot(delayed, solo = true, offsetMs = -2),
                StackSlot(excluded, solo = true, muted = true))
            val before = read(a)
            exportStackMix(context, slots, primary.path, dst) {}
            val out = ByteBuffer.wrap(read(dst)).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(58 + frames * 8, out.capacity())
            assertEquals(rate, out.getInt(24))
            assertEquals(3, out.getShort(20).toInt())
            assertEquals(32, out.getShort(34).toInt())
            assertEquals(frames, out.getInt(46))
            assertEquals(frames * 8, out.getInt(54))
            for (i in 0 until frames) {
                val left = i / 16384f * .25f + if (i - 192 in 0 until frames - 500) .125f else 0f
                assertEquals(left, out.getFloat(58 + i * 8), 0f)
                assertEquals(-left, out.getFloat(62 + i * 8), 0f)
            }
            val rendered = read(dst)
            assertTrue(runCatching { exportStackMix(context, slots, primary.path, dst) {} }.isFailure)
            assertArrayEquals(rendered, read(dst))
            assertTrue(runCatching { exportStackMix(context, slots, primary.path, a) {} }.isFailure)
            assertArrayEquals(before, read(a))
            val cancelled = fresh()
            assertTrue(runCatching { exportStackMix(context, slots, primary.path, cancelled) {
                throw CancellationException("cancel")
            } }.exceptionOrNull() is CancellationException)
            assertEquals(0, read(cancelled).size)
        } finally { owned.forEach { context.contentResolver.delete(it, null, null) } }
    }

    @Test fun mixedSampleRatesAndSpeedFitKeepStereoPitchAndOnePrimaryPass() = runBlocking {
        val owned = mutableListOf<Uri>()
        fun fresh() = newFile().also(owned::add)
        try {
            val primary = fixture(fresh(), 96_000, 96_000) { _, _ -> 0f }
            val voice = fixture(fresh(), 48_000, 48_000) { i, ch ->
                if (ch == 0 && i in 4_800 until 36_000) (.5 * sin(2 * PI * 800 * i / 48_000)).toFloat() else 0f
            }
            val dst = fresh()
            exportStackMix(context, listOf(StackSlot(primary, muted = true),
                StackSlot(voice, alignmentScale = 1.03)), primary.path, dst) {}
            val out = ByteBuffer.wrap(read(dst)).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals(96_000, out.getInt(24))
            assertEquals(96_000, out.getInt(46))
            fun left(i: Int) = out.getFloat(58 + i * 8)
            val crossings = (19_201..57_600).count { left(it - 1) <= 0 && left(it) > 0 }
            // 0.4 s of 800 Hz stays at 800 Hz, not 824 Hz.
            assertTrue("frequency crossings: " + crossings, crossings in 318..322)
            // At 1.03x the 750 ms tone end moves to ~728 ms. An ignored scale would still sound here.
            assertTrue((70_860..71_380 step 10).all { kotlin.math.abs(left(it)) < .001f })
            assertTrue((0 until 96_000 step 101).all { out.getFloat(62 + it * 8) == 0f })
        } finally { owned.forEach { context.contentResolver.delete(it, null, null) } }
    }
}
