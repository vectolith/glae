package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Upload progress card with a file name, progress bar, percentage and pause / cancel controls. */
@Composable
fun VLUploadProgress(
    modifier: Modifier = Modifier,
    fileName: String = "release-notes.pdf",
    size: String = "4.2 MB",
    progress: Double = 0.62,
    enabled: Boolean = true,
    onPause: ((Boolean) -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var value by remember { mutableStateOf(progress.coerceIn(0.0, 1.0)) }
    var paused by remember { mutableStateOf(false) }
    var cancelled by remember { mutableStateOf(false) }
    val complete = value >= 1.0
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            if (cancelled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Upload cancelled", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.heightIn(min = 44.dp).clickable(enabled = enabled, role = Role.Button) {
                            cancelled = false
                            paused = false
                        }.semantics { contentDescription = "Retry upload" },
                    ) {
                        Text("Retry", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(fileName, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
                    Text(if (complete) "Done" else "${(value * 100).roundToInt()}%", color = theme.inkBody, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(theme.line)
                        .semantics { progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), 0f..1f) },
                ) {
                    Box(Modifier.fillMaxWidth(value.toFloat()).height(6.dp).background(theme.accent))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(size, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                    if (!complete) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.heightIn(min = 44.dp)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    paused = !paused
                                    onPause?.invoke(paused)
                                }
                                .padding(horizontal = VLSpace.s2.dp)
                                .semantics { contentDescription = if (paused) "Resume upload" else "Pause upload" },
                        ) {
                            Text(if (paused) "Resume" else "Pause", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.heightIn(min = 44.dp)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    cancelled = true
                                    onCancel?.invoke()
                                }
                                .padding(horizontal = VLSpace.s2.dp)
                                .semantics { contentDescription = "Cancel upload" },
                        ) {
                            Text("Cancel", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
