package com.local.listentomusic.ui

import android.app.Activity
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.local.listentomusic.data.AppPreferences
import com.local.listentomusic.data.DocumentChange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class FolderSelectionResult(val change: DocumentChange, val reselected: Boolean = false)

internal object ScopedFolderPicker : ActivityResultContract<Uri?, FolderSelectionResult?>() {
    override fun createIntent(context: Context, input: Uri?) =
        Intent(context, ScopedFolderActivity::class.java).apply {
            if (input != null) putExtra(DocumentsContract.EXTRA_INITIAL_URI, input)
        }

    override fun parseResult(resultCode: Int, intent: Intent?): FolderSelectionResult? {
        val change = when (resultCode) {
            Activity.RESULT_OK -> DocumentChange.SAVED
            Activity.RESULT_FIRST_USER -> DocumentChange.SAVED_WITH_PENDING_RELEASE
            Activity.RESULT_FIRST_USER + 1 -> DocumentChange.NOT_SAVED
            else -> return null // Android Files cancellation is not an access error or a revoke.
        }
        return FolderSelectionResult(change, intent?.getBooleanExtra("reselected", false) == true)
    }
}

/** Own the temporary tree grant here. Return only status, never the DocumentsUI Intent or URI. */
class ScopedFolderActivity : ComponentActivity() {
    private val save by lazy { ViewModelProvider(this)[FolderSelectionSave::class.java] }
    private val savingBackGuard = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = Unit // Files already returned consent; let the short save finish.
    }
    private val picker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != RESULT_OK) { finish(); return@registerForActivityResult }
        val data = result.data
        val uri = data?.data
        val required = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        if (uri == null || uri.scheme != "content" || !DocumentsContract.isTreeUri(uri) ||
            data.flags and required != required) {
            finishWith(FolderSelectionResult(DocumentChange.NOT_SAVED))
        } else {
            savingBackGuard.isEnabled = true
            save.select(uri)
        }
    }

    @Suppress("DEPRECATION")
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (state?.getBoolean("saving") == true && !save.started) {
            // The process was lost after selection. Do not replay a previous consent.
            // DataStore may already have committed. Startup reads its durable state.
            finish()
            return
        }
        savingBackGuard.isEnabled = save.started
        onBackPressedDispatcher.addCallback(this, savingBackGuard)
        lifecycleScope.launch { finishWith(save.outcome.filterNotNull().first()) }
        if (state == null) {
            val initial = intent.getParcelableExtra<Uri>(DocumentsContract.EXTRA_INITIAL_URI)
            try { picker.launch(ActivityResultContracts.OpenDocumentTree().createIntent(this, initial)) }
            catch (_: ActivityNotFoundException) { finishWith(FolderSelectionResult(DocumentChange.NOT_SAVED)) }
        }
    }

    override fun onSaveInstanceState(out: Bundle) {
        out.putBoolean("saving", save.started)
        super.onSaveInstanceState(out)
    }

    private fun finishWith(result: FolderSelectionResult) {
        val code = when (result.change) {
            DocumentChange.SAVED -> RESULT_OK
            DocumentChange.SAVED_WITH_PENDING_RELEASE -> RESULT_FIRST_USER
            DocumentChange.NOT_SAVED -> RESULT_FIRST_USER + 1
        }
        setResult(code, Intent().putExtra("reselected", result.reselected))
        finish()
    }
}

/** Retain a pending preference transaction over rotation, but never persist a replayable picker result. */
internal class FolderSelectionSave(app: Application) : AndroidViewModel(app) {
    private val preferences = AppPreferences(app)
    val outcome = MutableStateFlow<FolderSelectionResult?>(null)
    var started = false
        private set

    fun select(uri: Uri) {
        if (started) return
        started = true
        viewModelScope.launch {
            outcome.value = withContext(Dispatchers.IO) {
                try {
                    val value = uri.toString()
                    val same = preferences.current().scopedMediaTreeUri == value
                    FolderSelectionResult(preferences.selectScopedMediaTree(value), same)
                } catch (_: java.io.IOException) { FolderSelectionResult(DocumentChange.NOT_SAVED) }
                catch (_: SecurityException) { FolderSelectionResult(DocumentChange.NOT_SAVED) }
                catch (_: IllegalArgumentException) { FolderSelectionResult(DocumentChange.NOT_SAVED) }
                catch (_: org.json.JSONException) { FolderSelectionResult(DocumentChange.NOT_SAVED) }
            }
        }
    }
}
