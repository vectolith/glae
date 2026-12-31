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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Stacked composition bar: one proportional bar split by share, a legend with percentages and a
 *  selected segment shown in the accent. */
@Composable
fun VLCompositionBar(
    modifier: Modifier = Modifier,
    title: String = "Traffic sources",
    labels: List<String> = listOf("Direct", "Search", "Social", "Email"),
    values: List<Int> = listOf(52, 31, 12, 5),
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf<Int?>(null) }
    val total = values.sum().coerceAtLeast(1).toDouble()
    fun tone(index: Int): Color = when (index % 5) {
        0 -> theme.accent
        1 -> theme.ink.copy(alpha = 0.65f)
        2 -> theme.inkMuted
        3 -> theme.inkFaint
        else -> theme.lineStrong
    }
    fun percent(index: Int): Int = ((values[index].toDouble() / total) * 100).roundToInt()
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
            Box(Modifier.fillMaxWidth().heightIn(min = 80.dp), contentAlignment = Alignment.Center) {
                Text("No data", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxWidth().height(14.dp),
            ) {
                values.forEachIndexed { index, value ->
                    val isOn = selected == index
                    val fraction = (value.toDouble() / total).coerceAtLeast(0.01).toFloat()
                    Box(
                        Modifier
                            .weight(fraction)
                            .fillMaxHeight()
                            .alpha(if (selected == null || isOn) 1f else 0.4f)
                            .clip(RoundedCornerShape(50))
                            .background(tone(index)),
                    )
                }
            }
            values.forEachIndexed { index, value ->
                val isOn = selected == index
                val name = labels.getOrElse(index) { "Segment ${index + 1}" }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            selected = if (isOn) null else index
                            onSelect?.invoke(index)
                        }
                        .semantics { contentDescription = "$name, $value, ${percent(index)} percent" },
                ) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(tone(index)))
                    Text(
                        name,
                        color = if (isOn) theme.ink else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = if (isOn) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "$value \u00B7 ${percent(index)}%",
                        color = if (isOn) theme.ink else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
