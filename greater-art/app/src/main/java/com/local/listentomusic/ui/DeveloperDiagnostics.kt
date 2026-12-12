package com.local.listentomusic.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaInspectorTheme
import com.local.listentomusic.ui.theme.GaRadius
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.inspectorThemeColors

/** Badge and service-hosted panel share state, but not layout constraints. */
@Stable
internal class DeveloperDiagnosticsState {
    val open = mutableStateOf(false)
    val showRegions = mutableStateOf(false)
    val showAdvanced = mutableStateOf(false)
    val warning = mutableStateOf(false)

    fun openPanel() {
        showRegions.value = false
        showAdvanced.value = false
        open.value = true
    }
}

@Composable
internal fun DeveloperDiagnosticsBadge(
    warning: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    belowPullHandle: Boolean = false,
) {
    val colors = inspectorThemeColors(MaterialTheme.colorScheme)
    val accent = if (warning) colors.error else colors.accent
    Surface(
        onClick = onOpen,
        modifier = modifier.sizeIn(minWidth = GaControl.touchTarget, minHeight = GaControl.touchTarget)
            .inspectElement("DEVELOPER_BUTTON", "Opens local diagnostics and element inspector"),
        shape = RoundedCornerShape(GaRadius.compact),
        color = if (belowPullHandle) Color.Transparent else colors.surface,
        border = if (belowPullHandle) null else BorderStroke(1.dp, accent.copy(alpha = .9f)),
    ) {
        // Only the label sits below the grip. The full target remains tappable.
        val labelPadding = if (belowPullHandle)
            PaddingValues(top = GaControl.touchTarget / 2 + GaSpacing.xs, bottom = GaSpacing.micro)
        else PaddingValues(horizontal = 9.dp, vertical = 5.dp)
        Text(if (warning) "DEV!" else "DEV",
            Modifier.padding(labelPadding).wrapContentHeight(Alignment.CenterVertically),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = accent,
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall)
    }
}

