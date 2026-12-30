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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Device row with a device icon, name, status, online dot and a trusted toggle. */
@Composable
fun VLDeviceRow(
    modifier: Modifier = Modifier,
    name: String = "MacBook Pro",
    detail: String = "GLÆ OS · 14-inch",
    online: Boolean = true,
    trusted: Boolean = true,
    enabled: Boolean = true,
    onToggleTrust: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(trusted) }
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
        ) { VLIconView(VLIcons.devices, tint = theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(if (online) theme.accent else theme.inkFaint))
                Text("$detail · " + (if (online) "Online" else "Offline"), color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(if (on) theme.accent else theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    on = !on
                    onToggleTrust?.invoke(on)
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics {
                    contentDescription = if (on) "Stop trusting $name" else "Trust $name"
                    this.selected = on
                },
        ) {
            VLIconView(if (on) VLIcons.verified else VLIcons.shield, tint = if (on) theme.onAccent else theme.inkMuted, size = VLIcon.small.dp)
            Text(if (on) "Trusted" else "Trust", color = if (on) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
