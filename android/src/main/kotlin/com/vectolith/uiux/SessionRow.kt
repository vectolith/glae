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

/** Active session row with a device icon, browser and device, location and sign-out action. */
@Composable
fun VLSessionRow(
    modifier: Modifier = Modifier,
    device: String = "Chrome on iPhone",
    detail: String = "Jacksonville · Active now",
    current: Boolean = true,
    enabled: Boolean = true,
    onSignOut: (() -> Void)? = null,
) {
    val theme = LocalVLTheme.current
    var out by remember { mutableStateOf(false) }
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
        ) { VLIconView(VLIcons.smartphone, tint = if (out) theme.inkMuted else theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(device, color = if (out) theme.inkMuted else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                if (current && !out) {
                    Box(
                        Modifier.clip(RoundedCornerShape(50)).background(theme.accent)
                            .padding(horizontal = VLSpace.s2.dp, vertical = 2.dp),
                    ) {
                        Text("This device", color = theme.onAccent, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Text(if (out) "Signed out" else detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        if (!current) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled && !out, role = Role.Button) {
                        out = true
                        onSignOut?.invoke()
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = if (out) "$device signed out" else "Sign out $device" },
            ) {
                Text(if (out) "Signed out" else "Sign out", color = if (out) theme.inkMuted else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
