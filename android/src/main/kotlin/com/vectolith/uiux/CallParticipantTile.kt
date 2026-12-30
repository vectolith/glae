package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Participant tile with an avatar, name, muted badge and active-speaker ring. */
@Composable
fun VLCallParticipantTile(
    modifier: Modifier = Modifier,
    name: String = "Ada",
    muted: Boolean = false,
    speaking: Boolean = false,
    enabled: Boolean = true,
    onToggleMute: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isMuted by remember { mutableStateOf(muted) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .widthIn(min = 72.dp)
            .heightIn(min = 88.dp)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .clickable(enabled = enabled, role = Role.Button) {
                isMuted = !isMuted
                onToggleMute?.invoke(isMuted)
            }
            .padding(VLSpace.s2.dp)
            .semantics {
                contentDescription = "$name, " + (if (isMuted) "muted" else "unmuted") + if (speaking) ", speaking" else ""
            },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(2.dp, if (speaking) theme.accent else theme.surfaceRaised, CircleShape),
            ) {
                Text(name.take(1), color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(theme.surface),
            ) {
                VLIconView(if (isMuted) VLIcons.micOff else VLIcons.mic, tint = if (isMuted) theme.danger else theme.inkMuted, size = VLIcon.small.dp)
            }
        }
        Text(name, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
    }
}
