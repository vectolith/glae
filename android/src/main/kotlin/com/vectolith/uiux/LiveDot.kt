package com.vectolith.uiux

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pulsing live indicator with a label, plus recording and inactive states. */
@Composable
fun VLLiveDot(
    modifier: Modifier = Modifier,
    label: String = "Live",
    active: Boolean = true,
    recording: Boolean = false,
) {
    val theme = LocalVLTheme.current
    val tone = when {
        !active -> theme.inkMuted
        recording -> theme.danger
        else -> theme.accent
    }
    val transition = rememberInfiniteTransition(label = "vl.live")
    val pulse by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.semantics {
            contentDescription = "$label, ${when { !active -> "inactive"; recording -> "recording"; else -> "live" }}"
        },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(16.dp)) {
            if (active) {
                Box(
                    Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            alpha = 0.2f + pulse * 0.5f
                            scaleX = 0.7f + pulse * 0.3f
                            scaleY = 0.7f + pulse * 0.3f
                        }
                        .clip(CircleShape)
                        .background(tone.copy(alpha = 0.28f)),
                )
            }
            Box(Modifier.size(7.dp).clip(CircleShape).background(tone))
        }
        Text(
            label.uppercase(),
            color = if (!active) theme.inkMuted else if (recording) theme.danger else theme.ink,
            fontSize = VLTypography.caption.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
