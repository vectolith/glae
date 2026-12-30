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

/** Trip summary card with route, dates, status and a details toggle. */
@Composable
fun VLTripCard(
    modifier: Modifier = Modifier,
    origin: String = "JFK",
    destination: String = "LHR",
    dates: String = "Jan 12 – Jan 19",
    status: String = "Confirmed",
    details: List<String> = listOf("Flight GL 204 · 7:30 pm", "Seat 12A · Window", "Hotel check-in Jan 12"),
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var expanded by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$origin → $destination", color = theme.ink, fontSize = (VLTypography.title * 0.8f).sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(theme.accent).padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
                ) {
                    Text(status, color = theme.onAccent, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(dates, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    details.forEach { line ->
                        Text(line, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                    }
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) {
                        expanded = !expanded
                        onToggle?.invoke(expanded)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = if (expanded) "Hide trip details" else "Show trip details" },
            ) {
                Text(if (expanded) "Hide details" else "Show details", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
