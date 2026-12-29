package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Panel whose width is adjusted by dragging a hairline handle. */
@Composable
fun VLResizablePanel(
    width: Dp,
    onWidthChange: (Dp) -> Unit,
    modifier: Modifier = Modifier,
    minWidth: Dp = 220.dp,
    maxWidth: Dp = 520.dp,
    content: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    var dragging by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val minPx = with(density) { minWidth.toPx() }
    val maxPx = with(density) { maxWidth.toPx() }
    var dragTotal by remember { mutableFloatStateOf(0f) }
    Row(modifier) {
        Box(Modifier.width(width).fillMaxHeight()) { content() }
        Box(
            Modifier
                .width(5.dp)
                .fillMaxHeight()
                .background(if (dragging) theme.accent else theme.lineStrong)
                .pointerInput(width, minPx, maxPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true; dragTotal = 0f },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                    ) { change, dragAmount ->
                        change.consume()
                        dragTotal = (dragTotal + dragAmount).coerceIn(minPx - width.toPx(), maxPx - width.toPx())
                        onWidthChange((width.toPx() + dragTotal).toDp())
                    }
                }
                .semantics {
                    contentDescription = "Resize panel"
                    progressBarRangeInfo = ProgressBarRangeInfo(width.value, minWidth.value..maxWidth.value)
                    setProgress { target ->
                        onWidthChange(target.dp.coerceIn(minWidth, maxWidth))
                        true
                    }
                },
        )
    }
}
