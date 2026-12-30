package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Build status card: status badge, branch, commit, duration and a rerun action. */
@Composable
fun VLBuildStatusBadge(
    modifier: Modifier = Modifier,
    status: String = "Passed",
    branch: String = "main",
    commit: String = "dfe1f52",
    duration: String = "1m 42s",
    enabled: Boolean = true,
    onRerun: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(status) }
    val lower = current.lowercase()
    val icon: ImageVector = when (lower) {
        "failed" -> VLIcons.error
        "running" -> VLIcons.sync
        else -> VLIcons.checkCircle
    }
    val tint = when (lower) {
        "failed" -> theme.danger
        "running" -> theme.inkMuted
        else -> theme.ink
    }
    val running = lower == "running"
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp),
    ) {
        VLIconView(icon, tint = tint, size = VLIcon.medium.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(current, color = tint, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text("$branch · $commit · $duration", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace, maxLines = 1)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(if (running) theme.surfaceRaised else theme.accent)
                .clickable(enabled = enabled && !running, role = Role.Button) {
                    current = "Running"
                    onRerun?.invoke()
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = if (running) "Build running" else "Rerun build" },
        ) {
            Text(if (running) "Running" else "Rerun", color = if (running) theme.inkMuted else theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
