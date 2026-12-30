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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Missed call row with a call icon, caller name, missed time and a callback button. */
@Composable
fun VLMissedCallRow(
    modifier: Modifier = Modifier,
    name: String = "Ada",
    detail: String = "Missed · Today, 09:12",
    missed: Boolean = true,
    enabled: Boolean = true,
    onCall: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var calling by remember { mutableStateOf(false) }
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
            modifier = Modifier.size(40.dp).clip(CircleShape).background(theme.surfaceRaised),
        ) { VLIconView(VLIcons.call, tint = if (missed) theme.danger else theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(
                if (calling) "Calling…" else detail,
                color = if (missed && !calling) theme.danger else theme.inkMuted,
                fontSize = VLTypography.caption.sp,
            )
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (calling) theme.accent else theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    calling = !calling
                    onCall?.invoke()
                }
                .semantics { contentDescription = if (calling) "Cancel call to $name" else "Call $name back" },
        ) {
            VLIconView(VLIcons.call, tint = if (calling) theme.onAccent else theme.ink, size = VLIcon.medium.dp)
        }
    }
}
