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

/** Media mosaic grid of image tiles with an overflow count and a selectable tile. */
@Composable
fun VLMediaMosaic(
    modifier: Modifier = Modifier,
    tiles: Int = 3,
    overflow: Int = 3,
    selectedIndex: Int? = null,
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf(selectedIndex) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            repeat(maxOf(1, tiles)) { i ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 76.dp)
                        .clip(RoundedCornerShape(VLRadius.medium.dp))
                        .background(if (selected == i) theme.accent else theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Button) {
                            selected = i
                            onSelect?.invoke(i)
                        }
                        .semantics {
                            contentDescription = "Media tile ${i + 1}"
                            this.selected = selected == i
                        },
                ) {
                    Text(
                        "${i + 1}",
                        color = if (selected == i) theme.onAccent else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            if (overflow > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(56.dp)
                        .heightIn(min = 76.dp)
                        .clip(RoundedCornerShape(VLRadius.medium.dp))
                        .background(theme.surfaceRaised)
                        .semantics { contentDescription = "$overflow more media items" },
                ) {
                    Text("+$overflow", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Text(
            selected?.let { "Tile ${it + 1} selected" } ?: "Tap a tile to select it",
            color = theme.inkMuted,
            fontSize = VLTypography.caption.sp,
        )
    }
}
