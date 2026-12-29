package com.vectolith.uiux

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Person

enum class VLGlassStyle { Surface, Bar, Pill }

/** Liquid Glass surface: translucent fill, blurred backdrop, specular hairline edge, inner highlight. */
@Composable
fun VLGlassSurface(
    style: VLGlassStyle = VLGlassStyle.Surface,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val theme = LocalVLTheme.current
    val shape: Shape = when (style) {
        VLGlassStyle.Surface -> RoundedCornerShape(VLRadius.card.dp)
        else -> RoundedCornerShape(50)
    }
    Box(
        modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom)))
            .border(1.dp, theme.glassEdge, shape)
            .padding(1.dp),
        content = content,
    )
}

enum class VLButtonVariant { Primary, Secondary, Ghost }

/**
 * Pill button on the Liquid Glass surface: primary, secondary and ghost variants with pressed scale,
 * focused ring, disabled, loading and 44dp minimum touch target, in the black and white palette.
 */
@Composable
fun VLButton(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: VLButtonVariant = VLButtonVariant.Primary,
    loading: Boolean = false,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = VLMotion.fast, easing = VLMotion.easing),
        label = "vl.button.pressed",
    )
    val active = enabled && !loading
    val container = when (variant) {
        VLButtonVariant.Primary -> theme.accent
        VLButtonVariant.Secondary -> theme.ink.copy(alpha = 0.08f)
        VLButtonVariant.Ghost -> Color.Transparent
    }
    val content = when (variant) {
        VLButtonVariant.Primary -> theme.onAccent
        VLButtonVariant.Secondary -> theme.ink
        VLButtonVariant.Ghost -> theme.inkMuted
    }
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .padding(VLFocus.offset.dp)
            .border(VLFocus.width.dp, if (focused) theme.accent else Color.Transparent, shape)
            .padding(VLFocus.offset.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(shape)
                .background(container)
                .then(if (variant == VLButtonVariant.Secondary) Modifier.border(1.dp, theme.line, shape) else Modifier)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = active,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 18.dp, vertical = 11.dp)
                .semantics(mergeDescendants = true) {
                    contentDescription = title
                    if (loading) stateDescription = "Loading"
                },
        ) {
            if (loading) VLButtonSpinner(tint = content)
            Text(title, color = content, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun VLButtonSpinner(tint: Color) {
    val transition = rememberInfiniteTransition(label = "vl.button.spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = VLMotion.loop / 6, easing = LinearEasing)),
        label = "vl.button.spinner.angle",
    )
    Canvas(Modifier.size(14.dp).graphicsLayer { rotationZ = angle }) {
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 270f,
            useCenter = false,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

/**
 * Content card on the black canvas with a hairline border or the Liquid Glass surface.
 * Interactive cards carry pressed scale, focus ring, selected border, disabled dimming and a
 * loading placeholder; static cards stay a plain surface.
 */
@Composable
fun VLCard(
    glass: Boolean = false,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
    onTap: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = VLMotion.fast, easing = VLMotion.easing),
        label = "card-press",
    )
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val borderColor = when {
        focused -> theme.accent
        selected -> theme.lineStrong
        else -> theme.line
    }
    val borderWidth = when {
        focused -> VLFocus.width.dp
        selected -> VLStroke.underline.dp
        else -> VLStroke.hairline.dp
    }
    val base = Modifier
        .alpha(if (enabled) 1f else VLOpacity.disabled)
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clip(shape)
        .then(
            if (glass) Modifier
                .background(theme.glassFillTop)
                .border(1.dp, theme.glassEdge, shape)
            else Modifier
                .background(theme.surface)
        )
        .border(borderWidth, borderColor, shape)
        .then(
            if (onTap != null) Modifier.clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled && !loading,
                role = Role.Button,
                onClick = onTap,
            ).focusable(enabled = enabled, interactionSource = interaction)
            else Modifier
        )
        .semantics(mergeDescendants = true) {
            when {
                loading -> stateDescription = "Loading"
                selected -> stateDescription = "Selected"
            }
        }

    Box(modifier = modifier.then(base).padding(16.dp), contentAlignment = Alignment.CenterStart) {
        content()
        if (loading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.matchParentSize().clip(shape).background(theme.surface.copy(alpha = 0.7f)),
            ) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(theme.inkMuted).semantics { contentDescription = "Loading" })
            }
        }
    }
}
