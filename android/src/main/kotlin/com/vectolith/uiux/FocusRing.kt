package com.vectolith.uiux
import androidx.compose.ui.unit.Dp

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Wraps a control in a visible focus ring for keyboard navigation. */
@Composable
fun VLFocusRing(
    focused: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = VLRadius.medium.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val theme = LocalVLTheme.current
    val outer = RoundedCornerShape(cornerRadius + VLFocus.offset.dp)
    val inner = RoundedCornerShape(cornerRadius)
    Box(
        modifier
            .semantics { stateDescription = if (focused) "Focused" else "" }
            .padding(VLFocus.offset.dp)
            .border(VLFocus.width.dp, if (focused) theme.accent else Color.Transparent, outer)
            .padding(VLFocus.offset.dp)
            .clip(inner),
        content = content,
    )
}
