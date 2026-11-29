package com.local.listentomusic.ui

import android.content.ClipboardManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.runtime.remember
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.local.listentomusic.PlaybackUiState
import com.local.listentomusic.data.WaveformDiagnostics
import com.local.listentomusic.data.WaveformStatus
import com.local.listentomusic.diagnostics.mediaReportFacts
import com.local.listentomusic.model.MediaKind
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class DeveloperDiagnosticsTest {
    @get:Rule val compose = createComposeRule()
    private val detail = "version=test\ndecoder=complete\nfirstFrameAttribution=retained\nlastImportantKey=42"

    @Test fun badgeInNarrowSlotKeepsServicePanelFullWidth() {
        compose.setContent {
            MaterialTheme {
                val state = remember { DeveloperDiagnosticsState() }
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.size(72.dp,52.dp)) { DeveloperDiagnosticsBadge(false, state::openPanel) }
                    DeveloperDiagnostics(listOf("App: test"), detail, emptyList(), false,
                        remember { UiInspectorState() }, {}, systemOverlay = true, state = state, showBadge = false)
                }
            }
        }
        compose.onNodeWithText("DEV").performClick()
        compose.onNodeWithTag("DEVELOPER_PANEL").assertWidthIsAtLeast(280.dp)
        compose.onNodeWithText("Pick an element").assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithText("Developer").assertDoesNotExist()
    }

    private fun show(warning: Boolean = false, selected: Boolean = false, privateDetails: Boolean = false) {
        val canary = "SYNTHETIC_PRIVATE_PLAYLIST"
        val inspector = UiInspectorState().apply {
            update("fixture", "NODES_CANVAS", canary, Rect(0f, 0f, 100f, 100f))
            if (selected) pick(Offset(20f, 30f))
        }
        val technical = if (privateDetails) detail + "\n" + mediaReportFacts(
            PlaybackUiState(currentPath = "content://fixture/SYNTHETIC_REF", title = "SYNTHETIC_TITLE",
                mediaKind = MediaKind.AUDIO),
            WaveformDiagnostics(WaveformStatus.FAILED, "SYNTHETIC_FILENAME", "SYNTHETIC_PROVIDER_ERROR"),
        ) else detail
        compose.setContent { MaterialTheme {
            DeveloperDiagnostics(listOf("App: test", "Screen: NODES", "Paused · Audio", "Warnings: None"),
                technical, listOf(if (privateDetails) "NODES_CANVAS · 100×100px · $canary" else "NODES_CANVAS · 100×100px"),
                warning, inspector, {})
        } }
        compose.onNodeWithText(if (warning) "DEV!" else "DEV").performClick()
    }

    @Test fun defaultIsConciseAndTechnicalDetailsCanExpandAndCollapse() {
        show()
        compose.onNodeWithText("Developer").assertIsDisplayed()
        capture("summary")
        compose.onNodeWithText(detail).assertDoesNotExist()
        compose.onNodeWithText("Show region IDs").assertDoesNotExist()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Technical details"))
        compose.onNodeWithText("Technical details").performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText(detail))
        compose.onNodeWithText(detail).assertIsDisplayed()
        capture("details")
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Hide technical details"))
        compose.onNodeWithText("Hide technical details").performClick()
        compose.onNodeWithText(detail).assertDoesNotExist()
    }

    @Test fun copyDoesNotTruncateToTheSummary() {
        show(privateDetails = true)
        compose.onNodeWithText("Copy bug report").performClick()
        compose.runOnIdle {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val clip = context.getSystemService(ClipboardManager::class.java).primaryClip
            assertEquals("$detail\nmedia=audio\nwaveform=FAILED\nwaveformError=present\nACTIVE REGIONS\n- NODES_CANVAS · 100×100px\n",
                clip?.getItemAt(0)?.text.toString())
        }
    }

    @Test fun selectedRegionExportsGeometryButNotPrivateDetail() {
        show(selected = true, privateDetails = true)
        compose.onNodeWithText("Copy bug report").performClick()
        compose.runOnIdle {
            val clipboard = InstrumentationRegistry.getInstrumentation().targetContext.getSystemService(ClipboardManager::class.java)
            val copied = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
            assertTrue(copied.contains("SELECTED ELEMENT\nNODES_CANVAS\nboundsPx=0,0 → 100,100"))
            assertTrue(copied.contains("touchPx=20,30"))
            assertTrue(copied.endsWith("ACTIVE REGIONS\n- NODES_CANVAS · 100×100px\n"))
            assertFalse(copied.contains("SYNTHETIC_"))
        }
    }

    @Test fun warningBadgeAndPickerArePreserved() {
        show(warning = true)
        compose.onNodeWithText("Needs attention").assertIsDisplayed()
        compose.onNodeWithText("Pick an element").performClick()
        compose.onNodeWithText("Developer").assertDoesNotExist()
    }

    @Test fun shortLargeFontPanelKeepsActionsReachable() {
        var disabled = false
        compose.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(320.dp, 360.dp)) then
                DeviceConfigurationOverride.FontScale(1.7f)) {
                MaterialTheme {
                    DeveloperDiagnostics(listOf("App: test", "Screen: NODES", "Playing · Video · Queue: 219",
                        "Stack: 6", "Surface: BACKGROUND", "Warnings: None"), detail, emptyList(), false,
                        remember { UiInspectorState() }, { disabled = true }, systemOverlay = true)
                }
            }
        }
        compose.onNodeWithText("DEV").performClick()
        compose.onNodeWithText("Copy bug report").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Turn off Developer Mode"))
        compose.onNodeWithText("Turn off Developer Mode").performClick()
        compose.runOnIdle { assertTrue(disabled) }
    }

    @Test fun explicitlyEnabledRegionsRemainVisibleAfterClosingThePanel() {
        show()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Technical details"))
        compose.onNodeWithText("Technical details").performClick()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Show region IDs"))
        compose.onNodeWithText("Show region IDs").performClick()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("NODES_CANVAS · 100×100px").assertIsDisplayed()
        compose.onNodeWithText("DEV").performClick()
        compose.onNodeWithText(detail).assertDoesNotExist()
        compose.onNodeWithText("Show region IDs").assertDoesNotExist()
    }

    private fun capture(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = requireNotNull(instrumentation.uiAutomation.takeScreenshot())
        try {
            java.io.File(instrumentation.targetContext.getExternalFilesDir(null), "developer-$name.png")
                .outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }
}
