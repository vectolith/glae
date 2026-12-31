package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLConnectivity { Hidden, Offline, Reconnecting }

/**
 * Inline banner under the header while the device is offline: status glyph, status line, the time of
 * the last sync and a 44dp retry action.
 */
@Composable
fun VLOfflineBanner(
    state: VLConnectivity = VLConnectivity.Offline,
    modifier: Modifier = Modifier,
    lastSync: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    if (state == VLConnectivity.Hidden) return
    val label = if (state == VLConnectivity.Reconnecting) "Reconnecting" else "You're offline" + (lastSync?.let { ", last synced $it" } ?: "")
    VLGlassSurface(VLGlassStyle.Pill, modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp)
                .semantics(mergeDescendants = true) { contentDescription = label },
        ) {
            Text(
                if (state == VLConnectivity.Reconnecting) "\u21bb" else "\u2298",
                color = if (state == VLConnectivity.Reconnecting) theme.ink else theme.danger,
                fontSize = VLIcon.medium.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    if (state == VLConnectivity.Reconnecting) "Reconnecting\u2026" else "You're offline",
                    color = theme.ink,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (lastSync != null) {
                    Text("Last synced $lastSync", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
            }
            if (state == VLConnectivity.Offline && onRetry != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(role = Role.Button, onClick = onRetry)
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Retry connection" },
                ) {
                    Text("Retry", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
