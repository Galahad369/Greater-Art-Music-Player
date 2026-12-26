package com.local.listentomusic.data

import com.local.listentomusic.model.StackAudioSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedStackUndoTest {
    private fun record(id: String, name: String = id): String {
        val a = SavedStackTrack("a.wav", .6f, muted = true, side = StackAudioSide.LEFT,
            rateChanges = listOf(SavedRateChange(2500.0, 1.0001), SavedRateChange(4000.0, 1.0)))
        val b = SavedStackTrack("夜.wav", .2f, solo = true, offsetMs = -51, alignmentScale = 1.000003,
            alignmentOffsetUs = -51120.5, side = StackAudioSide.at(.64f))
        val stack = SavedStack(id, name, listOf(a, b), b.path, loopEnabled = false, useSoundClock = true)
        return SavedStackCodec.encode(listOf(stack))
    }

    @Test fun undoRestoresTheExactRowIncludingAnUnrecognizedChannel() {
        val row = record("b").replace("~LEFT", "~UNKNOWN")
        // The old Undo path saved the tolerant playback view, which drops this token.
        assertNotEquals(row, SavedStackCodec.encode(SavedStackCodec.decode(row)))
        val before = listOf(record("a"), row, record("c")).joinToString("\n")
        val (remaining, removed) = requireNotNull(SavedStackCodec.removeForUndo(before, "b"))
        assertEquals(listOf(record("a"), record("c")).joinToString("\n"), remaining)
        assertEquals(before, removed.restoreInto(remaining))
    }

    @Test fun undoDoesNotRollBackOtherEditsOrReplaceANewerPreset() {
        val row = record("b")
        val (_, removed) = requireNotNull(SavedStackCodec.removeForUndo(record("a") + "\n" + row, "b"))
        val current = listOf(record("a", "edited"), record("c")).joinToString("\n")
        val restored = listOf(record("a", "edited"), row, record("c")).joinToString("\n")
        assertEquals(restored, removed.restoreInto(current))
        assertEquals(restored, removed.restoreInto(restored))
        val replaced = current + "\n" + record("b", "newer")
        assertEquals(replaced, removed.restoreInto(replaced))
        val paddedId = current + "\n" + record("b", "newer").replaceFirst("Yg|", "Yg==|") // Both spellings decode to the same ID "b".
        assertEquals(paddedId, removed.restoreInto(paddedId))
        assertEquals(row, removed.restoreInto(""))
    }

    @Test fun missingOrAmbiguousIdsAreNotDeleted() {
        val row = record("b")
        assertNull(SavedStackCodec.removeForUndo(row, "a"))
        assertNull(SavedStackCodec.removeForUndo("$row\n$row", "b"))
        assertNull(SavedStackCodec.removeForUndo(row.substringBefore('|') + "|invalid", "b"))
    }
}
