package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Compact trend line with an optional soft fill, a delta label and a loading skeleton. */
@Composable
fun VLSparkline(
    values: List<Double>,
    modifier: Modifier = Modifier,
    delta: String = "",
    positive: Boolean = true,
    filled: Boolean = true,
    loading: Boolean = false,
    height: Dp = 48.dp,
) {
    val theme = LocalVLTheme.current
    Column(modifier.semantics { contentDescription = "Trend line${if (delta.isEmpty()) "" else ", ${if (positive) "up" else "down"} $delta"}" }) {
        if (loading) {
            Box(Modifier.fillMaxWidth().height(height * 0.5f).clip(RoundedCornerShape(50)).background(theme.line))
        } else {
            Canvas(Modifier.fillMaxWidth().height(height)) {
                if (values.isNotEmpty()) {
                    val minValue = values.minOrNull() ?: 0.0
                    val maxValue = values.maxOrNull() ?: 1.0
                    val span = (maxValue - minValue).coerceAtLeast(0.0001)
                    val usable = (size.height - 4f).coerceAtLeast(1f)
                    fun point(index: Int): Offset {
                        val x = if (values.size > 1) size.width * index / (values.size - 1) else size.width / 2f
                        val y = size.height - ((values[index] - minValue) / span).toFloat() * usable - 2f
                        return Offset(x, y)
                    }
                    if (values.size > 1) {
                        val line = Path()
                        val first = point(0)
                        line.moveTo(first.x, first.y)
                        for (i in 1 until values.size) {
                            val p = point(i)
                            line.lineTo(p.x, p.y)
                        }
                        if (filled) {
                            val area = Path()
                            area.moveTo(first.x, size.height)
                            area.lineTo(first.x, first.y)
                            for (i in 1 until values.size) {
                                val p = point(i)
                                area.lineTo(p.x, p.y)
                            }
                            area.lineTo(point(values.lastIndex).x, size.height)
                            area.close()
                            drawPath(area, color = theme.ink.copy(alpha = 0.08f))
                        }
                        drawPath(
                            line,
                            color = theme.ink,
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    } else {
                        val p = point(0)
                        drawLine(theme.ink, Offset(0f, p.y), Offset(size.width, p.y), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    }
                }
            }
        }
        if (delta.isNotEmpty() && !loading) {
            Spacer(Modifier.height(VLSpace.s1.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                Text(if (positive) "\u2197" else "\u2198", color = if (positive) theme.ink else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                Text(delta, color = if (positive) theme.ink else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
