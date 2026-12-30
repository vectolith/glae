package com.vectolith.uiux

import androidx.compose.foundation.background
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

/** Order item row with a thumbnail tile, name, options, quantity and line price. */
@Composable
fun VLOrderItemRow(
    modifier: Modifier = Modifier,
    name: String = "GLÆ Tee",
    options: String = "Black · M",
    quantity: String = "1",
    price: String = "$32.00",
    refunded: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .clickable(enabled = enabled, role = Role.Button) { onTap?.invoke() }
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp)
            .heightIn(min = 56.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$name, $options, quantity $quantity, $price" + if (refunded) ", refunded" else ""
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised),
        ) { VLIconView(VLIcons.image, tint = theme.inkMuted, size = VLIcon.medium.dp) }
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(options, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            if (refunded) {
                Text("Refunded", color = theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(price, color = if (refunded) theme.inkMuted else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text("Qty $quantity", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
    }
}
