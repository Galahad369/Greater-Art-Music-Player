package com.local.listentomusic.data

import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.LocalOverride
import com.local.listentomusic.model.playerTitle
import com.local.listentomusic.model.queueCoverFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.RecordingResume
import com.local.listentomusic.model.mediaTitle
import com.local.listentomusic.model.mediaLeaf

import org.junit.Test

class FolderContinuityTest {
    @Test fun restoredQueueCoverFollowsOnlyTheExactSavedIdWithoutChangingTheQueue() {
        val id = stableDocumentKey(EXTERNAL_STORAGE_AUTHORITY, "primary:Music/Album/clip.wav")
        val otherId = stableDocumentKey(EXTERNAL_STORAGE_AUTHORITY, "primary:Music/Other/clip.wav")
        val file = MediaFile(id, "clip.wav", 1000, 1, 1, MediaKind.AUDIO,
            sourcePath = "content://test/tree/Album/document/Album%2Fclip.wav")
        val sibling = file.copy(path = otherId, sourcePath = "content://test/tree/Other/document/Other%2Fclip.wav")
        val queue = listOf(file, sibling, file)
        val edit = LocalOverride("演奏 Vol.2.wav", "content://covers/green")
        val saved = mapOf(id to edit, file.sourcePath to LocalOverride("Wrong", "content://covers/wrong"))

        val first = saved.queueCoverFile(queue.first())
        check(first == file.copy(coverUri = edit.coverUri))
        check(saved.playerTitle(id, file, file.name) == edit.title)
        check(saved.queueCoverFile(first) === first)
        check(saved.queueCoverFile(sibling) === sibling)
        check(saved.playerTitle(otherId, sibling, sibling.name) == "clip")

        val replaced = mapOf(id to edit.copy(coverUri = "content://covers/blue")).queueCoverFile(queue.last())
        check(replaced.coverUri == "content://covers/blue" && replaced.thumbnailRequestId != first.thumbnailRequestId)
        val titleOnly = mapOf(id to LocalOverride(edit.title))
        check(titleOnly.queueCoverFile(replaced) == file)
        check(titleOnly.queueCoverFile(file) === file)
        val removed = emptyMap<String, LocalOverride>()
        check(removed.queueCoverFile(first) == file && removed.queueCoverFile(file) === file)
        check(queue.map { it.path } == listOf(id, otherId, id) && queue.all { it.coverUri.isEmpty() })
    }

    @Test fun sessionTitleUsesOnlyTheExactEditedFile() {
        val path = "content://test/tree/A/document/A%2Fclip.mp4"
        val other = "content://test/tree/B/document/B%2Fclip.mp4"
        val title = "GA49.Vol.2.mp4"
        val saved = mapOf(path to LocalOverride(title))
        val file = MediaFile(path, title, 1000, 1, 1, MediaKind.VIDEO)
        check(file.displayTitle == "GA49.Vol.2") // .49 session with no local-title flag
        check(saved.playerTitle(path, file, title) == title)
        check(saved.playerTitle(path, null, title) == title)
        check(saved.playerTitle(other, file, "clip.mp4") == "clip")
        check(saved.playerTitle(other, file.copy(path = other), title) == "GA49.Vol.2")
    }

    private fun migrate(history: List<PlayHistoryEntry>, raw: String, rows: List<MediaFile>, volumes: List<StorageVolumeRoot>): Pair<List<PlayHistoryEntry>, String> {
        val original = FolderReferences(emptyList(), emptyList(), history = history)
        val updated = original.relink(rows, volumes)
        return updated.history to original.relinkBookmarks(updated, raw)
    }

