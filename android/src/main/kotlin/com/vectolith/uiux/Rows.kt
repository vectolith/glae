package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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

/** List row that slides to reveal one trailing action, destructive or neutral. */
@Composable
fun VLSwipeAction(
    title: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
    content: @Composable () -> Unit,
) {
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
                    .background(VLColor.surface2)
                    .clickable {
                        revealed = false
                        onAction()
                    },
            ) {
                Text(
                    title,
                    color = if (destructive) VLColor.danger else VLColor.white,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** Uppercase caption above a group of rows, with an optional trailing action and a hairline under it. */
@Composable
fun VLSectionHeader(title: String, actionTitle: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title.uppercase(),
                color = VLColor.mute,
                fontSize = VLTypography.caption.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.weight(1f))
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
        Box(Modifier.fillMaxWidth().height(VLStroke.hairline.dp).background(VLColor.line))
    }
}
