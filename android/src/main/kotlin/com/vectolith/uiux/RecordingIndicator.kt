package com.vectolith.uiux

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Recording indicator with a pulsing record dot, elapsed time and a stop control. */
@Composable
fun VLRecordingIndicator(
    modifier: Modifier = Modifier,
    elapsed: String = "00:12",
    recording: Boolean = true,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(recording) }
    val transition = rememberInfiniteTransition(label = "vl.rec")
    val pulse by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(50))
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(18.dp)) {
            if (on) {
                Box(
                    Modifier
                        .size(18.dp)
                        .graphicsLayer {
                            alpha = 0.2f + pulse * 0.5f
                            scaleX = 0.7f + pulse * 0.3f
                            scaleY = 0.7f + pulse * 0.3f
                        }
                        .clip(CircleShape)
                        .background(theme.danger.copy(alpha = 0.28f)),
                )
            }
            Box(Modifier.size(9.dp).clip(CircleShape).background(if (on) theme.danger else theme.inkFaint))
        }
        Text(if (on) "Recording" else "Paused", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        Text(elapsed, color = theme.inkBody, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    on = !on
                    onToggle?.invoke(on)
                }
                .semantics { contentDescription = if (on) "Stop recording" else "Start recording" },
        ) {
            VLIconView(if (on) VLIcons.stop else VLIcons.record, tint = if (on) theme.danger else theme.ink, size = VLIcon.medium.dp)
        }
    }
}
