package com.local.listentomusic.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.app.ActivityOptionsCompat
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.model.LocalOverride
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Injects a picker result without a real provider grant; not a device test of persisted URI access. */
class CoverSelectionPrivacyTest {
    @get:Rule val compose = createComposeRule()
    private val original = "content://example.invalid/cover-a"
    private val candidate = "content://example.invalid/cover-b"
    private var next = candidate
    private val owner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
                dispatchResult(requestCode, Activity.RESULT_OK, Intent().setData(Uri.parse(next)))
            }
        }
    }
    private val loads = mutableListOf<String>()
    private val saves = mutableListOf<Pair<String, Boolean>>()
    private val showing = mutableStateOf(true)

    private fun show(accept: Boolean) = compose.setContent {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
            MaterialTheme {
                if (showing.value) DisplayOverrideDialog(
                    MediaFile("fixture", "Synthetic song", 1000, 128, 0, MediaKind.AUDIO),
                    LocalOverride("", original), AppLanguage.ENGLISH,
                    { loads.add(it.coverUri); null }, { _, cover, picked -> saves.add(cover to picked); accept },
                    { showing.value = false },
                )
            }
        }
    }

    @Test fun choosingThenCancellingPreviewsWithoutRequestingAPersistentSave() {
        show(accept = true)
        compose.onNodeWithText("Choose image").performClick()
        compose.runOnIdle { assertTrue(candidate in loads); assertTrue(saves.isEmpty()) }
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { assertFalse(showing.value); assertTrue(saves.isEmpty()) }
    }

    @Test fun reselectingOriginalIsExplicitAndAFailedSaveKeepsTheDialogOpen() {
        next = original
        show(accept = false)
        compose.onNodeWithText("Choose image").performClick()
        compose.onNodeWithText("Save").performClick()
        compose.runOnIdle { assertEquals(listOf(original to true), saves); assertTrue(showing.value) }
        compose.onNodeWithText("Not saved. Try again or choose another image.").assertExists()
    }
}
