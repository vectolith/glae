package com.vectolith.uiux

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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

/** Floating composer capsule the size of a search bar: glass surface, attachment button, input, send button. */
@Composable
fun VLTextField(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    onAttach: (() -> Unit)? = null,
    onSend: (() -> Unit)? = null,
) {
    VLGlassSurface(VLGlassStyle.Pill, Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(6.dp),
        ) {
            Box(
                Modifier.size(36.dp).clip(CircleShape)
                    .background(Color(0x14FFFFFF))
                    .clickable(enabled = onAttach != null) { onAttach?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Attach", tint = VLColor.mute)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(color = VLColor.white, fontSize = 14.sp),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(placeholder, color = VLColor.mute, fontSize = 14.sp)
                    inner()
                },
            )
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(VLColor.white)
                    .clickable(enabled = onSend != null) { onSend?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = "Send", tint = VLColor.black)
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
        Text(label, color = VLColor.white, fontSize = VLTypography.body.sp, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .padding(start = VLSpace.s2.dp)
                .size(width = 52.dp, height = 32.dp)
                .clip(trackShape)
                .background(if (checked) VLColor.white else VLColor.surface2)
                .border(
                    width = if (focused) VLFocus.width.dp else 1.dp,
                    color = when {
                        focused -> VLColor.white
                        checked -> Color.Transparent
                        else -> VLColor.line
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
                    .background(if (checked) VLColor.black else VLColor.mute),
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
                    color = if (on) VLColor.white else VLColor.mute,
                    fontSize = 13.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .size(width = 24.dp, height = VLStroke.underline.dp)
                        .background(if (on) VLColor.white else Color.Transparent),
                )
            }
        }
    }
}

/** One destination in the bottom navigation bar. */
data class VLNavItem(
    val title: String,
    val glyph: String,
    val badge: String? = null,
    val dot: Boolean = false,
    val id: String = title,
)

/**
 * Floating Liquid Glass tab bar for any app: 2 to 5 destinations plus an overflow menu, each with an
 * icon and an optional label, count badge or notification dot, and one active item.
 */
@Composable
fun VLBottomNav(
    items: List<VLNavItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    maxTabs: Int = 5,
    enabled: Boolean = true,
) {
    val limit = maxTabs.coerceAtLeast(2)
    val overflowing = items.size > limit
    val visible = if (overflowing) (0 until limit - 1).toList() else items.indices.toList()
    val overflow = if (overflowing) (limit - 1 until items.size).toList() else emptyList()
    var menuOpen by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Pill, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(6.dp),
        ) {
            visible.forEach { index ->
                VLNavTab(items[index], selected = index == selected, showLabels = showLabels, enabled = enabled) { onSelect(index) }
            }
            if (overflow.isNotEmpty()) {
                Box {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                            .clip(CircleShape)
                            .clickable(enabled = enabled, role = Role.Button) { menuOpen = true }
                            .semantics { contentDescription = "More tabs" },
                    ) {
                        Text(
                            "\u22ef",
                            color = if (overflow.contains(selected)) VLColor.white else VLColor.mute,
                            fontSize = VLIcon.medium.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        overflow.forEach { index ->
                            DropdownMenuItem(
                                text = { Text(items[index].title, color = VLColor.white) },
                                onClick = {
                                    menuOpen = false
                                    onSelect(index)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VLNavTab(
    item: VLNavItem,
    selected: Boolean,
    showLabels: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val label = item.title + (item.badge?.let { ", $it new" } ?: "") + (if (item.dot) ", unread" else "")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
            .clip(CircleShape)
            .background(if (selected) Color.White.copy(alpha = 0.10f) else Color.Transparent)
            .selectable(
                selected = selected,
                onClick = onClick,
                enabled = enabled,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            )
            .padding(horizontal = if (showLabels) 8.dp else 0.dp, vertical = 6.dp)
            .semantics {
                contentDescription = label
                this.selected = selected
            },
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Text(
                item.glyph,
                color = if (selected) VLColor.white else VLColor.mute,
                fontSize = VLIcon.medium.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (item.badge != null) {
                Text(
                    item.badge,
                    color = VLColor.black,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .offset(x = 10.dp, y = (-6).dp)
                        .clip(CircleShape)
                        .background(VLColor.white)
                        .padding(horizontal = 4.dp),
                )
            } else if (item.dot) {
                Box(Modifier.offset(x = 3.dp, y = (-2).dp).size(7.dp).clip(CircleShape).background(VLColor.white))
            }
        }
        if (showLabels) {
            Text(
                item.title,
                color = if (selected) VLColor.white else VLColor.mute,
                fontSize = VLTypography.caption.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}

/** Pixel-mosaic avatar: a circle holding a blocky letter built from 5x5 cells. */
@Composable
fun VLAvatar(initial: String, size: Int = 32) {
    val letter = initial.take(1).uppercase()
    val code = letter.firstOrNull()?.code ?: 65
    val cell = (size * 0.12f)
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(VLColor.surface2)
            .border(1.dp, VLColor.line, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(cell.dp * 0.25f)) {
            repeat(5) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(cell.dp * 0.25f)) {
                    repeat(5) { col ->
                        val on = row == 0 || row == 4 || col == 0 || col == 4 ||
                            ((code shr ((row * 5 + col) % 7)) and 1) == 1
                        Box(
                            Modifier.size(cell.dp)
                                .background(if (on) VLColor.white.copy(alpha = 0.9f) else Color.Transparent)
                        )
                    }
                }
            }
        }
        Text(letter, color = VLColor.white, fontSize = (size * 0.42).sp, fontWeight = FontWeight.Bold)
    }
}

/** Small count or status pill over a dark edge. */
@Composable
fun VLBadge(text: String, danger: Boolean = false) {
    Box(
        Modifier.clip(CircleShape).background(VLColor.surface2)
            .border(1.dp, VLColor.line, CircleShape)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, color = if (danger) VLColor.danger else VLColor.white, fontSize = 10.sp)
    }
}
