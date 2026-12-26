package com.local.listentomusic.data

import com.local.listentomusic.model.StackAudioSide
import org.junit.Assert.*
import org.junit.Test

class SavedStackClockTest {
    @Test fun relinkKeepsUnrecognizedMixSettingsEvenInTheTrackBeingMoved() {
        val slot = SavedStackTrack("/sdcard/Music/A.wav", side = StackAudioSide.LEFT)
        val a = SavedStack("a", "A", listOf(slot), slot.path, useSoundClock = true)
        val b = a.copy(id = "b", name = "B")
        val raw = SavedStackCodec.encode(listOf(a, b)).replace("~LEFT", "~UNKNOWN")
        val next = requireNotNull(a.replaceTrackFile(slot.path, "doc:primary:Music/A.wav"))
        val expected = SavedStackCodec.encode(listOf(next, b)).replace("~LEFT", "~UNKNOWN")
        assertNotEquals(expected, SavedStackCodec.encode(SavedStackCodec.decode(expected)))
        val decoded = SavedStackCodec.decode(raw)
        val updated = listOf(decoded.first().copy(primaryPath = next.primaryPath,
            tracks = listOf(decoded.first().tracks.single().copy(path = next.primaryPath))), decoded.last())
        assertEquals(expected, SavedStackCodec.relink(raw, decoded, updated))
        assertEquals(raw.substringAfter('\n'), SavedStackCodec.without(raw, a.id))
        assertNull(SavedStackCodec.relink(raw, decoded.reversed(), updated))
        assertNull(SavedStackCodec.relink(raw, decoded, updated.dropLast(1)))
    }

    @Test fun onlyExplicitlySharedSoundPresetsRequestTheSharedClock() {
        val song = SavedStackTrack("歌", .6f, solo = true, side = StackAudioSide.LEFT)
        val delayed = song.copy(path = "二", offsetMs = -57, alignmentOffsetUs = -57081.125,
            alignmentScale = 1.000003, solo = false, side = StackAudioSide.RIGHT)
        val old = SavedStack("one", "Original", listOf(song, delayed), song.path, loopEnabled = false)
        val sound = old.copy(id = "two", useSoundClock = true)
        val legacy = SavedStackCodec.encode(listOf(old))
        assertEquals(6, legacy.split('|').size)
        assertFalse(SavedStackCodec.decode(legacy).single().useSoundClock)
        val both = listOf(old, sound)
        assertEquals(both, SavedStackCodec.decode(SavedStackCodec.encode(both)))
        val located = requireNotNull(sound.replaceTrackFile("二", "三"))
        assertTrue(located.useSoundClock)
        assertEquals(delayed.copy(path = "三"), located.tracks[1])
    }
}
