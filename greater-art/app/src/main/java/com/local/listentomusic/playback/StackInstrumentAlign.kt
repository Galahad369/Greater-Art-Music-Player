package com.local.listentomusic.playback

import android.content.Context
import android.util.AtomicFile
import com.local.listentomusic.data.OfflineAnalysisBudget
import com.local.listentomusic.data.MediaScanner
import com.local.listentomusic.model.MediaFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

internal data class StackInstrumentViews(val mono: StackInstrumentRegion, val side: StackInstrumentRegion?)
private const val STACK_ALIGNMENT_MAP_REVISION = 14

internal class StackInstrumentAlign(private val context: Context) {
    private val cache = File(context.applicationContext.cacheDir, "stack-align-v7-instruments")
    private val maps = File(context.applicationContext.cacheDir, "stack-align-v8-maps")
    companion object { private val mutex = Mutex(); private val mapMutex = Mutex() }

    suspend fun estimate(primary: MediaFile, companion: MediaFile): StackAlignment = withContext(Dispatchers.Default) {
        mapMutex.withLock {
            val target = withContext(Dispatchers.IO) {
                fun identity(file: MediaFile): String {
                    val source = File(file.sourcePath)
                    require(com.local.listentomusic.data.mediaReadable(context, file))
                    return "${com.local.listentomusic.data.mediaFingerprint(file)}|${file.durationMs}"
                }
                val key = MessageDigest.getInstance("SHA-256").digest(
                    "$STACK_ALIGNMENT_MAP_REVISION|pcm$STACK_PCM_WINDOW_REVISION|${identity(primary)}\u0000${identity(companion)}".toByteArray())
                    .joinToString("") { "%02x".format(it) }
                maps.mkdirs()
                File(maps, "$key.bin")
            }
            val cached = withContext(Dispatchers.IO) {
                runCatching { DataInputStream(target.inputStream().buffered()).use { readStackAlignmentMap(it, target.length()) } }
                    .getOrNull()?.also { target.setLastModified(System.currentTimeMillis()) }
            }
            if (cached != null) return@withLock cached
            val result = calculate(primary, companion)
            coroutineContext.ensureActive()
            withContext(Dispatchers.IO) {
                val atomic = AtomicFile(target)
                var output: java.io.FileOutputStream? = null
                try {
                    output = atomic.startWrite()
                    val data = DataOutputStream(output.buffered())
                    writeStackAlignmentMap(data, result); data.flush(); atomic.finishWrite(output)
                    maps.listFiles()?.filter { it.extension == "bin" }?.sortedByDescending { it.lastModified() }
                        ?.drop(96)?.forEach { it.delete() }
                } catch (_: java.io.IOException) { output?.let { atomic.failWrite(it) } }
                finally { output?.let { runCatching { it.close() } } }
            }
            result
        }
    }

    internal suspend fun region(file: MediaFile, start: Long, length: Long): StackInstrumentViews = withContext(Dispatchers.IO) {
        mutex.withLock {
            val source = File(file.sourcePath)
            require(com.local.listentomusic.data.mediaReadable(context, file))
            val identity = "7|pcm$STACK_PCM_WINDOW_REVISION|${com.local.listentomusic.data.mediaFingerprint(file)}|$start|$length"
            val key = MessageDigest.getInstance("SHA-256").digest(identity.toByteArray()).joinToString("") { "%02x".format(it) }
            cache.mkdirs()
            val target = File(cache, "$key.bin")
            val cached = runCatching {
                DataInputStream(target.inputStream().buffered()).use { readStackInstrumentViews(it, target.length(), start) }
            }.getOrNull()
            if (cached != null) { target.setLastModified(System.currentTimeMillis()); return@withLock cached }
            val active = coroutineContext
            val decoded = OfflineAnalysisBudget.mutex.withLock {
                val pcm = decodeStackPcmWindow(file, start, length, context = context)
                val mono = stackInstrumentFeatures(pcm.mono, start) { active.ensureActive() }
                val monoPower = pcm.mono.sumOf { it.toDouble() * it }
                val sidePower = pcm.side.sumOf { it.toDouble() * it }
                val side = if (stackPreferStereoSideSignal(monoPower, sidePower, pcm.stereo))
                    stackInstrumentFeatures(pcm.side, start) { active.ensureActive() } else null
                StackInstrumentViews(mono, side)
            }
            active.ensureActive()
            val atomic = AtomicFile(target)
            var output: java.io.FileOutputStream? = null
            try {
                output = atomic.startWrite()
                val data = DataOutputStream(output.buffered())
                writeStackInstrumentViews(data, decoded); data.flush(); atomic.finishWrite(output)
                cache.listFiles()?.filter { it.extension == "bin" }?.sortedByDescending { it.lastModified() }
                    ?.drop(48)?.forEach { it.delete() }
            } catch (_: java.io.IOException) { output?.let { atomic.failWrite(it) } }
            finally { output?.let { runCatching { it.close() } } }
            decoded
        }
    }

