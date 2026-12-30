package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Voice message bubble with a play control, a progress-filled waveform and its duration. */
@Composable
fun VLVoiceNoteBubble(
    duration: String,
    modifier: Modifier = Modifier,
    progress: Float = 0f,
    outgoing: Boolean = false,
    playing: Boolean = false,
    onPlay: () -> Unit = {},
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val shapes = listOf(6f, 12f, 18f, 10f, 22f, 14f, 8f, 16f, 20f, 11f, 7f, 15f)
    val shape = RoundedCornerShape(50)
    val fg = if (outgoing) theme.onAccent else theme.ink
    val filled = progress.coerceIn(0f, 1f)
    val background = if (outgoing) {
        Modifier.clip(shape).background(theme.accent)
    } else {
        Modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom)))
            .border(1.dp, theme.glassEdge, shape)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .then(background)
            .padding(horizontal = VLSpace.s1.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled, role = Role.Button) { onPlay() }
                .semantics { contentDescription = if (playing) "Pause voice message" else "Play voice message" },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (outgoing) theme.onAccent else theme.accent),
            ) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = if (outgoing) theme.accent else theme.onAccent,
                    modifier = Modifier.size(VLIcon.medium.dp),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            shapes.forEachIndexed { index, height ->
                val on = index.toFloat() / shapes.size <= filled
                Box(
                    Modifier
                        .width(2.dp)
                        .height((height * 1.4f).dp)
                        .clip(RoundedCornerShape(50))
                        .background((if (outgoing) theme.onAccent else theme.ink).copy(alpha = if (on) 1f else 0.35f)),
                )
            }
        }
        Text(
            duration,
            color = fg.copy(alpha = 0.85f),
            fontSize = VLTypography.caption.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(end = VLSpace.s2.dp),
        )
    }
}
