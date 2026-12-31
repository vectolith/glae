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

/** Map preview card with a pin, place name and address, plus directions and details actions. */
@Composable
fun VLMapPreviewCard(
    modifier: Modifier = Modifier,
    place: String = "GLÆ Studio",
    address: String = "24 Market Street, San Francisco",
    distance: String = "1.2 mi away",
    enabled: Boolean = true,
    onDirections: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var expanded by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (expanded) 180.dp else 110.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .semantics { contentDescription = "Map preview for $place" },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VLIconView(VLIcons.mapPin, tint = theme.ink, size = VLIcon.large.dp)
                    Text(distance, color = theme.inkMuted, fontSize = (VLTypography.caption - 1).sp)
                }
            }
            Column {
                Text(place, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text(address, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                if (expanded) Text(distance, color = theme.inkBody, fontSize = VLTypography.caption.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) { onDirections?.invoke() }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Open directions to $place" },
                ) {
                    Text("Directions", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Button) { expanded = !expanded }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = if (expanded) "Hide map details" else "Show map details" },
                ) {
                    Text(if (expanded) "Less" else "Details", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
