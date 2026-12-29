package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Page indicator dots with the active page elongated and tappable. */
@Composable
fun VLPageDots(
    count: Int,
    page: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { index ->
            val active = index == page
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(50)).clickable(enabled = enabled) { onPageChange(index) }
                .semantics { contentDescription = "Page ${index + 1} of $count"; selected = active },
                contentAlignment = Alignment.Center) {
                Box(Modifier.width(if (active) 22.dp else 8.dp).height(8.dp).clip(RoundedCornerShape(50))
                    .background(if (active) theme.accent else theme.inkMuted.copy(alpha = VLOpacity.thumb)))
            }
        }
    }
}