/** Local presentation only. The full copy payload is independent of the bounded summary. */
@Composable
internal fun DeveloperDiagnostics(
    summaryLines: List<String>,
    detailReport: String,
    regions: List<String>,
    warning: Boolean,
    inspector: UiInspectorState,
    onDisableDeveloperMode: () -> Unit,
    modifier: Modifier = Modifier,
    systemOverlay: Boolean = false,
    badgeAlignment: Alignment = if (systemOverlay) Alignment.TopCenter else Alignment.TopStart,
    language: AppLanguage = AppLanguage.ENGLISH,
    state: DeveloperDiagnosticsState = remember { DeveloperDiagnosticsState() },
    showBadge: Boolean = true,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val colors = inspectorThemeColors(MaterialTheme.colorScheme)
    val accent = if (warning) colors.error else colors.accent
    var overlayAllowed by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = object : androidx.lifecycle.DefaultLifecycleObserver {
            override fun onResume(owner: androidx.lifecycle.LifecycleOwner) {
                overlayAllowed = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var open by state.open
    var showRegions by state.showRegions
    var showAdvanced by state.showAdvanced
    SideEffect { state.warning.value = warning }
    LaunchedEffect(open) { if (open) overlayAllowed = Settings.canDrawOverlays(context) }
    fun text(key: String) = diagnosticsText(language, key)

    Box(Modifier.fillMaxSize()) {
        if (showRegions) Column(
            Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 8.dp, top = 48.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            regions.forEach { region ->
                Text(region, Modifier.background(colors.raised, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp), color = colors.foreground,
                    fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
            }
        }
        if (showBadge) DeveloperDiagnosticsBadge(
            warning = warning,
            onOpen = state::openPanel,
            modifier = modifier.align(badgeAlignment)
                .then(if (systemOverlay) Modifier else Modifier.statusBarsPadding())
                .padding(start = if (!systemOverlay && badgeAlignment == Alignment.TopStart) 18.dp else 0.dp,
                    end = if (!systemOverlay && badgeAlignment == Alignment.TopEnd) 18.dp else 0.dp,
                    top = if (systemOverlay) 2.dp else 16.dp),
        )
    }

    if (open) DiagnosticsDialog(
        onDismissRequest = { open = false },
        properties = DialogProperties(usePlatformDefaultWidth = false),
        systemOverlay = systemOverlay,
    ) {
        // Bound the complete panel, not only its technical dump. Landscape and
        // large fonts must still allow reaching Copy/Pick/Disable by scrolling.
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(
            Modifier.padding(GaSpacing.lg).widthIn(max = 420.dp).fillMaxWidth()
                .heightIn(max = (maxHeight - 32.dp).coerceAtLeast(1.dp)).testTag("DEVELOPER_PANEL"),
            color = colors.surface, contentColor = colors.foreground, shape = RoundedCornerShape(GaRadius.panel),
        ) {
            Column(Modifier.fillMaxWidth().padding(GaSpacing.lg)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(text("Developer"), style = MaterialTheme.typography.titleLarge)
                            Text(text(if (warning) "Needs attention" else "OK · local only"), color = accent,
                                style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = { open = false },
                            modifier = Modifier.sizeIn(minHeight = GaControl.touchTarget)) { Text(text("Close")) }
                    }
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm)) {
                    OutlinedButton(onClick = { open = false; showRegions = false; inspector.arm() },
                        modifier = Modifier.weight(1f).fillMaxHeight().sizeIn(minHeight = GaControl.touchTarget)) {
                        Text(text("Pick an element"), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                    Button(onClick = {
                        context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(
                            ClipData.newPlainText("Greater Art bug report", inspector.clipboardReport(detailReport, density.density)))
                    }, modifier = Modifier.weight(1f).fillMaxHeight().sizeIn(minHeight = GaControl.touchTarget)
                        .testTag("DEVELOPER_COPY_REPORT")) {
                        Text(text("Copy bug report"), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(GaSpacing.md))
                LazyColumn(Modifier.fillMaxWidth().weight(1f, fill = false).testTag("DEVELOPER_DETAILS_SCROLL"),
                    verticalArrangement = Arrangement.spacedBy(GaSpacing.md)) {
                item {
                    SelectionContainer {
                        Column(verticalArrangement = Arrangement.spacedBy(GaSpacing.xs)) {
                            summaryLines.take(8).forEach { line ->
                                Text(line, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item {
                    Text(text(if (overlayAllowed) "Floating permission: enabled" else "Floating permission: not granted"),
                        color = if (overlayAllowed) MaterialTheme.colorScheme.onSurfaceVariant else colors.error,
                        style = MaterialTheme.typography.bodySmall)
                }
                if (!overlayAllowed) item {
                    TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }, modifier = Modifier.sizeIn(minHeight = GaControl.touchTarget)) { Text(text("Open permission settings")) }
                }
                inspector.selected?.let { selected -> item {
                    Text("${selected.label} · ${selected.bounds.width.toInt()}×${selected.bounds.height.toInt()} px",
                        fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, color = accent)
                } }
                item {
                    TextButton(onClick = {
                        showAdvanced = !showAdvanced
                        if (!showAdvanced) showRegions = false
                    }, modifier = Modifier.sizeIn(minHeight = GaControl.touchTarget)) {
                        Text(text(if (showAdvanced) "Hide technical details" else "Technical details"))
                    }
                }
                if (showAdvanced) {
                    item {
                        Row(Modifier.fillMaxWidth().sizeIn(minHeight = GaControl.touchTarget)
                            .toggleable(showRegions, role = Role.Switch, onValueChange = { showRegions = it }),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(text("Show region IDs"), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                            Switch(showRegions, onCheckedChange = null)
                        }
                    }
                    item {
                        Surface(color = colors.raised, contentColor = colors.foreground,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(GaRadius.control)) {
                            SelectionContainer {
                                Text(detailReport, Modifier.fillMaxWidth().padding(14.dp),
                                    fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (showRegions) items(regions) { region ->
                        Text(region, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    OutlinedButton(onClick = {
                        open = false; showRegions = false
                        inspector.cancel(); inspector.clearSelection(); onDisableDeveloperMode()
                    }, modifier = Modifier.fillMaxWidth().sizeIn(minHeight = GaControl.touchTarget)
                        .inspectElement("DISABLE_DEVELOPER_MODE_BUTTON", "Turns off local developer diagnostics")) {
                        Text(text("Turn off Developer Mode"))
                    }
                }
            }
            }
        }
        }
    }
}

/** A Service has no Activity dialog token; keep the original report inside its window. */
@Composable
private fun DiagnosticsDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties,
    systemOverlay: Boolean,
    content: @Composable () -> Unit,
) {
    if (systemOverlay) {
        androidx.activity.compose.BackHandler { onDismissRequest() }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .4f)), contentAlignment = Alignment.Center) {
            GaInspectorTheme(content)
        }
    } else Dialog(onDismissRequest = onDismissRequest, properties = properties) { GaInspectorTheme(content) }
}
