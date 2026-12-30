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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Saved payment method row with brand mark, masked number, expiry and a selected or expired state. */
@Composable
fun VLPaymentMethodRow(
    modifier: Modifier = Modifier,
    brand: String = "Visa",
    last4: String = "4242",
    expiry: String = "08/29",
    selected: Boolean = false,
    expired: Boolean = false,
    enabled: Boolean = true,
    onSelect: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(selected) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(if (on) theme.surfaceRaised else Color.Transparent)
            .border(1.dp, if (on) theme.lineStrong else theme.line, shape)
            .clickable(enabled = enabled && !expired, role = Role.RadioButton) {
                on = true
                onSelect?.invoke()
            }
            .padding(horizontal = VLSpace.s3.dp)
            .alpha(if (enabled && !expired) 1f else VLOpacity.disabled)
            .semantics {
                contentDescription = "$brand ending $last4, " + if (expired) "expired" else "expires $expiry"
                this.selected = on
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(52.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(VLRadius.small.dp))
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, RoundedCornerShape(VLRadius.small.dp)),
        ) {
            Text(brand.uppercase(), color = theme.ink, fontSize = (VLTypography.caption - 2).sp, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
            Text("•••• $last4", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(
                if (expired) "Expired $expiry" else "Expires $expiry",
                color = if (expired) theme.danger else theme.inkMuted,
                fontSize = VLTypography.caption.sp,
            )
        }
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(22.dp).clip(CircleShape).border(if (on) 2.dp else 1.dp, if (on) theme.accent else theme.lineStrong, CircleShape)) {
            if (on) Box(Modifier.size(10.dp).clip(CircleShape).background(theme.accent))
        }
    }
}
