package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Row for a token, collection or setting: leading icon, name, subtitle and trailing value on a
 * 44dp minimum height, with pressed feedback when tappable and one combined screen-reader label.
 */
@Composable
fun VLListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: @Composable () -> Unit = {},
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val label = listOfNotNull(title, subtitle, trailing).joinToString(", ")
    val rowModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(VLRadius.large.dp))
            .background(if (pressed) theme.ink.copy(alpha = 0.06f) else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        modifier.fillMaxWidth().heightIn(min = 44.dp)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = rowModifier
            .padding(vertical = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        leading()
        Column {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Spacer(Modifier.weight(1f))
        if (trailing != null) Text(trailing, color = theme.ink, fontSize = VLTypography.body.sp)
    }
}

/** Square artwork tile with rounded edges and a hairline border. */
@Composable
fun VLImageTile(modifier: Modifier = Modifier, content: @Composable () -> Unit = {}) {
    val theme = LocalVLTheme.current
    val shape = RoundedCornerShape(VLRadius.large.dp)
    Box(
        modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
            .background(theme.surfaceRaised).border(1.dp, theme.line, shape)
    ) { content() }
}

/** Liquid Glass bottom sheet over a scrim, with a grabber, a title row and a 44dp close control. */
@Composable
fun VLSheet(
    title: String,
    onDismiss: () -> Unit,
    showClose: Boolean = true,
    content: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier.matchParentSize()
                .background(theme.scrim.copy(alpha = VLOpacity.scrim))
                .clickable(role = Role.Button, onClickLabel = "Close sheet", onClick = onDismiss)
                .semantics { contentDescription = "Close $title" },
        )
        VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.padding(top = 4.dp).size(width = 36.dp, height = 4.dp)
                        .background(theme.inkMuted, RoundedCornerShape(50)),
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        color = theme.ink,
                        fontSize = VLTypography.title.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    if (showClose) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(
                                    if (focused) VLFocus.width.dp else 0.dp,
                                    if (focused) theme.accent else Color.Transparent,
                                    CircleShape,
                                )
                                .clickable(interactionSource = interaction, indication = null, role = Role.Button) { onDismiss() }
                                .focusable(interactionSource = interaction)
                                .semantics { contentDescription = "Close" },
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.medium.dp))
                        }
                    }
                }
                content()
            }
        }
    }
}
