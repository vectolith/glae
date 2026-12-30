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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Error state: warning icon, title, muted message and a glass retry action with loading state. */
@Composable
fun VLErrorState(
    title: String,
    modifier: Modifier = Modifier,
    message: String = "Something went wrong.",
    retryTitle: String = "Try again",
    loading: Boolean = false,
    onRetry: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier.fillMaxWidth().padding(VLSpace.s6.dp).alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, CircleShape),
        ) {
            Text("!", color = theme.danger, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(message, color = theme.inkMuted, fontSize = VLTypography.caption.sp, textAlign = TextAlign.Center)
        if (onRetry != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .clickable(enabled = enabled && !loading, role = Role.Button) { onRetry() }
                    .padding(horizontal = VLSpace.s4.dp)
                    .alpha(if (loading) VLOpacity.disabled else 1f)
                    .semantics { contentDescription = if (loading) "Retrying" else retryTitle },
            ) {
                Text(
                    if (loading) "Retrying\u2026" else retryTitle,
                    color = theme.onAccent,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
