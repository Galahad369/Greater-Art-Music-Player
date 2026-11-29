package com.local.listentomusic.data

import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackLibraryScopeTest {
    private val tree = PlaybackLibraryScope("content://fixture/tree/A", setOf("excluded"))
    private val volumes = listOf(StorageVolumeRoot("primary", listOf("/fixture")))
    private fun row(path: String) = MediaFile(path, "same.wav", 0, 8, 1, MediaKind.AUDIO,
        sourcePath = "content://fixture/tree/A/document/allowed")
    private fun id(relative: String) = stableDocumentKey(EXTERNAL_STORAGE_AUTHORITY, "primary:$relative")
    private val allowed = row(id("A/same.wav"))

    @Test fun sameNameOutsideOrExcludedNeverResolvesAgainstTheSelectedIndex() {
        for (base in listOf("B/same.wav", "A/excluded/same.wav")) {
            assertNull(tree.savedRow(id(base), listOf(allowed), volumes))
            assertNull(tree.savedRow("/fixture/$base", listOf(allowed), volumes))
        }
        assertNull(tree.savedRow(allowed.path, emptyList(), volumes))
        assertEquals(allowed, tree.savedRow(allowed.path, listOf(allowed), volumes))
    }

    @Test fun exactLegacyCueUsesTheCurrentGrantedSourceAndKeepsBothClipBounds() {
        val result = requireNotNull(tree.savedRow("/fixture/A/same.wav#ga-cue=40:120", listOf(allowed), volumes))
        assertEquals(allowed.path + "#ga-cue=40:120", result.path)
        assertEquals(allowed.sourcePath, result.sourcePath)
        assertEquals(40L, result.clipStartMs)
        assertEquals(120L, result.clipEndMs)
        assertNull(tree.savedRow("/fixture/A/same.wav#ga-cue=120:40", listOf(allowed), volumes))
    }

    @Test fun providerIdentityIsExactEvenForOpaqueIdsAndAliases() {
        val opaque = row("content://fixture/document/id-17")
        assertEquals(opaque, tree.savedRow(opaque.path, listOf(opaque), emptyList()))
        assertEquals(opaque, tree.savedRow(opaque.sourcePath, listOf(opaque), emptyList()))
        assertEquals(opaque.path + "#ga-cue=1:", tree.savedRow(opaque.sourcePath + "#ga-cue=1:", listOf(opaque), emptyList())?.id)
        assertNull(tree.savedRow("content://fixture/tree/B/document/allowed", listOf(opaque), emptyList()))
        assertNull(tree.savedRow("content://elsewhere/document/id-17", listOf(opaque), emptyList()))
        assertNull(tree.savedRow("/fixture/A/SAME.wav", listOf(allowed), volumes))
    }

    @Test fun noTreeDoesNotConvertARevokedDocumentBackToARawFile() {
        val legacy = PlaybackLibraryScope(null, emptySet())
        val file = row("/fixture/A/same.wav").copy(sourcePath = "/fixture/A/same.wav")
        assertNull(legacy.savedRow(allowed.path, listOf(file), volumes))
        assertEquals(file, legacy.savedRow(file.path, listOf(file), volumes))
    }
}