    private suspend fun calculate(primary: MediaFile, companion: MediaFile): StackAlignment = withContext(Dispatchers.Default) {
        val duration = primary.durationMs
        val starts = stackRegionStarts(duration)
        if (starts.isEmpty()) return@withContext StackAlignment(0, 0.0, false)
        // Keep one slot per planned region: skipped or unmatched windows are
        // missing evidence, not a smaller denominator for whole-track support.
        val monoAnchors = MutableList<List<StackInstrumentAnchor>>(starts.size) { emptyList() }
        val sideAnchors = MutableList<List<StackInstrumentAnchor>>(starts.size) { emptyList() }
        val transientTimes = MutableList<Long?>(starts.size) { null }
        var allSide = true
        for ((index, start) in starts.withIndex()) {
            coroutineContext.ensureActive()
            val searchStart = (start - STACK_SEARCH_MS).coerceAtLeast(0)
            val searchEnd = minOf(companion.durationMs, start + STACK_REGION_MS + STACK_SEARCH_MS)
            if (searchEnd - searchStart < STACK_REGION_MS) continue
            val a = region(primary, start, STACK_REGION_MS)
            val b = region(companion, searchStart, searchEnd - searchStart)
            val active = coroutineContext
            val monoMatch = stackInstrumentCandidates(a.mono, b.mono) { active.ensureActive() }
            monoAnchors[index] = monoMatch
            val attack = (20 until a.mono.percussion.size - 20).maxByOrNull { a.mono.percussion[it] }
            if (attack != null) transientTimes[index] = start + attack * STACK_INSTRUMENT_HOP_MS
            if (a.side != null && b.side != null) {
                val sideMatch = stackInstrumentCandidates(a.side, b.side) { active.ensureActive() }
                sideAnchors[index] = sideMatch
                if (com.local.listentomusic.BuildConfig.DEBUG)
                    android.util.Log.d("StackAlignV7", "anchor=$start mono=$monoMatch side=$sideMatch")
            } else allSide = false
        }
        val mono = stackFitInstrumentCandidates(monoAnchors, duration)
        val side = if (allSide) stackFitInstrumentCandidates(sideAnchors, duration) else null
        if (com.local.listentomusic.BuildConfig.DEBUG)
            android.util.Log.d("StackAlignV7", "map mono=$mono side=$side sideRequired=$allSide")
        val evidence = stackSelectInstrumentEvidence(mono, side, duration)
            ?: return@withContext StackAlignment(0, 0.0, false)
        val nativeMonoRequired = evidence.nativeMonoRequired
        val coarse = evidence.alignment
        // Each refinement uses <=400ms original-rate PCM, released before the next anchor.
        val corrections = ArrayList<Double>()
        val supportedTimes = transientTimes.mapIndexedNotNull { index, time ->
            time?.takeIf { monoAnchors[index].any {
                abs(it.companionMs - (coarse.timeScale * it.primaryMs + coarse.offsetUs / 1000)) <= 25
            } }
        }.take(6)
        // An offset may put the first or last whole 6 s window outside the other
        // recording. Its 400 ms attack can still independently check the rate.
        val edgeChecks = if (!nativeMonoRequired && coarse.timeScale != 1.0 &&
            duration <= 60_000L && supportedTimes.size >= 4 && supportedTimes.size == coarse.anchorCount &&
            abs(coarse.timeScale - 1.0) * duration < 1.0) {
            starts.mapIndexedNotNull { i, start ->
                val mapped = coarse.timeScale * start + coarse.offsetUs / 1000
                transientTimes[i]?.takeIf { monoAnchors[i].isEmpty() && sideAnchors[i].isEmpty() &&
                    (mapped < 0 || mapped + STACK_REGION_MS * coarse.timeScale > companion.durationMs) }
            }
        } else emptyList()
        val edgeCorrections = ArrayList<Double>()
        var completeNativeWindows = true
        for (time in supportedTimes + edgeChecks) {
            val companionTime = coarse.timeScale * time + coarse.offsetUs / 1000
            val aStart = time - 200
            val bStart = companionTime.toLong() - 200
            if (aStart < 0 || bStart < 0 || aStart + 400 > duration || bStart + 400 > companion.durationMs) continue
            val correction = try { OfflineAnalysisBudget.mutex.withLock {
                val a = withContext(Dispatchers.IO) { decodeStackPcmWindow(primary, aStart, 400, null, context) }
                val b = withContext(Dispatchers.IO) { decodeStackPcmWindow(companion, bStart, 400, null, context) }
                if (!a.completeNativeWindow || !b.completeNativeWindow) completeNativeWindows = false
                val rate = minOf(a.sampleRate, b.sampleRate)
                val aSamples = if (nativeMonoRequired) a.mono else a.side
                val bSamples = if (nativeMonoRequired) b.mono else b.side
                val active = coroutineContext
                stackNativeLagUs(
                    stackNativeAttack(stackResampleAnalysis(aSamples, a.sampleRate, rate), rate),
                    stackNativeAttack(stackResampleAnalysis(bSamples, b.sampleRate, rate), rate), rate,
                ) { active.ensureActive() }?.plus((bStart - aStart - (companionTime - time)) * 1000)
            } } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Optional refinement preserves a dual-confirmed map. For mono-only
                // evidence, missing native confirmation instead makes us abstain.
                null
            }
            if (correction != null) {
                if (time in supportedTimes) corrections += correction else edgeCorrections += correction
            }
        }
        val validated = stackValidateNativeCorrections(coarse, corrections, nativeMonoRequired, starts.size)
        val refined = stackRefineNativeRate(coarse, validated, supportedTimes + edgeChecks,
            corrections + edgeCorrections, starts.size, duration, edgeChecks.size,
            mono = if (nativeMonoRequired) null else mono, complete = completeNativeWindows)
        if (com.local.listentomusic.BuildConfig.DEBUG)
            android.util.Log.d("StackAlignV8", "nativeRequired=$nativeMonoRequired correctionsUs=$corrections result=$refined")
        refined
    }
}

