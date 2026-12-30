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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Refund status: amount, refund method and progress steps from requested to refunded, with expandable details. */
@Composable
fun VLRefundStatus(
    modifier: Modifier = Modifier,
    amount: String = "$64.00",
    method: String = "Visa •••• 4242",
    steps: List<String> = listOf("Requested", "Approved", "Refunded"),
    currentStep: Int = 1,
    details: String = "Refund ID rf_2041 · 3–5 business days",
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var expanded by remember { mutableStateOf(false) }
    val activeStep = if (steps.isEmpty()) 0 else currentStep.coerceIn(0, steps.size - 1)
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.receipt, tint = theme.ink, size = VLIcon.medium.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text("Refund $amount", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text(method, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
            }
            val finished = steps.isNotEmpty() && activeStep == steps.size - 1
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (finished) theme.accent else theme.surfaceRaised)
                    .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
            ) {
                Text(steps.getOrElse(activeStep) { "" }, color = if (finished) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, label ->
                val done = index <= activeStep
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(24.dp).clip(CircleShape).background(if (done) theme.accent else theme.surfaceRaised)) {
                        if (done) VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
                    }
                    Text(label, color = if (done) theme.ink else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(enabled = enabled, role = Role.Button) { expanded = !expanded }
                .semantics {
                    contentDescription = if (expanded) "Hide refund details" else "View refund details"
                    stateDescription = if (expanded) "Expanded" else "Collapsed"
                },
        ) {
            Text(if (expanded) "Hide details" else "View details", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            VLIconView(if (expanded) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
        }
        if (expanded) {
            Text(
                details,
                color = theme.inkBody,
                fontSize = VLTypography.caption.sp,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised).padding(VLSpace.s3.dp),
            )
        }
    }
}
