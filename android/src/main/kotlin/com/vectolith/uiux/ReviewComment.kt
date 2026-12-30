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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Review comment: author, file and line reference, comment body and a resolve toggle. */
@Composable
fun VLReviewComment(
    modifier: Modifier = Modifier,
    author: String = "maya",
    location: String = "Sources/App.swift:42",
    body: String = "Clamp the typed value before updating the binding.",
    resolved: Boolean = false,
    enabled: Boolean = true,
    onResolve: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isResolved by remember { mutableStateOf(resolved) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) (if (isResolved) 0.7f else 1f) else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s3.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.chat, tint = theme.inkMuted, size = VLIcon.small.dp)
            Text(author, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            Text(location, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace, maxLines = 1, modifier = Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isResolved) theme.accent else theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) {
                        isResolved = !isResolved
                        onResolve?.invoke(isResolved)
                    }
                    .padding(horizontal = VLSpace.s2.dp)
                    .semantics {
                        contentDescription = if (isResolved) "Reopen comment" else "Resolve comment"
                        this.selected = isResolved
                    },
            ) {
                Text(if (isResolved) "Resolved" else "Resolve", color = if (isResolved) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(body, color = if (isResolved) theme.inkMuted else theme.inkBody, fontSize = VLTypography.body.sp)
    }
}
