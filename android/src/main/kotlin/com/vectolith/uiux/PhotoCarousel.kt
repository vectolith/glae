package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Photo pager: a framed gradient stage with counter, dots and 44dp previous and next controls. */
@Composable
fun VLPhotoCarousel(
    count: Int,
    modifier: Modifier = Modifier,
    index: Int = 0,
    height: Dp = 180.dp,
    onIndexChange: (Int) -> Unit = {},
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val total = count.coerceAtLeast(1)
    val current = index.coerceIn(0, total - 1)
    val shape = RoundedCornerShape(VLRadius.large.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(Brush.linearGradient(listOf(theme.surfaceRaised, theme.ink.copy(alpha = 0.16f))))
            .border(1.dp, theme.line, shape)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics { contentDescription = "Image ${current + 1} of $total" },
    ) {
        Text(
            "\u25EB",
            color = theme.inkMuted,
            fontSize = 30.sp,
            modifier = Modifier.align(Alignment.Center),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(VLSpace.s2.dp)
                .clip(CircleShape)
                .background(theme.scrim.copy(alpha = 0.55f))
                .padding(horizontal = VLSpace.s2.dp, vertical = 4.dp),
        ) {
            Text("${current + 1} / $total", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = VLSpace.s3.dp),
        ) {
            repeat(total) { dot ->
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (dot == current) theme.ink else theme.ink.copy(alpha = 0.35f)),
                )
            }
        }
        if (total > 1) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = VLSpace.s2.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised.copy(alpha = 0.85f))
                    .border(1.dp, theme.glassEdge, CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) { onIndexChange((current - 1 + total) % total) }
                    .semantics { contentDescription = "Previous image" },
            ) {
                Text("\u2039", color = theme.ink, fontSize = 22.sp)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = VLSpace.s2.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised.copy(alpha = 0.85f))
                    .border(1.dp, theme.glassEdge, CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) { onIndexChange((current + 1) % total) }
                    .semantics { contentDescription = "Next image" },
            ) {
                Text("\u203A", color = theme.ink, fontSize = 22.sp)
            }
        }
    }
}
