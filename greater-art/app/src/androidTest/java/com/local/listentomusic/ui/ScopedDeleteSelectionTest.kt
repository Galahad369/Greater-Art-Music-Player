package com.local.listentomusic.ui

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import com.local.listentomusic.data.deleteDocumentIdentity
import com.local.listentomusic.data.exactDeleteLeaf
import com.local.listentomusic.data.pickedDeleteLeaf
import org.junit.Assert.*
import org.junit.Test

/** No real provider or files. These checks cannot prove grant expiry or provider deletion. */
class ScopedDeleteSelectionTest {
    private val authority = "com.example.synthetic.documents"
    private val tree = DocumentsContract.buildTreeDocumentUri(authority, "folder-a")
    private val stable = DocumentsContract.buildDocumentUri(authority, "a/song.wav")
    private val other = DocumentsContract.buildDocumentUri(authority, "b/song.wav")
    private val source = DocumentsContract.buildDocumentUriUsingTree(tree, "a/song.wav")
    private fun picked(uri: Uri) = Intent().setData(uri).addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)

    @Test fun checksTheLibrarySourceAndPlaybackAliases() {
        assertTrue(exactDeleteLeaf(tree, stable.toString(), source.toString()))
        assertFalse(exactDeleteLeaf(tree, other.toString(), source.toString()))
        assertFalse(exactDeleteLeaf(DocumentsContract.buildTreeDocumentUri(authority, "folder-b"),
            stable.toString(), source.toString()))
        assertFalse(exactDeleteLeaf(tree, DocumentsContract.buildDocumentUri(authority, "folder-a").toString(),
            DocumentsContract.buildDocumentUriUsingTree(tree, "folder-a").toString()))
        assertEquals(deleteDocumentIdentity(stable.toString()), deleteDocumentIdentity("$source#ga-cue=123:999"))
        assertNotEquals(deleteDocumentIdentity(stable.toString()), deleteDocumentIdentity(other.toString()))
    }

    @Test fun requiresOneExactDocumentWithWriteAccess() {
        val id = stable.toString()
        assertEquals(stable, pickedDeleteLeaf(id, picked(stable)))
        assertNull(pickedDeleteLeaf(id, null))
        assertNull(pickedDeleteLeaf(id, picked(other)))
        assertNull(pickedDeleteLeaf(id, picked(tree)))
        assertNull(pickedDeleteLeaf(id, picked(source)))
        assertNull(pickedDeleteLeaf(id, Intent().setData(stable).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)))
        assertNull(pickedDeleteLeaf(id, picked(stable).addFlags(Intent.FLAG_GRANT_PREFIX_URI_PERMISSION)))
        assertNull(pickedDeleteLeaf(id, picked(stable).apply {
            clipData = ClipData.newRawUri(null, stable).apply { addItem(ClipData.Item(other)) }
        }))
    }
}
