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

/** Environment variable row with a monospace key, masked value, reveal toggle and copy. */
@Composable
fun VLEnvVarRow(
    modifier: Modifier = Modifier,
    name: String = "API_URL",
    value: String = "https://api.glae.dev",
    enabled: Boolean = true,
    onCopy: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var revealed by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s1.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
            Text(if (revealed) value else "••••••••••", color = theme.inkBody, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace, maxLines = 1)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clickable(enabled = enabled, role = Role.Button) { revealed = !revealed }
                .semantics { contentDescription = if (revealed) "Hide $name" else "Reveal $name" },
        ) {
            VLIconView(if (revealed) VLIcons.visibilityOff else VLIcons.visibility, tint = theme.inkMuted, size = VLIcon.medium.dp)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    copied = true
                    onCopy?.invoke()
                }
                .semantics { contentDescription = if (copied) "$name copied" else "Copy $name" },
        ) {
            VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = theme.inkMuted, size = VLIcon.medium.dp)
        }
    }
}
