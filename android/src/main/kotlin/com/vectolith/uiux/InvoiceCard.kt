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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Invoice card: invoice number, customer, amount, due date, status badge and a mark-paid action. */
@Composable
fun VLInvoiceCard(
    modifier: Modifier = Modifier,
    number: String = "INV-2041",
    customer: String = "GLÆ Studio",
    amount: String = "$1,280.00",
    due: String = "Jan 4",
    paid: Boolean = false,
    enabled: Boolean = true,
    onMarkPaid: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isPaid by remember { mutableStateOf(paid) }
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.receipt, tint = theme.ink, size = VLIcon.medium.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(number, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                Text(customer, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isPaid) theme.accent else theme.surfaceRaised)
                    .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
            ) {
                Text(if (isPaid) "Paid" else "Due", color = if (isPaid) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
            Text(amount, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (isPaid) "Settled" else "Due $due", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        if (!isPaid) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .clickable(enabled = enabled, role = Role.Button) {
                        isPaid = true
                        onMarkPaid?.invoke()
                    }
                    .semantics { contentDescription = "Mark invoice $number as paid" },
            ) {
                Text("Mark as paid", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
