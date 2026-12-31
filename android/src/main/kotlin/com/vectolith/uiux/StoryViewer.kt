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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Story viewer with segmented progress bars, tap to advance, a pause toggle and a close control. */
@Composable
fun VLStoryViewer(
    modifier: Modifier = Modifier,
    segments: Int = 3,
    captions: List<String> = listOf("Morning light", "Studio desk", "New components"),
    enabled: Boolean = true,
    onClose: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var index by remember { mutableStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    val total = maxOf(1, segments)
    val ended = index >= total
    fun advance() { index = minOf(index + 1, total) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(total) { i ->
                    Box(
                        Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(50)).background(
                            if (i < index) theme.accent else if (i == index) theme.inkMuted else theme.line
                        ),
                    )
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 150.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled && !paused && !ended, role = Role.Button) { advance() }
                    .semantics { contentDescription = if (ended) "Story ended" else "Story ${index + 1} of $total" },
            ) {
                Text(
                    if (ended) "Story ended" else captions.getOrElse(index) { "Story" },
                    color = if (ended) theme.inkMuted else theme.ink,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled && !ended, role = Role.Button) { paused = !paused }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = if (paused) "Resume story" else "Pause story" },
                ) {
                    Text(if (paused) "Play" else "Pause", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(enabled = enabled && !ended, role = Role.Button) { advance() }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Next story" },
                ) {
                    Text("Next", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp).clickable(enabled = enabled, role = Role.Button) {
                        onClose?.invoke()
                        index = total
                    }.semantics { contentDescription = "Close story" },
                ) { VLIconView(VLIcons.close, tint = theme.inkMuted, size = VLIcon.small.dp) }
            }
        }
    }
}
