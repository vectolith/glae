package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Event card with a date block, title, venue, attendee count and an RSVP action. */
@Composable
fun VLEventCard(
    modifier: Modifier = Modifier,
    day: String = "12",
    month: String = "JAN",
    title: String = "Design Systems Meetup",
    venue: String = "GLÆ Hall · 6:30 PM",
    attendees: Int = 48,
    going: Boolean = false,
    full: Boolean = false,
    enabled: Boolean = true,
    onRsvp: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(going) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp)),
            ) {
                Text(day, color = theme.ink, fontSize = (VLTypography.title * 0.85f).sp, fontWeight = FontWeight.SemiBold)
                Text(month.uppercase(), color = theme.inkMuted, fontSize = (VLTypography.caption - 2).sp, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(venue, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
                Text("${attendees + if (on) 1 else 0} going", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            val shape = RoundedCornerShape(50)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(shape)
                    .background(if (on) theme.surfaceRaised else theme.accent)
                    .border(1.dp, if (on) theme.line else Color.Transparent, shape)
                    .clickable(enabled = enabled && (!full || on), role = Role.Button) {
                        on = !on
                        onRsvp?.invoke(on)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics {
                        contentDescription = if (on) "Going, double tap to cancel" else if (full) "Event is full" else "RSVP to $title"
                        selected = on
                    },
            ) {
                if (on) {
                    VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    if (full && !on) "Full" else if (on) "Going" else "RSVP",
                    color = if (on) theme.ink else theme.onAccent,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
