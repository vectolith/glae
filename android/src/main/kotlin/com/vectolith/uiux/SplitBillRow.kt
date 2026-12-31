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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Split bill: a total and per-person share with a paid toggle per person, settling the bill once
 *  everyone has paid. */
@Composable
fun VLSplitBillRow(
    modifier: Modifier = Modifier,
    title: String = "Dinner at Nok",
    total: String = "$84.00",
    perPerson: String = "$28.00",
    people: List<String> = listOf("Ada", "Tunde", "You"),
    paid: List<Boolean> = listOf(true, false, false),
    enabled: Boolean = true,
    onToggle: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val paidState = remember { mutableStateListOf<Boolean>().apply { addAll(paid) } }
    val settled = paidState.isNotEmpty() && paidState.all { it }
    val paidCount = paidState.count { it }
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
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$total total \u00B7 $perPerson each", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Text(if (settled) "Settled" else "$paidCount of ${people.size} paid", color = if (settled) theme.accent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        people.forEachIndexed { index, person ->
            val isPaid = index < paidState.size && paidState[index]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clickable(enabled = enabled, role = Role.Button) {
                        if (index < paidState.size) paidState[index] = !paidState[index]
                        onToggle?.invoke(index)
                    }
                    .padding(horizontal = VLSpace.s2.dp)
                    .semantics { contentDescription = "$person, ${if (isPaid) "paid" else "owes $perPerson"}" },
            ) {
                VLIconView(if (isPaid) VLIcons.checkCircle else VLIcons.radioOutline, tint = if (isPaid) theme.accent else theme.inkMuted, size = VLIcon.medium.dp)
                Text(person, color = if (isPaid) theme.inkBody else theme.ink, fontSize = VLTypography.body.sp, maxLines = 1, modifier = Modifier.weight(1f))
                Text(if (isPaid) "Paid" else perPerson, color = if (isPaid) theme.inkMuted else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = if (isPaid) FontWeight.Medium else FontWeight.SemiBold)
            }
        }
    }
}
