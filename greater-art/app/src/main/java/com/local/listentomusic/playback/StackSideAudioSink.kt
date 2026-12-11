package com.local.listentomusic.playback

import android.content.Context
import android.os.SystemClock
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.ForwardingAudioSink
import com.local.listentomusic.model.StackAudioSide
import java.nio.ByteBuffer

// Null means ordinary playback, where even a mono source remains a native mono stream.
internal class StackSideRoute(@Volatile var position: StackAudioSide? = null) {
    @Volatile var supported = true
    val entryClock = StackEntryClock()
}

internal class StackSideRenderers(context: Context, private val route: StackSideRoute) : DefaultRenderersFactory(context) {
    override fun buildAudioSink(context: Context, enableFloatOutput: Boolean, enableAudioTrackPlaybackParams: Boolean): AudioSink? =
        super.buildAudioSink(context, enableFloatOutput, enableAudioTrackPlaybackParams)?.let { StackSideAudioSink(it, route) }
}

/** Changes sample placement, not the decoder, player clock, speed or video renderer. */
internal class StackSideAudioSink(sink: AudioSink, private val route: StackSideRoute) : ForwardingAudioSink(sink) {
    private val pcm = StackSidePcm()
    private var config: AudioSink.AudioSinkConfig? = null
    private var sample: StackSample? = null
    private var dualMono = false
    private var streamOffsetUs = 0L
    private var advancing = false

    override fun setOutputStreamOffsetUs(outputStreamOffsetUs: Long) {
        streamOffsetUs = outputStreamOffsetUs
        route.entryClock.clear()
        super.setOutputStreamOffsetUs(outputStreamOffsetUs)
    }

    override fun getCurrentPositionUs(sourceEnded: Boolean): Long {
        if (!route.entryClock.requested || !advancing || sourceEnded) return super.getCurrentPositionUs(sourceEnded)
        val before = SystemClock.elapsedRealtimeNanos()
        val positionUs = super.getCurrentPositionUs(false)
        val after = SystemClock.elapsedRealtimeNanos()
        if (positionUs != AudioSink.CURRENT_POSITION_NOT_SET && after - before in 0L..1_000_000L)
            route.entryClock.record(positionUs - streamOffsetUs, before + (after - before) / 2)
        return positionUs
    }

    override fun play() { super.play(); advancing = true }
    override fun pause() { advancing = false; route.entryClock.clear(); super.pause() }

    override fun configure(audioSinkConfig: AudioSink.AudioSinkConfig) {
        val format = audioSinkConfig.format
        val mapping = audioSinkConfig.outputChannelMapping
        val identity = mapping == null || mapping.length() == format.channelCount && (0 until mapping.length()).all { mapping[it] == it }
        sample = if (format.sampleMimeType == MimeTypes.AUDIO_RAW && format.channelCount in 1..2 && identity)
            StackSample.from(format.pcmEncoding) else null
        route.supported = sample != null
        config = audioSinkConfig
        configureOutput(audioSinkConfig, route.position != null)
    }

    private fun configureOutput(input: AudioSink.AudioSinkConfig, inStack: Boolean) {
        // A mono Stack lane needs two output channels even when centered, so changing
        // ear during playback does not flush the clock or recreate the output device.
        dualMono = inStack && sample != null && input.format.channelCount == 1
        if (!dualMono) { super.configure(input); return }
        val stereo = AudioSink.AudioSinkConfig.Builder(input.format.buildUpon().setChannelCount(2).build())
            .setTimeline(input.timeline)
            .setMediaPeriodId(input.mediaPeriodId)
            .build()
        super.configure(stereo)
    }

    override fun handleBuffer(buffer: ByteBuffer, presentationTimeUs: Long, encodedAccessUnitCount: Int): Boolean {
        val input = config
        // Read once: a concurrent Stop must not configure mono, then submit stereo bytes (or vice versa).
        val position = route.position
        if (!pcm.hasPending && input != null && input.format.channelCount == 1 && sample != null && dualMono != (position != null))
            configureOutput(input, position != null)
        val output = pcm.prepare(buffer, if (position != null) sample else null, input?.format?.channelCount ?: 0,
            position ?: StackAudioSide.STEREO)
        // The encoding describes sample bytes; Media3 separately requires the
        // ByteBuffer itself to keep the renderer's little-endian order.
        if (output !== buffer) output.order(buffer.order())
        if (!super.handleBuffer(output, presentationTimeUs, encodedAccessUnitCount)) return false
        pcm.finish(buffer)
        return true
    }

    override fun flush() { pcm.flush(); route.entryClock.clear(); super.flush() }
    override fun reset() {
        advancing = false; route.entryClock.clear()
        pcm.flush(); config = null; sample = null; dualMono = false
        super.reset()
    }
}
