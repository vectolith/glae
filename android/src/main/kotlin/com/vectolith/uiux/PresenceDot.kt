package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLPresenceStatus { Online, Away, Busy, Offline }

/** Status dot for online, away, busy and offline presence with optional caption. */
@Composable
fun VLPresenceDot(
    modifier: Modifier = Modifier,
    status: VLPresenceStatus = VLPresenceStatus.Online,
    label: String? = null,
    size: Dp = 10.dp,
) {
    val theme = LocalVLTheme.current
    val tone = when (status) {
        VLPresenceStatus.Online -> theme.accent
        VLPresenceStatus.Away -> theme.inkMuted
        VLPresenceStatus.Busy -> theme.danger
        VLPresenceStatus.Offline -> theme.inkFaint
    }
    val spoken = when (status) {
        VLPresenceStatus.Online -> "online"
        VLPresenceStatus.Away -> "away"
        VLPresenceStatus.Busy -> "busy"
        VLPresenceStatus.Offline -> "offline"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.semantics {
            contentDescription = if (label != null) "$label, $spoken" else spoken.replaceFirstChar { it.uppercase() }
        },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size + 4.dp).clip(CircleShape).background(theme.canvas)) {
            Box(Modifier.size(size).clip(CircleShape).background(tone))
        }
        if (label != null) {
            Text(label, color = theme.inkBody, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
        }
    }
}
