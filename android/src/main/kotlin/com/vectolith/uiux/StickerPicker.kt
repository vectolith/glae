package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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

/** Sticker picker with category tabs and a tappable sticker grid that previews the selection. */
@Composable
fun VLStickerPicker(
    modifier: Modifier = Modifier,
    categories: List<String> = listOf("Recent", "Faces", "Objects"),
    stickers: List<String> = listOf("★", "●", "◆", "▲", "✦", "✚", "☺", "♡"),
    selected: String? = null,
    enabled: Boolean = true,
    onPick: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "Recent") }
    var picked by remember { mutableStateOf(selected) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                categories.forEach { item ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (category == item) theme.accent else theme.surfaceRaised)
                            .clickable(enabled = enabled, role = Role.Button) { category = item }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics {
                                contentDescription = "$item stickers"
                                this.selected = category == item
                            },
                    ) {
                        Text(
                            item,
                            color = if (category == item) theme.onAccent else theme.ink,
                            fontSize = VLTypography.caption.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            if (stickers.isEmpty()) {
                Text("No stickers in this set", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            } else {
                stickers.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        row.forEach { sticker ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                                    .background(if (picked == sticker) theme.accent else theme.surfaceRaised)
                                    .clickable(enabled = enabled, role = Role.Button) {
                                        picked = sticker
                                        onPick?.invoke(sticker)
                                    }
                                    .semantics {
                                        contentDescription = "Sticker $sticker"
                                        this.selected = picked == sticker
                                    },
                            ) {
                                Text(sticker, color = if (picked == sticker) theme.onAccent else theme.ink, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
            Text(
                picked?.let { "Selected: $it" } ?: "Tap a sticker to pick it",
                color = theme.inkMuted,
                fontSize = VLTypography.caption.sp,
            )
        }
    }
}
