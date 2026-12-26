package com.local.listentomusic.model

/** Hearing position, not a selector for one of the source channels. */
@ConsistentCopyVisibility
data class StackAudioSide private constructor(val position: Float) {
    val token: String get() = when (this) {
        LEFT -> "LEFT"
        RIGHT -> "RIGHT"
        STEREO -> "STEREO"
        else -> "p:$position"
    }

    companion object {
        val LEFT = StackAudioSide(-1f)
        val STEREO = StackAudioSide(0f)
        val RIGHT = StackAudioSide(1f)
        val entries = listOf(LEFT, STEREO, RIGHT)

        fun at(p: Float): StackAudioSide = when {
            p == 0f -> STEREO
            p == -1f -> LEFT
            p == 1f -> RIGHT
            p in -1f..1f -> StackAudioSide(p)
            else -> STEREO
        }

        fun parse(token: String): StackAudioSide = when (token) {
            "LEFT" -> LEFT
            "RIGHT" -> RIGHT
            else -> if (!token.startsWith("p:")) STEREO else token.substring(2)
                .toDoubleOrNull()?.takeIf { it in -1.0..1.0 }?.let { at(it.toFloat()) } ?: STEREO
        }
    }
}
