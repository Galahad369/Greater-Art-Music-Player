package com.local.listentomusic.data

import com.local.listentomusic.model.StackAudioSide

import org.junit.Assert.*
import org.junit.Test

class SavedStackTest {
    @Test fun speakerPositionsSurviveSaveLoadAndFileReplacementWithoutChangingTiming() {
        val left = mix.tracks[0].copy(side = StackAudioSide.LEFT)
        val right = mix.tracks[1].copy(side = StackAudioSide.RIGHT, alignmentScale = 1.002, alignmentOffsetUs = -913.25)
        val original = mix.copy(tracks = listOf(left, right))
        val encoded = SavedStackCodec.encode(listOf(original))
        val expected = original.copy(tracks = listOf(left.copy(path = "replacement"), right))
        assertEquals(expected, SavedStackCodec.decode(encoded).single().replaceTrackFile(left.path, "replacement"))
        assertEquals(original, SavedStackCodec.decode(encoded).single())
        val unrecognized = SavedStackCodec.decode(encoded.replace("~LEFT", "~UNKNOWN")).single()
        assertEquals(listOf(left.copy(side = StackAudioSide.STEREO), right), unrecognized.tracks)
        val legacy = SavedStackCodec.encode(listOf(mix))
        assertFalse(legacy.contains("~STEREO"))
        assertTrue(SavedStackCodec.decode(legacy).single().tracks.all { it.side == StackAudioSide.STEREO })
    }
    @Test fun fractionalInstrumentTimingMapsSurviveSaveReload() {
        val aligned = mix.copy(tracks = mix.tracks.map { it.copy(offsetMs = 713, alignmentScale = 1.002, alignmentOffsetUs = 713245.125) })
        assertEquals(aligned, SavedStackCodec.decode(SavedStackCodec.encode(listOf(aligned))).single())
    }
    @Test fun offsetsPersistAndLegacyFourFieldsRemainReadable() {
        val aligned = mix.copy(tracks = mix.tracks.mapIndexed { index, track -> track.copy(offsetMs = index * -1000L) })
        assertEquals(aligned, SavedStackCodec.decode(SavedStackCodec.encode(listOf(aligned))).single())
        val legacy = SavedStackCodec.encode(listOf(mix)).replace("~false~0", "~false").replace("~true~0", "~true")
        assertEquals(mix, SavedStackCodec.decode(legacy).single())
    }
    private val mix = SavedStack("mix", "鋼琴 | live 🎵", listOf(
        SavedStackTrack("/Download/一.mp3", .35f, muted = true),
        SavedStackTrack("/Download/a,b|c.mp4", .8f, solo = true)),
        "/Download/a,b|c.mp4", false, "live")

    @Test fun restoresTheMixNotJustItsSongNames() {
        assertEquals(listOf(mix), SavedStackCodec.decode(SavedStackCodec.encode(listOf(mix))))
    }
    @Test fun corruptRowDoesNotDiscardOtherStacks() {
        assertEquals(listOf(mix), SavedStackCodec.decode("broken\n" + SavedStackCodec.encode(listOf(mix))))
    }
    @Test fun missingPrimaryFallsBackToASavedTrack() {
        val restored = SavedStackCodec.decode(SavedStackCodec.encode(listOf(mix.copy(primaryPath = "missing"))))
        assertEquals(mix.tracks.first().path, restored.single().primaryPath)
    }
    @Test fun nonFiniteLevelsAreRejectedBeforeReachingThePlayer() {
        assertTrue(SavedStackCodec.decode(SavedStackCodec.encode(listOf(
            mix.copy(tracks = listOf(SavedStackTrack("/Download/x.mp3", Float.NaN)))))).isEmpty())
    }
    @Test fun deletingOneMixPreservesOthers() {
        val other = mix.copy(id = "other")
        val restored = SavedStackCodec.decode(SavedStackCodec.encode(listOf(mix, other)))
        assertEquals(listOf(other), SavedStackCodec.decode(SavedStackCodec.encode(restored.filterNot { it.id == mix.id })))
    }
}
