package com.local.listentomusic.ui

import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.net.Uri
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.local.listentomusic.model.MediaFile
import com.local.listentomusic.model.MediaKind
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/** Checks Android's actual outgoing intents, not the lifetime of an OS grant to a different UID. */
@SdkSuppress(minSdkVersion = 29)
@Suppress("DEPRECATION")
class MediaSharePrivacyTest {
    @Test fun chooserCarriesExactReadOnlyItemsAndNeverTheLocalTitle() = runBlocking {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val first = Uri.parse("content://fixture.invalid/document/one")
        val second = Uri.parse("content://fixture.invalid/document/two")
        val privateTitle = "SyntheticLocalNickname.mp3"
        val provider = object : ContentProvider() {
            override fun onCreate() = true
            override fun getType(uri: Uri): String? = if (uri == first) "video/mp4; note=$privateTitle" else throw UnsupportedOperationException()
            override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, sort: String?): Cursor? = null
            override fun insert(uri: Uri, values: ContentValues?): Uri? = error("not used")
            override fun delete(uri: Uri, s: String?, a: Array<out String>?): Int = error("not used")
            override fun update(uri: Uri, values: ContentValues?, s: String?, a: Array<out String>?): Int = error("not used")
        }
        provider.attachInfo(base, ProviderInfo().apply { authority = "fixture.invalid"; exported = true })
        val resolver = ContentResolver.wrap(provider)
        val context = object : ContextWrapper(base) { override fun getContentResolver() = resolver }
        fun item(uri: Uri) = MediaFile(uri.toString(), privateTitle, 0, 0, 0, MediaKind.VIDEO)
        fun check(chooser: Intent, expected: List<Uri>, mime: String): Intent {
            assertEquals(Intent.ACTION_CHOOSER, chooser.action)
            val send = requireNotNull(chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT))
            assertEquals(mime, send.type)
            assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, send.flags and
                (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_PREFIX_URI_PERMISSION))
            val clip = requireNotNull(send.clipData)
            assertNull(clip.description.label)
            assertTrue(clip.description.hasMimeType(mime))
            assertTrue(clip.description.hasMimeType("text/uri-list"))
            assertEquals(expected, (0 until clip.itemCount).map { clip.getItemAt(it).uri })
            for (i in 0 until clip.itemCount) {
                val item = clip.getItemAt(i)
                assertNull(item.text)
                assertNull(item.htmlText)
                assertNull(item.intent)
            }
            assertFalse(send.hasExtra(Intent.EXTRA_TITLE))
            assertFalse(send.hasExtra(Intent.EXTRA_SUBJECT))
            assertFalse(send.hasExtra(Intent.EXTRA_TEXT))
            val outer = requireNotNull(chooser.clipData)
            assertEquals(expected, (0 until outer.itemCount).map { outer.getItemAt(it).uri })
            assertNull(outer.description.label)
            assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, chooser.flags and
                (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_PREFIX_URI_PERMISSION))
            return send
        }
        val single = check(AndroidShare.mediaChooser(context, item(first), "Share").getOrThrow(), listOf(first), "video/mp4")
        assertEquals(first, single.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))
        val multi = check(AndroidShare.mediaFilesChooser(context, listOf(item(first), item(first), item(second)), "Share").getOrThrow(),
            listOf(first, second), "video/*")
        assertEquals(listOf(first, second), multi.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM))
    }
}
