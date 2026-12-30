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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Heart-rate chart: a compact bar chart of beats per minute with average, resting and peak
 *  values and a range selector. */
@Composable
fun VLHeartRateChart(
    modifier: Modifier = Modifier,
    ranges: List<String> = listOf("Day", "Week", "Month"),
    readings: List<List<Double>> = listOf(
        listOf(62.0, 74.0, 68.0, 88.0, 122.0, 96.0, 71.0, 66.0),
        listOf(65.0, 72.0, 70.0, 78.0, 90.0, 84.0, 73.0, 68.0),
        listOf(64.0, 69.0, 71.0, 75.0, 80.0, 79.0, 72.0, 67.0),
    ),
    averages: List<String> = listOf("68 bpm", "71 bpm", "70 bpm"),
    peaks: List<String> = listOf("128 bpm", "142 bpm", "139 bpm"),
    enabled: Boolean = true,
    onRangeChange: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val safeRanges = if (ranges.isEmpty()) listOf("Day") else ranges
    val safeReadings = if (readings.isEmpty()) listOf(listOf(62.0, 74.0, 68.0, 88.0, 122.0, 96.0, 71.0, 66.0)) else readings
    var rangeIndex by remember { mutableStateOf(0) }
    val active = rangeIndex.coerceIn(0, safeReadings.size - 1)
    val values = safeReadings[active]
    val maxValue = (values.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.monitorHeart, tint = theme.ink, size = VLIcon.medium.dp)
            Text("Heart rate", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                safeRanges.forEachIndexed { index, label ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (index == active) theme.accent else Color.Transparent)
                            .clickable(enabled = enabled, role = Role.Button) {
                                rangeIndex = index.coerceAtMost(safeReadings.size - 1)
                                onRangeChange?.invoke(label)
                            }
                            .padding(horizontal = VLSpace.s2.dp)
                            .semantics {
                                contentDescription = "$label range"
                                this.selected = index == active
                            },
                    ) {
                        Text(label, color = if (index == active) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().height(96.dp),
        ) {
            values.forEach { reading ->
                val fraction = (reading / maxValue).toFloat().coerceIn(0f, 1f)
                Box(
                    Modifier
                        .weight(1f)
                        .height((96f * fraction).coerceAtLeast(6f).dp)
                        .clip(CircleShape)
                        .background(if (reading >= 100.0) theme.ink else theme.lineStrong),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Text("Avg ${averages.getOrElse(active) { "—" }}", color = theme.inkBody, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
            Text("Peak ${peaks.getOrElse(active) { "—" }}", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
    }
}
