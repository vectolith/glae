package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics

/** Soft black gradient fade at the edges of a scroll area; hides when there is nothing to scroll. */
@Composable
fun VLScrollShade(
    modifier: Modifier = Modifier,
    top: Boolean = true,
    bottom: Boolean = true,
    strength: Float = 0.9f,
    height: Dp = 24.dp,
    visible: Boolean = true,
) {
    val theme = LocalVLTheme.current
    if (!visible) return
    Column(modifier = modifier.clearAndSetSemantics {}) {
        if (top) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(height)
                    .background(Brush.verticalGradient(listOf(theme.canvas.copy(alpha = strength), theme.canvas.copy(alpha = 0f)))),
            )
        }
        Spacer(Modifier.weight(1f))
        if (bottom) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(height)
                    .background(Brush.verticalGradient(listOf(theme.canvas.copy(alpha = 0f), theme.canvas.copy(alpha = strength)))),
            )
        }
    }
}
