package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** One row in a sidebar. */
data class VLSidebarItem(
    val title: String,
    val glyph: String,
    val id: String = title,
    val badge: String? = null,
)

/** Vertical glass navigation rail. */
@Composable
fun VLSidebar(
    items: List<VLSidebarItem>,
    selection: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Surface, modifier) {
        Column(Modifier.padding(VLSpace.s2.dp), verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            if (title != null) {
                Text(title, color = theme.inkMuted, fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp))
            }
            items.forEach { item ->
                val on = item.id == selection
                val shape = RoundedCornerShape(VLRadius.medium.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(shape)
                        .background(if (on) theme.accent else Color.Transparent)
                        .clickable { onSelect(item.id) }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics {
                            contentDescription = item.title + (item.badge?.let { ", $it items" } ?: "")
                            selected = on
                        },
                ) {
                    Text(item.glyph, color = if (on) theme.onAccent else theme.ink, fontSize = VLIcon.medium.sp,
                        modifier = Modifier.width(20.dp))
                    Text(item.title, color = if (on) theme.onAccent else theme.ink,
                        fontSize = VLTypography.body.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)
                    Spacer(Modifier.weight(1f))
                    if (item.badge != null) {
                        Box(Modifier.clip(CircleShape).background(if (on) theme.scrim.copy(alpha = 0.15f) else theme.ink.copy(alpha = 0.08f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)) {
                            Text(item.badge, color = if (on) theme.onAccent else theme.ink,
                                fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
