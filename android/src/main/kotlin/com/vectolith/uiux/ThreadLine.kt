package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Vertical thread connector joining a column of avatars with hairline segments. */
@Composable
fun VLThreadLine(
    modifier: Modifier = Modifier,
    initials: List<String> = listOf("A", "B", "C"),
    activeIndex: Int = 0,
    tail: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.semantics { contentDescription = "Thread with ${initials.size} replies" },
    ) {
        initials.forEachIndexed { index, initial ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (index == activeIndex) theme.accent else theme.surfaceRaised),
            ) {
                Text(
                    initial,
                    color = if (index == activeIndex) theme.onAccent else theme.ink,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (index < initials.size - 1 || tail) {
                Box(
                    Modifier
                        .width(2.dp)
                        .height(if (index < initials.size - 1) 28.dp else 16.dp)
                        .background(if (index < activeIndex) theme.lineStrong else theme.line),
                )
            }
        }
    }
}
