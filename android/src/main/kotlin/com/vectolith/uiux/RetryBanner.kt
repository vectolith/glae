package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLRetryTone { Warning, Error, Info }

/** Inline retry banner with tone icon, message, retry action and optional dismiss button. */
@Composable
fun VLRetryBanner(
    message: String,
    modifier: Modifier = Modifier,
    tone: VLRetryTone = VLRetryTone.Warning,
    retrying: Boolean = false,
    onRetry: () -> Unit = {},
    onDismiss: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val glyph = if (tone == VLRetryTone.Info) "i" else "!"
    val iconTone = if (tone == VLRetryTone.Error) theme.danger else theme.inkMuted
    VLGlassSurface(VLGlassStyle.Surface, modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = VLSpace.s4.dp, end = if (onDismiss != null) VLSpace.s1.dp else VLSpace.s3.dp),
        ) {
            Text(glyph, color = iconTone, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                message,
                color = theme.ink,
                fontSize = VLTypography.body.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .clickable(enabled = enabled && !retrying, role = Role.Button, onClick = onRetry)
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = if (retrying) "Retrying" else "Retry" },
            ) {
                Text(
                    if (retrying) "Retrying\u2026" else "Retry",
                    color = theme.onAccent,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (onDismiss != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = enabled, role = Role.Button) { onDismiss() }
                        .semantics { contentDescription = "Dismiss" },
                ) {
                    Text("\u2715", color = theme.inkMuted, fontSize = 12.sp)
                }
            }
        }
    }
}
