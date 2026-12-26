package com.local.listentomusic.data

import com.local.listentomusic.model.LocalOverride
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.playback.FolderResumeTimeline
import com.local.listentomusic.playback.shouldRestoreSavedSession
import org.junit.Assert.*
import org.junit.Test

class FolderResumeTest {
    private val tree = "content://$EXTERNAL_STORAGE_AUTHORITY/tree/primary%3AMusic"
    private val roots = listOf(StorageVolumeRoot("primary", listOf("/sdcard")))
    private val raw = "/sdcard/Music/夜.wav"
    private fun file(name: String) = MediaFile(stableDocumentKey(EXTERNAL_STORAGE_AUTHORITY, "primary:Music/$name"),
        name, 60000, 8, 1, MediaKind.AUDIO)
    private val a = file("夜.wav")
    private val b = file("B.wav")

    @Test fun parkedPrimaryAndReleaseCannotOverwriteTheOrdinaryOccurrence() {
        val timeline = FolderResumeTimeline()
        val order = listOf(a.id, b.id, a.id)
        timeline.replaced(false) { order }
        var original: FolderResumeTimeline.Checkpoint? = null
        assertTrue(timeline.startStack(
            checkpoint = { original = timeline.checkpoint(a.id, 18400, 2) },
            start = {
                assertNotNull(original)
                timeline.replaced(true) { error("Do not capture the primary as an ordinary queue") }
                true
            },
        ))
        assertNull(timeline.checkpoint(a.id, 0, 0))
        assertTrue(timeline.startStack({ error("Already parked") }, { true }))
        timeline.replaced(true) { listOf(b.id) }
        // stop/release clears the coordinator but leaves its playlist installed.
        assertNull(timeline.checkpoint(b.id, 3400, 0))
        assertEquals(FolderResumeTimeline.Checkpoint(a.id, 18400, order, 2), original)
        timeline.replaced(false) { listOf(b.id) }
        assertEquals(FolderResumeTimeline.Checkpoint(b.id, 5100, listOf(b.id), 0),
            timeline.checkpoint(b.id, 5100, 0))
        assertFalse(timeline.startStack({}, { false }))
        assertNotNull(timeline.checkpoint(b.id, 6100, 0))
        timeline.partialRestore()
        assertNull(timeline.checkpoint(b.id, 6200, 0)!!.queue)
    }

    @Test fun sameUriRegrantIsObservableButAnExistingPlayerStillWins() {
        val revoked = UserPreferences(scopedMediaTreeUri = tree, folderGrantRevision = 3)
        assertEquals(revoked.playbackLibraryScope(), revoked.copy(lastPositionMs = 7).playbackLibraryScope())
        val recovered = revoked.copy(folderGrantRevision = 4)
        assertNotEquals(revoked.playbackLibraryScope(), recovered.playbackLibraryScope())
        assertTrue(shouldRestoreSavedSession(serviceAlive = true, mediaItemCount = 0))
        assertFalse(shouldRestoreSavedSession(serviceAlive = true, mediaItemCount = 1))
    }

    @Test fun firstGrantMapsCurrentRowAndRepeatedQueueBeforeTheMigrationCommits() {
        val old = UserPreferences(scopedMediaTreeUri = tree, lastPath = raw,
            encodedQueue = StoredPathListCodec.encodeQueue(listOf(raw, "/sdcard/Music/B.wav", raw)),
            queueIndex = 2, localOverrides = mapOf(raw to LocalOverride("Edited.Vol.2.wav")))
        val restored = old.folderPlaybackQueue(listOf(b, a), roots)!!
        assertEquals(listOf(a.id, b.id, a.id), restored.files.map { it.id })
        assertEquals(2, restored.index)
        assertEquals("Edited.Vol.2.wav", restored.files[restored.index].displayTitle)
        assertTrue(old.folderPlaybackQueue(listOf(a), roots)!!.partial)
        val otherCase = file("夜.WAV")
        assertNull(old.folderPlaybackQueue(listOf(otherCase, b), roots))
        val untouched = FolderReferences(emptyList(), emptyList(), lastPath = raw, queue = listOf(raw))
        assertEquals(untouched, untouched.relink(listOf(otherCase), roots))
    }
}
