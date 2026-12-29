package com.vectolith.uiux

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path

/** Seal with a check marking a verified account or asset, in solid and outline variants with muted and interactive states. */
@Composable
fun VLVerifiedMark(
    size: Int = 14,
    muted: Boolean = false,
    outline: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = tween(durationMillis = VLMotion.fast, easing = VLMotion.easing),
        label = "verified-press",
    )
    val tint = if (muted) theme.inkMuted else theme.ink
    val mark: @Composable () -> Unit = {
        if (outline) {
            Canvas(Modifier.size(size.dp).graphicsLayer { scaleX = scale; scaleY = scale }) {
                val stroke = 1.4.dp.toPx()
                val w = this.size.width
                val h = this.size.height
                drawCircle(color = tint, radius = this.size.minDimension / 2f - stroke, style = Stroke(width = stroke))
                val path = Path().apply {
                    moveTo(w * 0.28f, h * 0.52f)
                    lineTo(w * 0.44f, h * 0.68f)
                    lineTo(w * 0.72f, h * 0.34f)
                }
                drawPath(path, color = tint, style = Stroke(width = stroke * 1.1f, cap = StrokeCap.Round))
            }
        } else {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size.dp).graphicsLayer { scaleX = scale; scaleY = scale },
            )
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .then(
                if (onTap != null) Modifier
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .clip(CircleShape)
                    .border(
                        if (focused) VLFocus.width.dp else 0.dp,
                        if (focused) theme.accent else Color.Transparent,
                        CircleShape,
                    )
                    .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) { onTap() }
                    .focusable(enabled = enabled, interactionSource = interaction)
                else Modifier
            )
            .semantics { contentDescription = "Verified" },
    ) { mark() }
}

/**
 * Line loader: a row of vertical lines that breathe in sequence. Pauses statically when paused or
 * under reduced motion, and settles into a done state.
 */
@Composable
fun VLLineLoader(
    count: Int = 12,
    height: Int = 16,
    variant: String = "inline",
    paused: Boolean = false,
    done: Boolean = false,
) {
    val theme = LocalVLTheme.current
    val still = paused || done
    val spacing = if (variant == "full") 4.dp else 3.dp
    fun level(index: Int): Float = when {
        done -> 0.4f
        still -> 0.6f
        else -> 0.35f + 0.25f * (1f + (index % 3 - 1) * 0.6f)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        modifier = Modifier
            .then(if (variant == "full") Modifier.fillMaxWidth() else Modifier)
            .height(height.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "Loading"
                stateDescription = when {
                    done -> "Done"
                    still -> "Paused"
                    else -> "Loading"
                }
            },
    ) {
        if (still) {
            repeat(count) { index ->
                Box(
                    Modifier
                        .width(2.dp)
                        .height((height * level(index)).dp)
                        .background(if (done) theme.accent.copy(alpha = 0.35f) else theme.accent.copy(alpha = 0.6f), RoundedCornerShape(50)),
                )
            }
        } else {
            val transition = rememberInfiniteTransition(label = "line-loader")
            repeat(count) { index ->
                val wave by transition.animateFloat(
                    initialValue = 0.35f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = VLMotion.normal * 3, easing = VLMotion.easing, delayMillis = (index % 6) * 55),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "line-loader-$index",
                )
                Box(
                    Modifier
                        .width(2.dp)
                        .height((height * wave).dp)
                        .background(theme.accent.copy(alpha = 0.25f + 0.75f * wave), RoundedCornerShape(50)),
                )
            }
        }
    }
}

/** Thin determinate progress line with a white fill on a hairline track. */
@Composable
fun VLProgressLine(value: Float?) {
    val theme = LocalVLTheme.current
    Box(
        Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(50)).background(theme.line)
    ) {
        val fraction = value?.coerceIn(0f, 1f) ?: 0.3f
        Box(
            Modifier.fillMaxWidth(fraction).height(3.dp).clip(RoundedCornerShape(50)).background(theme.accent)
        )
    }
}
