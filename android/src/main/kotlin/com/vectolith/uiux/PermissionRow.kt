package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Permission row with an icon tile, permission name, explanation and a grant switch. */
@Composable
fun VLPermissionRow(
    modifier: Modifier = Modifier,
    title: String = "Notifications",
    detail: String = "Alerts, sounds and badges",
    icon: ImageVector = VLIcons.notifications,
    granted: Boolean = true,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(granted) }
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
        ) { VLIconView(icon, tint = theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Box(
            contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
            modifier = Modifier
                .size(width = 52.dp, height = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(if (on) theme.accent else theme.surfaceRaised)
                .border(1.dp, theme.line, RoundedCornerShape(50))
                .clickable(enabled = enabled, role = Role.Switch) {
                    on = !on
                    onToggle?.invoke(on)
                }
                .padding(horizontal = 3.dp)
                .semantics { contentDescription = "$title, " + (if (on) "granted" else "denied") },
        ) {
            Box(Modifier.size(26.dp).clip(CircleShape).background(if (on) theme.onAccent else theme.inkMuted))
        }
    }
}
