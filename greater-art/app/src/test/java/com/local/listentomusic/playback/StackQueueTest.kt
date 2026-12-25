package com.local.listentomusic.playback

import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.StackAudioSide
import com.local.listentomusic.model.queueEntries
import com.local.listentomusic.model.visibleQueueRows
import org.junit.Assert.*
import org.junit.Test

class StackQueueTest {
    private fun song(id: String) = MediaFile(id, "$id.mp4", 10000, 10, 0, MediaKind.VIDEO)
    private fun group(vararg names: String) =
        StackSession(names.map { StackSlot(song(it)) }, names.first())

    @Test fun groupOccupiesOnePositionAndKeepsNeighboursOnVisualChange() {
        val songs = listOf("two", "before", "lead", "three", "after", "next").map(::song)
        val stack = group("lead", "two", "three")
        val queue = StackQueue.create(songs, stack)
        assertEquals(1, queue.index)
        assertEquals(listOf("before", "lead", "after", "next"), queue.files.map { it.path })
        val promoted = queue.update(stack.copy(primaryPath = "three"))
        assertEquals(1, promoted.index)
        assertEquals(listOf("before", "three", "after", "next"), promoted.files.map { it.path })
        assertSame(promoted, promoted.update(stack.copy(primaryPath = "three", positionMs = 900)))
    }

    @Test fun preserveExplicitRepeatsAndReturnRemovedCompanionsToTheList() {
        val songs = listOf("before", "lead", "other", "after", "lead", "other", "after").map(::song)
        val queue = StackQueue.create(songs, group("lead", "other", "third"))
        assertEquals(listOf("before", "lead", "after", "lead", "other", "after"), queue.files.map { it.path })
        assertEquals(songs, queue.update(group("lead", "third")).files)
    }

    @Test fun outsidePlaylistStillHasAReachableStackAndOrdinarySongs() {
        val queue = StackQueue.create(listOf(song("one"), song("two")), group("missing", "extra"))
        assertEquals(0, queue.index)
        assertEquals(listOf("missing", "one", "two"), queue.files.map { it.path })
    }

    @Test fun searchKeepsParentWithoutGivingCompanionsTheirOwnTransportPosition() {
        val entries = queueEntries(listOf("before", "lead", "after").map(::song))
        val voices = listOf(song("second"), song("third"))
        val all = visibleQueueRows(entries, 1, voices, "")
        assertEquals(listOf("before", "lead", "second", "third", "after"), all.map { it.file.path })
        assertEquals(listOf(0, 1, 1, 1, 2), all.map { it.index })
        assertEquals(all.size, all.distinctBy { it.stableKey }.size)
        val match = visibleQueueRows(entries, 1, voices, "THIRD")
        assertEquals(listOf("lead", "third"), match.map { it.file.path })
        assertFalse(match.first().isCompanion)
        assertTrue(match.last().isCompanion)
        assertEquals(2, visibleQueueRows(entries, 1, voices, "after").single().index)
        assertSame(entries, visibleQueueRows(entries, 1, emptyList(), ""))
    }

    @Test fun reenterUsesTheSamePrimaryTimingAndMixControls() {
        val harmony = StackSlot(song("voice"), side = StackAudioSide.LEFT, volume = .4f, muted = true,
            offsetMs = 203, alignmentOffsetUs = 202750.0, alignmentScale = 1.001)
        val lead = StackSlot(song("lead"), side = StackAudioSide.RIGHT, solo = true)
        val mix = StackSession(listOf(harmony, lead), "lead", loopEnabled = true)
        val queue = StackQueue.create(listOf(song("before"), lead.file, harmony.file, song("after")), mix)
        val commands = mutableListOf<String>()
        try {
            StackPlayback.startCommand = { files, sides ->
                assertEquals(mapOf("lead" to StackAudioSide.RIGHT, "voice" to StackAudioSide.LEFT), sides)
                assertEquals(listOf(lead.file, harmony.file), files)
                StackPlayback.publish(StackSession())
                StackPlayback.publish(mix)
                true
            }
            StackPlayback.volumeCommand = { path, volume -> commands.add("volume $path $volume") }
            StackPlayback.muteCommand = { commands.add("mute $it") }
            StackPlayback.soloCommand = { commands.add("solo $it") }
            StackPlayback.loopCommand = { commands.add("loop $it") }
            StackPlayback.alignmentsCommand = { mappings, fromReview ->
                assertFalse("Restoring a saved queue is not a new Apply", fromReview)
                val voice = mappings.getValue("voice")
                assertEquals(202750.0, voice.offsetUs, 0.0)
                assertEquals(1.001, voice.timeScale, 0.0)
                assertEquals(203L, voice.offsetMs)
                commands.add("align")
            }
            assertTrue(StackQueueNavigation.start(mix, queue))
            assertSame(queue, StackQueueNavigation.active)
            assertEquals(listOf("volume lead 1.0", "solo lead", "volume voice 0.4", "mute voice",
                "loop true", "align"), commands)
            StackPlayback.publish(mix.copy(primaryPath = "voice"))
            assertEquals(listOf("before", "voice", "after"), StackQueueNavigation.active!!.files.map { it.path })
            StackPlayback.publish(StackSession())
            assertNull(StackQueueNavigation.active)
        } finally {
            StackPlayback.detach()
        }
    }

    @Test fun changingVisualAfterReorderKeepsTheMarkedDuplicate() {
        val mix = group("lead", "voice")
        val edited = listOf("lead", "voice", "before", "lead", "after").map(::song)
        val queue = StackQueue.create(emptyList(), mix).withOrder(edited, 3)
        val switched = queue.update(mix.copy(primaryPath = "voice"))
        assertEquals(3, switched.index)
        assertEquals(listOf("lead", "voice", "before", "voice", "after"), switched.files.map { it.path })
    }

    @Test fun editedQueueKeepsMarkedDuplicateWhenMembershipChanges() {
        val mix = group("lead", "voice")
        val edited = listOf("lead", "voice", "before", "lead", "after").map(::song)
        val queue = StackQueue.create(emptyList(), mix).withOrder(edited, 3)
        val added = queue.update(group("lead", "voice", "new"))
        assertEquals(3, added.index)
        assertEquals(edited, added.files)
        val folded = added.update(group("voice", "lead", "before"))
        assertEquals(2, folded.index)
        assertEquals(listOf("lead", "voice", "voice", "after"), folded.files.map { it.path })
        val restored = folded.update(mix)
        assertEquals(3, restored.index)
        assertEquals(edited, restored.files)
    }
}
