package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

/**
 * Safe area inset container: pins a glass bar to the leading, trailing, top or bottom safe edge
 * with a hairline separator and blurred material, keeping content clear of it.
 */
@Composable
fun VLSafeAreaInset(
    modifier: Modifier = Modifier,
    edge: String = "bottom",
    visible: Boolean = true,
    bar: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val horizontalBar = edge == "top" || edge == "bottom"
    if (horizontalBar) {
        Column(modifier.fillMaxSize()) {
            if (visible && edge == "top") vlInsetBar(horizontal = true, trailing = false, bar = bar)
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            if (visible && edge == "bottom") vlInsetBar(horizontal = true, trailing = true, bar = bar)
        }
    } else {
        Row(modifier.fillMaxSize()) {
            if (visible && edge == "leading") vlInsetBar(horizontal = false, trailing = false, bar = bar)
            Box(Modifier.weight(1f).fillMaxHeight()) { content() }
            if (visible && edge == "trailing") vlInsetBar(horizontal = false, trailing = true, bar = bar)
        }
    }
}

@Composable
private fun vlInsetBar(horizontal: Boolean, trailing: Boolean, bar: @Composable () -> Unit) {
    val theme = LocalVLTheme.current
    val fill = Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom))
    if (horizontal) {
        Column(Modifier.fillMaxWidth().background(fill)) {
            if (trailing) Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
            bar()
            if (!trailing) Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
        }
    } else {
        Row(Modifier.fillMaxHeight().background(fill)) {
            if (trailing) Box(Modifier.width(1.dp).fillMaxHeight().background(theme.line))
            bar()
            if (!trailing) Box(Modifier.width(1.dp).fillMaxHeight().background(theme.line))
        }
    }
}
