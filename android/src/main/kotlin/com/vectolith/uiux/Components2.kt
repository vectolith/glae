package com.vectolith.uiux
import androidx.compose.ui.unit.Dp

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.style.TextOverflow

/** Floating composer capsule the size of a search bar: glass surface, attachment button, input, send button. */
@Composable
fun VLTextField(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    onAttach: (() -> Unit)? = null,
    onSend: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Pill, Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(6.dp),
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(theme.ink.copy(alpha = 0.08f))
                    .clickable(enabled = onAttach != null, role = Role.Button) { onAttach?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                VLIconView(VLIcons.add, tint = theme.inkMuted, contentDescription = "Attach file")
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(color = theme.ink, fontSize = 14.sp),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(placeholder, color = theme.inkMuted, fontSize = 14.sp)
                    inner()
                },
            )
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(theme.accent)
                    .clickable(enabled = onSend != null, role = Role.Button) { onSend?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                VLIconView(VLIcons.arrowUp, tint = theme.onAccent, contentDescription = "Send")
            }
        }
    }
}

/**
 * On/off switch in the black and white palette: a 44dp row with the label and a custom glass track
 * holding a sliding white knob, with switch semantics and a focus ring.
 */
@Composable
fun VLToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = tween(durationMillis = VLMotion.normal, easing = VLMotion.easing),
        label = "vl.toggle.knob",
    )
    val trackShape = RoundedCornerShape(50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interaction,
                indication = null,
            )
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                stateDescription = if (checked) "On" else "Off"
            }
            .padding(vertical = 4.dp),
    ) {
        Text(label, color = theme.ink, fontSize = VLTypography.body.sp, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .padding(start = VLSpace.s2.dp)
                .size(width = 52.dp, height = 32.dp)
                .clip(trackShape)
                .background(if (checked) theme.accent else theme.surfaceRaised)
                .border(
                    width = if (focused) VLFocus.width.dp else 1.dp,
                    color = when {
                        focused -> theme.accent
                        checked -> Color.Transparent
                        else -> theme.line
                    },
                    shape = trackShape,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier
                    .padding(3.dp)
                    .offset(x = knobOffset)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (checked) theme.canvas else theme.inkMuted),
            )
        }
    }
}

/**
 * Row of tabs with an underline marking the active one, 44dp targets, tab semantics and disabled state.
 */
@Composable
fun VLSegmentedTabs(
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        items.forEachIndexed { index, title ->
            val on = index == selected
            val interaction = remember { MutableInteractionSource() }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .selectable(
                        selected = on,
                        onClick = { onSelect(index) },
                        enabled = enabled,
                        role = Role.Tab,
                        interactionSource = interaction,
                        indication = null,
                    )
                    .semantics {
                        contentDescription = title
                        this.selected = on
                    },
            ) {
                Text(
                    title,
                    color = if (on) theme.ink else theme.inkMuted,
                    fontSize = 13.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .size(width = 24.dp, height = VLStroke.underline.dp)
                        .background(if (on) theme.accent else Color.Transparent),
                )
            }
        }
    }
}

/** Pixel-mosaic avatar: a circle holding a blocky letter built from 5x5 cells. */
@Composable
fun VLAvatar(initial: String, size: Dp = 32.dp) {
    val theme = LocalVLTheme.current
    val letter = initial.take(1).uppercase()
    val code = letter.firstOrNull()?.code ?: 65
    val cell = size * 0.12f
    Box(
        Modifier.size(size).clip(CircleShape).background(theme.surfaceRaised)
            .border(1.dp, theme.line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(cell * 0.25f)) {
            repeat(5) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(cell * 0.25f)) {
                    repeat(5) { col ->
                        val on = row == 0 || row == 4 || col == 0 || col == 4 ||
                            ((code shr ((row * 5 + col) % 7)) and 1) == 1
                        Box(
                            Modifier.size(cell)
                                .background(if (on) theme.accent.copy(alpha = 0.9f) else Color.Transparent)
                        )
                    }
                }
            }
        }
        Text(letter, color = theme.ink, fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.Bold)
    }
}

/** Small count or status pill over a dark edge: count, status and dot styles with danger and muted tones. */
@Composable
enum class VLBadgeStyle { Count, Status, Dot }

fun VLBadge(
    text: String,
    danger: Boolean = false,
    style: VLBadgeStyle = VLBadgeStyle.Count,
    muted: Boolean = false,
    enabled: Boolean = true,
    accessibilityLabel: String? = null,
) {
    val theme = LocalVLTheme.current
    val trimmed = text.trim()
    val display = when {
        style == VLBadgeStyle.Count && (trimmed.toIntOrNull() ?: 0) > 99 -> "99+"
        style == VLBadgeStyle.Status -> trimmed.uppercase()
        else -> trimmed
    }
    val tone = when {
        muted -> theme.inkMuted
        danger -> theme.danger
        else -> theme.ink
    }
    val spoken = accessibilityLabel ?: if (style == VLBadgeStyle.Dot) "Status" else display
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
    ) {
        if (style == VLBadgeStyle.Dot) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, CircleShape)
                    .padding(5.dp),
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(tone))
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, CircleShape)
                    .padding(horizontal = 6.dp),
            ) {
                Text(
                    display,
                    color = tone,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
