package com.local.listentomusic.playback

import androidx.media3.common.MediaItem
import com.local.listentomusic.model.MediaFile

/**
 * One top-level queue position represents the whole mix. Keep the original order:
 * changing the primary visual must not move this position to the new visual's old row.
 */
internal class StackQueue private constructor(
    private val source: List<MediaFile>,
    private val anchor: String,
    private val members: Set<String>,
    val files: List<MediaFile>,
    val index: Int,
    private val edited: EditedOrder? = null,
) {
    // After a playlist edit, source already contains one collapsed Stack entry.
    // Its position, not the first matching path, identifies it among explicit repeats.
    private data class EditedOrder(
        val marker: Int,
        val folded: Set<String>,
        val occurrences: List<MediaFile>,
    )

    fun update(stack: StackSession): StackQueue {
        if (stack.slots.size == members.size && stack.slots.all { it.file.path in members }) {
            if (stack.primaryPath == files[index].path) return this
            val next = stack.slots.firstOrNull { it.file.path == stack.primaryPath } ?: return this
            val changed = files.toMutableList()
            changed[index] = next.file
            return StackQueue(source, anchor, members, changed, index, edited)
        }
        if (edited != null) {
            val primary = stack.slots.firstOrNull { it.file.path == stack.primaryPath }?.file
                ?: stack.slots.first().file
            val paths = stack.slots.mapTo(mutableSetOf()) { it.file.path }
            // Retain the surviving anchor through later visual changes.
            val key = anchor.takeIf { it in paths } ?: primary.path
            val newlyFolded = (paths - edited.folded).toMutableSet()
            val changed = ArrayList<MediaFile>(source.size)
            var position = 0
            for ((i, file) in source.withIndex()) {
                if (i == edited.marker) {
                    val pivot = edited.occurrences.indexOfFirst { it.path == key }
                    position = changed.size
                    for ((j, take) in edited.occurrences.withIndex()) {
                        if (take.path in paths) continue
                        changed.add(take)
                        if (j < pivot) position++
                    }
                    changed.add(position, primary)
                } else if (!newlyFolded.remove(file.path)) changed.add(file)
            }
            return StackQueue(source, key, paths, changed, position, edited)
        }
        return create(source, stack, anchor.takeIf { id -> stack.slots.any { it.file.path == id } })
    }

    fun withOrder(ordered: List<MediaFile>, position: Int): StackQueue {
        // Keep the actual folded occurrences, including the old lead if present.
        // A displayed primary is not evidence that it ever had a playlist row.
        val remaining = (members - edited?.folded.orEmpty()).toMutableSet()
        val occurrences = mutableListOf<MediaFile>()
        for ((i, file) in source.withIndex()) {
            if (edited != null && i == edited.marker) {
                edited.occurrences.filterTo(occurrences) { it.path in members }
            } else if (remaining.remove(file.path)) {
                occurrences.add(file)
            }
        }
        return StackQueue(ordered, anchor, members, ordered, position, EditedOrder(position, members, occurrences))
    }

    companion object {
        fun create(source: List<MediaFile>, stack: StackSession, anchor: String? = null): StackQueue {
            val primary = stack.slots.firstOrNull { it.file.path == stack.primaryPath }?.file
                ?: stack.slots.first().file
            val key = anchor ?: primary.path
            val members = stack.slots.mapTo(mutableSetOf()) { it.file.path }
            // Fold one occurrence per take. Repeated playlist entries are intentional.
            val remaining = members.toMutableSet()
            val files = ArrayList<MediaFile>(source.size)
            var index = -1
            for (file in source) {
                if (!remaining.remove(file.path)) files.add(file)
                else if (file.path == key) {
                    index = files.size
                    files.add(primary)
                }
            }
            if (index < 0) {
                index = 0
                files.add(0, primary)
            }
            return StackQueue(source, key, members, files, index)
        }
    }
}

/** Main-thread queue state shared by the Activity and the expanded player window.
 * Never append navigation entries to the coordinator's single-item video timeline.
 */
internal object StackQueueNavigation {
    var active: StackQueue? = null
        private set
    private var starting: StackQueue? = null

    private const val MIX_KEY = "com.local.listentomusic.stackEntry"
    private data class ReturnPoint(val token: String, val mix: StackSession, val queue: StackQueue)
    private var parked: ReturnPoint? = null

    fun onSession(session: StackSession) {
        active = if (!session.active) null else (active ?: starting)?.update(session)
            ?: StackQueue.create(emptyList(), session)
    }

    fun start(mix: StackSession, queue: StackQueue): Boolean {
        val slots = mix.slots.sortedBy { it.file.path != mix.primaryPath }
        starting = queue
        try {
            // start() publishes the empty old session, then the new primary, synchronously.
            if (!StackPlayback.start(slots.map { it.file }, slots.associate { it.file.path to it.side })) return false
        } finally {
            starting = null
        }
        parked = null
        QueueStartOrder.advance()
        slots.forEach { slot ->
            StackPlayback.setVolume(slot.file.path, slot.volume)
            if (slot.muted) StackPlayback.toggleMute(slot.file.path)
            if (slot.solo) StackPlayback.toggleSolo(slot.file.path)
        }
        StackPlayback.setLoop(mix.loopEnabled)
        StackPlayback.setAlignments(slots.associate { it.file.path to
            StackAlignment(it.offsetMs, 1.0, true, timeScale = it.alignmentScale,
                offsetUs = it.alignmentOffsetUs ?: it.offsetMs * 1000.0) })
        return true
    }

    // Mark only this occurrence. The same file in another playlist is an ordinary song.
    fun park(queue: StackQueue, mix: StackSession, item: MediaItem): MediaItem {
        val point = ReturnPoint(java.util.UUID.randomUUID().toString(), mix, queue)
        parked = point
        val extras = android.os.Bundle(item.mediaMetadata.extras ?: android.os.Bundle.EMPTY)
        extras.putString(MIX_KEY, point.token)
        return item.buildUpon().setMediaMetadata(item.mediaMetadata.buildUpon().setExtras(extras).build()).build()
    }

    fun forget() { parked = null }

    fun isReturnPoint(item: MediaItem?): Boolean {
        val point = parked ?: return false
        return item != null && item.mediaId == point.mix.primaryPath &&
            item.mediaMetadata.extras?.getString(MIX_KEY) == point.token
    }

    fun resume(player: androidx.media3.common.Player): Boolean {
        val point = parked ?: return false
        if (!isReturnPoint(player.currentMediaItem)) return false
        parked = null
        val original = point.queue
        val index = player.currentMediaItemIndex
        val sameOrder = index == original.index && player.mediaItemCount == original.files.size &&
            original.files.indices.all { original.files[it].path == player.getMediaItemAt(it).mediaId }
        val queue = if (sameOrder) original else {
            // Respect intervening edits and entries filtered out by the session's access check.
            val known = original.files.associateBy { it.path }
            val files = List(player.mediaItemCount) {
                val item = player.getMediaItemAt(it)
                known[item.mediaId] ?: com.local.listentomusic.model.mediaFileFromSession(item)
            }
            original.withOrder(files, index)
        }
        return start(point.mix, queue)
    }
}
