package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Donut chart with up to five tonal segments, a center value and a compact legend. */
@Composable
fun VLDonutChart(
    segments: List<Double>,
    modifier: Modifier = Modifier,
    centerValue: String = "68%",
    caption: String = "Total",
    labels: List<String> = emptyList(),
    size: Dp = 148.dp,
    thickness: Dp = 16.dp,
) {
    val theme = LocalVLTheme.current
    val total = segments.sum().coerceAtLeast(0.0001)
    val tones = listOf(theme.accent, theme.ink.copy(alpha = 0.55f), theme.ink.copy(alpha = 0.30f), theme.inkFaint)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s6.dp),
        modifier = modifier,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
            Canvas(Modifier.fillMaxSize().semantics { contentDescription = "$caption: $centerValue" }) {
                val strokeWidth = thickness.toPx()
                drawArc(
                    color = theme.line,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                var cursor = -90f
                segments.forEachIndexed { index, value ->
                    val sweep = (value / total * 360.0).toFloat()
                    drawArc(
                        color = tones[index % tones.size],
                        startAngle = cursor,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                    )
                    cursor += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(centerValue, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
                Text(caption, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        if (labels.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                segments.indices.forEach { index ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(tones[index % tones.size]))
                        Text(
                            labels.getOrElse(index) { "Segment ${index + 1}" },
                            color = theme.inkBody,
                            fontSize = VLTypography.caption.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
