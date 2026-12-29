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

/** One action in an alert or action sheet. */
data class VLAlertAction(val title: String, val destructive: Boolean = false, val onClick: () -> Unit = {})

/** Centered Liquid Glass dialog over a scrim: title, message and stacked actions. */
@Composable
fun VLAlert(title: String, message: String? = null, actions: List<VLAlertAction>, onDismiss: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = VLOpacity.scrim))
            .clickable { onDismiss() },
    ) {
        VLGlassSurface(VLGlassStyle.Surface, Modifier.padding(28.dp)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier.padding(18.dp),
            ) {
                Text(title, color = VLColor.white, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                if (message != null) {
                    Text(message, color = VLColor.mute, fontSize = VLTypography.caption.sp)
                }
                actions.forEachIndexed { index, action ->
                    val primary = index == 0 && !action.destructive
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(if (primary) VLColor.white else VLGlass.fill.first())
                            .border(1.dp, if (primary) Color.Transparent else VLColor.line, CircleShape)
                            .clickable {
                                onDismiss()
                                action.onClick()
                            }
                            .padding(vertical = 12.dp),
                    ) {
                        Text(
                            action.title,
                            color = if (primary) VLColor.black else if (action.destructive) VLColor.danger else VLColor.white,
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
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = VLOpacity.scrim))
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
                                Text(title, color = VLColor.white, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (message != null) {
                                Text(message, color = VLColor.mute, fontSize = 11.sp)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(VLColor.line))
                    }
                    actions.forEachIndexed { index, action ->
                        if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(VLColor.line))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().clickable { action.onClick() }.padding(vertical = 14.dp),
                        ) {
                            Text(
                                action.title,
                                color = if (action.destructive) VLColor.danger else VLColor.white,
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
                    Text("Cancel", color = VLColor.white, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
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
    VLGlassSurface(VLGlassStyle.Surface, modifier.widthIn(max = 240.dp)) {
        Column(Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(VLColor.line))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { item.onClick() }.padding(horizontal = 14.dp, vertical = 11.dp),
                ) {
                    Icon(
                        item.icon,
                        contentDescription = null,
                        tint = if (item.destructive) VLColor.danger else VLColor.white,
                        modifier = Modifier.size(VLIcon.medium.dp),
                    )
                    Text(item.title, color = if (item.destructive) VLColor.danger else VLColor.white, fontSize = 13.sp)
                }
            }
        }
    }
}

/** Small Liquid Glass bubble with an arrow, one line of text and an optional action. */
@Composable
fun VLPopover(
    text: String,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    arrowUp: Boolean = true,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (arrowUp) {
            Box(
                Modifier.size(12.dp).rotate(45f)
                    .background(Color.White.copy(alpha = 0.07f))
                    .border(1.dp, VLGlass.edge),
            )
        }
        VLGlassSurface(VLGlassStyle.Surface) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.padding(VLSpace.s3.dp),
            ) {
                Text(text, color = VLColor.white, fontSize = VLTypography.caption.sp)
                if (actionTitle != null && onAction != null) {
                    Text(
                        actionTitle,
                        color = VLColor.white,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onAction() },
                    )
                }
            }
        }
        if (!arrowUp) {
            Box(
                Modifier.size(12.dp).rotate(45f)
                    .background(Color.White.copy(alpha = 0.07f))
                    .border(1.dp, VLGlass.edge),
            )
        }
    }
}

/** Inline glass notice across the width: icon, title, one line of body text, an optional action and dismiss. */
@Composable
fun VLBanner(
    title: String,
    message: String? = null,
    icon: ImageVector = Icons.Filled.Info,
    warning: Boolean = false,
    actionTitle: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(VLSpace.s3.dp),
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (warning) VLColor.danger else VLColor.white,
                modifier = Modifier.size(VLIcon.medium.dp),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = VLColor.white, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                if (message != null) {
                    Text(message, color = VLColor.mute, fontSize = VLTypography.caption.sp)
                }
            }
            if (actionTitle != null && onAction != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable { onAction() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(actionTitle, color = VLColor.white, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (onDismiss != null) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Dismiss",
                    tint = VLColor.mute,
                    modifier = Modifier.size(VLIcon.medium.dp).clickable { onDismiss() },
                )
            }
        }
    }
}
