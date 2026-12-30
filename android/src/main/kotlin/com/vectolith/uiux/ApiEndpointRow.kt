package com.vectolith.uiux

import androidx.compose.foundation.background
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

/** API endpoint row with method pill, route path, status and latency, and a copy action. */
@Composable
fun VLApiEndpointRow(
    modifier: Modifier = Modifier,
    method: String = "GET",
    path: String = "/v1/components",
    status: String = "200",
    latency: String = "42 ms",
    enabled: Boolean = true,
    onCopy: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var copied by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .clickable(enabled = enabled, role = Role.Button) {
                copied = true
                onCopy?.invoke()
            }
            .padding(horizontal = VLSpace.s3.dp)
            .semantics { contentDescription = "$method $path, status $status, $latency" },
    ) {
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(theme.accent)
                .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
        ) {
            Text(method, color = theme.onAccent, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.Bold)
        }
        Text(path, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f), maxLines = 1)
        Text(status, color = if (status.startsWith("2")) theme.syntaxSuccess else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Text(latency, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = theme.inkMuted, size = VLIcon.small.dp)
    }
}
