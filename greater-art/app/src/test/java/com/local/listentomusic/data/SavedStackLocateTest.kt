package com.local.listentomusic.data

import org.junit.Assert.*
import org.junit.Test

class SavedStackLocateTest {
    private val lead = SavedStackTrack("/old", .375f, muted = true, solo = true,
        offsetMs = -63, alignmentScale = 1.002, alignmentOffsetUs = -62512.5)
    private val other = SavedStackTrack("/other", .77f)
    private val stack = SavedStack("42", "Live", listOf(other, lead), lead.path, false, "concert")

    @Test fun replacePrimaryAndReloadPreservesSlotAndEveryMixSetting() {
        val path = "content://fixture/document/new"
        val replaced = requireNotNull(stack.replaceTrackFile("/old", path))
        assertEquals(stack.copy(primaryPath = path, tracks = listOf(other, lead.copy(path = path))),
            SavedStackCodec.decode(SavedStackCodec.encode(listOf(replaced))).single())
    }

    @Test fun rejectDuplicateOrStaleSlotAndKeepUnrelatedPrimary() {
        assertNull(stack.replaceTrackFile("/old", "/other"))
        assertNull(stack.replaceTrackFile("/absent", "/new"))
        assertEquals(stack.primaryPath, stack.replaceTrackFile("/other", "/new")?.primaryPath)
    }
}
