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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Price breakdown: collapsible subtotal, shipping, tax and discount rows with the final total. */
@Composable
fun VLPriceBreakdown(
    modifier: Modifier = Modifier,
    labels: List<String> = listOf("Subtotal", "Shipping", "Tax", "Discount"),
    values: List<String> = listOf("$86.00", "$6.00", "$7.20", "-$10.00"),
    totalLabel: String = "Total",
    total: String = "$89.20",
    expanded: Boolean = true,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var open by remember { mutableStateOf(expanded) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    open = !open
                    onToggle?.invoke(open)
                }
                .semantics {
                    contentDescription = "$totalLabel $total"
                    stateDescription = if (open) "Expanded" else "Collapsed"
                },
        ) {
            Text(totalLabel, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(total, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            VLIconView(if (open) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
        }
        if (open) {
            Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                labels.forEachIndexed { index, label ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp)) {
                        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                        Text(values.getOrElse(index) { "" }, color = if (label.lowercase().contains("discount")) theme.ink else theme.inkBody, fontSize = VLTypography.caption.sp)
                    }
                }
            }
        }
    }
}
