package com.vectolith.uiux

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Chat composer: glass pill input with a placeholder on the left and a round send button on the right. */
@Composable
fun VLComposer(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String = "Message",
    sending: Boolean = false,
    onSend: () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(VLGlass.fill.first())
            .border(1.dp, VLColor.line, CircleShape)
            .padding(start = VLSpace.s4.dp, end = VLSpace.s1.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Text(
            if (text.isEmpty()) placeholder else text,
            color = if (text.isEmpty()) VLColor.mute else VLColor.white,
            fontSize = VLTypography.body.sp,
            modifier = Modifier.weight(1f),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .background(VLColor.white, CircleShape)
                .border(1.dp, Color.Transparent, CircleShape),
        ) {
            Icon(Icons.Filled.ArrowUpward, contentDescription = "Send", tint = VLColor.black, modifier = Modifier.size(VLIcon.medium.dp))
        }
    }
}

/** Chat bubble: a glass bubble on the leading side for received messages, filled white on the trailing side for sent ones. */
@Composable
fun VLMessageBubble(text: String, sent: Boolean = false) {
    Row(
        horizontalArrangement = if (sent) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text,
            color = if (sent) VLColor.black else VLColor.white,
            fontSize = VLTypography.body.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(VLRadius.card.dp))
                .background(if (sent) VLColor.white else VLGlass.fill.first())
                .border(1.dp, if (sent) Color.Transparent else VLColor.line, RoundedCornerShape(VLRadius.card.dp))
                .padding(horizontal = VLSpace.s4.dp, vertical = VLSpace.s3.dp),
        )
    }
}

/** Three dots that light in sequence while the assistant is replying. */
@Composable
fun VLTypingDots() {
    val transition = rememberInfiniteTransition(label = "typing")
    val pulse = transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(VLMotion.fast * 4, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "typing-pulse",
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(3) {
            Box(Modifier.size(6.dp).background(VLColor.white.copy(alpha = pulse.value), CircleShape))
        }
    }
}

/** Assistant identity: round avatar with an idle float, the name and a short status line. */
@Composable
fun VLMascot(name: String, status: String = "", glyph: ImageVector? = null) {
    val transition = rememberInfiniteTransition(label = "mascot")
    val float = transition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(animation = tween(1400, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "mascot-float",
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(VLColor.surface2, CircleShape)
                .border(1.dp, VLColor.line, CircleShape),
        ) {
            if (glyph != null) Icon(glyph, contentDescription = null, tint = VLColor.white, modifier = Modifier.size(VLIcon.large.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, color = VLColor.white, fontSize = VLTypography.body.sp)
            if (status.isNotEmpty()) Text(status, color = VLColor.mute, fontSize = VLTypography.caption.sp)
        }
    }
}

/** Terminal panel: monospaced log lines on the dark surface inside a hairline rounded box. */
@Composable
fun VLTerminal(lines: List<String>, title: String = "Terminal") {
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(VLColor.black)
            .border(1.dp, VLColor.line, RoundedCornerShape(VLRadius.card.dp))
            .padding(VLSpace.s3.dp),
    ) {
        Text(title.uppercase(), color = VLColor.mute, fontSize = 10.sp)
        lines.forEach { line ->
            Text(line, color = VLColor.white, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
        }
    }
}
