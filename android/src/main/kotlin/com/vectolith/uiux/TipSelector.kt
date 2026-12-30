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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.max

/** Tip selector: bill amount, preset tip percentage chips and the tip and total they produce. */
@Composable
fun VLTipSelector(
    modifier: Modifier = Modifier,
    bill: Double = 48.5,
    percentages: List<Int> = listOf(10, 15, 18, 20),
    currency: String = "$",
    initialPercent: Int = 18,
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val safeBill = max(bill, 0.0)
    var selected by remember { mutableStateOf(percentages.indexOf(initialPercent).coerceAtLeast(0)) }
    val index = if (percentages.isEmpty()) 0 else selected.coerceIn(0, percentages.size - 1)
    val percent = percentages.getOrElse(index) { 0 }
    val tip = safeBill * percent / 100.0
    val total = safeBill + tip
    fun money(value: Double): String = currency + String.format(Locale.US, "%.2f", value)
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
        Text("Bill ${money(safeBill)}", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            percentages.forEachIndexed { position, value ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (position == index) theme.accent else theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Tab) {
                            selected = position
                            onSelect?.invoke(value)
                        }
                        .semantics {
                            contentDescription = "$value percent tip"
                            this.selected = position == index
                        },
                ) {
                    Text("$value%", color = if (position == index) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(VLRadius.medium.dp))
                .background(theme.surfaceRaised)
                .padding(VLSpace.s3.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tip", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                Text(money(tip), color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Total", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                Text(money(total), color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
