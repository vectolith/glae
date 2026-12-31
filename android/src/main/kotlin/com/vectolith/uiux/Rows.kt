package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription

/** List row that slides to reveal one trailing action, destructive or neutral. */
@Composable
fun VLSwipeAction(
    title: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
    content: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    var revealed by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(VLRadius.large.dp)),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount < -20f) revealed = true
                        if (dragAmount > 20f) revealed = false
                    }
                },
        ) {
            content()
        }
        if (revealed) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(88.dp)
                    .fillMaxHeight()
                    .background(theme.surfaceRaised)
                    .clickable {
                        revealed = false
                        onAction()
                    },
            ) {
                Text(
                    title,
                    color = if (destructive) theme.danger else theme.onDanger,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** Uppercase caption above a group of rows, with an optional trailing 44dp action and a hairline under it. */
@Composable
fun VLSectionHeader(
    title: String,
    actionTitle: String? = null,
    actionEnabled: Boolean = true,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title.uppercase(),
                color = theme.inkMuted,
                fontSize = VLTypography.caption.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            if (actionTitle != null && onAction != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .clip(CircleShape)
                        .border(
                            if (focused) VLFocus.width.dp else 0.dp,
                            if (focused) theme.accent else Color.Transparent,
                            CircleShape,
                        )
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = actionEnabled,
                            role = Role.Button,
                        ) { onAction() }
                        .focusable(enabled = actionEnabled, interactionSource = interaction)
                        .semantics {
                            contentDescription = actionTitle
                            stateDescription = "Section action for $title"
                        }
                        .alpha(if (actionEnabled) 1f else VLOpacity.disabled)
                        .padding(horizontal = VLSpace.s2.dp),
                ) {
                    Text(
                        actionTitle,
                        color = if (actionEnabled) theme.ink else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(VLStroke.hairline.dp).background(theme.line))
    }
}