// Native attacks can correct sub-hop interpolation only on a dual-confirmed map.
// Keep the original short-clip policy. For a full song, require all six independent
// attacks and predict each one from the other five before accepting a revised clock.
internal fun stackRefineNativeRate(
    coarse: StackAlignment, refined: StackAlignment, timesMs: List<Long>,
    correctionsUs: List<Double>, planned: Int, durationMs: Long, edgeCount: Int = 0,
    mono: StackAlignment?, complete: Boolean = true,
): StackAlignment {
    if (mono == null || !mono.confident || !refined.confident || !coarse.confident ||
        coarse.timeScale == 1.0 || durationMs <= 0 ||
        coarse.anchorCount < 4 || coarse.anchorCount + edgeCount != planned ||
        timesMs.size != planned || correctionsUs.size != planned ||
        timesMs.min() > durationMs / 3 || timesMs.max() < durationMs * 2 / 3 ||
        timesMs.max() - timesMs.min() < durationMs / 2 ||
        correctionsUs.any { !it.isFinite() }) return refined

    val longTrack = durationMs > 60_000L
    if (longTrack) {
        // No clipped, missing or substituted windows. Require a single native
        // cluster, not the smaller quorum that suffices for an offset correction.
        if (!complete || planned != 6 || edgeCount != 0 || correctionsUs.any { abs(it) > 12_000.0 } ||
            correctionsUs.max() - correctionsUs.min() > 4_000.0) return refined
        val starts = stackRegionStarts(durationMs)
        if (timesMs.indices.any { timesMs[it] !in starts[it] until starts[it] + STACK_REGION_MS }) return refined
    } else if (abs(coarse.timeScale - 1.0) * durationMs >= 1.0 ||
        correctionsUs.any { abs(it) > 1_000.0 }) return refined

    val anchors = timesMs.mapIndexed { i, time ->
        StackInstrumentAnchor(time.toDouble(), time * coarse.timeScale +
            (coarse.offsetUs + correctionsUs[i]) / 1000.0, coarse.correlation, -1)
    }
    val fit = stackFitInstrumentMap(anchors, durationMs)
    if (!fit.confident || fit.residualMs > .001) return refined
    if (longTrack) {
        // The two views agreed before refinement. Do not let a changed slope
        // take the result outside that agreement anywhere in the song.
        if (stackSelectInstrumentEvidence(mono, fit, durationMs) == null) return refined
        for ((i, held) in anchors.withIndex()) {
            val other = stackFitInstrumentMap(anchors.filterIndexed { j, _ -> i != j }, durationMs)
            val predictedMs = held.primaryMs * other.timeScale + other.offsetUs / 1000.0
            if (!other.confident || abs(held.companionMs - predictedMs) > .001) return refined
        }
    } else if (abs(fit.timeScale - 1.0) * durationMs >= 1.0) return refined
    return refined.copy(offsetMs = fit.offsetMs, offsetUs = fit.offsetUs, timeScale = fit.timeScale)
}

