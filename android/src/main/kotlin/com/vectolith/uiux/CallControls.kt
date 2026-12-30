package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
private fun CallControlButton(
    icon: ImageVector,
    on: Boolean,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalVLTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (on) theme.accent else theme.surfaceRaised)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = on
            },
    ) {
        VLIconView(icon, tint = if (on) theme.onAccent else theme.ink, size = VLIcon.large.dp)
    }
}

/** In-call control bar with mute, camera, speaker and end-call buttons. */
@Composable
fun VLCallControls(
    modifier: Modifier = Modifier,
    muted: Boolean = false,
    cameraOn: Boolean = true,
    speakerOn: Boolean = false,
    enabled: Boolean = true,
    onEnd: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isMuted by remember { mutableStateOf(muted) }
    var camOn by remember { mutableStateOf(cameraOn) }
    var spkOn by remember { mutableStateOf(speakerOn) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        CallControlButton(if (isMuted) VLIcons.micOff else VLIcons.mic, isMuted, if (isMuted) "Unmute" else "Mute", enabled) { isMuted = !isMuted }
        CallControlButton(VLIcons.videocam, camOn, if (camOn) "Turn camera off" else "Turn camera on", enabled) { camOn = !camOn }
        CallControlButton(if (spkOn) VLIcons.volumeUp else VLIcons.volumeOff, spkOn, if (spkOn) "Speaker off" else "Speaker on", enabled) { spkOn = !spkOn }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(theme.danger)
                .clickable(enabled = enabled, role = Role.Button) { onEnd?.invoke() }
                .semantics { contentDescription = "End call" },
        ) {
            VLIconView(VLIcons.callEnd, tint = theme.onDanger, size = VLIcon.large.dp)
        }
    }
}
