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
import kotlin.math.roundToInt

/** Conversion funnel: proportional bars per stage with counts, their share of the top stage and a
 *  selected stage shown in the accent. */
@Composable
fun VLFunnelChart(
    modifier: Modifier = Modifier,
    title: String = "Checkout funnel",
    stages: List<String> = listOf("Viewed", "Added to cart", "Checkout", "Purchased"),
    values: List<Int> = listOf(12400, 3210, 980, 412),
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf<Int?>(null) }
    val top = (values.firstOrNull() ?: 1).coerceAtLeast(1).toDouble()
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
        Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        if (values.isEmpty()) {
            Box(Modifier.fillMaxWidth().heightIn(min = 120.dp), contentAlignment = Alignment.Center) {
                Text("No funnel data", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        } else {
            values.forEachIndexed { index, count ->
                val fraction = (count.toDouble() / top).coerceIn(0.08, 1.0).toFloat()
                val share = ((count.toDouble() / top) * 100).roundToInt()
                val isOn = selected == index
                val name = stages.getOrElse(index) { "Stage ${index + 1}" }
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = enabled, role = Role.Button) {
                            selected = if (isOn) null else index
                            onSelect?.invoke(index)
                        }
                        .padding(vertical = 4.dp)
                        .semantics { contentDescription = "$name, $count, $share percent of top" },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        Text(
                            name,
                            color = if (isOn) theme.ink else theme.inkMuted,
                            fontSize = VLTypography.caption.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "$count \u00B7 $share%",
                            color = if (isOn) theme.ink else theme.inkMuted,
                            fontSize = VLTypography.caption.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.line),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraction)
                                .height(22.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isOn) theme.accent else theme.ink.copy(alpha = 0.45f)),
                        )
                    }
                }
            }
        }
    }
}
