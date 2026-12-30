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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Webhook row: endpoint URL, subscribed events and a live toggle that enables or pauses delivery. */
@Composable
fun VLWebhookRow(
    modifier: Modifier = Modifier,
    url: String = "https://api.glae.dev/hooks",
    events: List<String> = listOf("push", "pull_request"),
    active: Boolean = true,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(active) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp),
    ) {
        VLIconView(VLIcons.webhook, tint = if (on) theme.ink else theme.inkMuted, size = VLIcon.medium.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(url, color = if (on) theme.ink else theme.inkMuted, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace, maxLines = 1)
            Text(events.joinToString(" · "), color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (on) theme.accent else theme.surfaceRaised)
                .padding(horizontal = VLSpace.s2.dp, vertical = 4.dp),
        ) {
            Text(if (on) "Active" else "Paused", color = if (on) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(50))
                .clickable(enabled = enabled, role = Role.Switch) {
                    on = !on
                    onToggle?.invoke(on)
                }
                .semantics {
                    contentDescription = if (on) "Pause deliveries" else "Enable deliveries"
                    stateDescription = if (on) "On" else "Off"
                },
        ) {
            Box(
                contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
                modifier = Modifier
                    .width(44.dp)
                    .height(26.dp)
                    .clip(CircleShape)
                    .background(if (on) theme.accent else theme.surfaceRaised)
                    .padding(3.dp),
            ) {
                Box(Modifier.size(20.dp).clip(CircleShape).background(if (on) theme.onAccent else theme.inkMuted))
            }
        }
    }
}
