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

/** Comment item with an avatar tile, author, time, body and like and reply actions. */
@Composable
fun VLCommentItem(
    modifier: Modifier = Modifier,
    author: String = "Ada",
    time: String = "2h",
    text: String = "This component is exactly what I needed.",
    likes: Int = 3,
    liked: Boolean = false,
    enabled: Boolean = true,
    onLike: ((Boolean) -> Unit)? = null,
    onReply: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(liked) }
    var count by remember { mutableStateOf(likes) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.surfaceRaised),
        ) { Text(author.take(1), color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Bold) }
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier.weight(1f),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(author, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text(time, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Text(text, color = theme.inkBody, fontSize = VLTypography.body.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            on = !on
                            count += if (on) 1 else -1
                            onLike?.invoke(on)
                        }
                        .semantics {
                            contentDescription = if (on) "Unlike comment, $count likes" else "Like comment, $count likes"
                            this.selected = on
                        },
                ) {
                    VLIconView(if (on) VLIcons.favorite else VLIcons.favoriteBorder, tint = if (on) theme.ink else theme.inkMuted, size = VLIcon.medium.dp)
                    Text("$count", color = if (on) theme.ink else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) { onReply?.invoke() }
                        .semantics { contentDescription = "Reply to $author" },
                ) {
                    VLIconView(VLIcons.reply, tint = theme.inkMuted, size = VLIcon.medium.dp)
                    Text("Reply", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
