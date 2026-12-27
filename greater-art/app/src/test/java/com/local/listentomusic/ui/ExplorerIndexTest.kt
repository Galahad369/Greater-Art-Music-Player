package com.local.listentomusic.ui

import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import com.local.listentomusic.model.UNREPORTED_BROWSE_FOLDER
import org.junit.Assert.assertEquals
import org.junit.Test

class ExplorerIndexTest {
    private val now = 1_800_000_000_000L
    private fun track(path: String) =
        MediaFile("/Music/$path", path.substringAfterLast('/'), 120_000, 100, now, MediaKind.AUDIO)

    private fun ExplorerIndex.browse(
        folder: String = "",
        query: String = "",
        filter: ExplorerFilter = ExplorerFilter(),
    ) = page(ExplorerScope.FOLDERS, folder, query, filter, emptySet(), emptyList(), now)

    @Test fun eachLevelShowsOnlyDirectFilesAndCountsAllDescendants() {
        val one = track("Mix 2/Take.mp3")
        val two = track("Mix 2/Live/Set/Take.mp3")
        val three = track("Mix 20/Take.mp3")
        val root = track("Take.mp3")
        val index = ExplorerIndex(listOf(three, two, one, root), "/Music/")
        assertEquals(ExplorerPage(listOf(ExplorerFolder("Mix 2", 2), ExplorerFolder("Mix 20", 1)),
            listOf(root), listOf(three, two, one, root)), index.browse())
        assertEquals(ExplorerPage(listOf(ExplorerFolder("Mix 2/Live", 1)), listOf(one), listOf(two, one)),
            index.browse("Mix 2"))
        assertEquals(listOf(two), index.browse("Mix 2/Live/Set").files)
        assertEquals(ExplorerPage(emptyList(), emptyList()), index.browse("Mix"))
    }

    @Test fun unreportedPathsNeverRevealAnOpaqueIdOrEscapeTheSelectedRoot() {
        val id = "content://provider/secret/id.ogg"
        val opaque = track("Title.wav").copy(path = id, sourcePath = id)
        val nested = opaque.copy(path = "$id/1", relativePath = "Shows\\東京\\Title.MP3")
        val root = opaque.copy(path = "$id/2", relativePath = "Title.wav")
        val unknown = listOf(opaque, track("../secret/file.wav"), track("file.wav").copy(
            path = "/MusicCopy/secret/title.wav", sourcePath = "/MusicCopy/secret/title.wav")) +
            listOf("/secret/song.wav", "secret//song.wav", "../secret/song.wav", id, "", "\u0000/title.wav")
                .mapIndexed { i, bad -> opaque.copy(path = "$id/$i/bad", relativePath = bad) }
        val index = ExplorerIndex(unknown + listOf(nested, root), "/Music")
        assertEquals(listOf(root), index.browse().files)
        assertEquals(unknown, index.browse(UNREPORTED_BROWSE_FOLDER).files)
        assertEquals(listOf(nested), index.browse("Shows/東京").files)
        assertEquals(ExplorerPage(emptyList(), emptyList()), index.browse(query = "secret"))
        assertEquals(listOf("mp3", "wav"), index.extensions)
    }

    @Test fun folderAndMetadataSearchKeepEveryMatchingAncestorAndRespectCombinedFilters() {
        val clip = track("Shows/Paris/Été.MP4").copy(kind = MediaKind.VIDEO,
            name = "Title.v2", hasLocalTitle = true, artist = "Léon", album = "Spring")
        val other = track("Shows/Paris/Other.mp3")
        val index = ExplorerIndex(listOf(clip, other), "/Music")
        val video = ExplorerFilter(MediaKind.VIDEO, ".mp4", LengthFilter.SHORT, 1)
        for (query in listOf(" Paris ", "LEON", "spring", "Title", "ete.mp4")) {
            assertEquals(listOf(ExplorerFolder("Shows", 1)), index.browse("", query, video).folders)
            assertEquals(listOf(ExplorerFolder("Shows/Paris", 1)), index.browse("Shows", query, video).folders)
            assertEquals(listOf(clip), index.browse("Shows/Paris", query, video).files)
        }
        assertEquals(emptyList<ExplorerFolder>(), index.browse(filter = video.copy(kind = MediaKind.AUDIO)).folders)
        assertEquals(emptyList<ExplorerFolder>(), index.browse(filter = video.copy(extension = "mp3")).folders)
    }

    @Test fun flatScopesRespectIdentityAndOrderRatherThanMatchingNames() {
        val a = track("A/Same.mp3")
        val b = track("B/Same.mp3")
        val c = track("B/Other.flac")
        val index = ExplorerIndex(listOf(b, a, c), "/Music")
        fun flat(scope: ExplorerScope, query: String = "") = index.page(scope, "A", query, ExplorerFilter(),
            setOf(a.path, c.path, "missing"), listOf("missing", c.path, b.path, c.path), now)
        assertEquals(ExplorerPage(emptyList(), listOf(b, a)), flat(ExplorerScope.ALL, "same"))
        assertEquals(listOf(a, c), flat(ExplorerScope.FAVORITES).files)
        assertEquals(listOf(a), flat(ExplorerScope.FAVORITES, "same").files)
        assertEquals(listOf(c, b), flat(ExplorerScope.RECENT).files)
        assertEquals(listOf(b), flat(ExplorerScope.RECENT, "B/Same").files)
    }

