package com.local.listentomusic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.ui.components.GaTonalIconAction
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaSpacing
import com.local.listentomusic.ui.theme.gaChromeColor

/**
 * Persistent navigation for the Library family. The pager is the source of truth:
 * Stack = 0, All songs = 1, Nodes = 2. The indicator follows drag/fling progress
 * continuously so navigation, page motion and the shared wallpaper stay spatially aligned.
 */
@Composable
internal fun LibraryFamilyNavigationBar(
    currentPage: Int,
    pageOffsetFraction: Float,
    language: AppLanguage,
    inline: Boolean = false,
    onPage: (Int) -> Unit,
) {
    val position = libraryPagerNavigationPosition(currentPage, pageOffsetFraction)
    val destinations = listOf(
        LibraryFamilyDestination(
            icon = Icons.Rounded.Layers,
            label = uiText(language, "Stack", "疊播"),
        ),
        LibraryFamilyDestination(
            icon = Icons.Rounded.LibraryMusic,
            label = uiText(language, "All songs", "所有歌曲"),
        ),
        LibraryFamilyDestination(
            icon = Icons.Rounded.Hub,
            label = uiText(language, "Nodes", "關聯圖"),
        ),
    )
    Surface(
        modifier = Modifier.fillMaxWidth()
            .inspectElement("LIBRARY_FAMILY_NAV", "Persistent Stack, All songs, Nodes navigation"),
        color = if (inline) Color.Transparent else gaChromeColor(),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = if (inline) 0.dp else GaSpacing.sm)) {
            val density = LocalDensity.current
            val labelStyle = MaterialTheme.typography.labelLarge
            val measurer = rememberTextMeasurer()
            val tabWidth = constraints.maxWidth / 3f
            // Reserve equal widths throughout a drag, including the frame the selected page changes.
            val labelWidth = remember(measurer, destinations, labelStyle) {
                destinations.maxOf { measurer.measure(it.label, style = labelStyle, maxLines = 1).size.width }
            }
            val labeled = !inline && labelWidth + with(density) { 38.dp.toPx() } <= tabWidth
            Row(
                Modifier.fillMaxWidth().height(GaControl.touchTarget).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEachIndexed { index, destination ->
                    val selected = index == currentPage
                    val ink = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    Row(
                        modifier = Modifier.weight(1f).height(GaControl.touchTarget)
                            .selectable(selected = selected, role = Role.Tab, onClick = { onPage(index) })
                            .inspectElement("LIBRARY_FAMILY_NAV_$index", "Open ${destination.label}"),
                        horizontalArrangement = Arrangement.spacedBy(GaSpacing.xs, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label,
                            tint = ink,
                            modifier = Modifier.size(if (labeled) 20.dp else GaControl.icon),
                        )
                        if (labeled) Text(destination.label, Modifier.clearAndSetSemantics { },
                            style = labelStyle, color = ink, maxLines = 1)
                    }
                }
            }
            val rail = if (inline) 24.dp else 36.dp
            Box(Modifier.align(Alignment.BottomStart)
                .offset { IntOffset(((position + .5f) * tabWidth - rail.toPx() / 2).roundToInt(), 0) }
                .size(rail, GaSpacing.micro)
                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(50)))
        }
    }
}

private data class LibraryFamilyDestination(
    val icon: ImageVector,
    val label: String,
)

/** Shared Library-family header: Stack and Nodes are alternate Library views, not separate apps. */
@Composable
internal fun LibraryPageHeader(
    title: String,
    subtitle: String,
    onLibrary: () -> Unit,
    elementName: String,
) {
    Row(
        Modifier.fillMaxWidth().height(80.dp).padding(horizontal = GaSpacing.lg)
            .inspectElement(elementName, "$title title and Library navigation"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GaTonalIconAction(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Library",
            onClick = onLibrary,
            modifier = Modifier.inspectElement("${elementName}_LIBRARY_BUTTON", "Returns to Library"),
        )
        Spacer(Modifier.width(GaSpacing.md))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
