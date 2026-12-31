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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pricing plan card with name, price, billing period, feature list, featured badge and a select button. */
@Composable
fun VLPlanCard(
    modifier: Modifier = Modifier,
    name: String = "Pro",
    price: String = "$9",
    period: String = "/ month",
    features: List<String> = listOf("Unlimited projects", "Priority support", "Custom themes"),
    featured: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    onSelect: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(selected) }
    Box(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(name, color = theme.ink, fontSize = (VLTypography.title * 0.8f).sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    if (featured) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(theme.accent)
                                .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
                        ) {
                            Text("Popular", color = theme.onAccent, fontSize = (VLTypography.caption - 2).sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(price, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
                    Text(period, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    features.forEach { feature ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                            VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                            Text(feature, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                        }
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (on) theme.surfaceRaised else theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) {
                            on = true
                            onSelect?.invoke()
                        }
                        .semantics {
                            contentDescription = if (on) "$name plan selected" else "Choose $name plan"
                            this.selected = on
                        },
                ) {
                    if (on) {
                        VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        if (on) "Selected" else "Choose $name",
                        color = if (on) theme.ink else theme.onAccent,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        if (on) {
            Box(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min)
                    .border(2.dp, theme.accent, RoundedCornerShape(VLRadius.card.dp))
            )
        }
    }
}