    @Test fun artistAndAlbumGroupsNeverEscapeTheCurrentFolderSearchOrTab() {
        val a = track("Mix/Song.mp3")
        val b = track("Mix/Live/Song.mp3")
        val sibling = track("Mix 2/Song.mp3")
        val index = ExplorerIndex(listOf(b, track("Mix/Other.mp3"), sibling, a, track("Mix/Song.wav")), "/Music")
        val page = index.browse("Mix", "Song", ExplorerFilter(extension = "mp3"))
        assertEquals(listOf(a), page.files)
        assertEquals(listOf(b, a), page.groupFiles)
        fun grouped(scope: ExplorerScope) = index.page(scope, "", "Song", ExplorerFilter(),
            setOf(sibling.path), listOf(a.path, b.path), now).groupFiles
        assertEquals(listOf(sibling), grouped(ExplorerScope.FAVORITES))
        assertEquals(listOf(a, b), grouped(ExplorerScope.RECENT))
    }

    @Test fun recentResolvesUniqueSourceAliasesBeforeDedupButNeverGuessesACueOrAmbiguousFile() {
        val uri = "content://provider/tree/music/document/song"
        val stable = track("Song.mp3").copy(path = "content://provider/document/song", sourcePath = uri)
        val next = track("Next.mp3")
        fun recent(vararg files: MediaFile) = ExplorerIndex(files.toList() + next, "/Music").page(
            ExplorerScope.RECENT, "", "", ExplorerFilter(), emptySet(),
            listOf(uri, next.path, stable.path, "missing"), now).files
        assertEquals(listOf(stable, next), recent(stable))
        val exact = stable.copy(path = uri)
        assertEquals(listOf(exact, next, stable), recent(stable, exact))
        assertEquals(listOf(next, stable), recent(stable, stable.copy(path = "/other")))
        val cue = track("Cue.mp3").copy(path = "/Music/Cue.mp3#ga-cue=0:500", sourcePath = uri)
        assertEquals(listOf(next), recent(cue))
    }

    @Test fun switchingTypeKeepsOnlyCompatibleFormatsAndPreservesTimeFilters() {
        val video = track("Film.MP4").copy(kind = MediaKind.VIDEO)
        val audio = track("Song.mp4")
        val index = ExplorerIndex(listOf(video, audio, track("Music.mp3")), "/Music")
        assertEquals(listOf("mp3", "mp4"), index.extensionsFor(null))
        assertEquals(listOf("mp4"), index.extensionsFor(MediaKind.VIDEO))
        assertEquals(listOf("mp3", "mp4"), index.extensionsFor(MediaKind.AUDIO))
        val mp3 = ExplorerFilter(extension = "mp3", length = LengthFilter.SHORT, modifiedWithinDays = 7)
        val videoFilter = index.withKind(mp3, MediaKind.VIDEO)
        assertEquals(mp3.copy(kind = MediaKind.VIDEO, extension = ""), videoFilter)
        assertEquals(listOf(video), index.browse(filter = videoFilter).files)
        val clip = videoFilter.copy(extension = "mp4")
        assertEquals(clip.copy(kind = MediaKind.AUDIO), index.withKind(clip, MediaKind.AUDIO))
        assertEquals(clip.copy(kind = null), index.withKind(clip, null))
    }

    @Test fun lengthAndDateBoundariesDoNotIncludeUnknownMetadata() {
        val files = listOf(0L, 1L, 179_999L, 180_000L, 599_999L, 600_000L).map {
            track("$it.mp3").copy(durationMs = it)
        }
        val index = ExplorerIndex(files, "/Music")
        assertEquals(5, index.knownDurations)
        assertEquals(6, index.knownDates)
        fun lengths(length: LengthFilter) = index.browse(filter = ExplorerFilter(length = length)).files
        assertEquals(files, lengths(LengthFilter.ANY))
        assertEquals(files.slice(1..2), lengths(LengthFilter.SHORT))
        assertEquals(files.slice(3..4), lengths(LengthFilter.MEDIUM))
        assertEquals(files.takeLast(1), lengths(LengthFilter.LONG))
        val edge = track("edge.mp3").copy(modifiedMs = now - 86_400_000)
        val dates = ExplorerIndex(listOf(edge, track("old.mp3").copy(modifiedMs = edge.modifiedMs - 1),
            track("unknown.mp3").copy(modifiedMs = 0), track("future.mp3").copy(modifiedMs = now + 1)), "/Music")
        assertEquals(listOf(edge), dates.browse(filter = ExplorerFilter(modifiedWithinDays = 1)).files)
    }

    @Test fun aNormalScanCanReportNoDurationsWithoutLosingAnySongs() {
        val files = listOf("Long.wav","Short.mp3").map { track(it).copy(durationMs = 0, modifiedMs = 0) }
        val unknown = ExplorerIndex(files, "/Music")
        assertEquals(0, unknown.knownDurations)
        assertEquals(0, unknown.knownDates)
        assertEquals(files, unknown.browse().files)
    }
}
