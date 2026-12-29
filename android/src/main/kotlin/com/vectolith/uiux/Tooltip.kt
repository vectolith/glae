package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Small bubble naming a control; shows on long-press and hides on tap. */
@Composable
fun VLTooltip(
    text: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    var showing by remember { mutableStateOf(false) }
    Box(modifier) {
        Box(Modifier.pointerInput(Unit) {
            detectTapGestures(onLongPress = { showing = true }, onTap = { showing = false })
        }) { content() }
        if (showing) {
            Box(Modifier.offset(y = 44.dp).align(androidx.compose.ui.Alignment.BottomCenter)
                .clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surface)
                .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp))
                .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp)
                .semantics { contentDescription = text }) {
                Text(text, color = theme.ink, fontSize = VLTypography.caption.sp)
            }
        }
    }
}
