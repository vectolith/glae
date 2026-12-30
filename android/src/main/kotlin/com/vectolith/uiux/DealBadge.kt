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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Promotional deal badge with a discount, optional caption and a limited-time marker. */
@Composable
fun VLDealBadge(
    modifier: Modifier = Modifier,
    label: String = "-20%",
    caption: String = "Today only",
    limited: Boolean = true,
    muted: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val tone = if (muted) theme.inkMuted else theme.onAccent
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(50))
            .background(if (muted) theme.surfaceRaised else theme.accent)
            .clickable(enabled = enabled, role = Role.Button) { onTap?.invoke() }
            .padding(horizontal = VLSpace.s3.dp, vertical = 6.dp)
            .heightIn(min = 32.dp)
            .semantics { contentDescription = label + if (caption.isNotEmpty()) ", $caption" else "" },
    ) {
        if (limited) VLIconView(VLIcons.bolt, tint = tone, size = VLIcon.small.dp)
        Text(label, color = tone, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Bold)
        if (caption.isNotEmpty()) {
            Text(caption, color = tone.copy(alpha = 0.8f), fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
