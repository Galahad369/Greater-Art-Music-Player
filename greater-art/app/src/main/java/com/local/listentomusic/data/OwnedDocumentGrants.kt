package com.local.listentomusic.data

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
