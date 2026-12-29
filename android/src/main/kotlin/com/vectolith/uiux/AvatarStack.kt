package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Overlapping circular avatars with a count badge for the people beyond the first three. */
@Composable
fun VLAvatarStack(initials: List<String>, maxVisible: Int = 3) {
    val visible = initials.take(maxVisible)
    val overflow = (initials.size - maxVisible).coerceAtLeast(0)
    Row(horizontalArrangement = Arrangement.spacedBy(-10.dp), verticalAlignment = Alignment.CenterVertically) {
        visible.forEach { name ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(VLColor.surface2)
                    .border(1.dp, VLColor.line, CircleShape),
            ) {
                Text(name.take(1).uppercase(), color = VLColor.white, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (overflow > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(VLColor.surface2)
                    .border(1.dp, VLColor.line, CircleShape),
            ) {
                Text("+$overflow", color = VLColor.white, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