internal fun writeStackAlignmentMap(output: DataOutputStream, value: StackAlignment) {
    output.writeInt(STACK_ALIGNMENT_MAP_REVISION); output.writeLong(value.offsetMs); output.writeDouble(value.correlation)
    output.writeBoolean(value.confident); output.writeDouble(value.timeScale); output.writeDouble(value.offsetUs)
    output.writeInt(value.anchorCount); output.writeDouble(value.residualMs)
}

internal fun readStackAlignmentMap(input: DataInputStream, length: Long): StackAlignment {
    require(length == 49L && input.readInt() == STACK_ALIGNMENT_MAP_REVISION)
    val value = StackAlignment(input.readLong(), input.readDouble(), input.readBoolean(), input.readDouble(),
        input.readDouble(), input.readInt(), input.readDouble())
    require(value.correlation.isFinite() && value.correlation in 0.0..1.0 && value.timeScale in .985..1.015)
    require(value.offsetUs.isFinite() && abs(value.offsetUs) <= 30_000_000 && abs(value.offsetMs.toDouble()) <= 30_000)
    require(abs(value.offsetUs / 1000 - value.offsetMs) <= .501 && value.anchorCount in 0..6)
    require(value.residualMs.isFinite() && value.residualMs in 0.0..25.0 && (!value.confident || value.anchorCount >= 3))
    return value
}

internal fun writeStackInstrumentViews(output: DataOutputStream, views: StackInstrumentViews) {
    output.writeInt(7); output.writeInt(views.mono.percussion.size); output.writeBoolean(views.side != null)
    fun write(region: StackInstrumentRegion) {
        region.percussion.forEach(output::writeFloat); region.bass.forEach(output::writeFloat)
        region.chroma.forEach { it.forEach(output::writeFloat) }
    }
    write(views.mono); views.side?.let(::write)
}

internal fun readStackInstrumentViews(input: DataInputStream, length: Long, start: Long): StackInstrumentViews {
    require(input.readInt() == 7)
    val n = input.readInt(); val hasSide = input.readBoolean()
    require(n in 150..1800 && length == 9L + n * 14L * 4 * (if (hasSide) 2 else 1))
    fun read(): StackInstrumentRegion {
        fun floats(count: Int) = FloatArray(count) { input.readFloat().also { require(it.isFinite() && abs(it) < 1e9) } }
        return StackInstrumentRegion(start, floats(n), floats(n), Array(n) { floats(12) })
    }
    return StackInstrumentViews(read(), if (hasSide) read() else null)
}
