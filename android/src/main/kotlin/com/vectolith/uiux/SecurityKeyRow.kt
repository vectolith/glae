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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Security key row with a key icon, name, last-used note and a remove action. */
@Composable
fun VLSecurityKeyRow(
    modifier: Modifier = Modifier,
    name: String = "GLÆ Key 5",
    detail: String = "Last used · 2 days ago",
    enabled: Boolean = true,
    onRemove: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var removed by remember { mutableStateOf(false) }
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
        ) { VLIconView(VLIcons.key, tint = if (removed) theme.inkMuted else theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                name,
                color = if (removed) theme.inkMuted else theme.ink,
                fontSize = VLTypography.body.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (removed) TextDecoration.LineThrough else null,
            )
            Text(if (removed) "Removed" else detail, color = if (removed) theme.danger else theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.surfaceRaised)
                .clickable(enabled = enabled && !removed, role = Role.Button) {
                    removed = true
                    onRemove?.invoke()
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = if (removed) "$name removed" else "Remove $name" },
        ) {
            Text(if (removed) "Removed" else "Remove", color = if (removed) theme.inkMuted else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
