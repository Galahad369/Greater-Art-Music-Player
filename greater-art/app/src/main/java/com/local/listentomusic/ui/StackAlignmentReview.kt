package com.local.listentomusic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.playback.StackAlignmentMethod
import com.local.listentomusic.playback.StackAlignmentProgress
import com.local.listentomusic.playback.StackSlot
import com.local.listentomusic.playback.StackPictureFailure
import com.local.listentomusic.ui.components.GaDivider
import com.local.listentomusic.ui.theme.GaControl
import com.local.listentomusic.ui.theme.GaSpacing
import java.math.BigDecimal
import java.math.RoundingMode

private fun signedStackOffsetText(milliseconds: Double): String =
    "${if (milliseconds >= 0.0) "+" else ""}${stackOffsetText(milliseconds)}"

private fun stackReviewRate(rate: Double): String {
    val exact = BigDecimal.valueOf(rate)
    val shown = exact.setScale(6, RoundingMode.HALF_UP).stripTrailingZeros()
    return "${if (shown.compareTo(exact) == 0) "" else "≈"}${shown.toPlainString()}×"
}

internal fun pictureFailureText(language: AppLanguage, failure: StackPictureFailure): String = uiText(language, when (failure) {
    StackPictureFailure.QUICK_TIME_LIMIT -> "Not completed before the quick scan time limit."
    StackPictureFailure.WAIT_TIME_LIMIT -> "Picture scan waited too long for the analysis decoder."
    StackPictureFailure.DECODE_TIME_LIMIT -> "Picture decoding reached its time limit."
    StackPictureFailure.UNREADABLE -> "This video could not be read. Check folder access."
    StackPictureFailure.UNSUPPORTED -> "This video cannot be analysed by this device."
    StackPictureFailure.DECODER_ERROR -> "The video decoder failed. No timing was changed."
    StackPictureFailure.REFERENCE_UNAVAILABLE -> "The reference video could not be analysed."
    StackPictureFailure.INSUFFICIENT_REFERENCE -> "The reference video has insufficient picture evidence."
}, "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StackAlignmentReview(
    language: AppLanguage,
    slots: List<StackSlot>,
    alignment: StackAlignmentProgress,
    onDismiss: () -> Unit,
    onApply: (Set<String>) -> Unit,
    onManualOffset: (String) -> Unit,
    onWiderPictureSearch: () -> Unit,
) {
    val picture = alignment.method == StackAlignmentMethod.PICTURE
    val eligible = alignment.eligiblePaths.toSet()
    var optedIn by remember(alignment) { mutableStateOf(emptySet<String>()) }
    val selected = alignment.timingsForApply(optedIn)
    val reviewed = if (alignment.applied) alignment.appliedTimings else alignment.proposal
    val reference = slots.firstOrNull { it.file.path == alignment.primaryPath }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(0.9f).padding(horizontal = GaSpacing.lg).padding(bottom = GaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(GaSpacing.sm),
        ) {
            Text(uiText(language, "Review offsets", "檢視偏移"), Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge)
            LazyColumn(
                Modifier.fillMaxWidth().weight(1f).testTag("STACK_ALIGNMENT_REVIEW_LIST"),
                overscrollEffect = null,
            ) {
                item(key = "summary") {
                    Column(Modifier.padding(bottom = GaSpacing.sm), verticalArrangement = Arrangement.spacedBy(GaSpacing.sm)) {
                        Text(
                            if (picture) uiText(language, "Picture timing is frame-limited. Matching images does not verify matching sound.", "畫面對齊的精度受影格限制；影像相同不代表聲音已同步。")
                            else uiText(language, "Sound estimates backing timing. Vocals can affect the result; review before applying.", "聲音分析會估算伴奏時間，但人聲仍可能影響結果；套用前請先檢查。"),
                            Modifier.testTag("STACK_ALIGNMENT_METHOD"),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        reference?.let {
                            Text(
                                "${uiText(language, "Reference track", "參考歌曲")}: ${it.file.name}",
                                Modifier.testTag("STACK_ALIGNMENT_REFERENCE"),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        if (picture) alignment.pictureFailures[alignment.primaryPath]?.let { failure ->
                            Text(pictureFailureText(language, failure), Modifier.testTag("STACK_ALIGNMENT_REFERENCE_FAILURE"),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val status = if (alignment.applied) uiText(language, "Timing applied", "已套用時間調整")
                            else uiText(language, "Suggested offsets", "建議偏移")
                        Text(
                            "$status: ${alignment.matched ?: 0}/${alignment.total}",
                            Modifier.testTag("STACK_ALIGNMENT_STATUS"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (alignment.canRetryPictureWider || alignment.canRetryFailedPictureScan) {
                            TextButton(
                                onClick = onWiderPictureSearch,
                                modifier = Modifier.fillMaxWidth().heightIn(min = GaControl.touchTarget).testTag("STACK_ALIGNMENT_WIDER"),
                            ) { Text(if (alignment.widePictureSearch) uiText(language, "Retry picture scan", "重試畫面分析")
                                else uiText(language, "Wider search (±30 s)", "擴大搜尋（±30 秒）")) }
                        }
                    }
                }
                items(slots.filter { it.file.path in eligible }, key = { it.file.path }) { slot ->
                    val path = slot.file.path
                    val alternative = if (picture) alignment.pictureAlternatives[path] else null
                    val result = reviewed[path] ?: if (!alignment.applied) alternative?.timing else null
                    val currentMs = (slot.alignmentOffsetUs ?: slot.offsetMs * 1000.0) / 1000.0
                    GaDivider()
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = GaSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(GaSpacing.xs),
                    ) {
                        Text(slot.file.name, style = MaterialTheme.typography.titleSmall,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (alternative != null) {
                            Text(uiText(language, "The pictures match, but one offset cannot line up every cut.",
                                "畫面相符，但無法用同一個偏移對齊每次切換。"), style = MaterialTheme.typography.bodySmall)
                            if (!alignment.applied) {
                                Row(Modifier.fillMaxWidth().heightIn(min = GaControl.touchTarget)
                                    .testTag("STACK_ALIGNMENT_APPROXIMATE_$path")
                                    .toggleable(value = path in optedIn, role = Role.Checkbox) { include ->
                                        optedIn = if (include) optedIn + path else optedIn - path
                                    }, verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(GaSpacing.sm)) {
                                    Checkbox(checked = path in optedIn, onCheckedChange = null)
                                    Text(uiText(language, "Include approximate timing", "採用近似時間"),
                                        style = MaterialTheme.typography.bodyMedium)
                                }
                            } else if (result == null) {
                                Text(uiText(language, "Kept unchanged", "保持不變"), style = MaterialTheme.typography.bodySmall)
                            }
                        } else if (result == null) {
                            val unfinished = alignment.quickPictureTimedOut &&
                                alignment.eligiblePaths.indexOf(slot.file.path) >= alignment.completed
                            Text(
                                "${uiText(language, "Kept unchanged", "保持不變")} · " +
                                    when {
                                        picture && alignment.pictureFailures[slot.file.path] != null ->
                                            pictureFailureText(language, requireNotNull(alignment.pictureFailures[slot.file.path]))
                                        unfinished -> uiText(language, "Not completed before the quick scan time limit.", "未能在快速搜尋時限內完成。")
                                        picture -> uiText(language, "Could not establish one consistent picture offset.", "未能確立一致的畫面偏移。")
                                        else -> uiText(language, "Could not establish one consistent sound offset.", "未能確立一致的聲音偏移。")
                                    },
                                Modifier.testTag("STACK_ALIGNMENT_REASON_${slot.file.path}"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        val offsetLabel = if (result != null && !alignment.applied)
                            uiText(language, "Current → proposed", "目前 → 建議")
                        else uiText(language, "Offset (ms)", "偏移（毫秒）")
                        val timing = if (result == null || alignment.applied) signedStackOffsetText(currentMs)
                            else "${signedStackOffsetText(currentMs)} → ${signedStackOffsetText(result.offsetUs / 1000.0)}"
                        Text("$offsetLabel: $timing${if (result != null && !alignment.applied) " ms" else ""}", Modifier.testTag("STACK_ALIGNMENT_TIMING_${slot.file.path}"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (result != null && !alignment.applied) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface)
                        if (result != null && (slot.alignmentScale != result.timeScale || alignment.applied && result.timeScale != 1.0)) {
                            val proposedRate = stackReviewRate(result.timeScale)
                            val speed = if (alignment.applied) proposedRate
                                else "${stackReviewRate(slot.alignmentScale)} → $proposedRate"
                            Text("${uiText(language, "Speed fit", "速度配合")}: $speed",
                                Modifier.testTag("STACK_ALIGNMENT_SPEED_${slot.file.path}"),
                                style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(
                            onClick = { onManualOffset(slot.file.path) },
                            modifier = Modifier.align(Alignment.End).heightIn(min = GaControl.touchTarget)
                                .testTag("STACK_ALIGNMENT_MANUAL_${slot.file.path}"),
                        ) { Text(uiText(language, "Manual offset", "手動偏移")) }
                    }
                }
            }
            GaDivider()
            Text(
                when {
                    alignment.applied -> uiText(language, "Timing was applied, not verified. Listen and adjust if needed.", "已套用時間調整，但尚未驗證。請聆聽並按需要調整。")
                    selected.isNotEmpty() -> uiText(language, "Applying timing briefly pauses the Stack. Listen to check the result.", "套用時間調整時，疊播會短暫暫停。請聆聽並檢查結果。")
                    else -> uiText(language, "Uncertain matches kept unchanged", "未能確認的匹配保持不變")
                },
                Modifier.testTag("STACK_ALIGNMENT_CAUTION"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = GaControl.touchTarget)) {
                    Text(uiText(language, "Close", "關閉"))
                }
                if (selected.isNotEmpty()) {
                    Button(onClick = { onApply(optedIn) }, modifier = Modifier.heightIn(min = GaControl.touchTarget).testTag("STACK_ALIGNMENT_APPLY")) {
                        Text(uiText(language, "Apply timing ({count})", "套用時間調整（{count}）")
                            .replace("{count}", selected.size.toString()))
                    }
                }
            }
        }
    }
}
