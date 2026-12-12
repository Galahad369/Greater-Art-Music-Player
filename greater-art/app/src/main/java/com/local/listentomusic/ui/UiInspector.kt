package com.local.listentomusic.ui

import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.ui.theme.inspectorThemeColors
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaControl

internal data class InspectorRegion(
    val label: String,
    val detail: String,
    val bounds: Rect,
    val order: Long,
)

@Stable
internal class UiInspectorState {
    private class Entry(val label: String, val detail: String, val order: Long)

    // Snapshot state holds only membership + labels. Coordinates live in a plain map so
    // scrolling (which repositions every row each frame) never writes snapshot state and
    // never recomposes the diagnostics readers at the app root.
    private val entries = mutableStateMapOf<Any, Entry>()
    private val layouts = HashMap<Any, LayoutCoordinates>()
    // Unit tests and non-layout callers can inject fixed bounds without putting
    // per-frame production geometry back into snapshot state.
    private val fixedBounds = HashMap<Any, Rect>()
    internal val regions: Map<Any, InspectorRegion>
        get() = entries.mapNotNull { (key, entry) ->
            boundsOf(key)?.let { key to InspectorRegion(entry.label, entry.detail, it, entry.order) }
        }.toMap()
    private val hitProviders = mutableMapOf<Any, (Offset) -> InspectorRegion?>()
    var armed by mutableStateOf(false)
    var selected by mutableStateOf<InspectorRegion?>(null)
        private set
    var matchingRegions by mutableStateOf<List<InspectorRegion>>(emptyList())
        private set
    var selectedMatchIndex by mutableIntStateOf(0)
        private set
    var lastTouch by mutableStateOf(Offset.Zero)
        private set
    private var order = 0L

    fun update(key: Any, label: String, detail: String, coordinates: LayoutCoordinates) {
        layouts[key] = coordinates
        fixedBounds.remove(key)
        updateEntry(key, label, detail)
    }

    internal fun update(key: Any, label: String, detail: String, bounds: Rect) {
        layouts.remove(key)
        fixedBounds[key] = bounds
        updateEntry(key, label, detail)
    }

    private fun updateEntry(key: Any, label: String, detail: String) {
        val previous = entries[key]
        if (previous?.label == label && previous.detail == detail) return
        entries[key] = Entry(label, detail, previous?.order ?: ++order)
    }

    private fun boundsOf(key: Any): Rect? {
        val bounds = layouts[key]?.takeIf { it.isAttached }?.boundsInRoot() ?: fixedBounds[key] ?: return null
        return bounds.takeIf {
            it.left.isFinite() && it.top.isFinite() && it.width > 0f && it.height > 0f
        }
    }

    fun remove(key: Any) { entries.remove(key); layouts.remove(key); fixedBounds.remove(key) }
    fun setHitProvider(key: Any, provider: (Offset) -> InspectorRegion?) { hitProviders[key] = provider }
    fun removeHitProvider(key: Any) { hitProviders.remove(key) }
    fun arm() { selected = null; matchingRegions = emptyList(); selectedMatchIndex = 0; armed = true }
    fun cancel() { armed = false }
    fun clearSelection() { selected = null; matchingRegions = emptyList(); selectedMatchIndex = 0 }
    fun clear() { armed = false; clearSelection(); entries.clear(); layouts.clear(); fixedBounds.clear(); hitProviders.clear() }

    fun pick(point: Offset) {
        lastTouch = point
        val preciseHits = hitProviders.values.mapNotNull { it(point) }
        matchingRegions = (preciseHits + regions.values).asSequence()
            .filter { it.bounds.contains(point) }
            .sortedWith(compareBy<InspectorRegion> { it.bounds.width * it.bounds.height }.thenByDescending { it.order })
            .toList()
        selectedMatchIndex = 0
        selected = matchingRegions.firstOrNull()
            ?: InspectorRegion("WINDOW_BACKGROUND", "No interactive element at this point", Rect(point, 1f), Long.MAX_VALUE)
        armed = false
    }

    fun selectNextMatch() {
        if (matchingRegions.size < 2) return
        selectedMatchIndex = (selectedMatchIndex + 1) % matchingRegions.size
        selected = matchingRegions[selectedMatchIndex]
    }

    /** Free-form details can contain a song name or a document reference. Only the screen uses them. */
    fun selectionReport(density: Float, includeLocalDetail: Boolean = false): String? = selected?.let { region ->
        buildString {
            appendLine(region.label)
            if (includeLocalDetail && region.detail.isNotBlank()) appendLine(region.detail)
            appendLine("boundsPx=${region.bounds.left.toInt()},${region.bounds.top.toInt()} → ${region.bounds.right.toInt()},${region.bounds.bottom.toInt()}")
            appendLine("sizePx=${region.bounds.width.toInt()}×${region.bounds.height.toInt()}")
            appendLine("touchPx=${lastTouch.x.toInt()},${lastTouch.y.toInt()}")
            if (matchingRegions.isNotEmpty()) appendLine("stack=${selectedMatchIndex + 1}/${matchingRegions.size}")
            append("sizeDp=${(region.bounds.width / density).toInt()}×${(region.bounds.height / density).toInt()}")
        }
    }

