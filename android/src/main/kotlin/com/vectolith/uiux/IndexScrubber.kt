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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Alphabetical index scrubber: a column of letter targets with the active letter shown in a bubble
 *  and the selected letter filled in the accent. */
@Composable
fun VLIndexScrubber(
    modifier: Modifier = Modifier,
    letters: List<String> = listOf("A", "F", "K", "M", "S", "T"),
    active: String = "M",
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(active) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val bubbleShape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s4.dp),
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(bubbleShape)
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, bubbleShape)
                .semantics { contentDescription = "Section $current" },
        ) {
            Text(if (current.isEmpty()) "\u2013" else current, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
        }
        Column {
            letters.forEach { letter ->
                val isOn = current == letter
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(VLRadius.small.dp))
                        .background(if (isOn) theme.accent else theme.surface)
                        .clickable(enabled = enabled, role = Role.Button) {
                            current = letter
                            onSelect?.invoke(letter)
                        }
                        .semantics { contentDescription = "Jump to $letter" },
                ) {
                    Text(letter, color = if (isOn) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
