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

/** Two-factor authentication row with method, status pill and a manage button. */
@Composable
fun VLTwoFactorRow(
    modifier: Modifier = Modifier,
    method: String = "Authenticator app",
    detail: String = "6-digit codes every 30s",
    enabled: Boolean = true,
    enabledInitially: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(enabledInitially) }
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
        ) { VLIconView(if (on) VLIcons.shield else VLIcons.lockOpen, tint = theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(method, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(if (on) theme.accent else theme.surfaceRaised)
                        .padding(horizontal = VLSpace.s2.dp, vertical = 2.dp),
                ) {
                    Text(if (on) "On" else "Off", color = if (on) theme.onAccent else theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    on = !on
                    onToggle?.invoke(on)
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = if (on) "Manage $method" else "Enable $method" },
        ) {
            Text(if (on) "Manage" else "Enable", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
