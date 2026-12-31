package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Reply preview for a message composer: an accent bar, the person replied to, the quoted message
 *  and a dismiss button. */
@Composable
fun VLReplyPreview(
    modifier: Modifier = Modifier,
    author: String = "Maya",
    message: String = "Are we still on for 7?",
    enabled: Boolean = true,
    onDismiss: (() -> Unit)? = null,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var dismissed by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    if (!dismissed) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = modifier
                .alpha(if (enabled) 1f else VLOpacity.disabled)
                .clip(shape)
                .background(theme.surface)
                .border(1.dp, theme.line, shape)
                .padding(start = VLSpace.s3.dp, end = VLSpace.s1.dp, top = VLSpace.s1.dp, bottom = VLSpace.s1.dp)
                .clickable(enabled = enabled, role = Role.Button) { onTap?.invoke() }
                .semantics { contentDescription = "Replying to $author: $message" },
        ) {
            Box(Modifier.width(3.dp).height(36.dp).clip(RoundedCornerShape(50)).background(theme.accent))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Replying to $author", color = theme.accent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(message, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clickable(enabled = enabled, role = Role.Button) {
                        dismissed = true
                        onDismiss?.invoke()
                    }
                    .semantics { contentDescription = "Dismiss reply" },
            ) {
                VLIconView(VLIcons.close, tint = theme.inkMuted, size = VLIcon.small.dp)
            }
        }
    }
}
