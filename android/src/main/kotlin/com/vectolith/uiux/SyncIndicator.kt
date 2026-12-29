package com.vectolith.uiux

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLSyncState { Syncing, Synced, Offline, Error }

/** Compact sync status row with a state glyph and label. */
@Composable
fun VLSyncIndicator(
    state: VLSyncState,
    modifier: Modifier = Modifier,
    detail: String? = null,
) {
    val theme = LocalVLTheme.current
    val label = when (state) {
        VLSyncState.Syncing -> "Syncing\u2026"
        VLSyncState.Synced -> "Synced"
        VLSyncState.Offline -> "Offline"
        VLSyncState.Error -> "Sync failed"
    }
    val transition = rememberInfiniteTransition(label = "sync")
    val angle by transition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween((VLMotion.loop / 6).toInt(), easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )
    val spin = if (state == VLSyncState.Syncing) Modifier.rotate(angle) else Modifier
    Row(
        modifier
            .heightIn(min = 44.dp)
            .padding(horizontal = VLSpace.s3.dp)
            .semantics { contentDescription = label + (detail?.let { ", $it" } ?: "") },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
    ) {
        when (state) {
            VLSyncState.Syncing -> Icon(Icons.Filled.Refresh, null, tint = theme.ink, modifier = spin)
            VLSyncState.Synced -> Icon(Icons.Filled.CheckCircle, null, tint = theme.ink)
            VLSyncState.Offline -> Icon(Icons.Filled.Close, null, tint = theme.inkMuted)
            VLSyncState.Error -> Icon(Icons.Filled.Warning, null, tint = theme.danger)
        }
        Column {
            Text(label, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            detail?.let { Text(it, color = theme.inkMuted, fontSize = VLTypography.caption.sp) }
        }
    }
}
