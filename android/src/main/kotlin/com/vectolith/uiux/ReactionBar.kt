package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Horizontal emoji reaction bar with a glass track, 44dp targets and a selected state. */
@Composable
fun VLReactionBar(
    modifier: Modifier = Modifier,
    reactions: List<String> = listOf("\uD83D\uDC4D", "\u2764\uFE0F", "\uD83D\uDE02", "\uD83C\uDF89", "\uD83D\uDD25"),
    selected: String? = null,
    onPick: (String) -> Unit = {},
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    fun spoken(emoji: String): String = when (emoji) {
        "\uD83D\uDC4D" -> "Like"
        "\u2764\uFE0F" -> "Love"
        "\uD83D\uDE02" -> "Haha"
        "\uD83C\uDF89" -> "Celebrate"
        "\uD83D\uDD25" -> "Fire"
        else -> "Reaction"
    }
    VLGlassSurface(VLGlassStyle.Pill, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier.padding(horizontal = VLSpace.s2.dp),
        ) {
            reactions.forEach { emoji ->
                val isOn = emoji == selected
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isOn) theme.accent.copy(alpha = 0.20f) else Color.Transparent)
                        .border(if (isOn) VLStroke.underline.dp else 0.dp, if (isOn) theme.accent else Color.Transparent, CircleShape)
                        .clickable(enabled = enabled, role = Role.Button) { onPick(emoji) }
                        .semantics {
                            contentDescription = spoken(emoji)
                            this.selected = isOn
                        },
                ) {
                    Text(emoji, fontSize = 18.sp)
                }
            }
        }
    }
}
