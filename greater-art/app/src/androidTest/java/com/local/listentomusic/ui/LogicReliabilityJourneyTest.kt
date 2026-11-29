package com.local.listentomusic.ui

import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.DocumentsContract
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.Lifecycle
import androidx.media3.common.Player
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.local.listentomusic.LibraryStatus
import com.local.listentomusic.MainActivity
import com.local.listentomusic.MainViewModel
import com.local.listentomusic.data.AppBackgroundMode
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.AppPreferences
import com.local.listentomusic.data.FloatingWindowMode
import com.local.listentomusic.data.SavedStack
import com.local.listentomusic.data.SavedStackTrack
import com.local.listentomusic.playback.MiniWindowOverlayService
import com.local.listentomusic.playback.PlaybackService
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Actual app buttons, on-device storage/provider calls, and a real playback service. */
class LogicReliabilityJourneyTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext

    @Test fun tappingSelectedSongAfterEarlierFileDisappearsStartsThatSong() = journey { root, prefs, open ->
        val gone = wave(root, "GA01 missing")
        val selected = wave(root, "GA02 selected")
        val other = wave(root, "GA03 other")
        val id = prefs.createPlaylistWithPaths(root.name, listOf(gone.path, selected.path, other.path))
        try {
            prefs.setActivePlaylist(id)
            val model = open()
            await("Fixture playlist visible") { model.library.value.files.map { it.path } == listOf(gone.path, selected.path, other.path) }
            onMain { model.stopLibraryObservation() }
            assertTrue("Test fixture move failed", gone.renameTo(File(root, "moved-away.tmp")))
            compose.onNodeWithText("GA02 selected", substring = true).performClick()
            await("Service started a fixture") {
                onMain { model.controller.value?.let { it.playbackState == Player.STATE_READY &&
                    it.currentMediaItem?.mediaId in listOf(selected.path, other.path) } == true }
            }
            assertEquals("WRONG_SONG: earlier unreadable entry must not move the tap", selected.path,
                onMain { model.controller.value?.currentMediaItem?.mediaId })
        } finally { prefs.deletePlaylist(id) }
    }

    @Test fun removeReferenceThenSaveAndReopenMix() = journey { root, prefs, open ->
        val primary = wave(root, "GA01 reference")
        val ahead = wave(root, "GA02 ahead")
        val behind = wave(root, "GA03 behind")
        val label = root.name + "-seed"
        val savedName = root.name + "-reopen"
        val seed = SavedStack(root.name, label, listOf(SavedStackTrack(primary.path),
            SavedStackTrack(ahead.path, offsetMs = 30_000),
            SavedStackTrack(behind.path, offsetMs = -30_000)), primary.path)
        prefs.saveStack(seed)
        try {
            val model = open()
            await("Three test tracks scanned") { model.stackFiles.value.count { it.sourcePath.startsWith(root.path + "/") } == 3 }
            compose.onNodeWithContentDescription("Stack").performClick()
            compose.onNodeWithContentDescription("Saved Stacks").performClick()
            compose.onNodeWithText(label).performClick()
            compose.onAllNodesWithContentDescription("Remove track")[0].performClick()
            compose.onNodeWithContentDescription("Save Stack").performClick()
            compose.onNode(hasText("Stack name (optional)")).performTextInput(savedName)
            compose.onNodeWithText("Save", substring = false).performClick()
            await("STACK_SAVE_LOST: saved draft should decode and reappear", 5_000L) {
                runBlocking { prefs.current().savedStacks.any { it.name == savedName } }
            }
            val stored = prefs.current().savedStacks.single { it.name == savedName }
            assertEquals(listOf(ahead.path, behind.path), stored.tracks.map { it.path })
            compose.onNodeWithContentDescription("Saved Stacks").performClick()
            compose.onNodeWithText(savedName).performClick()
        } finally {
            prefs.current().savedStacks.filter { it.id == seed.id || it.name == savedName }.forEach { prefs.deleteStack(it.id) }
        }
    }

    @Test fun freshLibraryPrimaryActionOpensDocumentTreeWithoutBroadAccess() = freshFolderJourney(null)

    @Test fun acceptedFolderDropsTemporaryWriteWhileOriginalLibraryIsStillAlive() {
        val nonce = InstrumentationRegistry.getArguments().getString("privacyTreeNonce")
        assumeTrue(nonce != null)
        require(nonce!!.matches(Regex("[0-9a-f]{16}")))
        freshFolderJourney("GA-Privacy-" + nonce)
    }

    private fun freshFolderJourney(fixture: String?) {
        assumeTrue(InstrumentationRegistry.getArguments().getString("ownedFreshLibrary") == "true")
        assumeTrue(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R)
        // Require a separate clean fixture user. Never clear the existing library or revoke its grants.
        assertTrue("Test user must not have All Files Access", !Environment.isExternalStorageManager())
        assertTrue("Test user must have no retained documents", context.contentResolver.persistedUriPermissions.isEmpty())
        val prefs = runBlocking { AppPreferences(context).current() }
        assertEquals(null, prefs.scopedMediaTreeUri)
        assertEquals(AppLanguage.ENGLISH, prefs.appLanguage)
        ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java)).use { scenario ->
            lateinit var model: MainViewModel
            lateinit var original: MainActivity
            scenario.onActivity { original = it; model = ViewModelProvider(it)[MainViewModel::class.java] }
            await("Empty Library needs a folder") { model.library.value.status == LibraryStatus.NEEDS_PERMISSION }
            await("Library is in front after optional first-run prompts") {
                val root = instrument.uiAutomation.rootInActiveWindow ?: return@await false
                val owner = root.packageName?.toString()
                if (owner in setOf("com.android.permissioncontroller", "com.google.android.permissioncontroller")) {
                    // On a clean API 33+ user MainActivity can ask for notifications; do not grant them.
                    root.findAccessibilityNodeInfosByViewId("com.android.permissioncontroller:id/permission_deny_button")
                        .firstOrNull()?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return@await false
                }
                if (owner != context.packageName) return@await false
                val dismiss = compose.onAllNodes(hasText("Not now"))
                if (dismiss.fetchSemanticsNodes().isNotEmpty()) {
                    dismiss[0].performClick()
                    return@await false
                }
                true
            }
            // On the old screen tap its actual primary button too: the failure must be the wrong OS destination.
            val treeLaunch = instrument.addMonitor(IntentFilter(Intent.ACTION_OPEN_DOCUMENT_TREE), null, false)
            try {
                compose.onNode(hasText("Choose folder") or hasText("Open settings")).performClick()
                await("FRESH_LIBRARY: primary action must open DocumentsUI, not all-files settings") {
                    instrument.uiAutomation.rootInActiveWindow?.packageName?.toString() in
                        setOf("com.google.android.documentsui", "com.android.documentsui")
                }
                assertEquals("Expected exactly one real tree-picker launch, not an individual file picker", 1, treeLaunch.hits)
                if (fixture != null) {
                    // Host creates both folders and checks their provider contents in the same disposable user.
                    val base = "primary:Download/" + fixture
                    val authority = "com.android.externalstorage.documents"
                    val tree = DocumentsContract.buildTreeDocumentUri(authority, base + "/A")
                    val sibling = DocumentsContract.buildDocumentUriUsingTree(tree, base + "/A/control.wav")
                    val read = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    val write = Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    fun granted(u: Uri, flag: Int) = context.checkUriPermission(u, android.os.Process.myPid(),
                        android.os.Process.myUid(), flag) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    assertTrue(!granted(sibling, read) && !granted(sibling, write))
                    fun expectDenied(u: Uri, mode: String) {
                        try {
                            context.contentResolver.openFileDescriptor(u, mode)?.use {}
                            org.junit.Assert.fail("Expected provider permission denial")
                        } catch (_: SecurityException) { /* Missing files and null results do not pass. */ }
                    }
                    try {
                        await("Owned fixture must be visible in Android Files Downloads") { clickNativeText(fixture) }
                        await("Enter synthetic folder A") { clickNativeText("A") }
                        await("Select folder A") { clickNativeText("Use this folder") }
                        await("Confirm folder A") { clickNativeText("Allow") }
                        await("The same Library is resumed with positive read access") {
                            scenario.state == Lifecycle.State.RESUMED && granted(sibling, read) &&
                                model.library.value.files.any { it.sourcePath == sibling.toString() }
                        }
                        scenario.onActivity { org.junit.Assert.assertSame(original, it) }
                        val held = context.contentResolver.persistedUriPermissions.single { it.uri == tree }
                        assertTrue(held.isReadPermission && !held.isWritePermission)
                        requireNotNull(context.contentResolver.openFileDescriptor(sibling, "r")).use { assertTrue(it.statSize > 0) }
                        await("The folder owner finished; same-tree sibling WRITE must now be denied") { !granted(sibling, write) }
                        expectDenied(sibling, "rw")
                        // A provider may reject a tree-qualified outside ID as invalid rather than as denied.
                        // Use B's own canonical tree URI for the actual descriptor-negative control.
                        val other = DocumentsContract.buildDocumentUriUsingTree(
                            DocumentsContract.buildTreeDocumentUri(authority, base + "/B"), base + "/B/tone.wav")
                        expectDenied(other, "r")
                        assertTrue(!granted(other, read) && !granted(other, write))
                        assertTrue("No broad permission was granted", !Environment.isExternalStorageManager())
                    } finally {
                        runBlocking {
                            val saved = AppPreferences(context)
                            if (saved.current().scopedMediaTreeUri == tree.toString()) check(saved.revokeScopedMediaTree())
                        }
                    }
                }
            } finally {
                instrument.removeMonitor(treeLaunch)
                val foreground = instrument.uiAutomation.rootInActiveWindow?.packageName?.toString()
                if (foreground in setOf("com.google.android.documentsui", "com.android.documentsui", "com.android.settings")) {
                    val command = instrument.uiAutomation.executeShellCommand("input keyevent KEYCODE_BACK")
                    ParcelFileDescriptor.AutoCloseInputStream(command).use { it.readBytes() }
                }
            }
            if (fixture != null) return@use
            await("Cancel must return to the Library") { scenario.state == Lifecycle.State.RESUMED }
            assertEquals(LibraryStatus.NEEDS_PERMISSION, model.library.value.status)
            assertEquals(null, runBlocking { AppPreferences(context).current().scopedMediaTreeUri })
            assertTrue("Cancel did not grant document access", context.contentResolver.persistedUriPermissions.isEmpty())
            assertTrue("No broad permission was granted", !Environment.isExternalStorageManager())
        }
    }

    @Test fun expiredFolderGrantRecoveryOpensPickerAndReloadsTheFolder() = journey { root, prefs, open ->
        val item = wave(root, "GA scoped recovery")
        val nested = File(root, "excluded-" + UUID.randomUUID())
        val hidden = File(nested, "GA preview canary.wav")
        val secondExclusion = "excluded-" + UUID.randomUUID()
        val originalExclusions = prefs.current().excludedFolders
        val tree = DocumentsContract.buildTreeDocumentUri("com.android.externalstorage.documents", "primary:Download/${root.name}")
        val resolver = context.contentResolver
        assertTrue("Fixture must start without a grant", resolver.persistedUriPermissions.none { it.uri == tree })
        prefs.setScopedMediaTreeUri(tree.toString())
        try {
            assertTrue(nested.mkdir())
            assertEquals(hidden, wave(nested, "GA preview canary"))
            val model = open()
            await("Revoked folder recognized") { model.library.value.status == LibraryStatus.CANNOT_READ }
            val recovery = compose.onNode(hasText("Choose folder again") or hasText("Open settings"))
            recovery.performClick()
            await("FOLDER_RECOVERY: open Android's folder picker, not All Files Access settings", 30_000L) {
                instrument.uiAutomation.rootInActiveWindow?.packageName?.contains("documentsui") == true
            }
            await("Owned fixture folder shown") { clickNativeText(root.name) || nativeContains(root.name) }
            await("Tap actual Use this folder button") { clickNativeText("Use this folder") }
            await("Confirm Android folder grant") { clickNativeText("Allow") }
            await("Granted folder is actually readable and visible") {
                resolver.persistedUriPermissions.any { it.uri == tree && it.isReadPermission } &&
                    model.library.value.files.any { it.name == item.name } &&
                    model.library.value.files.any { it.name == hidden.name }
            }
            onMain { model.previewScopedMediaTree() }
            await("Preview actually showed the synthetic media before revocation") {
                model.scopedDiscoveredMedia.value.any { it.name == item.name } &&
                    model.scopedDiscoveredMedia.value.any { it.name == hidden.name }
            }
            onMain {
                model.setFolderExcluded(nested.name, true)
                model.setFolderExcluded(secondExclusion, true)
            }
            await("Excluding a subfolder invalidates the populated Settings preview") {
                model.settings.value.excludedFolders.containsAll(listOf(nested.name, secondExclusion)) &&
                    model.scopedDiscoveredMedia.value.isEmpty()
            }
            onMain { model.previewScopedMediaTree() }
            await("A fresh preview still shows the included track") {
                model.scopedDiscoveredMedia.value.any { it.name == item.name }
            }
            assertTrue("Excluded filenames must not reappear in the folder preview",
                model.scopedDiscoveredMedia.value.none { it.name == hidden.name })
            await("The Library uses the same exclusions") {
                model.library.value.files.any { it.name == item.name } &&
                    model.library.value.files.none { it.name == hidden.name }
            }
            // Exercise the same stored-role transition as Reset without resetting other test settings.
            assertTrue("Could not revoke the owned fixture grant", prefs.revokeScopedMediaTree())
            await("A folder removed from preferences cannot leave the old Settings preview on screen") {
                model.settings.value.scopedMediaTreeUri == null && model.scopedDiscoveredMedia.value.isEmpty() &&
                    resolver.persistedUriPermissions.none { it.uri == tree && it.isReadPermission }
            }
        } finally {
            try {
                prefs.setExcludedFolders(originalExclusions)
            } finally {
                try {
                    val grant = resolver.persistedUriPermissions.firstOrNull { it.uri == tree && it.isReadPermission }
                    if (grant != null) resolver.releasePersistableUriPermission(tree, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    // If a baseline assertion failed in the system picker/settings, return to the app.
                    val activePackage = instrument.uiAutomation.rootInActiveWindow?.packageName?.toString().orEmpty()
                    if ("documentsui" in activePackage || activePackage == "com.android.settings") {
                        val command = instrument.uiAutomation.executeShellCommand("input keyevent KEYCODE_BACK")
                        ParcelFileDescriptor.AutoCloseInputStream(command).use { it.readBytes() }
                    }
                } finally {
                    assertTrue(!hidden.exists() || hidden.delete())
                    assertTrue(!nested.exists() || nested.delete())
                }
            }
        }
    }

    @Test fun damagedBackupLeavesSavedDataIntact(): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("logicReliabilityBackup") == "true")
        val prefs = AppPreferences(context)
        val id = UUID.randomUUID().toString()
        val path = "/storage/emulated/0/Download/GA-QA-$id.wav"
        val seed = SavedStack(id, "GA-QA backup", listOf(SavedStackTrack(path)), path)
        prefs.saveStack(seed)
        val original = prefs.exportBackup()
        val invalid = JSONObject(original).put("saved_stacks_v1", "invalid-record").toString()
        try {
            assertTrue("A damaged Stack payload must reject the backup", runCatching { prefs.restoreBackup(invalid) }.isFailure)
            assertEquals(JSONObject(original).toString(), JSONObject(prefs.exportBackup()).toString())
            assertEquals(seed, prefs.current().savedStacks.single { it.id == id })
        } finally {
            if (prefs.exportBackup() != original) prefs.restoreBackup(original)
            prefs.deleteStack(id)
        }
    }

    private fun nativeNode(text: String): AccessibilityNodeInfo? {
        val root = instrument.uiAutomation.rootInActiveWindow ?: return null
        val nodes = ArrayDeque(listOf(root))
        while (nodes.isNotEmpty()) {
            val node = nodes.removeFirst()
            if (node.isVisibleToUser && node.text?.toString()?.equals(text, ignoreCase = true) == true) return node
            for (i in 0 until node.childCount) node.getChild(i)?.let(nodes::addLast)
        }
        return null
    }

    private fun nativeContains(text: String) = nativeNode(text) != null
    private fun clickNativeText(text: String): Boolean {
        var node = nativeNode(text)
        while (node != null && !node.isClickable) node = node.parent
        return node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
    }

    private fun journey(test: suspend (File, AppPreferences, () -> MainViewModel) -> Unit): Unit = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("logicReliabilityJourney") == "true")
        assertTrue("All Files Access is required only for owned fixtures on the QA emulator", Environment.isExternalStorageManager())
        val root = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "GA-QA-${UUID.randomUUID().toString().take(8)}")
        assertTrue("Use a new owned fixture folder", root.mkdir())
        val prefs = AppPreferences(context)
        val old = prefs.current()
        var scenario: ActivityScenario<MainActivity>? = null
        var model: MainViewModel? = null
        try {
            prefs.setAppLanguage(AppLanguage.ENGLISH)
            prefs.setScopedMediaTreeUri(null)
            prefs.setActivePlaylist(null)
            prefs.setFloatingWindowMode(FloatingWindowMode.NONE)
            prefs.setBackgroundMode(AppBackgroundMode.DEFAULT)
            prefs.setResumePlayback(false)
            prefs.setAutoPictureInPicture(false)
            prefs.setBluetoothOnlyListening(false)
            test(root, prefs) {
                val current = ActivityScenario.launch<MainActivity>(Intent(context, MainActivity::class.java))
                scenario = current
                current.onActivity { model = ViewModelProvider(it)[MainViewModel::class.java] }
                requireNotNull(model)
            }
        } finally {
            onMain { model?.controller?.value?.takeIf { it.isConnected }?.let { it.pause(); it.clearMediaItems() } }
            if (scenario?.state?.isAtLeast(Lifecycle.State.CREATED) == true) scenario?.onActivity { it.finish() }
            scenario?.close()
            context.stopService(Intent(context, MiniWindowOverlayService::class.java))
            context.stopService(Intent(context, PlaybackService::class.java))
            instrument.waitForIdleSync()
            prefs.setAppLanguage(old.appLanguage)
            prefs.setScopedMediaTreeUri(old.scopedMediaTreeUri)
            prefs.setActivePlaylist(old.activePlaylistId)
            prefs.setFloatingWindowMode(old.floatingWindowMode)
            prefs.setBackgroundMode(old.backgroundMode)
            prefs.setResumePlayback(old.resumePlayback)
            prefs.setAutoPictureInPicture(old.autoPictureInPicture)
            prefs.setBluetoothOnlyListening(old.bluetoothOnlyListening)
            prefs.savePlayback(old.lastPath, old.lastPositionMs, old.playbackSpeed, old.repeatMode)
            root.listFiles()?.forEach { if (it.isFile) it.delete() }
            root.delete()
        }
    }

    private fun wave(root: File, title: String): File {
        val bytes = 8000 * 2 * 40
        val wav = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN)
            .put("RIFF".toByteArray()).putInt(36 + bytes).put("WAVEfmt ".toByteArray())
            .putInt(16).putShort(1).putShort(1).putInt(8000).putInt(16000)
            .putShort(2).putShort(16).put("data".toByteArray()).putInt(bytes).array()
        return File(root, "$title.wav").apply { writeBytes(wav) }
    }

    private fun await(message: String, timeout: Long = 15_000L, condition: () -> Boolean) {
        val until = SystemClock.elapsedRealtime() + timeout
        while (SystemClock.elapsedRealtime() < until) {
            if (condition()) return
            Thread.sleep(50)
        }
        throw AssertionError(message)
    }

    private fun <T> onMain(block: () -> T): T = FutureTask(block).let { task ->
        instrument.runOnMainSync(task)
        task.get(10, TimeUnit.SECONDS)
    }
}
