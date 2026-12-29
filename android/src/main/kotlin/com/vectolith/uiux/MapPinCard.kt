package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Place card: a map tile panel with a pin marker, the place name, address and optional distance, and a directions button. */
@Composable
fun VLMapPinCard(
    title: String,
    address: String,
    modifier: Modifier = Modifier,
    distance: String? = null,
    compact: Boolean = false,
    enabled: Boolean = true,
    onDirections: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val mapShape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s3.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics { contentDescription = "$title, $address" },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 72.dp else 120.dp)
                .clip(mapShape)
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, mapShape),
        ) {
            Canvas(Modifier.matchParentSize()) {
                val step = size.width / 4f
                for (i in 1..3) {
                    drawLine(theme.line, Offset(step * i, 0f), Offset(step * i, size.height), strokeWidth = VLStroke.hairline.toFloat())
                }
                val vstep = size.height / 3f
                for (j in 1..2) {
                    drawLine(theme.line, Offset(0f, vstep * j), Offset(size.width, vstep * j), strokeWidth = VLStroke.hairline.toFloat())
                }
            }
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = theme.ink, modifier = Modifier.size(28.dp))
        }
        if (compact) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(address, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 1)
                    if (!distance.isNullOrEmpty()) {
                        Text(distance, color = theme.inkMuted, fontSize = VLTypography.numeric.sp, fontFamily = FontFamily.Monospace)
                    }
                }
                vlDirectionsButton(title, enabled, onDirections)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(address, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 2)
                if (!distance.isNullOrEmpty()) {
                    Text(distance, color = theme.inkMuted, fontSize = VLTypography.numeric.sp, fontFamily = FontFamily.Monospace)
                }
            }
            vlDirectionsButton(title, enabled, onDirections)
        }
    }
}

@Composable
private fun vlDirectionsButton(title: String, enabled: Boolean, onDirections: (() -> Unit)?) {
    val theme = LocalVLTheme.current
    if (onDirections == null) return
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(theme.accent)
            .clickable(enabled = enabled, role = Role.Button) { onDirections() }
            .heightIn(min = 44.dp)
            .padding(horizontal = VLSpace.s3.dp)
            .semantics { contentDescription = "Directions to $title" },
    ) {
        Text("Directions", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
    }
}
