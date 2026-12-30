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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

/** Budget meter: category chips over a spend meter with spent and limit amounts and a remaining
 *  or over-budget state. */
@Composable
fun VLBudgetMeter(
    modifier: Modifier = Modifier,
    categories: List<String> = listOf("Groceries", "Dining", "Transport"),
    spent: List<Double> = listOf(420.0, 180.0, 60.0),
    limits: List<Double> = listOf(600.0, 300.0, 120.0),
    currency: String = "$",
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf(0) }
    val index = if (categories.isEmpty()) 0 else selected.coerceIn(0, categories.size - 1)
    val spentValue = spent.getOrElse(index) { 0.0 }
    val limitValue = max(limits.getOrElse(index) { 0.0 }, 1.0)
    val fraction = min(max(spentValue / limitValue, 0.0), 1.0).toFloat()
    val over = spentValue > limitValue
    fun money(value: Double): String = "$currency${value.toInt()}"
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
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            categories.forEachIndexed { position, name ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (position == index) theme.accent else theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Tab) {
                            selected = position
                            onSelect?.invoke(name)
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics {
                            contentDescription = name
                            this.selected = position == index
                        },
                ) {
                    Text(name, color = if (position == index) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
            Text(money(spentValue), color = if (over) theme.danger else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(" of ${money(limitValue)}", color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
            Text(if (over) "Over by ${money(spentValue - limitValue)}" else "${money(limitValue - spentValue)} left", color = if (over) theme.danger else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(theme.surfaceRaised)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                if (fraction > 0f) {
                    Box(
                        Modifier
                            .weight(fraction.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (over) theme.danger else theme.accent),
                    )
                }
                if (fraction < 1f) Spacer(Modifier.weight((1f - fraction).coerceAtLeast(0.01f)))
            }
        }
    }
}
