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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Issue row: number, title, author, labels and comment count, with a tap that toggles open and closed state. */
@Composable
fun VLIssueRow(
    modifier: Modifier = Modifier,
    number: String = "#128",
    title: String = "Number field clamps typed values",
    author: String = "maya",
    labels: List<String> = listOf("bug", "forms"),
    comments: Int = 4,
    closed: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isClosed by remember { mutableStateOf(closed) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .clickable(enabled = enabled, role = Role.Button) {
                isClosed = !isClosed
                onToggle?.invoke(isClosed)
            }
            .padding(VLSpace.s3.dp)
            .semantics { contentDescription = "Issue $number, $title, ${if (isClosed) "closed" else "open"}, $comments comments" },
    ) {
        VLIconView(if (isClosed) VLIcons.checkCircle else VLIcons.bug, tint = if (isClosed) theme.inkMuted else theme.danger, size = VLIcon.medium.dp)
        Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                Text(number, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                Text(title, color = if (isClosed) theme.inkMuted else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                labels.forEach { label ->
                    Box(Modifier.clip(RoundedCornerShape(50)).background(theme.surfaceRaised).padding(horizontal = VLSpace.s2.dp, vertical = 2.dp)) {
                        Text(label, color = theme.inkBody, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.weight(1f))
                VLIconView(VLIcons.chat, tint = theme.inkMuted, size = VLIcon.small.dp)
                Text("$comments", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Text("$author · ${if (isClosed) "Closed" else "Open"}", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
    }
}
