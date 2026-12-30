package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Row of reaction chips with counts under a message; the sender's own reaction is highlighted. */
@Composable
fun VLMessageReactions(
    emojis: List<String>,
    counts: List<Int>,
    modifier: Modifier = Modifier,
    mine: String? = null,
    onTap: (String) -> Unit = {},
) {
    val theme = LocalVLTheme.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        emojis.forEachIndexed { index, emoji ->
            val count = counts.getOrElse(index) { 0 }
            val isMine = emoji == mine
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(role = Role.Button) { onTap(emoji) }
                    .semantics {
                        contentDescription = "$emoji $count"
                        selected = isMine
                    },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (isMine) theme.accent.copy(alpha = 0.18f) else theme.surfaceRaised)
                        .border(1.dp, if (isMine) theme.accent else theme.line, RoundedCornerShape(50))
                        .padding(horizontal = VLSpace.s3.dp),
                ) {
                    Text(emoji, fontSize = 14.sp)
                    Text(
                        "$count",
                        color = if (isMine) theme.ink else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
