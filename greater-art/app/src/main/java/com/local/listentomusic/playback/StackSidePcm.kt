package com.local.listentomusic.playback

import androidx.media3.common.C
import com.local.listentomusic.model.StackAudioSide
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal enum class StackSample(val bytes: Int, val order: ByteOrder = ByteOrder.LITTLE_ENDIAN) {
    U8(1), S16(2), S24(3), S32(4), F32(4), F64(8),
    S16_BE(2, ByteOrder.BIG_ENDIAN), S24_BE(3, ByteOrder.BIG_ENDIAN), S32_BE(4, ByteOrder.BIG_ENDIAN),
    F32_BE(4, ByteOrder.BIG_ENDIAN), F64_BE(8, ByteOrder.BIG_ENDIAN);

    companion object {
        fun from(encoding: Int): StackSample? = when (encoding) {
            C.ENCODING_PCM_8BIT -> U8
            C.ENCODING_PCM_16BIT -> S16
            C.ENCODING_PCM_24BIT -> S24
            C.ENCODING_PCM_32BIT -> S32
            C.ENCODING_PCM_FLOAT -> F32
            C.ENCODING_PCM_DOUBLE -> F64
            C.ENCODING_PCM_16BIT_BIG_ENDIAN -> S16_BE
            C.ENCODING_PCM_24BIT_BIG_ENDIAN -> S24_BE
            C.ENCODING_PCM_32BIT_BIG_ENDIAN -> S32_BE
            C.ENCODING_PCM_FLOAT_BIG_ENDIAN -> F32_BE
            C.ENCODING_PCM_DOUBLE_BIG_ENDIAN -> F64_BE
            else -> null
        }
    }

    fun read(b: ByteBuffer): Double = when (this) {
        U8 -> ((b.get().toInt() and 255) - 128).toDouble()
        S16, S16_BE -> b.short.toDouble()
        S24, S24_BE -> {
            val a = b.get().toInt() and 255
            val m = b.get().toInt() and 255
            val z = b.get().toInt() and 255
            val value = if (this == S24) (z shl 16) or (m shl 8) or a else (a shl 16) or (m shl 8) or z
            ((value shl 8) shr 8).toDouble()
        }
        S32, S32_BE -> b.int.toDouble()
        F32, F32_BE -> b.float.toDouble()
        F64, F64_BE -> b.double
    }

    fun write(b: ByteBuffer, value: Double) {
        when (this) {
            U8 -> b.put((value.toInt() + 128).toByte())
            S16, S16_BE -> b.putShort(value.toInt().toShort())
            S24, S24_BE -> {
                val v = value.toInt()
                if (this == S24) b.put(v.toByte()).put((v shr 8).toByte()).put((v shr 16).toByte())
                else b.put((v shr 16).toByte()).put((v shr 8).toByte()).put(v.toByte())
            }
            S32, S32_BE -> b.putInt(value.toInt())
            F32, F32_BE -> b.putFloat(value.toFloat())
            F64, F64_BE -> b.putDouble(value)
        }
    }
}

// Average, never sum: identical full-scale channels must not clip in one ear.
internal fun foldStackStereo(left: Double, right: Double): Double = left * .5 + right * .5

internal fun placeStackSamples(samples: FloatArray, frames: Int, side: StackAudioSide) {
    if (side == StackAudioSide.STEREO) return
    for (frame in 0 until frames) {
        val i = frame * 2
        val mono = foldStackStereo(samples[i].toDouble(), samples[i + 1].toDouble()).toFloat()
        samples[i] = if (side == StackAudioSide.LEFT) mono else 0f
        samples[i + 1] = if (side == StackAudioSide.RIGHT) mono else 0f
    }
}

internal class StackSidePcm {
    private var source: ByteBuffer? = null
    private var pending: ByteBuffer? = null
    private var scratch = ByteBuffer.allocateDirect(0)

    fun prepare(input: ByteBuffer, sample: StackSample?, channels: Int, side: StackAudioSide): ByteBuffer {
        // Media3 retries the same buffer on short writes. Finish that block with
        // its original matrix even if a UI change arrived since the first write.
        pending?.let { check(source === input); return it }
        val result = if (sample == null || channels !in 1..2 || channels == 2 && side == StackAudioSide.STEREO) input
        else {
            val frames = input.remaining() / (channels * sample.bytes)
            val needed = frames * 2 * sample.bytes
            if (scratch.capacity() < needed) scratch = ByteBuffer.allocateDirect(needed)
            val out = scratch.order(sample.order).apply { clear() }
            val src = input.duplicate().order(sample.order)
            repeat(frames) {
                val first = sample.read(src)
                val value = if (channels == 1) first else foldStackStereo(first, sample.read(src))
                sample.write(out, if (side == StackAudioSide.RIGHT) 0.0 else value)
                sample.write(out, if (side == StackAudioSide.LEFT) 0.0 else value)
            }
            out.flip()
            out
        }
        source = input
        pending = result
        return result
    }

    fun finish(input: ByteBuffer) { input.position(input.limit()); flush() }
    fun flush() { source = null; pending = null }
    val hasPending: Boolean get() = pending != null
}
