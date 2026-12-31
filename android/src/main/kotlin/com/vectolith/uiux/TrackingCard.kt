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

/** Delivery tracking card with a carrier, status steps and an estimated arrival line. */
@Composable
fun VLTrackingCard(
    modifier: Modifier = Modifier,
    carrier: String = "GLÆ Express",
    eta: String = "Arrives tomorrow by 6 pm",
    steps: List<String> = listOf("Label created", "Shipped", "In transit", "Delivered"),
    current: Int = 2,
    enabled: Boolean = true,
    onAdvance: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var step by remember { mutableStateOf(current.coerceIn(0, maxOf(0, steps.size - 1))) }
    val delivered = step >= steps.size - 1
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(carrier, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (delivered) "Delivered" else eta, color = if (delivered) theme.inkBody else theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(if (delivered) theme.accent else theme.surfaceRaised)
                        .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
                ) {
                    Text(if (delivered) "DELIVERED" else "IN TRANSIT", color = if (delivered) theme.onAccent else theme.ink, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                steps.forEachIndexed { i, label ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(if (i <= step) theme.accent else theme.line))
                        Text(
                            label,
                            color = if (i <= step) theme.ink else theme.inkMuted,
                            fontSize = VLTypography.caption.sp,
                            fontWeight = if (i == step) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        if (i < step) VLIconView(VLIcons.check, tint = theme.inkMuted, size = VLIcon.small.dp)
                    }
                }
            }
            if (!delivered) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Button) {
                            step = minOf(step + 1, steps.size - 1)
                            onAdvance?.invoke(step)
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Advance delivery status" },
                ) {
                    Text("Advance status", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