    fun clipboardReport(technicalReport: String, density: Float): String = completeDeveloperReport(
        technicalReport,
        regions.values.sortedBy { it.order }.map { "${it.label} · ${it.bounds.width.toInt()}×${it.bounds.height.toInt()}px" },
        selectionReport(density),
    )
}

internal val LocalUiInspector = compositionLocalOf<UiInspectorState?> { null }

internal fun Modifier.inspectElement(label: String, detail: String = ""): Modifier = composed {
    val inspector = LocalUiInspector.current ?: return@composed this
    val key = remember { Any() }
    DisposableEffect(inspector, key) { onDispose { inspector.remove(key) } }
    onGloballyPositioned { inspector.update(key, label, detail, it) }
}

@Composable
internal fun UiInspectorHost(
    enabled: Boolean,
    state: UiInspectorState,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val colors = inspectorThemeColors(MaterialTheme.colorScheme)
    val inspectorError = colors.error
    val inspectorAccent = colors.accent
    fun text(key: String) = diagnosticsText(language, key)
    LaunchedEffect(enabled) { if (!enabled) state.clear() }
    BackHandler(enabled && state.armed) { state.cancel() }
    CompositionLocalProvider(LocalUiInspector provides if (enabled) state else null) {
        Box(Modifier.fillMaxSize()) {
            content()
            if (enabled && state.armed) {
                Box(
                    Modifier.matchParentSize().zIndex(100f)
                        .background(Color.Black.copy(alpha = 0.08f))
                        .pointerInput(Unit) { detectTapGestures { state.pick(it) } },
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(12.dp).zIndex(101f),
                    color = colors.raised.copy(alpha = com.local.listentomusic.ui.theme.GaAlpha.notice),
                    contentColor = colors.foreground,
                    shape = RoundedCornerShape(GaRadius.compact),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text("Tap an element"), Modifier.padding(horizontal = 8.dp).testTag("INSPECTOR_PROMPT"),
                            style = MaterialTheme.typography.labelSmall)
                        IconButton(onClick = state::cancel, modifier = Modifier.size(GaControl.touchTarget)) {
                            Icon(Icons.Rounded.Close, text("Cancel inspector"), Modifier.size(GaControl.icon))
                        }
                    }
                }
            }
            if (enabled) state.selected?.let { region ->
                Canvas(Modifier.matchParentSize().zIndex(98f)) {
                    drawRect(inspectorError.copy(alpha = 0.10f), region.bounds.topLeft, region.bounds.size)
                    drawRect(inspectorError, region.bounds.topLeft, region.bounds.size,
                        style = Stroke(2.dp.toPx()))
                    drawLine(inspectorAccent, Offset(state.lastTouch.x - 10.dp.toPx(), state.lastTouch.y),
                        Offset(state.lastTouch.x + 10.dp.toPx(), state.lastTouch.y), 1.dp.toPx())
                    drawLine(inspectorAccent, Offset(state.lastTouch.x, state.lastTouch.y - 10.dp.toPx()),
                        Offset(state.lastTouch.x, state.lastTouch.y + 10.dp.toPx()), 1.dp.toPx())
                }
                val report = remember(region, state.lastTouch, density.density, state.selectedMatchIndex) {
                    state.selectionReport(density.density, includeLocalDetail = true).orEmpty()
                }
                BoxWithConstraints(Modifier.matchParentSize().zIndex(99f)) {
                Surface(
                    // Library's detached-size dock is a separate WindowManager
                    // surface. Keep the inspector's actions above that dock.
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                        .padding(start = 12.dp, end = 12.dp, bottom = 76.dp)
                        .heightIn(max = (maxHeight - 76.dp).coerceAtLeast(1.dp)),
                    color = colors.surface,
                    contentColor = colors.foreground,
                    shape = RoundedCornerShape(GaRadius.control),
                    tonalElevation = 6.dp,
                ) {
                    Column(Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp, end = 6.dp, bottom = 6.dp)) {
                        Text(report, Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
                            fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically) {
                            if (state.matchingRegions.size > 1) {
                                TextButton(onClick = state::selectNextMatch,
                                    modifier = Modifier.weight(1f).sizeIn(minHeight = GaControl.touchTarget)) {
                                    Text("${text("Next match")} ${state.selectedMatchIndex + 1}/${state.matchingRegions.size}")
                                }
                            }
                            TextButton(modifier = Modifier.sizeIn(minHeight = GaControl.touchTarget), onClick = {
                                val copied = state.selectionReport(density.density) ?: return@TextButton
                                context.getSystemService(ClipboardManager::class.java)
                                    ?.setPrimaryClip(ClipData.newPlainText("Greater Art element", copied))
                            }) { Text(text("Copy")) }
                            IconButton(onClick = state::clearSelection, modifier = Modifier.size(GaControl.touchTarget)) {
                                Icon(Icons.Rounded.Close, text("Close selection"), Modifier.size(GaControl.icon))
                            }
                        }
                    }
                }
                }
            }
        }
    }
}
