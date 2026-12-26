package com.local.listentomusic.data

import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.StackAudioSide
import com.local.listentomusic.model.expandStackKeyword
import com.local.listentomusic.model.matchesStackKeyword
import com.local.listentomusic.model.searchText
import com.local.listentomusic.model.mediaLeaf
import org.junit.Assert.assertEquals
import org.junit.Test

class FolderMigrationTest {
    private val roots = listOf(StorageVolumeRoot("primary", listOf("/storage/emulated/0", "/sdcard")))
    private val first = "/sdcard/Mix/夜 + %.wav"
    private val second = "/storage/emulated/0/Mix/B.wav"
    private val other = "/storage/emulated/0/Other/B.wav"
    private fun document(name: String) = MediaFile(
        stableDocumentKey(EXTERNAL_STORAGE_AUTHORITY, "primary:Mix/$name"), name, 2500, 100, 1, MediaKind.AUDIO,
        sourcePath = "content://provider/tree/chosen/document/$name"
    )
    private val a = document("夜 + %.wav")
    private val b = document("B.wav")
    private val files = listOf(a, b)
    private val playlist = LocalPlaylist("id", "Mix", listOf(second, other, first))
    private val track = SavedStackTrack(first, .32f, muted = true, offsetMs = -123,
        alignmentScale = 1.0001, alignmentOffsetUs = -123456.5, side = StackAudioSide.LEFT)
    private val stack = SavedStack("group", "Test", listOf(track, SavedStackTrack(second, solo = true,
        side = StackAudioSide.RIGHT)), first, loopEnabled = false, keyword = "Mix")

    @Test fun upgradeFindsOriginalSongsInOrderWithoutBorrowingSibling() {
        val saved = FolderReferences(listOf(playlist), listOf(stack)).relink(files, roots).playlists.single()
        assertEquals(listOf(b, a), expandStackKeyword(saved.paths, files, saved.stackKeyword))
        assertEquals(listOf(b.path, other, a.path), saved.paths)
    }

    @Test fun nestedKeywordsUseReadableNamesNotTheAndroidGrant() {
        val nested = b.copy(relativePath = "演奏/ライヴ + 100%/B.wav")
        assertEquals(true, matchesStackKeyword(nested, "ライヴ + 100%"))
        assertEquals(false, matchesStackKeyword(nested, "content://provider"))
        assertEquals(false, matchesStackKeyword(nested, "document"))
    }

    @Test fun aSharedAliasDoesNotBlockAnUnrelatedSongInTheSameList() {
        val old = playlist.copy(paths = listOf(first, a.id, second))
        assertEquals(listOf(first, a.id, b.id),
            FolderReferences(listOf(old), emptyList()).relink(files, roots).playlists.single().paths)
    }

    @Test fun searchKeepsJapaneseVoicingAndAcceptsComposedText() {
        assertEquals(searchText("Café"), searchText("CAFE"))
        assertEquals(searchText("ガ"), searchText("カ\u3099"))
        assertEquals(false, searchText("ガ") == searchText("カ"))
    }

    @Test fun displayDecodesTheDocumentOnceButNeverDecodesLiteralNames() {
        val literal = "ガ + %2F #? 歌.wav"
        assertEquals(literal, mediaLeaf(document(literal).id))
        assertEquals(literal, mediaLeaf("/sdcard/演奏/$literal"))
    }

    @Test fun editsAndDuplicateQueueOccurrencesMoveTogetherEvenWithAMissingFile() {
        val old = FolderReferences(emptyList(), emptyList(), lastPath = first,
            overridePaths = listOf(first, second, other), queue = listOf(first, second, first, other))
        val partial = old.relink(listOf(a), roots)
        assertEquals(listOf(a.id, second, other), partial.overridePaths)
        val both = partial.relink(files, roots)
        assertEquals(listOf(a.id, b.id, other), both.overridePaths)
        assertEquals(listOf(a.id, b.id, a.id, other), both.queue)
        assertEquals(a.id, both.lastPath)
        assertEquals(both, both.relink(files, roots))
        val conflict = old.copy(overridePaths = listOf(first, a.id, second))
        assertEquals(listOf(first, a.id, b.id), conflict.relink(files, roots).overridePaths)
    }

