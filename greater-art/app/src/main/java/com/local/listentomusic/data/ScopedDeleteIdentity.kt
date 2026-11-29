package com.local.listentomusic.data

import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import com.local.listentomusic.model.sourceMediaPath

/** Return the provider identity only. Never infer a document from a display name. */
internal fun deleteDocumentIdentity(value: String): DocumentRef? {
    val uri = Uri.parse(sourceMediaPath(value))
    if (uri.scheme != "content" || uri.query != null || uri.fragment != null) return null
    val authority = uri.authority?.takeIf { it.isNotEmpty() && '@' !in it && ':' !in it } ?: return null
    val parts = uri.pathSegments
    val id = when {
        parts.size == 2 && parts[0] == "document" -> parts[1]
        parts.size == 4 && parts[0] == "tree" && parts[2] == "document" -> parts[3]
        else -> return null
    }
    return id.takeIf(String::isNotEmpty)?.let { DocumentRef(authority, it) }
}

internal fun exactDeleteLeaf(tree: Uri, stable: String, source: String): Boolean {
    val ref = deleteDocumentIdentity(stable) ?: return false
    return tree.scheme == "content" && tree.authority == ref.authority && tree.query == null && tree.fragment == null &&
        tree.pathSegments.size == 2 && tree.pathSegments.first() == "tree" &&
        DocumentsContract.getTreeDocumentId(tree) != ref.documentId &&
        DocumentsContract.buildDocumentUri(ref.authority, ref.documentId).toString() == stable &&
        DocumentsContract.buildDocumentUriUsingTree(tree, ref.documentId).toString() == source
}

/** The system selection authorizes at most this one document. Picker cancel is handled before this point. */
internal fun pickedDeleteLeaf(stable: String, result: Intent?): Uri? {
    val intent = result ?: return null
    val candidate = intent.data ?: return null
    if (candidate.toString() != stable || deleteDocumentIdentity(stable) == null ||
        candidate.pathSegments.firstOrNull() != "document" ||
        intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION == 0 ||
        intent.flags and Intent.FLAG_GRANT_PREFIX_URI_PERMISSION != 0) return null
    val clip = intent.clipData ?: return candidate
    return candidate.takeIf { clip.itemCount == 1 && clip.getItemAt(0).uri == candidate && clip.getItemAt(0).intent == null }
}
