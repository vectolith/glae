package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

/** Asset row with a symbol tile, name, quantity, fiat value and 24-hour change. */
@Composable
fun VLAssetRow(
    modifier: Modifier = Modifier,
    symbol: String = "GL",
    name: String = "GLÆ Token",
    quantity: String = "12.50",
    value: String = "$1,240.00",
    change: String = "+3.1%",
    up: Boolean = true,
    flat: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val changeColor = if (flat) theme.inkMuted else if (up) theme.inkBody else theme.danger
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
            .semantics(mergeDescendants = true) { contentDescription = "$name, $quantity $symbol, $value, $change" },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(40.dp).clip(CircleShape).background(theme.surfaceRaised),
        ) { Text(symbol, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Bold) }
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text("$quantity $symbol", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(value, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (!flat) {
                    VLIconView(
                        if (up) VLIcons.trendingUp else VLIcons.arrowDownRight,
                        tint = changeColor,
                        size = VLIcon.small.dp,
                    )
                }
                Text(change, color = changeColor, fontSize = VLTypography.caption.sp)
            }
        }
    }
}
