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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Reminder row with time, label, repeat text and a toggle to turn it on or off. */
@Composable
fun VLReminderRow(
    modifier: Modifier = Modifier,
    time: String = "9:00 AM",
    label: String = "Daily standup",
    repeatText: String = "Every weekday",
    on: Boolean = true,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var active by remember { mutableStateOf(on) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(time, color = if (active) theme.ink else theme.inkMuted, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(label, color = theme.inkBody, fontSize = VLTypography.caption.sp)
            Text(repeatText, color = theme.inkMuted, fontSize = (VLTypography.caption - 1).sp)
        }
        Box(
            contentAlignment = if (active) Alignment.CenterEnd else Alignment.CenterStart,
            modifier = Modifier
                .size(44.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    active = !active
                    onToggle?.invoke(active)
                }
                .semantics {
                    contentDescription = if (active) "Turn off reminder $label" else "Turn on reminder $label"
                    this.selected = active
                },
        ) {
            Box(
                contentAlignment = if (active) Alignment.CenterEnd else Alignment.CenterStart,
                modifier = Modifier
                    .width(52.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) theme.accent else theme.surfaceRaised)
                    .border(1.dp, if (active) theme.accent else theme.line, RoundedCornerShape(50))
                    .padding(3.dp),
            ) {
                Box(Modifier.size(26.dp).clip(CircleShape).background(if (active) theme.onAccent else theme.inkMuted))
            }
        }
    }
}
