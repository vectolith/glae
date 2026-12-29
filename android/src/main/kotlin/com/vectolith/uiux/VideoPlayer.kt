package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun vlClock(value: Float): String {
    val seconds = value.coerceAtLeast(0f).toInt()
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

/**
 * Video player frame: a 16:9 stage with a centred play control, play and pause, a scrubbable
 * progress bar with elapsed and total time, and a mute toggle, all on 44dp targets.
 */
@Composable
fun VLVideoPlayer(
    time: Float,
    onTimeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "",
    duration: Float = 90f,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val total = duration.coerceAtLeast(1f)
    var playing by remember { mutableStateOf(false) }
    var ended by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    fun toggle() {
        if (!enabled) return
        if (ended) { ended = false; onTimeChange(0f); playing = true } else playing = !playing
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.canvas)
            .border(1.dp, theme.line, shape)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Brush.linearGradient(listOf(theme.surfaceRaised, theme.canvas)))
                .clickable(enabled = enabled, role = Role.Button) { toggle() }
                .semantics { contentDescription = if (playing) "Pause video" else "Play video" },
        ) {
            if (!playing) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(theme.accent),
                ) {
                    Icon(
                        if (ended) Icons.Filled.Refresh else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = theme.onAccent,
                        modifier = Modifier.size(VLIcon.large.dp),
                    )
                }
            }
            if (title.isNotEmpty()) {
                Text(
                    title,
                    color = theme.ink,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(VLSpace.s3.dp)
                        .clip(CircleShape)
                        .background(theme.canvas.copy(alpha = VLOpacity.scrim))
                        .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.padding(horizontal = VLSpace.s2.dp, vertical = VLSpace.s2.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) { toggle() }
                    .semantics { contentDescription = if (playing) "Pause" else "Play" },
            ) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = theme.ink,
                    modifier = Modifier.size(VLIcon.medium.dp),
                )
            }
            Text(vlClock(time), color = theme.ink, fontSize = VLTypography.numeric.sp, fontFamily = FontFamily.Monospace)
            VLSlider(
                value = time.coerceIn(0f, total),
                onValueChange = { onTimeChange(it); if (ended) ended = false },
                modifier = Modifier.weight(1f),
                label = "Playback position",
                valueLabel = "${vlClock(time)} of ${vlClock(total)}",
                range = 0f..total,
                enabled = enabled,
            )
            Text(vlClock(total), color = theme.inkMuted, fontSize = VLTypography.numeric.sp, fontFamily = FontFamily.Monospace)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) { muted = !muted }
                    .semantics { contentDescription = if (muted) "Unmute" else "Mute" },
            ) {
                Icon(
                    if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                    contentDescription = null,
                    tint = if (muted) theme.inkMuted else theme.ink,
                    modifier = Modifier.size(VLIcon.medium.dp),
                )
            }
        }
    }
}
