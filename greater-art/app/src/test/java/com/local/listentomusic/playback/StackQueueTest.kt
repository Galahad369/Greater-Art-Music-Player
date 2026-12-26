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

    @Test fun restoringFoldedTakeAfterReorderKeepsBothOrdinaryRepeatsAndTheMarkedRow() {
        val mix = group("lead", "voice", "third")
        val lead = song("lead")
        val voice = song("voice")
        val repeatLead = lead.copy(name = "second lead")
        val repeatVoice = voice.copy(name = "second voice")
        val tail = song("tail")
        val queue = StackQueue.create(listOf(lead, voice, song("third"), tail, repeatLead, repeatVoice), mix)
        val edited = queue.withOrder(listOf(repeatLead, lead, tail, repeatVoice), 1)
        val restored = edited.update(group("lead", "third"))
        assertEquals(1, restored.index)
        assertEquals(listOf(repeatLead, lead, voice, tail, repeatVoice), restored.files)
        val folded = restored.update(mix)
        assertEquals(edited.files, folded.files)
        assertEquals(edited.index, folded.index)
    }

    @Test fun repeatedEditsKeepActualFoldsButNeverResurrectFilteredOrAbsentRows() {
        val mix = group("lead", "voice", "third", "outside")
        val queue = StackQueue.create(listOf("voice", "lead", "third", "removed", "tail").map(::song), mix)
        val edited = queue.withOrder(listOf(song("tail"), song("lead")), 1)
            .withOrder(listOf(song("lead"), song("tail")), 0)
        val restored = edited.update(group("lead", "third"))
        assertEquals(listOf("voice", "lead", "tail"), restored.files.map { it.path })
        assertEquals(1, restored.index)
    }

    @Test fun unlistedCompanionNeverConsumesAnExplicitRepeatAfterAnEdit() {
        val mix = group("lead", "voice", "outside")
        val queue = StackQueue.create(listOf(song("lead"), song("voice")), mix)
        val edited = queue.withOrder(listOf(song("outside"), song("lead")), 1)
        val removed = edited.update(group("lead", "voice"))
        assertEquals(edited.files, removed.files)
        assertEquals(edited.files, removed.update(mix).files)
    }

    @Test fun promotedVisualKeepsTheOriginalLeadOccurrenceAcrossTwoEdits() {
        val mix = group("lead", "voice", "third")
        val lead = song("lead")
        val voice = song("voice")
        val repeatVoice = voice.copy(name = "ordinary voice")
        val tail = song("tail")
        val queue = StackQueue.create(listOf(lead, voice, song("third"), tail, repeatVoice), mix)
        val promoted = queue.update(mix.copy(primaryPath = "voice"))
        val edited = promoted.withOrder(listOf(tail, voice, repeatVoice), 1)
            .withOrder(listOf(repeatVoice, tail, voice), 2)
        val removed = edited.update(group("voice", "third"))
        assertEquals(listOf(repeatVoice, tail, lead, voice), removed.files)
        assertEquals(3, removed.index)
        val switchedBack = removed.update(mix).update(group("lead", "third"))
        assertEquals(listOf(repeatVoice, tail, lead, voice), switchedBack.files)
        assertEquals(2, switchedBack.index)
    }

    @Test fun promotingARealTakeDoesNotTurnAnOutsideLeadIntoAPlaylistRow() {
        val mix = group("outside", "voice", "third")
        val queue = StackQueue.create(listOf("voice", "third", "tail").map(::song), mix)
        val promoted = queue.update(mix.copy(primaryPath = "voice"))
            .withOrder(listOf(song("tail"), song("voice")), 1)
        val removed = promoted.update(group("voice", "third"))
        assertEquals(listOf("tail", "voice"), removed.files.map { it.path })
        assertEquals(1, removed.index)
        val switchedBack = removed.update(mix).update(group("outside", "third"))
        assertEquals(listOf("tail", "outside", "voice"), switchedBack.files.map { it.path })
        assertEquals(1, switchedBack.index)
    }

    @Test fun addingAnOutsideTakeKeepsTheSurvivingAnchorAfterAVisualChange() {
        val mix = group("lead", "voice", "third", "drums")
        val queue = StackQueue.create(listOf("lead", "voice", "third", "drums", "tail").map(::song), mix)
        val edited = queue.withOrder(listOf(song("tail"), song("lead")), 1)
        val surviving = edited.update(group("voice", "drums"))
        assertEquals(listOf("tail", "lead", "voice", "third"), surviving.files.map { it.path })
        val promoted = surviving.update(group("drums", "voice"))
        assertEquals(listOf("tail", "lead", "drums", "third"), promoted.files.map { it.path })
        assertEquals(2, promoted.index)
        val expanded = promoted.update(group("drums", "voice", "outside"))
        assertEquals(promoted.files, expanded.files)
        assertEquals(promoted.index, expanded.index)
    }
}
