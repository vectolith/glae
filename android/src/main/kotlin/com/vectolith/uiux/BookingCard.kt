package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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

/** Booking card with service, date, location, status and reschedule and cancel actions. */
@Composable
fun VLBookingCard(
    modifier: Modifier = Modifier,
    service: String = "Studio session",
    whenText: String = "Fri, 3 Jan · 10:00",
    whereText: String = "Room 204",
    status: String = "Confirmed",
    enabled: Boolean = true,
    onReschedule: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var state by remember { mutableStateOf(status) }
    val cancelled = state == "Cancelled"
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(service, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(if (cancelled) theme.surfaceRaised else theme.accent)
                        .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
                ) {
                    Text(state, color = if (cancelled) theme.danger else theme.onAccent, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                VLIconView(VLIcons.calendar, tint = theme.inkMuted, size = VLIcon.medium.dp)
                Text(whenText, color = theme.inkBody, fontSize = VLTypography.caption.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                VLIconView(VLIcons.mapPin, tint = theme.inkMuted, size = VLIcon.medium.dp)
                Text(whereText, color = theme.inkBody, fontSize = VLTypography.caption.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled && !cancelled, role = Role.Button) {
                            state = "Rescheduled"
                            onReschedule?.invoke()
                        }
                        .semantics { contentDescription = "Reschedule booking" },
                ) {
                    Text("Reschedule", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled && !cancelled, role = Role.Button) {
                            state = "Cancelled"
                            onCancel?.invoke()
                        }
                        .semantics { contentDescription = "Cancel booking" },
                ) {
                    Text("Cancel", color = if (cancelled) theme.inkMuted else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
