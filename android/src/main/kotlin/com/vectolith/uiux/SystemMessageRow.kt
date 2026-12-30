package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

/** System message row: centered notice with an icon and an optional action for thread events. */
@Composable
fun VLSystemMessageRow(
    modifier: Modifier = Modifier,
    text: String = "You joined the group",
    icon: ImageVector = VLIcons.info,
    actionTitle: String = "View",
    enabled: Boolean = true,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp),
    ) {
        VLIconView(icon, tint = theme.inkMuted, size = VLIcon.small.dp)
        Text(text, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
        if (actionTitle.isNotEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) { onAction?.invoke() }
                    .padding(horizontal = VLSpace.s2.dp)
                    .semantics { contentDescription = "$actionTitle: $text" },
            ) {
                Text(actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
