package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Commit row with a commit icon, short hash, message, author, time and status. */
@Composable
fun VLCommitRow(
    modifier: Modifier = Modifier,
    hash: String = "b3f9a1c",
    message: String = "Add icon map checks",
    author: String = "VECTOLITH",
    time: String = "2h ago",
    status: String = "passed",
    enabled: Boolean = true,
    onCopy: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var copied by remember { mutableStateOf(false) }
    val statusIcon = when (status) {
        "failed" -> VLIcons.closeCircle
        "running" -> VLIcons.sync
        else -> VLIcons.checkCircle
    }
    val statusTint = when (status) {
        "failed" -> theme.danger
        "running" -> theme.inkMuted
        else -> theme.ink
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(start = VLSpace.s3.dp, end = VLSpace.s1.dp, top = VLSpace.s1.dp, bottom = VLSpace.s1.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.surfaceRaised),
        ) { VLIconView(VLIcons.gitCommit, tint = theme.inkMuted, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Text(message, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text("$hash · $author · $time", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        VLIconView(statusIcon, tint = statusTint, size = VLIcon.medium.dp)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    copied = true
                    onCopy?.invoke()
                }
                .semantics { contentDescription = if (copied) "Hash copied" else "Copy commit hash $hash" },
        ) {
            VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = theme.inkMuted, size = VLIcon.medium.dp)
        }
    }
}
