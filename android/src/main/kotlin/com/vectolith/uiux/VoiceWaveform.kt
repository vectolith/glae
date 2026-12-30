package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Voice waveform of vertical bars with played and unplayed split, seek and play control. */
@Composable
fun VLVoiceWaveform(
    modifier: Modifier = Modifier,
    levels: List<Double> = listOf(0.3, 0.5, 0.8, 0.4, 0.9, 0.6, 0.35, 0.7, 0.85, 0.5, 0.4, 0.75, 0.9, 0.45, 0.6, 0.3),
    progress: Double = 0.4,
    playing: Boolean = false,
    duration: String = "0:24",
    enabled: Boolean = true,
    onTogglePlay: ((Boolean) -> Unit)? = null,
    onSeek: ((Double) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isPlaying by remember { mutableStateOf(playing) }
    var position by remember { mutableStateOf(progress) }
    var width by remember { mutableStateOf(1) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(theme.accent)
                .clickable(enabled = enabled, role = Role.Button) {
                    isPlaying = !isPlaying
                    onTogglePlay?.invoke(isPlaying)
                }
                .semantics { contentDescription = if (isPlaying) "Pause voice note" else "Play voice note" },
        ) {
            VLIconView(if (isPlaying) VLIcons.pause else VLIcons.play, tint = theme.onAccent, size = VLIcon.medium.dp)
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .onSizeChanged { width = maxOf(it.width, 1) }
                .pointerInput(levels) {
                    detectTapGestures { offset ->
                        val f = (offset.x / width).coerceIn(0f, 1f).toDouble()
                        position = f
                        onSeek?.invoke(f)
                    }
                }
                .semantics { contentDescription = "Waveform, ${(position * 100).toInt()} percent played" },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize(),
            ) {
                levels.forEachIndexed { index, level ->
                    val played = index.toDouble() / maxOf(levels.size - 1, 1) <= position
                    Box(
                        Modifier
                            .padding(end = 2.dp)
                            .width(3.dp)
                            .height((8 + level * 28).dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (played) theme.ink else theme.inkFaint),
                    )
                }
            }
        }
        Text(duration, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
    }
}
