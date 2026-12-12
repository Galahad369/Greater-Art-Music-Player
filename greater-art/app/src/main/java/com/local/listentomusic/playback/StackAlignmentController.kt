package com.local.listentomusic.playback

import android.content.Context
import com.local.listentomusic.model.MediaKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class StackAlignmentMethod { SOUND, PICTURE }

// Cancellation makes a job inactive before decoder cleanup and its final state
// writes finish. A replacement must not share ownership during that interval.
internal fun stackAlignmentRequestBusy(job: Job?): Boolean = job?.isCompleted == false

data class StackAlignmentProgress(val running: Boolean = false, val completed: Int = 0,
    val total: Int = 0, val matched: Int? = null, val failed: Boolean = false,
    val primaryPath: String? = null, val paths: List<String> = emptyList(),
    val method: StackAlignmentMethod = StackAlignmentMethod.SOUND,
    val proposal: Map<String, StackAlignment> = emptyMap(),
    val applied: Boolean = false,
    val widePictureSearch: Boolean = false,
    val readingPictureReference: Boolean = false,
    val quickPictureTimedOut: Boolean = false,
    val eligiblePaths: List<String> = emptyList(),
    val results: Map<String, StackAlignment> = emptyMap(),
    val pictureFailures: Map<String, StackPictureFailure> = emptyMap(),
    val pictureAlternatives: Map<String, StackPictureAlternative> = emptyMap(),
    val appliedTimings: Map<String, StackAlignment> = emptyMap(),
) {
    internal fun timingsForApply(optedIn: Set<String>): Map<String, StackAlignment> {
        if (running || failed || applied) return emptyMap()
        if (method != StackAlignmentMethod.PICTURE || optedIn.isEmpty()) return proposal
        return proposal + pictureAlternatives.filterKeys { it in optedIn }.mapValues { it.value.timing }
    }
    internal fun belongsTo(session: StackSession): Boolean =
        session.active && primaryPath == session.primaryPath && paths == session.slots.map { it.file.path }

    internal val canRetryPictureWider: Boolean
        get() = !running && method == StackAlignmentMethod.PICTURE && !widePictureSearch &&
            total > 0 && matched != null

    internal val canRetryFailedPictureScan: Boolean
        get() = !running && method == StackAlignmentMethod.PICTURE && widePictureSearch &&
            pictureFailures.values.any { it == StackPictureFailure.WAIT_TIME_LIMIT || it == StackPictureFailure.DECODE_TIME_LIMIT }
}

/** Analysis belongs to the playback session, not a disposable pager page. */
object StackAlignmentController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutable = MutableStateFlow(StackAlignmentProgress())
    val state = mutable.asStateFlow()
    private var job: Job? = null

    fun start(context: Context, method: StackAlignmentMethod) =
        start(context, method, StackPictureSearch.QUICK)

    fun retryPictureWider(context: Context) {
        val previous = mutable.value
        if ((previous.canRetryPictureWider || previous.canRetryFailedPictureScan) && previous.belongsTo(StackPlayback.state.value)) {
            start(context, StackAlignmentMethod.PICTURE, StackPictureSearch.WIDE)
        }
    }

    private fun start(context: Context, method: StackAlignmentMethod, pictureSearch: StackPictureSearch) {
        if (stackAlignmentRequestBusy(job)) return
        val snapshot = StackPlayback.state.value
        val primary = snapshot.slots.firstOrNull { it.file.path == snapshot.primaryPath } ?: return
        if (method == StackAlignmentMethod.PICTURE && primary.file.kind != MediaKind.VIDEO) return
        val companions = snapshot.slots.filter {
            it.file.path != snapshot.primaryPath && it.error == null &&
                (method == StackAlignmentMethod.SOUND || it.file.kind == MediaKind.VIDEO)
        }
        if (companions.isEmpty()) return
        if (snapshot.playing) StackPlayback.pause()
        val intent = StackPlayback.transportRevision
        fun unchanged() = StackPlayback.state.value.let {
            it.active && it.primaryPath == snapshot.primaryPath &&
                it.slots.map { slot -> slot.file.path } == snapshot.slots.map { slot -> slot.file.path }
        }
        mutable.value = StackAlignmentProgress(running = true, total = companions.size,
            primaryPath = snapshot.primaryPath, paths = snapshot.slots.map { it.file.path }, method = method,
            widePictureSearch = pictureSearch == StackPictureSearch.WIDE,
            eligiblePaths = companions.map { it.file.path },
            readingPictureReference = method == StackAlignmentMethod.PICTURE)
        job = scope.launch {
            try {
                coroutineScope {
                    val watcher = launch {
                        StackPlayback.state.collect {
                            if (!unchanged() || StackPlayback.transportRevision != intent) this@coroutineScope.cancel()
                        }
                    }
                    try {
                        val files = companions.map { it.fileForAlignment() }
                        val referenceFile = primary.fileForAlignment()
                        val progress: (Int) -> Unit = { index ->
                            mutable.value = mutable.value.copy(completed = index, readingPictureReference = false)
                        }
                        val pictureResult = if (method == StackAlignmentMethod.PICTURE)
                            StackPictureAlign(context.applicationContext)
                                .estimateAll(referenceFile, files, pictureSearch, progress)
                        else null
                        val matches = if (method == StackAlignmentMethod.PICTURE) requireNotNull(pictureResult).matches
                            else StackAudioAlign(context.applicationContext).estimateAll(referenceFile, files, progress)
                        ensureActive()
                        if (unchanged() && StackPlayback.transportRevision == intent) {
                            val proposal = matches.filterValues { it.confident }
                            mutable.value = mutable.value.copy(running = false,
                                completed = if (pictureResult == null) companions.size else mutable.value.completed,
                                matched = proposal.size, proposal = proposal, results = matches, readingPictureReference = false,
                                quickPictureTimedOut = pictureResult?.quickTimedOut == true,
                                pictureFailures = pictureResult?.failures.orEmpty(),
                                pictureAlternatives = pictureResult?.alternatives.orEmpty())
                        }
                    } finally { watcher.cancel() }
                }
            } catch (_: CancellationException) {
                mutable.value = StackAlignmentProgress()
            } catch (failure: Exception) {
                com.local.listentomusic.diagnostics.CrashReports.recordRecoverable("stack-alignment", failure)
                mutable.value = mutable.value.copy(running = false, failed = true)
            } finally {
                if (snapshot.playing && unchanged() && StackPlayback.transportRevision == intent) StackPlayback.play()
                mutable.value = mutable.value.copy(running = false)
                job = null
            }
        }
    }

    fun cancel() { job?.cancel() }

    fun apply(reviewed: StackAlignmentProgress, optedIn: Set<String>) {
        val pending = mutable.value
        if (pending !== reviewed) return
        val selected = pending.timingsForApply(optedIn)
        if (selected.isEmpty()) return
        if (!pending.belongsTo(StackPlayback.state.value)) {
            discard()
            return
        }
        StackPlayback.setAlignments(selected, fromReview = true)
        mutable.value = pending.copy(proposal = emptyMap(), applied = true, appliedTimings = selected, matched = selected.size)
    }

    fun discard() {
        if (!mutable.value.running) mutable.value = StackAlignmentProgress()
    }
}
