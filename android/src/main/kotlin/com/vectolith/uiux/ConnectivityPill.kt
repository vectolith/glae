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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLConnectionState { Online, Weak, Offline }

/** Connectivity status pill with a colored dot and a short label for online, weak or offline. */
@Composable
fun VLConnectivityPill(
    modifier: Modifier = Modifier,
    state: VLConnectionState = VLConnectionState.Online,
    label: String? = null,
) {
    val theme = LocalVLTheme.current
    val tone = when (state) {
        VLConnectionState.Online -> theme.accent
        VLConnectionState.Weak -> theme.inkMuted
        VLConnectionState.Offline -> theme.danger
    }
    val spoken = when (state) {
        VLConnectionState.Online -> "Online"
        VLConnectionState.Weak -> "Weak signal"
        VLConnectionState.Offline -> "Offline"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .heightIn(min = 30.dp)
            .clip(CircleShape)
            .background(theme.surfaceRaised)
            .padding(horizontal = VLSpace.s3.dp)
            .semantics { contentDescription = if (label != null) "$label, ${spoken.lowercase()}" else spoken },
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(tone))
        Text(label ?: spoken, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
