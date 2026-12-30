package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Circular goal progress with a center percentage, a label and a completed state. */
@Composable
fun VLGoalRing(
    value: Double,
    modifier: Modifier = Modifier,
    label: String = "Goal",
    caption: String = "",
    size: Dp = 132.dp,
    lineWidth: Dp = 12.dp,
) {
    val theme = LocalVLTheme.current
    val clamped = value.coerceIn(0.0, 1.0)
    val percent = (clamped * 100).roundToInt()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "$label $percent percent complete${if (caption.isEmpty()) "" else ", $caption"}" },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = lineWidth.toPx(), cap = StrokeCap.Round)
            drawArc(theme.line, 0f, 360f, false, style = stroke)
            if (clamped > 0.0) {
                drawArc(theme.accent, -90f, 360f * clamped.toFloat(), false, style = stroke)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (clamped >= 1.0) {
                Text("\u2713", color = theme.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            } else {
                Text("$percent%", color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
            if (caption.isNotEmpty()) {
                Text(caption, color = theme.inkFaint, fontSize = VLTypography.caption.sp)
            }
        }
    }
}
