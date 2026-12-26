package com.local.listentomusic.data

import com.local.listentomusic.model.StackAudioSide
import java.util.Base64

/** A simultaneous mix, deliberately independent of sequential Library playlists. */
data class SavedStackTrack(val path: String, val volume: Float = 1f, val muted: Boolean = false, val solo: Boolean = false,
    val offsetMs: Long = 0L, val alignmentScale: Double = 1.0, val alignmentOffsetUs: Double? = null,
    val side: StackAudioSide = StackAudioSide.STEREO, val rateChanges: List<SavedRateChange> = emptyList())

// Preserve the saved time map across folder changes. Playback is unchanged.
data class SavedRateChange(val atMs: Double, val scale: Double) {
    init { require(atMs.isFinite() && atMs > 0.0 && scale in .97..1.03) }
}

data class SavedStack(
    val id: String,
    val name: String,
    val tracks: List<SavedStackTrack>,
    val primaryPath: String,
    val loopEnabled: Boolean = true,
    val keyword: String = "",
    val useSoundClock: Boolean = false,
)

/** Replace one identity, not its mixer channel. Never collapse two distinct slots. */
internal fun SavedStack.replaceTrackFile(oldPath: String, newPath: String): SavedStack? {
    if (newPath.isBlank() || tracks.none { it.path == oldPath } ||
        (oldPath != newPath && tracks.any { it.path == newPath })) return null
    return copy(tracks = tracks.map { if (it.path == oldPath) it.copy(path = newPath) else it },
        primaryPath = if (primaryPath == oldPath) newPath else primaryPath)
}

internal object SavedStackCodec {
    // Playback tolerates unknown mixer tokens. Re-encoding that view would erase them,
    // even from presets outside the selected folder. Only change verified path fields.
    fun relink(raw: String, old: List<SavedStack>, updated: List<SavedStack>): String? {
        if (old.size != updated.size) return null
        val lines = raw.split('\n').toMutableList()
        var index = 0
        for ((lineIndex, line) in lines.withIndex()) {
            if (line.isBlank()) continue
            val before = old.getOrNull(index) ?: return null
            val after = updated[index++]
            if (before == after) continue
            val fields = line.split('|').toMutableList()
            if (fields.size < 6 || fields[0] != encode(before.id) || before.id != after.id ||
                fields[2] != encode(before.primaryPath)) return null
            val tracks = fields[5].split(',').toMutableList()
            if (tracks.size != before.tracks.size || tracks.size != after.tracks.size) return null
            for (slot in tracks.indices) {
                val path = encode(before.tracks[slot].path)
                if (!tracks[slot].startsWith("$path~")) return null
                tracks[slot] = encode(after.tracks[slot].path) + tracks[slot].substring(path.length)
            }
            fields[2] = encode(after.primaryPath)
            fields[5] = tracks.joinToString(",")
            lines[lineIndex] = fields.joinToString("|")
        }
        return if (index == old.size) lines.joinToString("\n") else null
    }

    private fun idToken(row: String) = row.substringBefore('|').trimEnd('=')

    // Retain only the deleted row, not a decoded copy or a stale snapshot of all presets.
    class Removed(private val row: String, private val index: Int) {
        fun restoreInto(current: String): String {
            if (current.isEmpty()) return row
            val lines = current.split('\n').toMutableList()
            val token = SavedStackCodec.idToken(row)
            if (lines.any { SavedStackCodec.idToken(it) == token }) return current
            lines.add(index.coerceAtMost(lines.size), row)
            return lines.joinToString("\n")
        }
    }

    fun removeForUndo(raw: String, id: String): Pair<String, Removed>? {
        val token = encode(id)
        val lines = raw.split('\n').toMutableList()
        val index = lines.indices.singleOrNull { idToken(lines[it]) == token } ?: return null
        val row = lines.removeAt(index)
        if (decode(row).singleOrNull()?.id != id) return null
        return lines.joinToString("\n") to Removed(row, index)
    }

    fun without(raw: String, id: String): String {
        val prefix = encode(id) + "|"
        return raw.split('\n').filterNot { it.startsWith(prefix) }.joinToString("\n")
    }

    private fun encode(value: String) = Base64.getUrlEncoder().withoutPadding().encodeToString(value.toByteArray(Charsets.UTF_8))
    private fun decodeText(value: String) = String(Base64.getUrlDecoder().decode(value), Charsets.UTF_8)

    fun encode(stacks: List<SavedStack>): String = stacks.joinToString("\n") { stack ->
        listOf(encode(stack.id), encode(stack.name), encode(stack.primaryPath), stack.loopEnabled.toString(),
            encode(stack.keyword), stack.tracks.joinToString(",") {
                "${encode(it.path)}~${it.volume}~${it.muted}~${it.solo}~${it.offsetMs}" +
                    (if (it.alignmentOffsetUs != null || it.alignmentScale != 1.0) "~${it.alignmentScale}~${it.alignmentOffsetUs ?: it.offsetMs * 1000.0}" else "") +
                    (if (it.side != StackAudioSide.STEREO) "~${it.side.token}" else "") +
                    (if (it.rateChanges.isEmpty()) "" else it.rateChanges.joinToString(";", prefix = "~r:") { point ->
                        "${point.atMs}:${point.scale}"
                    })
            }).joinToString("|") + if (stack.useSoundClock) "|sound" else ""
    }

    fun decode(raw: String): List<SavedStack> = raw.lineSequence().mapNotNull { line ->
        runCatching {
            val fields = line.split('|')
            require(fields.size == 6 || (fields.size == 7 && fields[6] == "sound"))
            val tracks = fields[5].split(',').map { track ->
                val parts = track.substringBefore("~r:").split('~')
                val changes = if ("~r:" !in track) emptyList() else {
                    val entries = track.substringAfter("~r:").split(';', limit = 17)
                    require(entries.size <= 16)
                    entries.map { entry ->
                        SavedRateChange(entry.substringBefore(':').toDouble(), entry.substringAfter(':', "").toDouble())
                    }.also { points -> require(points.zipWithNext().all { (a, b) -> a.atMs < b.atMs }) }
                }
                require(parts.size in 4..8)
                val side = if (parts.size == 6 || parts.size == 8) StackAudioSide.parse(parts.last()) else StackAudioSide.STEREO
                val volume = parts[1].toFloat().also { require(it.isFinite()) }.coerceIn(0f, 1f)
                SavedStackTrack(decodeText(parts[0]).also { require(it.isNotBlank()) }, volume,
                    parts[2].toBooleanStrict(), parts[3].toBooleanStrict(),
                    if (parts.size >= 5) parts[4].toLong().also { require(it in -30_000L..30_000L) } else 0L,
                    if (parts.size >= 7) parts[5].toDouble().also { require(it.isFinite() && it in .97..1.03) } else 1.0,
                    if (parts.size >= 7) parts[6].toDouble().also { require(it.isFinite() && it in -30_000_000.0..30_000_000.0) } else null,
                    side, changes)
            }.distinctBy { it.path }
            require(tracks.size in 1..8)
            val primary = decodeText(fields[2]).takeIf { path -> tracks.any { it.path == path } } ?: tracks.first().path
            SavedStack(decodeText(fields[0]).also { require(it.isNotBlank()) },
                decodeText(fields[1]).also { require(it.isNotBlank()) }, tracks, primary,
                fields[3].toBooleanStrict(), decodeText(fields[4]).take(80), fields.getOrNull(6) == "sound")
        }.getOrNull()
    }.distinctBy { it.id }.toList()
}
