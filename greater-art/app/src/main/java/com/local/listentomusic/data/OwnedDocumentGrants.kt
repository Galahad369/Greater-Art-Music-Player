package com.local.listentomusic.data

internal enum class DocumentChange { NOT_SAVED, SAVED, SAVED_WITH_PENDING_RELEASE }

internal fun remainingReadReleases(pending: Set<String>, retained: Set<String>, release: (String) -> Boolean) =
    pending.filterTo(mutableSetOf()) { it !in retained && !release(it) }

/** The caller serializes all steps. Both stage and commit are durable before the next OS call. */
internal suspend fun replaceOwnedDocument(
    candidate: String?,
    held: (String) -> Boolean,
    stage: suspend (String) -> Unit,
    take: (String) -> Boolean,
    commit: suspend () -> Unit,
    reconcile: suspend () -> Boolean,
): DocumentChange {
    if (candidate != null && !held(candidate)) {
        stage(candidate)
        if (!take(candidate)) {
            reconcile()
            return DocumentChange.NOT_SAVED
        }
    }
    try {
        commit()
    } catch (failure: java.io.IOException) {
        // A failed write keeps the previous owner. A staged acquisition can be undone or retried on restart.
        try { reconcile() } catch (_: java.io.IOException) { /* The durable cleanup entry remains. */ }
        throw failure
    }
    val complete = try { reconcile() } catch (_: java.io.IOException) { false }
    return if (complete) DocumentChange.SAVED else DocumentChange.SAVED_WITH_PENDING_RELEASE
}

/** Keep the saved retry action until the OS confirms release of the last owner's grant. */
internal fun <K> clearOwnedDocumentRefs(
    saved: Map<K, String>,
    clearing: Set<K>,
    covers: Set<String>,
    release: (String) -> Boolean,
    forget: (K) -> Unit,
): Boolean {
    val retained = covers + saved.filterKeys { it !in clearing }.values
    var complete = true
    for ((uri, owners) in saved.filterKeys { it in clearing }.entries.groupBy { it.value }) {
        if (uri in retained || release(uri)) owners.forEach { forget(it.key) }
        else complete = false
    }
    return complete
}
