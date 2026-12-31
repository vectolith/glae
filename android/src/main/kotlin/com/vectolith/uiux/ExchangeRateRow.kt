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

/** Exchange rate row with a currency pair, the rate and a swap control. */
@Composable
fun VLExchangeRateRow(
    modifier: Modifier = Modifier,
    base: String = "USD",
    quote: String = "EUR",
    rate: String = "0.92",
    inverse: String = "1.09",
    updated: String = "Updated 2m ago",
    swapped: Boolean = false,
    enabled: Boolean = true,
    onSwap: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var swappedState by remember { mutableStateOf(swapped) }
    val from = if (swappedState) quote else base
    val to = if (swappedState) base else quote
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("$from / $to", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "1 $from = ${if (swappedState) inverse else rate} $to",
                color = theme.inkBody,
                fontSize = VLTypography.caption.sp,
            )
            Text(updated, color = theme.inkMuted, fontSize = (VLTypography.caption - 1).sp)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    swappedState = !swappedState
                    onSwap?.invoke(swappedState)
                }
                .semantics { contentDescription = "Swap to $to to $from" },
        ) {
            VLIconView(VLIcons.swapHoriz, tint = theme.ink, size = VLIcon.medium.dp)
        }
    }
}
