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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Cart line item with a thumbnail, name, variant, quantity stepper, price and remove action. */
@Composable
fun VLCartLine(
    modifier: Modifier = Modifier,
    name: String = "Everyday Tote",
    variant: String = "Black · One size",
    price: String = "$48.00",
    quantity: Int = 1,
    unavailable: Boolean = false,
    enabled: Boolean = true,
    onQuantityChange: ((Int) -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var qty by remember { mutableStateOf(maxOf(1, quantity)) }
    fun setQty(next: Int) {
        val clamped = next.coerceIn(1, 99)
        qty = clamped
        onQuantityChange?.invoke(clamped)
    }
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(VLSpace.s3.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(VLRadius.medium.dp))
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp)),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(
                if (unavailable) "Unavailable" else variant,
                color = if (unavailable) theme.danger else theme.inkMuted,
                fontSize = VLTypography.caption.sp,
                maxLines = 1,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled && !unavailable && qty > 1, role = Role.Button) { setQty(qty - 1) }
                        .semantics { contentDescription = "Decrease quantity" },
                ) {
                    Text("−", color = theme.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("$qty", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.widthIn(min = 28.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled && !unavailable, role = Role.Button) { setQty(qty + 1) }
                        .semantics { contentDescription = "Increase quantity" },
                ) {
                    Text("+", color = theme.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            Text(price, color = if (unavailable) theme.inkMuted else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(enabled = enabled, role = Role.Button) { onRemove?.invoke() }
                    .padding(horizontal = VLSpace.s2.dp)
                    .semantics { contentDescription = "Remove $name" },
            ) {
                Text("Remove", color = theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
