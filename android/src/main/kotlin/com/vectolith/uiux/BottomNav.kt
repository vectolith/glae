package com.vectolith.uiux

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** One destination in a navigation bar: icon, label and optional badge, dot or disabled state. */
data class VLNavItem(
    val title: String,
    val icon: ImageVector,
    val badge: String? = null,
    val showDot: Boolean = false,
    val enabled: Boolean = true,
    val id: String = title,
)

enum class VLBottomNavStyle { Automatic, IconOnly, Labeled }

/**
 * Floating Liquid Glass navigation pill for any app: 2 or more destinations with icons, optional
 * labels, count badges or notification dots, one selected item, disabled items, press feedback
 * and 44dp touch targets.
 */
@Composable
fun VLBottomNav(
    items: List<VLNavItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    style: VLBottomNavStyle = VLBottomNavStyle.Automatic,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val showLabels = when (style) {
        VLBottomNavStyle.Labeled -> true
        VLBottomNavStyle.IconOnly -> false
        VLBottomNavStyle.Automatic -> items.size <= 5
    }
    VLGlassSurface(VLGlassStyle.Pill, modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(6.dp)) {
            items.forEachIndexed { index, item ->
                val on = index == selected
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.94f else 1f,
                    animationSpec = tween(VLMotion.fast),
                    label = "navPress",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (on) theme.ink.copy(alpha = 0.12f) else Color.Transparent)
                        .selectable(
                            selected = on,
                            onClick = { onSelect(index) },
                            enabled = enabled && item.enabled,
                            role = Role.Tab,
                            interactionSource = interaction,
                            indication = null,
                        )
                        .alpha(if (item.enabled && enabled) 1f else VLOpacity.disabled)
                        .semantics {
                            contentDescription = buildString {
                                append(item.title)
                                val count = item.badge
                                if (!count.isNullOrEmpty()) append(", $count new")
                                else if (item.showDot) append(", new")
                            }
                            this.selected = on
                            if (!item.enabled) stateDescription = "Unavailable"
                        },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(horizontal = if (showLabels) 12.dp else 10.dp),
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                item.icon,
                                contentDescription = null,
                                tint = if (on) theme.ink else theme.inkMuted,
                                modifier = Modifier.size(VLIcon.medium.dp),
                            )
                            if (item.showDot && item.badge.isNullOrEmpty()) {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(theme.accent)
                                        .border(1.dp, theme.canvas, CircleShape)
                                )
                            }
                            if (!item.badge.isNullOrEmpty()) {
                                Text(
                                    item.badge,
                                    color = theme.ink,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(theme.surfaceRaised)
                                        .border(1.dp, theme.line, RoundedCornerShape(50))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                        }
                        if (showLabels) {
                            Text(
                                item.title,
                                color = if (on) theme.ink else theme.inkMuted,
                                fontSize = 10.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