    @Test fun historyAndPosition() {
        val name = "繁體中文 + %2F 雨夜.mp4"
        val path = "/storage/emulated/0/Music/演奏/第二層/$name"
        val sibling = path.replace("演奏", "別處")
        val volumes = listOf(StorageVolumeRoot("primary", listOf("/storage/emulated/0", "/sdcard")))
        val id = stableDocumentKey(EXTERNAL_STORAGE_AUTHORITY, "primary:Music/演奏/第二層/$name")
        val file = MediaFile(id, name, 965000, 40000, 1, MediaKind.VIDEO,
            sourcePath = "content://com.android.externalstorage.documents/tree/primary%3AMusic/document/" + id.substringAfterLast('/'))
        val rows = listOf(file)
        val old = FolderReferences(emptyList(), emptyList(), lastPath = path, overridePaths = listOf(path,sibling),
            queue = listOf(path, sibling, path))
        val fresh = old.relink(rows,volumes)
        check(fresh.queue == listOf(id, sibling, id) && fresh.lastPath == id && fresh.overridePaths == listOf(id,sibling))
        check(mediaLeaf(id) == name && mediaTitle(name,id) == name.removeSuffix(".mp4"))
        check(file.displayTitle == "繁體中文 + %2F 雨夜")
        val edited = file.copy(name = "紅葉 Vol. 2.mp4", hasLocalTitle = true)
        check(edited.displayTitle == "紅葉 Vol. 2.mp4" && edited.path == id)
        val scope = PlaybackLibraryScope("content://com.android.externalstorage.documents/tree/primary%3AMusic", emptySet())
        check(scope.savedRow(path,rows,volumes) == file && scope.savedRow(id,rows,volumes) == file)
        check(scope.savedRow(sibling,rows,volumes) == null)
        println("PASS exact Library identity, unedited filename, sibling exclusion, repeated queue IDs and override key")
        val prior = listOf(PlayHistoryEntry(path, 55),PlayHistoryEntry(sibling, 43),PlayHistoryEntry(path, 11))
        val raw = RecordingResume.update(RecordingResume.update("",RecordingResume.key(path),71500),RecordingResume.key(sibling),11000)
        val (history,marks) = migrate(prior,raw,rows,volumes)
        val matches = history.map { entry -> rows.firstOrNull { it.path == entry.path || it.sourcePath == entry.path } }
        val position = RecordingResume.read(marks)[RecordingResume.key(file.path)]
        println("History matches: " + matches.map { it != null } + " (expected true, false, true). Resume ms: $position (expected 71500).")
        check(history.map { it.playedAtEpochMs } == listOf(55L,43L,11L) && history[1] == prior[1])
        check(RecordingResume.read(marks)[RecordingResume.key(sibling)] == 11000L)
        check(matches == listOf(file,null,file) && position == 71500L) { "History or resume lost its link after stable ID change" }
        check(migrate(history,marks,rows,volumes) == history to marks)
        val newer = RecordingResume.update(raw,RecordingResume.key(file.path),122000L)
        check(RecordingResume.read(migrate(prior,newer,rows,volumes).second)[RecordingResume.key(id)] == 122000L)
        check(migrate(prior,raw,emptyList(),volumes) == prior to raw)
        println("PASS repeated history, resume bookmark, newer position, idempotence and no grant")
    }


    @Test fun previousGrant() {
        val authority = EXTERNAL_STORAGE_AUTHORITY
        val doc = "primary:Music/現場/第二層/夜 + %2F.wav"
        val id = stableDocumentKey(authority,doc)
        fun grant(root: String) = "content://$authority/tree/" + encodeUriComponent(root)
        val parent = grant("primary:Music")
        val child = grant("primary:Music/現場")
        val now = MediaFile(id, "夜 + %2F.wav", 1000, 200, 1, MediaKind.AUDIO, sourcePath = "$parent/document/" + encodeUriComponent(doc))
        val rows = listOf(now)
        val old = "$child/document/" + encodeUriComponent(doc)
        val scope = PlaybackLibraryScope(parent,emptySet())
        fun resolve(key:String): MediaFile? {
            val exact = FolderReferences(emptyList(), emptyList(), lastPath=key).relink(rows,emptyList()).lastPath!!
            return scope.savedRow(exact,rows,emptyList())
        }
        check(resolve(id) == now && resolve(now.sourcePath) == now)
        check(resolve(old.replace("com.android.externalstorage.documents","other.provider")) == null)
        check(resolve(old.replace(encodeUriComponent(doc),encodeUriComponent("primary:Other/夜 + %2F.wav"))) == null)
        check(resolve(old + "?other=1") == null)
        check(resolve(old.replace("document/","document/path/")) == null)
        println("PASS stable ID, current grant, wrong provider, different file, unexpected query and malformed path")
        val refs = FolderReferences(emptyList(), emptyList(), queue=listOf(old,old), overridePaths=listOf(old))
        val migrated = refs.relink(rows,emptyList())
        check(migrated.queue == listOf(now.id,now.id) && migrated.overridePaths == listOf(now.id))
        val found = resolve(old)
        check(found == now && found.sourcePath == now.sourcePath) { "Same provider and document ID under previous tree failed to reconnect" }
        println("PASS previous tree resolves to current readable identity, without opening the previous grant")
    }
}
