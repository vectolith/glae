package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Follow toggle button: Follow with a person-plus icon, Following with a check mark. */
@Composable
fun VLFollowButton(
    modifier: Modifier = Modifier,
    name: String = "GLÆ Studio",
    following: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(following) }
    val shape = RoundedCornerShape(50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (on) theme.surfaceRaised else theme.accent)
            .border(1.dp, if (on) theme.line else theme.accent, shape)
            .clickable(enabled = enabled, role = Role.Button) {
                on = !on
                onToggle?.invoke(on)
            }
            .padding(horizontal = VLSpace.s4.dp)
            .semantics {
                contentDescription = if (on) "Following $name, tap to unfollow" else "Follow $name"
                this.selected = on
            },
    ) {
        VLIconView(if (on) VLIcons.check else VLIcons.personAdd, tint = if (on) theme.ink else theme.onAccent, size = VLIcon.medium.dp)
        Text(
            if (on) "Following" else "Follow",
            color = if (on) theme.ink else theme.onAccent,
            fontSize = VLTypography.body.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
