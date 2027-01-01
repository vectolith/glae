package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Chart: the dotted grid is the rectangle (no outline), a white line with a soft fill, range pills below. */
enum class VLChartRange(val label: String) { Day("1D"), Week("1W"), Month("1M") }

@Composable
fun VLChart(
    points: List<Double>,
    range: VLChartRange = VLChartRange.Day,
    emptyText: String = "No data for this range yet",
    onRange: (VLChartRange) -> Unit = {},
) {
    val theme = LocalVLTheme.current
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.semantics {
            contentDescription = if (points.size < 2) emptyText else "Chart, ${points.size} points"
        },
    ) {
        Box(Modifier.fillMaxWidth().height(120.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val step = 12.dp.toPx()
                var y = step / 2
                while (y < size.height) {
                    var x = step / 2
                    while (x < size.width) {
                        drawCircle(theme.ink.copy(alpha = 0.30f), radius = 1.dp.toPx(), center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
                if (points.size < 2) {
                    drawLine(
                        color = theme.ink.copy(alpha = 0.18f),
                        start = Offset(0f, size.height / 2),
                        end = Offset(size.width, size.height / 2),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    return@Canvas
                }
                val minV = points.min()
                val maxV = points.max()
                val span = (maxV - minV).takeIf { it > 0.0 } ?: 1.0
                val line = Path()
                points.forEachIndexed { index, value ->
                    val px = index.toFloat() / (points.size - 1) * size.width
                    val py = size.height - ((value - minV) / span).toFloat() * (size.height - 10f) - 5f
                    if (index == 0) line.moveTo(px, py) else line.lineTo(px, py)
                }
                val area = Path().apply {
                    addPath(line)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(area, theme.ink.copy(alpha = 0.08f))
                drawPath(line, theme.accent, style = Stroke(width = 1.5.dp.toPx()))
            }
            if (points.size < 2) {
                Text(emptyText, color = theme.inkMuted, fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VLChartRange.values().forEach { option ->
                val selected = option == range
                Box(
                    Modifier
                        .background(theme.ink.copy(alpha = 0.06f), CircleShape)
                        .border(1.dp, if (selected) theme.ink.copy(alpha = 0.6f) else theme.ink.copy(alpha = 0.10f), CircleShape)
                        .clickable { onRange(option) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(option.label, color = if (selected) theme.ink else theme.inkMuted, fontSize = 12.sp)
                }
            }
        }
    }
}
