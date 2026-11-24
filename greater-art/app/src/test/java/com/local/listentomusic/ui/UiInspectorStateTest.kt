package com.local.listentomusic.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UiInspectorStateTest {
    @Test fun clipboardIncludesOnlyRegionIdsAndGeometryEvenForUnselectedRows() {
        val inspector = UiInspectorState()
        inspector.update("row", "LIBRARY_MEDIA_ROW", "PRIVATE_FIXTURE_SONG", Rect(0f, 0f, 90f, 50f))
        inspector.update("menu", "PLAYLIST_MENU", "PRIVATE_FIXTURE_PLAYLIST", Rect(90f, 0f, 120f, 40f))
        val unselected = inspector.clipboardReport("queue=3", 1f)
        assertEquals("queue=3\nACTIVE REGIONS\n- LIBRARY_MEDIA_ROW · 90×50px\n- PLAYLIST_MENU · 30×40px\n", unselected)
        inspector.pick(Offset(3f, 4f))
        val selected = inspector.clipboardReport("queue=3", 1f)
        assertTrue(selected.contains("SELECTED ELEMENT\nLIBRARY_MEDIA_ROW\nboundsPx=0,0 → 90,50"))
        assertTrue(selected.contains("touchPx=3,4"))
        assertFalse(selected.contains("PRIVATE_FIXTURE"))
        assertTrue(inspector.selectionReport(1f, includeLocalDetail = true)!!.contains("PRIVATE_FIXTURE_SONG"))
    }

    @Test fun preciseCanvasHitTakesPriorityOverScreenRegion() {
        val inspector = UiInspectorState()
        inspector.update("screen", "NODES_SCREEN", "Graph page", Rect(0f, 0f, 400f, 800f))
        inspector.update("canvas", "NODES_GRAPH_CANVAS", "Graph", Rect(0f, 80f, 400f, 700f))
        inspector.setHitProvider("node") { point ->
            if (Rect(90f, 90f, 140f, 140f).contains(point))
                InspectorRegion("NODES_MEDIA_NODE", "A song.mp4", Rect(90f, 90f, 140f, 140f), Long.MAX_VALUE)
            else null
        }

        inspector.pick(Offset(110f, 110f))
        assertEquals("NODES_MEDIA_NODE", inspector.selected?.label)
        inspector.selectNextMatch()
        assertEquals("NODES_GRAPH_CANVAS", inspector.selected?.label)
    }

    @Test fun blankSpaceReportsBackgroundNotMissingImplementation() {
        val inspector = UiInspectorState()
        inspector.pick(Offset(10f, 20f))
        assertEquals("WINDOW_BACKGROUND", inspector.selected?.label)
    }
}
