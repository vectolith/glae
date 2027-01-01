package com.vectolith.uiux
import androidx.compose.ui.unit.Dp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Circular progress: a white arc on a hairline track with a centered numeric label. */
@Composable
fun VLProgressRing(value: Float?, size: Dp = 64.dp, lineWidth: Dp = 6.dp, label: String? = null) {
    val theme = LocalVLTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .semantics {
                contentDescription = label ?: "Progress"
                stateDescription = value?.let { "${(it.coerceIn(0f, 1f) * 100).toInt()} percent" } ?: "Loading"
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = lineWidth.toPx()
            val inset = sw / 2
            val arc = Size(this.size.width - sw, this.size.height - sw)
            drawArc(
                color = theme.line,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arc,
                style = Stroke(width = sw, cap = StrokeCap.Round),
            )
            if (value != null) {
                drawArc(
                    color = theme.ink,
                    startAngle = -90f,
                    sweepAngle = 360f * value.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arc,
                    style = Stroke(width = sw, cap = StrokeCap.Round),
                )
            }
        }
        if (label != null) {
            Text(label, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
