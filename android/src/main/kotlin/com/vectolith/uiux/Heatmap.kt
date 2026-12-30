package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Activity heatmap grid of weeks by days, shaded from empty to full on the theme ink role. */
@Composable
fun VLHeatmap(
    values: List<Int>,
    modifier: Modifier = Modifier,
    weeks: Int = 12,
    label: String = "Activity",
    cell: Dp = 12.dp,
) {
    val theme = LocalVLTheme.current
    val maxValue = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val columns = weeks.coerceAtLeast(1)
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text("Less", color = theme.inkFaint, fontSize = VLTypography.caption.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(horizontal = VLSpace.s1.dp)) {
                repeat(4) { level ->
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(theme.ink.copy(alpha = 0.08f + 0.27f * level)),
                    )
                }
            }
            Text("More", color = theme.inkFaint, fontSize = VLTypography.caption.sp)
        }
        Spacer(Modifier.height(VLSpace.s2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(columns) { week ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(7) { day ->
                        val index = week * 7 + day
                        val value = values.getOrElse(index) { 0 }
                        val level = value.toFloat() / maxValue.toFloat()
                        Box(
                            Modifier
                                .size(cell)
                                .clip(RoundedCornerShape(2.dp))
                                .background(theme.ink.copy(alpha = 0.08f + 0.82f * level))
                                .semantics { contentDescription = "Day ${index + 1}: $value" },
                        )
                    }
                }
            }
        }
    }
}
