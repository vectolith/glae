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

/** Meeting link row with a link icon, title, join URL and copy button. */
@Composable
fun VLMeetingLinkRow(
    modifier: Modifier = Modifier,
    title: String = "Design review",
    url: String = "glae.me/design-review",
    enabled: Boolean = true,
    onCopy: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var copied by remember { mutableStateOf(false) }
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
        ) { VLIconView(VLIcons.link, tint = theme.ink, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(url, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(if (copied) theme.accent else theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    copied = true
                    onCopy?.invoke()
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = if (copied) "Link copied" else "Copy meeting link" },
        ) {
            VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = if (copied) theme.onAccent else theme.ink, size = VLIcon.small.dp)
            Text(if (copied) "Copied" else "Copy", color = if (copied) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
