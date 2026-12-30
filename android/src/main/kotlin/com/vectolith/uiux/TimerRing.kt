package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Circular timer with a progress arc, tabular time readout, optional label and play/pause control. */
@Composable
fun VLTimerRing(
    progress: Double,
    modifier: Modifier = Modifier,
    time: String = "00:00",
    label: String = "",
    running: Boolean = false,
    countdown: Boolean = true,
    onToggle: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val clamped = progress.coerceIn(0.0, 1.0)
    val arc = if (countdown) 1.0 - clamped else clamped
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(148.dp)
                .semantics { contentDescription = "${if (label.isEmpty()) "Timer" else label}, $time${if (countdown) " remaining" else " elapsed"}" },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                drawArc(theme.line, 0f, 360f, false, style = stroke)
                if (arc > 0.0) {
                    drawArc(theme.accent, -90f, 360f * arc.toFloat(), false, style = stroke)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(time, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
                if (label.isNotEmpty()) {
                    Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        if (onToggle != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) { onToggle() }
                    .semantics { contentDescription = if (running) "Pause timer" else "Start timer" },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(theme.accent),
                ) {
                    Icon(
                        if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = theme.onAccent,
                        modifier = Modifier.size(VLIcon.medium.dp),
                    )
                }
            }
        }
    }
}
