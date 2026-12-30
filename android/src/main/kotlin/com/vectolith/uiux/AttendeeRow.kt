package com.vectolith.uiux

import androidx.compose.foundation.background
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

/** Attendee row with an avatar, name, role, organizer badge and RSVP control. */
@Composable
fun VLAttendeeRow(
    modifier: Modifier = Modifier,
    name: String = "Ada",
    role: String = "Design",
    organizer: Boolean = true,
    response: String = "accepted",
    enabled: Boolean = true,
    onRespond: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val states = listOf("accepted", "pending", "declined")
    var index by remember { mutableStateOf(states.indexOf(response).coerceAtLeast(0)) }
    val current = states[index]
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.surfaceRaised),
        ) { Text(name.take(1), color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Bold) }
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                if (organizer) {
                    Box(
                        Modifier.clip(RoundedCornerShape(50)).background(theme.surfaceRaised)
                            .padding(horizontal = VLSpace.s2.dp, vertical = 2.dp),
                    ) {
                        Text("Organizer", color = theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Text(role, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    index = (index + 1) % states.size
                    onRespond?.invoke(states[index])
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = "$name, $current. Tap to change response" },
        ) {
            val icon = when (current) {
                "accepted" -> VLIcons.checkCircle
                "pending" -> VLIcons.clock
                else -> VLIcons.closeCircle
            }
            val tone = if (current == "declined") theme.danger else theme.ink
            VLIconView(icon, tint = tone, size = VLIcon.medium.dp)
            Text(current.replaceFirstChar { it.uppercase() }, color = tone, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
