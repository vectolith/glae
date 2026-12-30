package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Heart toggle button for a wishlist, outlined when off and filled when saved. */
@Composable
fun VLWishlistButton(
    modifier: Modifier = Modifier,
    saved: Boolean = false,
    label: String = "Save to wishlist",
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(saved) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .size(44.dp)
            .clip(CircleShape)
            .background(if (on) theme.accent else theme.surfaceRaised)
            .clickable(enabled = enabled, role = Role.Button) {
                on = !on
                onToggle?.invoke(on)
            }
            .semantics {
                contentDescription = if (on) "Remove from wishlist" else label
                this.selected = on
            },
    ) {
        VLIconView(
            if (on) VLIcons.favorite else VLIcons.favoriteBorder,
            tint = if (on) theme.onAccent else theme.ink,
            size = VLIcon.large.dp,
        )
    }
}
