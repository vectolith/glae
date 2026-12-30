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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Paywall sheet with trial offer, feature list, plan switch and start / restore actions. */
@Composable
fun VLPaywallSheet(
    modifier: Modifier = Modifier,
    title: String = "GLÆ Pro",
    features: List<String> = listOf("Every component, every platform", "Theme presets", "Priority updates"),
    monthlyPrice: String = "$4 / month",
    annualPrice: String = "$32 / year",
    startPlan: String = "annual",
    enabled: Boolean = true,
    onStart: ((String) -> Unit)? = null,
    onRestore: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var plan by remember { mutableStateOf(startPlan) }
    var started by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            if (started) {
                Text("Trial started — $plan plan", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Text(title, color = theme.ink, fontSize = (VLTypography.title * 0.9f).sp, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    features.forEach { feature ->
                        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("✓", color = theme.ink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(feature, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    listOf("monthly", "annual").forEach { option ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (plan == option) theme.accent else theme.surfaceRaised)
                                .clickable(enabled = enabled, role = Role.Button) { plan = option }
                                .semantics {
                                    contentDescription = "$option plan"
                                    this.selected = plan == option
                                },
                        ) {
                            Text(
                                if (option == "annual") "Annual" else "Monthly",
                                color = if (plan == option) theme.onAccent else theme.ink,
                                fontSize = VLTypography.caption.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Text(if (plan == "annual") annualPrice else monthlyPrice, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) {
                            onStart?.invoke(plan)
                            started = true
                        }
                        .semantics { contentDescription = "Start free trial" },
                ) {
                    Text("Start free trial", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) { onRestore?.invoke() }
                        .semantics { contentDescription = "Restore purchases" },
                ) {
                    Text("Restore purchases", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
