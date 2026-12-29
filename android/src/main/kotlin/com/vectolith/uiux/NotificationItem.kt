package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Row for one notification: leading avatar, title with an unread dot, body, timestamp and an optional
 * trailing action, on a 44dp minimum height with one combined screen-reader label.
 */
@Composable
fun VLNotificationItem(
    title: String,
    body: String,
    time: String,
    modifier: Modifier = Modifier,
    initial: String = "\u00b7",
    unread: Boolean = false,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    enabled: Boolean = true,
    onOpen: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val label = "$title, $body, $time" + if (unread) ", unread" else ""
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .then(
                if (onOpen != null) {
                    Modifier.clip(RoundedCornerShape(VLRadius.large.dp)).clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onOpen,
                    )
                } else {
                    Modifier
                },
            )
            .padding(VLSpace.s3.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, CircleShape),
        ) {
            Text(initial, color = theme.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(
                    title,
                    color = theme.ink,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (unread) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(theme.accent))
                }
                Text(time, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Text(body, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 2)
            if (actionTitle != null && onAction != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(top = VLSpace.s1.dp)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.ink.copy(alpha = 0.08f))
                        .border(1.dp, theme.line, RoundedCornerShape(50))
                        .clickable(enabled = enabled, role = Role.Button, onClick = onAction)
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = actionTitle },
                ) {
                    Text(actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
