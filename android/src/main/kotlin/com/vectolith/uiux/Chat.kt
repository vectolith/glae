package com.vectolith.uiux

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Path

/** Chat composer: glass pill input with a placeholder on the left and a round send button on the right. */
@Composable
fun VLComposer(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String = "Message",
    sending: Boolean = false,
    onSend: () -> Unit = {},
) {
    val theme = LocalVLTheme.current
    val canSend = text.isNotBlank() && !sending
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(theme.glassFillTop)
            .border(1.dp, theme.line, CircleShape)
            .padding(start = VLSpace.s4.dp, end = VLSpace.s1.dp, top = 6.dp, bottom = 6.dp),
    ) {
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
            decorationBox = { inner ->
                if (text.isEmpty()) Text(placeholder, color = theme.inkMuted, fontSize = VLTypography.body.sp)
                inner()
            },
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .background(theme.accent.copy(alpha = if (canSend) 1f else VLOpacity.disabled), CircleShape)
                .clickable(enabled = canSend) { onSend() },
        ) {
            Icon(Icons.Filled.ArrowUpward, contentDescription = "Send", tint = theme.onAccent, modifier = Modifier.size(VLIcon.medium.dp))
        }
    }
}

/** Chat bubble: a glass bubble on the leading side for received messages, filled white on the trailing side for sent ones. */
@Composable
fun VLMessageBubble(text: String, sent: Boolean = false) {
    val theme = LocalVLTheme.current
    Row(
        horizontalArrangement = if (sent) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text,
            color = if (sent) theme.onAccent else theme.ink,
            fontSize = VLTypography.body.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(VLRadius.card.dp))
                .background(if (sent) theme.accent else theme.glassFillTop)
                .border(1.dp, if (sent) Color.Transparent else theme.line, RoundedCornerShape(VLRadius.card.dp))
                .padding(horizontal = VLSpace.s4.dp, vertical = VLSpace.s3.dp),
        )
    }
}

/**
 * Rounded glass speech bubble with a small two-dot tail at the lower left and three dots inside
 * pulsing in sequence while the assistant is replying; static when paused or under reduced motion.
 */
@Composable
fun VLTypingDots(paused: Boolean = false) {
    val theme = LocalVLTheme.current
    val context = LocalContext.current
    val reduceMotion = remember {
        try {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        } catch (_: Exception) {
            false
        }
    }
    val still = paused || reduceMotion
    val shape = remember { VLTypingBubbleShape() }
    val transition = rememberInfiniteTransition(label = "typing")
    Box(
        modifier = Modifier
            .size(64.dp, 44.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Typing"
                stateDescription = if (still) "Paused" else "Assistant is typing"
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom)))
                .border(1.dp, theme.glassEdge, shape),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(x = 20.5.dp, y = 14.5.dp),
        ) {
            repeat(3) { index ->
                val pulse = transition.animateFloat(
                    initialValue = 0.35f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(VLMotion.normal * 2, delayMillis = index * 200, easing = VLMotion.easing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "typing-$index",
                )
                val grow = transition.animateFloat(
                    initialValue = 0.85f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(VLMotion.normal * 2, delayMillis = index * 200, easing = VLMotion.easing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "typing-scale-$index",
                )
                val alpha = if (still) (if (index == 0) 1f else 0.35f) else pulse.value
                val scale = if (still) 1f else grow.value
                Box(
                    Modifier
                        .size(7.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(CircleShape)
                        .background(theme.accent.copy(alpha = alpha)),
                )
            }
        }
    }
}

private class VLTypingBubbleShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val sx = size.width / 64f
        val sy = size.height / 44f
        val bubble = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 6.5f * sx,
                    top = 0.5f * sy,
                    right = 63.5f * sx,
                    bottom = 35.5f * sy,
                    cornerRadius = CornerRadius(17.5f * sy, 17.5f * sy),
                ),
            )
        }
        val tail = Path().apply { addOval(Rect(4.5f * sx, 29f * sy, 13.5f * sx, 38f * sy)) }
        val tip = Path().apply { addOval(Rect(1f * sx, 37.5f * sy, 6f * sx, 42.5f * sy)) }
        val merged = Path.combine(PathOperation.Union, Path.combine(PathOperation.Union, bubble, tail), tip)
        return Outline.Generic(merged)
    }
}

/** Assistant identity: round avatar with an idle float, the name and a short status line. */
@Composable
fun VLMascot(name: String, status: String = "", glyph: ImageVector? = null) {
    val theme = LocalVLTheme.current
    val transition = rememberInfiniteTransition(label = "mascot")
    val float = transition.animateFloat(
        initialValue = 2f,
        targetValue = -2f,
        animationSpec = infiniteRepeatable(animation = tween(1400, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "mascot-float",
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer { translationY = float.value }
                .background(theme.surfaceRaised, CircleShape)
                .border(1.dp, theme.line, CircleShape),
        ) {
            if (glyph != null) Icon(glyph, contentDescription = null, tint = theme.ink, modifier = Modifier.size(VLIcon.large.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp)
            if (status.isNotEmpty()) Text(status, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
    }
}

/** Terminal panel: monospaced log lines, toned by role (prompt, command, output, success, error) from the syntax tokens. */
@Composable
fun VLTerminal(lines: List<String>, title: String = "Terminal") {
    val theme = LocalVLTheme.current
    fun kindOf(line: String): Int {
        val t = line.trim()
        return when {
            t.startsWith("$ ") || t.startsWith("> ") -> 0
            t.startsWith("\u2713") || t.startsWith("ok ", true) || t.startsWith("done", true) -> 2
            t.startsWith("\u2717") || t.startsWith("error", true) || t.startsWith("failed", true) -> 3
            else -> 1
        }
    }
    fun tone(kind: Int): Color = when (kind) {
        0 -> theme.syntaxPlain
        2 -> theme.syntaxSuccess
        3 -> theme.syntaxError
        else -> theme.syntaxPunctuation
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.canvas)
            .border(1.dp, theme.line, RoundedCornerShape(VLRadius.card.dp))
            .padding(VLSpace.s3.dp)
            .semantics { contentDescription = title },
    ) {
        Text(title.uppercase(), color = theme.syntaxPrompt, fontSize = 10.sp)
        lines.forEach { line ->
            val kind = kindOf(line)
            if (kind == 0 && line.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(line.first().toString(), color = theme.syntaxPrompt, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                    Text(line.drop(1).trimStart(), color = theme.syntaxPlain, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                }
            } else {
                Text(line, color = tone(kind), fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}
