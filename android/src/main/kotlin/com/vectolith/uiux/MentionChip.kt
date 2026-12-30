package com.vectolith.uiux

import androidx.compose.foundation.background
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

/** Chip naming a person in a message, with an at-sign icon, handle and optional verified badge. */
@Composable
fun VLMentionChip(
    modifier: Modifier = Modifier,
    name: String = "ada",
    verified: Boolean = true,
    selected: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(selected) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(50))
            .background(if (on) theme.accent else theme.surfaceRaised)
            .clickable(enabled = enabled, role = Role.Button) {
                on = !on
                onTap?.invoke()
            }
            .padding(horizontal = VLSpace.s3.dp)
            .semantics {
                contentDescription = "Mention $name"
                this.selected = on
            },
    ) {
        VLIconView(VLIcons.alternateEmail, tint = if (on) theme.onAccent else theme.inkMuted, size = VLIcon.medium.dp)
        Text(name, color = if (on) theme.onAccent else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        if (verified) VLIconView(VLIcons.verified, tint = if (on) theme.onAccent else theme.ink, size = VLIcon.small.dp)
    }
}
