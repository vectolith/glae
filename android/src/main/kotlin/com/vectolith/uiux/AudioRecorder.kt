package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Audio recorder: a 56dp record control that becomes stop while recording, a level meter driven
 * by the levels you supply, an elapsed clock and pause and resume actions.
 */
@Composable
fun VLAudioRecorder(
    elapsed: Float,
    onElapsedChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    limit: Float = 300f,
    levels: List<Float> = emptyList(),
    enabled: Boolean = true,
    onStart: (() -> Unit)? = null,
    onStop: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var phase by remember { mutableStateOf("idle") }
    val meter = if (levels.isEmpty()) List(24) { 0.3f } else levels.take(24)
    val busy = phase == "recording" || phase == "paused"
    val atLimit = elapsed >= limit
    val status = when (phase) {
        "recording" -> "Recording"
        "paused" -> "Paused"
        "finished" -> "Recording saved"
        else -> "Tap to record"
    }
    fun main() {
        if (!enabled) return
        if (phase == "idle" || phase == "finished") {
            onElapsedChange(0f)
            phase = "recording"
            onStart?.invoke()
        } else {
            phase = "finished"
            onStop?.invoke()
        }
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s4.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.surfaceRaised)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.height(34.dp),
        ) {
            meter.forEach { level ->
                Box(
                    Modifier
                        .width(3.dp)
                        .height((6 + level.coerceIn(0f, 1f) * 26).dp)
                        .clip(CircleShape)
                        .background(if (phase == "recording") theme.accent else theme.line)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                vlClock(elapsed),
                color = if (atLimit) theme.danger else theme.ink,
                fontSize = VLTypography.title.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
            )
            Text(status, color = if (phase == "recording") theme.danger else theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s6.dp)) {
            if (busy) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(theme.ink.copy(alpha = 0.08f))
                        .border(1.dp, theme.line, CircleShape)
                        .clickable(enabled = enabled, role = Role.Button) { phase = if (phase == "recording") "paused" else "recording" }
                        .semantics { contentDescription = if (phase == "recording") "Pause recording" else "Resume recording" },
                ) {
                    Icon(
                        if (phase == "recording") Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = theme.ink,
                        modifier = Modifier.size(VLIcon.medium.dp),
                    )
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (busy) theme.danger else theme.accent)
                    .clickable(enabled = enabled, role = Role.Button) { main() }
                    .semantics { contentDescription = if (busy) "Stop recording" else "Record" },
            ) {
                Icon(
                    if (busy) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = null,
                    tint = if (busy) theme.onDanger else theme.onAccent,
                    modifier = Modifier.size(VLIcon.large.dp),
                )
            }
        }
    }
}