    @Test fun savedStackKeepsPrimarySettingsAndBothChannels() {
        val saved = FolderReferences(listOf(playlist), listOf(stack)).relink(files, roots).stacks.single()
        val restored = SavedStackCodec.decode(SavedStackCodec.encode(listOf(saved))).single()
        assertEquals(stack.copy(primaryPath = a.id, tracks = listOf(
            track.copy(path = a.id), stack.tracks[1].copy(path = b.id)
        )), restored)
    }

    @Test fun partialSelectionThenRegrantIsLosslessAndRepeatable() {
        val old = FolderReferences(listOf(playlist), listOf(stack), listOf(first, other), listOf(second, first), second)
        assertEquals(old, old.relink(emptyList(), roots))
        val one = old.relink(listOf(a), roots)
        assertEquals(listOf(a.id, other), one.favourites)
        assertEquals(listOf(second, a.id), one.order)
        assertEquals(second, one.lastPath)
        val both = one.relink(files, roots)
        assertEquals(b.id, both.lastPath)
        assertEquals(listOf(b.id, a.id), both.order)
        assertEquals(old.relink(files, roots), both)
        assertEquals(both, both.relink(files, roots))
    }

    @Test fun aliasesCannotConsumeASecondMixerSlot() {
        val two = stack.copy(tracks = listOf(track, track.copy(path = a.id, muted = false)))
        val old = FolderReferences(emptyList(), listOf(two))
        assertEquals(old, old.relink(files, roots))
    }

    @Test fun stackAndLibraryAgreeBeforeAndAfterSelection() {
        val legacy = listOf(a.copy(path = first, sourcePath = first), b.copy(path = second, sourcePath = second))
        val old = FolderReferences(listOf(playlist), listOf(stack))
        assertEquals(legacy.map { it.id }, old.stacks.single().tracks.map { it.path })
        val updated = old.relink(files, roots)
        val ids = updated.stacks.single().tracks.map { it.path }
        assertEquals(files, ids.map { id -> files.single { it.id == id } })
        assertEquals(a.id, updated.stacks.single().primaryPath)
        assertEquals(old, old.relink(listOf(document("other.wav")), roots))
    }

    @Test fun betaPanAndRateMapAreNotReencodedAsStereoOrDroppedWhenRelinking() {
        // Literal suffixes from the private beta through .40. A codec self-round-trip alone
        // would miss a reader and writer that both discard unrecognized channel settings.
        val old = SavedStackCodec.encode(listOf(stack))
            .replace("~LEFT,", "~p:-0.39~r:2500.0:1.0001;4000.0:1.0,")
            .replace("~RIGHT", "~p:0.64") + "|sound"
        val decoded = SavedStackCodec.decode(old)
        assertEquals(old, SavedStackCodec.encode(decoded))
        val mapped = FolderReferences(emptyList(), decoded).relink(files, roots)
        val saved = SavedStackCodec.decode(SavedStackCodec.encode(mapped.stacks)).single()
        assertEquals(decoded.single().copy(primaryPath = a.id,
            tracks = decoded.single().tracks.mapIndexed { i, slot -> slot.copy(path = files[i].id) }), saved)
        assertEquals(saved, saved.replaceTrackFile(a.id, first)?.replaceTrackFile(first, a.id))
    }

    @Test fun restoreUsesTheMiddleOfTheActiveListAndKeepsTheExactOccurrence() {
        val third = document("C.wav")
        val ordered = listOf(b, a, third)
        assertEquals(FolderQueue(ordered, 1), folderQueue(a, ordered, ordered, emptyList(), -1))
        val edited = listOf(a, third, a, b)
        val ids = StoredPathListCodec.decode(StoredPathListCodec.encodeQueue(edited.map { it.id }))
        assertEquals(FolderQueue(edited, 2), folderQueue(a, ordered, ordered, ids, 2))
        assertEquals(FolderQueue(listOf(a), 0, partial = true), folderQueue(a, files, files, ids, 2))
        assertEquals(FolderQueue(listOf(a), 0), folderQueue(a, files, listOf(b), emptyList(), -1))
    }
}
