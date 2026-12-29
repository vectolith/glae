package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.toMutableStateList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path

/** Glass top bar: wordmark on the left, actions on the right, one hairline under it. */
@Composable
fun VLTopBar(
    modifier: Modifier = Modifier,
    leading: @Composable RowScope.() -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val theme = LocalVLTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(theme.glassFillTop)
            .drawBehind {
                drawLine(
                    color = theme.line,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(horizontal = VLSpace.s4.dp),
    ) {
        leading()
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

/** Footer line centred under the content: a muted legal line, optional note and optional 44dp link action. */
@Composable
fun VLFooter(
    text: String,
    note: String? = null,
    compact: Boolean = false,
    linkTitle: String? = null,
    linkEnabled: Boolean = true,
    onLink: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else VLSpace.s1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = theme.line,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(vertical = if (compact) VLSpace.s2.dp else VLSpace.s4.dp)
            .semantics(mergeDescendants = true) { contentDescription = listOfNotNull(text, note).joinToString(". ") },
    ) {
        Text(text, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        if (note != null) Text(note, color = theme.inkFaint, fontSize = VLTypography.caption.sp)
        if (linkTitle != null && onLink != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .clip(CircleShape)
                    .border(if (focused) VLFocus.width.dp else 0.dp, if (focused) theme.accent else Color.Transparent, CircleShape)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = linkEnabled,
                        role = Role.Button,
                    ) { onLink() }
                    .focusable(enabled = linkEnabled, interactionSource = interaction)
                    .semantics { contentDescription = linkTitle }
                    .padding(horizontal = VLSpace.s2.dp),
            ) {
                Text(
                    linkTitle,
                    color = if (linkEnabled) theme.ink else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** Product wordmark: an optional glyph beside the name in the heading face, with compact and interactive states. */
@Composable
fun VLWordmark(
    name: String,
    glyph: ImageVector? = null,
    compact: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(durationMillis = VLMotion.fast, easing = VLMotion.easing),
        label = "wordmark-press",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(
                if (onTap != null) Modifier
                    .heightIn(min = 44.dp)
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
            .semantics(mergeDescendants = true) {
                contentDescription = name
                heading()
            },
    ) {
        if (glyph != null) {
            Icon(
                glyph,
                contentDescription = null,
                tint = theme.ink,
                modifier = Modifier.size(if (compact) VLIcon.small.dp else VLIcon.medium.dp),
            )
        }
        Text(
            name,
            color = theme.ink,
            fontSize = if (compact) (VLTypography.title * 0.8f).sp else VLTypography.title.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

/**
 * Page header: an uppercase eyebrow, a large title, an optional lead and optional 44dp back and
 * trailing actions, plus a loading placeholder.
 */
@Composable
fun VLPageHeader(
    eyebrow: String,
    title: String,
    lead: String? = null,
    backTitle: String = "Back",
    onBack: (() -> Unit)? = null,
    actionTitle: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val backInteraction = remember { MutableInteractionSource() }
    val backFocused by backInteraction.collectIsFocusedAsState()
    val actionInteraction = remember { MutableInteractionSource() }
    val actionFocused by actionInteraction.collectIsFocusedAsState()
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        if (onBack != null || (actionTitle != null && onAction != null)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                if (onBack != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                            .clip(CircleShape)
                            .border(if (backFocused) VLFocus.width.dp else 0.dp, if (backFocused) theme.accent else Color.Transparent, CircleShape)
                            .clickable(
                                interactionSource = backInteraction,
                                indication = null,
                                enabled = enabled,
                                role = Role.Button,
                            ) { onBack() }
                            .focusable(enabled = enabled, interactionSource = backInteraction)
                            .semantics { contentDescription = backTitle }
                            .padding(horizontal = VLSpace.s2.dp),
                    ) {
                        Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = null, tint = theme.ink, modifier = Modifier.size(VLIcon.medium.dp))
                        Text(backTitle, color = theme.ink, fontSize = VLTypography.body.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                if (actionTitle != null && onAction != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                            .clip(CircleShape)
                            .background(theme.ink.copy(alpha = 0.08f))
                            .border(
                                if (actionFocused) VLFocus.width.dp else 1.dp,
                                if (actionFocused) theme.accent else theme.line,
                                CircleShape,
                            )
                            .clickable(
                                interactionSource = actionInteraction,
                                indication = null,
                                enabled = enabled && !loading,
                                role = Role.Button,
                            ) { onAction() }
                            .focusable(enabled = enabled, interactionSource = actionInteraction)
                            .semantics { contentDescription = actionTitle }
                            .padding(horizontal = VLSpace.s3.dp),
                    ) {
                        Text(actionTitle, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        if (loading) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Loading" },
            ) {
                Box(Modifier.width(72.dp).height(10.dp).clip(CircleShape).background(theme.line))
                Box(Modifier.width(190.dp).height(24.dp).clip(CircleShape).background(theme.line))
                Box(Modifier.width(260.dp).height(12.dp).clip(CircleShape).background(theme.line))
            }
        } else {
            if (eyebrow.isNotEmpty()) {
                Text(
                    eyebrow.uppercase(),
                    color = theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                )
            }
            Text(
                title,
                color = theme.ink,
                fontSize = VLTypography.display.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            if (lead != null) Text(lead, color = theme.inkBody, fontSize = VLTypography.body.sp)
        }
    }
}

/** Side drawer over a scrim: glass panel sliding from the leading or trailing edge with a title and 44dp close control. */
@Composable
fun VLDrawer(
    title: String,
    open: Boolean,
    onClose: () -> Unit,
    side: String = "left",
    content: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    if (!open) return
    val closeInteraction = remember { MutableInteractionSource() }
    val closeFocused by closeInteraction.collectIsFocusedAsState()
    Box(
        alignment = if (side == "right") Alignment.TopEnd else Alignment.TopStart,
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.scrim.copy(alpha = VLOpacity.scrim))
            .semantics { contentDescription = "$title drawer" },
    ) {
        Box(
            Modifier
                .matchParentSize()
                .clickable(role = Role.Button, onClickLabel = "Close drawer") { onClose() }
                .semantics { contentDescription = "Close $title" },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .heightIn(min = 220.dp)
                .clip(RoundedCornerShape(VLRadius.card.dp))
                .background(theme.glassFillTop)
                .border(1.dp, theme.glassEdge, RoundedCornerShape(VLRadius.card.dp))
                .padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    title,
                    color = theme.ink,
                    fontSize = VLTypography.title.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.weight(1f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(
                            if (closeFocused) VLFocus.width.dp else 0.dp,
                            if (closeFocused) theme.accent else Color.Transparent,
                            CircleShape,
                        )
                        .clickable(
                            interactionSource = closeInteraction,
                            indication = null,
                            role = Role.Button,
                        ) { onClose() }
                        .focusable(interactionSource = closeInteraction)
                        .semantics { contentDescription = "Close" },
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.medium.dp))
                }
            }
            content()
        }
    }
}
