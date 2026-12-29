package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.KeyboardArrowLeft

/** One action in an alert or action sheet. */
data class VLAlertAction(val title: String, val destructive: Boolean = false, val onClick: () -> Unit = {})

/** Centered Liquid Glass dialog over a scrim: title, message and stacked actions. */
@Composable
fun VLAlert(title: String, message: String? = null, actions: List<VLAlertAction>, onDismiss: () -> Unit) {
    val theme = LocalVLTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.scrim.copy(alpha = VLOpacity.scrim))
            .clickable { onDismiss() },
    ) {
        VLGlassSurface(VLGlassStyle.Surface, Modifier.padding(28.dp)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier.padding(18.dp),
            ) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                if (message != null) {
                    Text(message, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                actions.forEachIndexed { index, action ->
                    val primary = index == 0 && !action.destructive
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(if (primary) theme.accent else theme.glassFillTop)
                            .border(1.dp, if (primary) Color.Transparent else theme.line, CircleShape)
                            .clickable {
                                onDismiss()
                                action.onClick()
                            }
                            .padding(vertical = 12.dp),
                    ) {
                        Text(
                            action.title,
                            color = if (primary) theme.onAccent else if (action.destructive) theme.danger else theme.ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

/** Glass sheet of stacked actions anchored to the bottom edge, with a separate cancel button. */
@Composable
fun VLActionSheet(
    actions: List<VLAlertAction>,
    onCancel: () -> Unit,
    title: String? = null,
    message: String? = null,
) {
    val theme = LocalVLTheme.current
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.scrim.copy(alpha = VLOpacity.scrim))
            .clickable { onCancel() },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        ) {
            VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    if (title != null || message != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            if (title != null) {
                                Text(title, color = theme.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (message != null) {
                                Text(message, color = theme.inkMuted, fontSize = 11.sp)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                    }
                    actions.forEachIndexed { index, action ->
                        if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().clickable { action.onClick() }.padding(vertical = 14.dp),
                        ) {
                            Text(
                                action.title,
                                color = if (action.destructive) theme.danger else theme.ink,
                                fontSize = VLTypography.body.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
            VLGlassSurface(VLGlassStyle.Pill, Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().clickable { onCancel() }.padding(vertical = 14.dp),
                ) {
                    Text("Cancel", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** One row in a context menu. */
data class VLContextMenuItem(val title: String, val icon: ImageVector, val destructive: Boolean = false, val onClick: () -> Unit = {})

/** Floating Liquid Glass menu of long-press actions with leading icons and a hairline between rows. */
@Composable
fun VLContextMenu(items: List<VLContextMenuItem>, modifier: Modifier = Modifier) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Surface, modifier.widthIn(max = 240.dp)) {
        Column(Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { item.onClick() }.padding(horizontal = 14.dp, vertical = 11.dp),
                ) {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        tint = if (item.destructive) theme.danger else theme.ink,
                        modifier = Modifier.size(VLIcon.medium.dp),
                    )
                    Text(item.title, color = if (item.destructive) theme.danger else theme.ink, fontSize = 13.sp)
                }
            }
        }
    }
}

/** Small Liquid Glass bubble with an arrow, one line of text and an optional 44dp action. */
@Composable
fun VLPopover(
    text: String,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    arrowUp: Boolean = true,
    isPresented: Boolean = true,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    if (!isPresented) return
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.semantics(mergeDescendants = actionTitle == null) { contentDescription = text }) {
        if (arrowUp) {
            Box(
                Modifier.size(12.dp).rotate(45f)
                    .background(theme.ink.copy(alpha = 0.07f))
                    .border(1.dp, theme.glassEdge),
            )
        }
        VLGlassSurface(VLGlassStyle.Surface) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.padding(VLSpace.s3.dp),
            ) {
                Text(text, color = theme.ink, fontSize = VLTypography.caption.sp)
                if (actionTitle != null && onAction != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                            .clip(CircleShape)
                            .background(theme.ink.copy(alpha = 0.08f))
                            .border(
                                if (focused) VLFocus.width.dp else 1.dp,
                                if (focused) theme.accent else theme.line,
                                CircleShape,
                            )
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                enabled = enabled,
                                role = Role.Button,
                            ) { onAction() }
                            .focusable(enabled = enabled, interactionSource = interaction)
                            .semantics { contentDescription = actionTitle }
                            .padding(horizontal = VLSpace.s3.dp),
                    ) {
                        Text(
                            actionTitle,
                            color = theme.ink,
                            fontSize = VLTypography.body.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        if (!arrowUp) {
            Box(
                Modifier.size(12.dp).rotate(45f)
                    .background(theme.ink.copy(alpha = 0.07f))
                    .border(1.dp, theme.glassEdge),
            )
        }
    }
}

/**
 * Inline glass notice across the width: leading icon, title, one line of body text, an optional
 * 44dp action with a loading state and a 44dp dismiss control.
 */
@Composable
fun VLBanner(
    title: String,
    message: String? = null,
    icon: ImageVector = Icons.Filled.Info,
    warning: Boolean = false,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    success: Boolean = false,
    actionLoading: Boolean = false,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val tint = if (warning) theme.danger else theme.ink
    val actionInteraction = remember { MutableInteractionSource() }
    val actionFocused by actionInteraction.collectIsFocusedAsState()
    val dismissInteraction = remember { MutableInteractionSource() }
    val dismissFocused by dismissInteraction.collectIsFocusedAsState()
    VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth().alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = VLSpace.s3.dp, vertical = 4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(top = 2.dp).size(VLIcon.medium.dp))
            Column(
                Modifier.weight(1f).semantics(mergeDescendants = true) {
                    contentDescription = if (message != null) "$title. $message" else title
                },
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                if (message != null) {
                    Text(message, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
            }
            if (actionTitle != null && onAction != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .clip(CircleShape)
                        .background(theme.ink.copy(alpha = 0.10f))
                        .border(
                            if (actionFocused) VLFocus.width.dp else 1.dp,
                            if (actionFocused) theme.accent else theme.line,
                            CircleShape,
                        )
                        .clickable(
                            interactionSource = actionInteraction,
                            indication = null,
                            enabled = enabled && !actionLoading,
                            role = Role.Button,
                        ) { onAction() }
                        .focusable(enabled = enabled, interactionSource = actionInteraction)
                        .semantics {
                            contentDescription = actionTitle
                            if (actionLoading) stateDescription = "Loading"
                        }
                        .padding(horizontal = 10.dp),
                ) {
                    Text(
                        if (actionLoading) "…" else actionTitle,
                        color = theme.ink,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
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
                    Icon(Icons.Filled.Close, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.small.dp))
                }
            }
        }
    }
}
