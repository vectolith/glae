package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.stateDescription

/** Toast: floating glass capsule with a leading icon, one short line and optional 44dp action and dismiss controls. */
@Composable
enum class VLToastKind { Success, Error, Sent }

fun VLToast(
    text: String,
    kind: VLToastKind = VLToastKind.Success,
    visible: Boolean = true,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    if (!visible) return
    val icon = when (kind) {
        VLToastKind.Error -> VLIcons.close
        VLToastKind.Sent -> VLIcons.arrowUp
        VLToastKind.Success -> VLIcons.checkCircle
    }
    val tint = if (kind == VLToastKind.Error) theme.danger else theme.ink
    val actionInteraction = remember { MutableInteractionSource() }
    val actionFocused by actionInteraction.collectIsFocusedAsState()
    val dismissInteraction = remember { MutableInteractionSource() }
    val dismissFocused by dismissInteraction.collectIsFocusedAsState()
    VLGlassSurface(
        VLGlassStyle.Pill,
        Modifier.semantics {
            contentDescription = text
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .padding(start = VLSpace.s4.dp, end = if (onDismiss != null || actionTitle != null) 2.dp else VLSpace.s4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(VLIcon.medium.dp))
            Text(text, color = tint, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
            if (actionTitle != null && onAction != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .clip(CircleShape)
                        .border(if (actionFocused) VLFocus.width.dp else 0.dp, if (actionFocused) theme.accent else Color.Transparent, CircleShape)
                        .clickable(interactionSource = actionInteraction, indication = null, role = Role.Button) { onAction() }
                        .focusable(interactionSource = actionInteraction)
                        .semantics { contentDescription = actionTitle }
                        .padding(horizontal = VLSpace.s2.dp),
                ) {
                    Text(actionTitle, color = tint, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (onDismiss != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(if (dismissFocused) VLFocus.width.dp else 0.dp, if (dismissFocused) theme.accent else Color.Transparent, CircleShape)
                        .clickable(interactionSource = dismissInteraction, indication = null, role = Role.Button) { onDismiss() }
                        .focusable(interactionSource = dismissInteraction)
                        .semantics { contentDescription = "Dismiss" },
                ) {
                    Icon(VLIcons.close, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.small.dp))
                }
            }
        }
    }
}

/** EmptyState: reason icon, one muted line, one 44dp glass button with pressed, focused, loading and disabled states. */
@Composable
enum class VLEmptyStateReason { NoResults, NoItems, NoActivity, AllClear }
enum class VLEmptyStateAction { Explore, Create }

fun VLEmptyState(
    reason: VLEmptyStateReason,
    message: String,
    actionTitle: String? = null,
    action: VLEmptyStateAction = VLEmptyStateAction.Explore,
    onAction: (() -> Unit)? = null,
    loading: Boolean = false,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val icon: ImageVector = when (reason) {
        VLEmptyStateReason.NoItems -> VLIcons.`package`
        VLEmptyStateReason.NoActivity -> VLIcons.clock
        VLEmptyStateReason.AllClear -> VLIcons.inbox
        else -> VLIcons.search
    }
    val actionIcon: ImageVector = if (action == VLEmptyStateAction.Create) VLIcons.add else VLIcons.explore
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = VLSpace.s6.dp)
            .semantics(mergeDescendants = false) { contentDescription = message },
    ) {
        Icon(icon, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.xlarge.dp))
        Text(message, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        if (actionTitle != null && onAction != null) {
            VLGlassSurface(
                VLGlassStyle.Pill,
                Modifier
                    .alpha(if (enabled) 1f else VLOpacity.disabled)
                    .border(
                        if (focused) VLFocus.width.dp else 1.dp,
                        if (focused) theme.accent else theme.line,
                        CircleShape,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = enabled && !loading,
                            role = Role.Button,
                        ) { onAction() }
                        .focusable(enabled = enabled, interactionSource = interaction)
                        .semantics {
                            contentDescription = actionTitle
                            if (loading) stateDescription = "Loading"
                        }
                        .padding(horizontal = 18.dp),
                ) {
                    if (!loading) {
                        Icon(actionIcon, contentDescription = null, tint = theme.ink, modifier = Modifier.size(VLIcon.small.dp))
                    }
                    Text(
                        if (loading) "Loading…" else actionTitle,
                        color = theme.ink,
                        fontSize = VLTypography.body.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/** Skeleton: outlined glass rows or one card with a block and two bars, pulsing unless paused. */
@Composable
enum class VLSkeletonVariant { Row, Card }

fun VLSkeleton(rows: Int = 3, variant: VLSkeletonVariant = VLSkeletonVariant.Row, paused: Boolean = false) {
    val theme = LocalVLTheme.current
    val alpha = if (paused) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val pulse by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.55f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(durationMillis = 900, easing = VLMotion.easing),
                repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
            ),
            label = "skeleton-pulse",
        )
        pulse
    }
    val shape = RoundedCornerShape(VLRadius.large.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .alpha(alpha)
            .semantics(mergeDescendants = true) {
                contentDescription = "Loading"
                stateDescription = if (paused) "Paused" else "Loading"
            },
    ) {
        if (variant == VLSkeletonVariant.Card) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, theme.line, shape)
                    .padding(VLSpace.s3.dp),
            ) {
                Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.line))
                Box(Modifier.width(150.dp).height(10.dp).clip(CircleShape).background(theme.line))
                Box(Modifier.width(96.dp).height(10.dp).clip(CircleShape).background(theme.line))
            }
        } else {
            repeat(rows) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, theme.line, shape)
                        .padding(8.dp),
                ) {
                    Box(Modifier.size(34.dp).background(theme.line, RoundedCornerShape(8.dp)))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.width(110.dp).height(8.dp).background(theme.line, CircleShape))
                        Box(Modifier.width(64.dp).height(8.dp).background(theme.line, CircleShape))
                    }
                }
            }
        }
    }
}

/**
 * Chip: filter pill with a leading icon, 44dp tall; filled white when selected, glass outline when
 * not, with selectable semantics, a focus ring and selected state.
 */
@Composable
enum class VLChipIcon { Grid, Image, Music, Tag }

fun VLChip(
    title: String,
    modifier: Modifier = Modifier,
    icon: VLChipIcon = VLChipIcon.Tag,
    selected: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val vector: ImageVector = when (icon) {
        VLChipIcon.Grid -> VLIcons.gridView
        VLChipIcon.Image -> VLIcons.image
        VLChipIcon.Music -> VLIcons.musicNote
        VLChipIcon.Tag -> VLIcons.tag
    }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = CircleShape
    val interactionModifier = if (onTap != null) {
        Modifier.selectable(
            selected = selected,
            onClick = onTap,
            enabled = enabled,
            role = Role.Tab,
            interactionSource = interaction,
            indication = null,
        )
    } else {
        Modifier
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (selected) theme.accent else theme.surfaceRaised)
            .border(
                width = if (focused) VLFocus.width.dp else 1.dp,
                color = when {
                    focused -> theme.accent
                    selected -> Color.Transparent
                    else -> theme.line
                },
                shape = shape,
            )
            .then(interactionModifier)
            .padding(horizontal = 12.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics {
                contentDescription = title
                this.selected = selected
            },
    ) {
        Icon(vector, contentDescription = null, tint = if (selected) theme.onAccent else theme.ink, modifier = Modifier.size(11.dp))
        Text(title, color = if (selected) theme.onAccent else theme.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
