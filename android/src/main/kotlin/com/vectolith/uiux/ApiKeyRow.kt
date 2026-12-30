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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** API key row with label, masked prefix, created and last-used notes and a revoke action. */
@Composable
fun VLApiKeyRow(
    modifier: Modifier = Modifier,
    label: String = "Live key",
    prefix: String = "gl_live_9f2c…a41",
    detail: String = "Created 12 Dec · Last used 2 days ago",
    enabled: Boolean = true,
    onRevoke: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var revoked by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised),
        ) { VLIconView(if (revoked) VLIcons.lock else VLIcons.key, tint = if (revoked) theme.inkMuted else theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(label, color = if (revoked) theme.inkMuted else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(if (revoked) theme.surfaceRaised else theme.accent)
                        .padding(horizontal = VLSpace.s2.dp, vertical = 2.dp),
                ) {
                    Text(if (revoked) "Revoked" else "Active", color = if (revoked) theme.danger else theme.onAccent, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(prefix, color = theme.inkBody, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
            Text(if (revoked) "This key can no longer be used" else detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.surfaceRaised)
                .clickable(enabled = enabled && !revoked, role = Role.Button) {
                    revoked = true
                    onRevoke?.invoke()
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = if (revoked) "$label revoked" else "Revoke $label" },
        ) {
            Text(if (revoked) "Revoked" else "Revoke", color = if (revoked) theme.inkMuted else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
