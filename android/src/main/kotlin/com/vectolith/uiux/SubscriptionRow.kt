package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

enum class VLSubscriptionStatus { Active, Trial, Cancelled }

/** Subscription row with service name, status pill, renewal detail, price and a manage action. */
@Composable
fun VLSubscriptionRow(
    modifier: Modifier = Modifier,
    name: String = "GLÆ Plus",
    detail: String = "Renews Jan 12",
    price: String = "$4.99 / month",
    status: VLSubscriptionStatus = VLSubscriptionStatus.Active,
    enabled: Boolean = true,
    onManage: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val label = when (status) {
        VLSubscriptionStatus.Active -> "Active"
        VLSubscriptionStatus.Trial -> "Trial"
        VLSubscriptionStatus.Cancelled -> "Cancelled"
    }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(theme.surfaceRaised)
                            .border(1.dp, if (status == VLSubscriptionStatus.Cancelled) theme.danger.copy(alpha = 0.5f) else theme.line, RoundedCornerShape(50))
                            .padding(horizontal = VLSpace.s2.dp, vertical = 2.dp),
                    ) {
                        Text(
                            label,
                            color = if (status == VLSubscriptionStatus.Cancelled) theme.danger else theme.ink,
                            fontSize = (VLTypography.caption - 1).sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Text(detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                Text(price, color = theme.inkBody, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(50))
                    .clickable(enabled = enabled, role = Role.Button) { onManage?.invoke() }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "Manage $name subscription" },
            ) {
                Text("Manage", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
