package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Conversation row: avatar with presence, name, last message, time, pin and unread count. */
@Composable
fun VLChatListItem(
    name: String,
    message: String,
    modifier: Modifier = Modifier,
    time: String = "",
    unread: Int = 0,
    online: Boolean = false,
    muted: Boolean = false,
    pinned: Boolean = false,
    selected: Boolean = false,
    onTap: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val initial = name.trim().take(1).uppercase()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(if (selected) theme.ink.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(enabled = enabled && onTap != null, role = Role.Button) { onTap?.invoke() }
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics {
                contentDescription = "$name${if (pinned) ", pinned" else ""}, $message${if (unread > 0) ", $unread unread" else ""}, ${if (online) "online" else "offline"}"
            },
    ) {
        Box(Modifier.size(48.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, CircleShape),
            ) {
                Text(initial, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (online) theme.accent else theme.inkFaint)
                    .border(2.dp, theme.canvas, CircleShape),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                Text(
                    name,
                    color = if (muted) theme.inkMuted else theme.ink,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (pinned) Text("\u25CF", color = theme.inkMuted, fontSize = 8.sp)
                Spacer(Modifier.weight(1f))
                if (time.isNotEmpty()) {
                    Text(time, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(
                    message,
                    color = if (muted) theme.inkFaint else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (unread > 0) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 20.dp)
                            .clip(CircleShape)
                            .background(theme.accent)
                            .padding(horizontal = 6.dp),
                    ) {
                        Text(
                            if (unread > 99) "99+" else "$unread",
                            color = theme.onAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
