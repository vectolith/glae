package com.vectolith.uiux

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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

/**
 * Overlapping circular avatars with a count badge for the people beyond the visible limit.
 * Supports compact sizing, a pressed scale, a focus ring, a disabled state and an empty state;
 * each avatar is a 44dp target when tappable and the stack exposes one combined label when static.
 */
@Composable
fun VLAvatarStack(
    initials: List<String>,
    modifier: Modifier = Modifier,
    maxVisible: Int = 3,
    compact: Boolean = false,
    enabled: Boolean = true,
    onAvatarClick: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val diameter = if (compact) 24.dp else 32.dp
    val fontSize = if (compact) 11.sp else 12.sp
    if (initials.isEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = modifier.semantics(mergeDescendants = true) { contentDescription = "No people" },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(diameter).clip(CircleShape).border(1.dp, theme.line, CircleShape),
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.small.dp))
            }
            Text("No people", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        return
    }
    val visible = initials.take(maxVisible)
    val overflow = (initials.size - maxVisible).coerceAtLeast(0)
    val interactive = onAvatarClick != null
    val combined = if (overflow > 0) {
        "${initials.size} people: ${visible.joinToString(", ") { it.take(1).uppercase() }}, plus $overflow more"
    } else {
        "${initials.size} people: ${visible.joinToString(", ") { it.take(1).uppercase() }}"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) (-8).dp else (-10).dp),
        modifier = modifier
            .alpha(if (enabled || !interactive) 1f else VLOpacity.disabled)
            .semantics(mergeDescendants = !interactive) {
                if (!interactive) contentDescription = combined
            },
    ) {
        visible.forEachIndexed { index, name ->
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val focused by interaction.collectIsFocusedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.93f else 1f,
                animationSpec = tween(durationMillis = VLMotion.fast, easing = VLMotion.easing),
                label = "avatar-press",
            )
            val circle: @Composable () -> Unit = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(diameter)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(CircleShape)
                        .background(theme.surfaceRaised)
                        .border(if (focused) VLFocus.width.dp else 1.dp, if (focused) theme.accent else theme.line, CircleShape),
                ) {
                    Text(name.take(1).uppercase(), color = theme.ink, fontSize = fontSize, fontWeight = FontWeight.SemiBold)
                }
            }
            if (onAvatarClick != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = enabled,
                            role = Role.Button,
                        ) { onAvatarClick(index) }
                        .focusable(enabled = enabled, interactionSource = interaction)
                        .semantics { contentDescription = "$name, person ${index + 1} of ${initials.size}" },
                ) { circle() }
            } else {
                circle()
            }
        }
        if (overflow > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(diameter)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, CircleShape)
                    .semantics { contentDescription = "$overflow more" },
            ) {
                Text("+$overflow", color = theme.ink, fontSize = if (compact) 10.sp else 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
