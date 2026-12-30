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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Vertical bar chart with a baseline, value labels and an optional highlighted bar. */
@Composable
fun VLBarChart(
    values: List<Double>,
    modifier: Modifier = Modifier,
    labels: List<String> = emptyList(),
    highlight: Int? = null,
    height: Dp = 140.dp,
) {
    val theme = LocalVLTheme.current
    if (values.isEmpty()) {
        Box(modifier.fillMaxWidth().height(height), contentAlignment = Alignment.Center) {
            Text("No data", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        return
    }
    val maxValue = (values.maxOrNull() ?: 1.0).coerceAtLeast(0.0001)
    val usableHeight = (height.value - 8f).coerceAtLeast(4f)
    Column(modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth().height(height),
        ) {
            values.forEachIndexed { index, value ->
                val fraction = (value / maxValue).coerceIn(0.04, 1.0).toFloat()
                val isOn = highlight == index
                Box(
                    Modifier
                        .weight(1f)
                        .height((usableHeight * fraction).dp)
                        .clip(RoundedCornerShape(VLRadius.small.dp))
                        .background(if (isOn) theme.accent else theme.ink.copy(alpha = 0.42f))
                        .semantics {
                            contentDescription = "${labels.getOrElse(index) { "Bar ${index + 1}" }}: ${"%.0f".format(value)}"
                        },
                )
            }
        }
        Spacer(Modifier.height(VLSpace.s2.dp))
        Box(Modifier.fillMaxWidth().height(VLStroke.hairline.dp).background(theme.line))
        if (labels.isNotEmpty()) {
            Spacer(Modifier.height(VLSpace.s2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                values.forEachIndexed { index, _ ->
                    Text(
                        labels.getOrElse(index) { "" },
                        color = if (highlight == index) theme.ink else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
