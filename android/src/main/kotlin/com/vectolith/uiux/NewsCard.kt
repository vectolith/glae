package com.vectolith.uiux

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** News article card with source, headline, summary, timestamp and a bookmark action. */
@Composable
fun VLNewsCard(
    modifier: Modifier = Modifier,
    source: String = "The Wire",
    headline: String = "City transit adds late-night routes",
    summary: String = "Three new lines run until 2am from Monday, with night fares capped.",
    time: String = "2h",
    bookmarked: Boolean = false,
    enabled: Boolean = true,
    onOpen: (() -> Unit)? = null,
    onBookmark: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var saved by remember { mutableStateOf(bookmarked) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = VLSpace.s3.dp, end = VLSpace.s3.dp, top = VLSpace.s1.dp, bottom = VLSpace.s3.dp)
                .then(if (onOpen != null) Modifier.clickable(enabled = enabled) { onOpen() } else Modifier),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(
                    source.uppercase() + " · " + time,
                    color = theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            saved = !saved
                            onBookmark?.invoke(saved)
                        }
                        .semantics {
                            contentDescription = if (saved) "Remove bookmark" else "Bookmark article"
                            selected = saved
                        },
                ) {
                    VLIconView(if (saved) VLIcons.bookmark else VLIcons.bookmarkBorder, tint = if (saved) theme.accent else theme.inkMuted, size = VLIcon.medium.dp)
                }
            }
            Text(headline, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Text(summary, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 2)
        }
    }
}
