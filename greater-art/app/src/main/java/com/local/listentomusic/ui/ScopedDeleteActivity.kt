package com.local.listentomusic.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Process
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.local.listentomusic.MainViewModel
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.deleteDocumentIdentity
import com.local.listentomusic.data.pickedDeleteLeaf
import com.local.listentomusic.model.MediaFile
import java.lang.ref.WeakReference
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The picker sends its temporary grant to this Activity only. Never persist it or forward it to the Library. */
class ScopedDeleteActivity : ComponentActivity() {
    private data class Request(val token: String, val owner: WeakReference<MainViewModel>, val tree: Uri,
        val file: MediaFile, val language: AppLanguage) {
        fun current() = owner.get()?.scopedDeleteCandidate(tree, file.path, file.sourcePath)?.let {
            it.name == file.name && it.relativePath == file.relativePath && it.sizeBytes == file.sizeBytes &&
                it.modifiedMs == file.modifiedMs
        } == true
    }
    companion object {
        private var pending: Request? = null
        internal fun start(context: Context, model: MainViewModel, row: MediaFile): Boolean {
            val tree = model.settings.value.scopedMediaTreeUri?.let(Uri::parse) ?: return false
            val file = model.scopedDeleteCandidate(tree, row.path, row.sourcePath) ?: return false
            if (pending != null) return false
            val request = Request(UUID.randomUUID().toString(), WeakReference(model), tree, file, model.settings.value.appLanguage)
            pending = request
            try {
                context.startActivity(Intent(context, ScopedDeleteActivity::class.java).putExtra("request", request.token))
            } catch (_: android.content.ActivityNotFoundException) {
                pending = null
                return false
            }
            return true
        }
    }
    private val request get() = pending?.takeIf { it.token == intent.getStringExtra("request") }
    private var dialog: AlertDialog? = null
    private val select = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val req = request
        if (result.resultCode != Activity.RESULT_OK || req == null || isFinishing) { finish(); return@registerForActivityResult }
        val uri = pickedDeleteLeaf(req.file.path, result.data) ?: run { refuse(req); return@registerForActivityResult }
        lifecycleScope.launch {
            if (!validated(req, uri) || isFinishing || isDestroyed || request !== req || !req.current()) {
                refuse(req); return@launch
            }
            dialog = AlertDialog.Builder(this@ScopedDeleteActivity)
                .setTitle(uiText(req.language, "Permanently delete this file?", "永久刪除此檔案？"))
                .setMessage(req.file.relativePath + "\n\n" + uiText(req.language,
                    "This deletes the original file, not just its playlist entry.", "這會刪除原始檔案，而不只是播放清單項目。"))
                .setNegativeButton(uiText(req.language, "Cancel", "取消")) { _, _ -> finish() }
                .setOnCancelListener { finish() }
                .setPositiveButton(uiText(req.language, "Permanently delete", "永久刪除")) { _, _ -> confirm(req, uri) }
                .show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val req = request
        // No replay after process death, rotation, or restoration of a pending activity result.
        if (savedInstanceState != null || req == null || !req.current()) { finish(); return }
        try {
            select.launch(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*").putExtra(DocumentsContract.EXTRA_INITIAL_URI, Uri.parse(req.file.path)))
        } catch (_: android.content.ActivityNotFoundException) { refuse(req) }
    }

    private suspend fun validated(req: Request, picked: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val ref = deleteDocumentIdentity(req.file.path) ?: return@withContext false
            val source = Uri.parse(req.file.sourcePath)
            if (!contentResolver.persistedUriPermissions.any { it.uri == req.tree && it.isReadPermission } ||
                checkUriPermission(picked, Process.myPid(), Process.myUid(), Intent.FLAG_GRANT_WRITE_URI_PERMISSION) !=
                    PackageManager.PERMISSION_GRANTED || !DocumentsContract.isDocumentUri(this@ScopedDeleteActivity, picked)) return@withContext false
            // Query through the OLD read-only tree as well as the newly picked leaf. A separate leaf
            // grant is not a substitute for the selected folder, and a directory is never a media file.
            val columns = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE, DocumentsContract.Document.COLUMN_FLAGS,
                DocumentsContract.Document.COLUMN_SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            listOf(source, picked).all { uri ->
                contentResolver.query(uri, columns, null, null, null)?.use { row ->
                    val id = row.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val name = row.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mime = row.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val flags = row.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_FLAGS)
                    fun sameLong(column: String, expected: Long): Boolean {
                        if (expected <= 0) return true
                        val index = row.getColumnIndex(column)
                        return index >= 0 && !row.isNull(index) && row.getLong(index) == expected
                    }
                    row.moveToFirst() && row.getString(id) == ref.documentId && row.getString(name) == req.file.name &&
                        !row.getString(mime).isNullOrBlank() && row.getString(mime) != DocumentsContract.Document.MIME_TYPE_DIR &&
                        (uri != picked || (row.getInt(flags) and DocumentsContract.Document.FLAG_SUPPORTS_DELETE) != 0) &&
                        sameLong(DocumentsContract.Document.COLUMN_SIZE, req.file.sizeBytes) &&
                        sameLong(DocumentsContract.Document.COLUMN_LAST_MODIFIED, req.file.modifiedMs) &&
                        !row.moveToNext()
                } == true
            }
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { false } // Provider refusal or disappearance: never try a different file.
    }

    private fun confirm(req: Request, uri: Uri) {
        lifecycleScope.launch {
            if (!validated(req, uri) || isFinishing || request !== req || !req.current()) { refuse(req); return@launch }
            val owner = req.owner.get() ?: run { finish(); return@launch }
            // Once confirmed, a rotation must not cancel queue cleanup after the provider already deleted the item.
            // Neither the picker result nor the mutation is replayed after process death.
            withContext(NonCancellable) {
                val removed = withContext(Dispatchers.IO) {
                    try { DocumentsContract.deleteDocument(contentResolver, uri) }
                    catch (e: CancellationException) { throw e }
                    catch (_: Exception) { false }
                }
                if (removed) owner.scopedDocumentDeleted(req.file.path)
                if (!isDestroyed) { if (removed) finish() else refuse(req) }
            }
        }
    }
    private fun refuse(req: Request) {
        if (!isFinishing && !isDestroyed) Toast.makeText(this, uiText(req.language,
            "Could not delete the selected file. Check the file and its access in Android Files.",
            "無法刪除所選檔案，請在 Android 檔案管理員檢查檔案和權限。"), Toast.LENGTH_LONG).show()
        finish()
    }
    override fun onDestroy() {
        dialog?.dismiss()
        if (isFinishing && request != null) pending = null
        super.onDestroy()
    }
}
