package com.local.listentomusic.ui

import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.data.StorageVolumeRoot
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryPlaybackProjectionTest {
    @Test fun clockTicksAreOmittedButMediaAndControlsStillPropagate() = runBlocking {
        val initial = PlaybackUiState(currentPath = "one.mp4", isPlaying = true, durationMs = 10_000L)
        val paused = initial.copy(isPlaying = false, positionMs = 1_500L)
        val next = paused.copy(currentPath = "two.mp4", speed = 2f, currentQueueIndex = 1)
        val result = flowOf(initial, initial.copy(positionMs = 500L), initial.copy(positionMs = 1_000L),
            paused, next).libraryShellPlayback().toList()
        assertEquals(listOf(initial, paused.copy(positionMs = 0L), next.copy(positionMs = 0L)), result)
    }

    private val roots = listOf(StorageVolumeRoot("primary", listOf("/storage/emulated/0", "/sdcard")))
    private val raw = "/storage/emulated/0/Music/one.mp3"
    private val provider = "content://com.android.externalstorage.documents"
    private val stable = "$provider/document/primary%3AMusic%2Fone.mp3"
    private val tree = "$provider/tree/primary%3AMusic/document/primary%3AMusic%2Fone.mp3"
    private val row = MediaFile(stable, "one.mp3", 1000, 1, 0, MediaKind.AUDIO, sourcePath = tree)

    @Test fun continuedSessionUsesTheExactIndexedIdInEitherStorageMode() {
        val sibling = row.copy(path = stable.replace("Music", "Other"), sourcePath = tree.replace("Music", "Other"))
        val indexed = listOf(sibling, row)
        assertEquals(stable, libraryCurrentPath(raw, indexed, roots))
        assertEquals(stable, libraryCurrentPath("/sdcard/Music/one.mp3", indexed, roots))
        assertEquals(stable, libraryCurrentPath(tree, indexed, emptyList()))
        assertEquals(stable, libraryCurrentPath(stable.replace("%2F", "%2f"), indexed, roots))
        val local = listOf(row.copy(path = raw, sourcePath = raw))
        assertEquals(raw, libraryCurrentPath(tree, local, roots))
        assertEquals(raw, libraryCurrentPath(stable, local, roots))
        assertEquals(raw, libraryCurrentPath(raw, listOf(sibling), roots))
        assertEquals(raw, libraryCurrentPath(raw, listOf(row.copy(path = stable.replace("one", "ONE"))), roots))
    }

    @Test fun locateNeverSubstitutesACueSegmentForAFileOrGuessesBetweenAliases() {
        val cue = row.copy(path = "$stable#ga-cue=100:500", clipStartMs = 100, clipEndMs = 500)
        assertEquals(tree, libraryCurrentPath(tree, listOf(cue), roots))
        assertEquals(cue.path, libraryCurrentPath(cue.path, listOf(row), roots))
        assertEquals(stable, libraryCurrentPath(tree, listOf(cue, row), roots))
        assertEquals(tree, libraryCurrentPath(tree, listOf(row, row.copy(path = raw)), roots))
    }
}
