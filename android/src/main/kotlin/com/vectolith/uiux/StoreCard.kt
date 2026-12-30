package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

/** Store card with a storefront icon tile, store name, category, star rating and open status. */
@Composable
fun VLStoreCard(
    modifier: Modifier = Modifier,
    name: String = "GLÆ Store",
    category: String = "Design goods",
    rating: String = "4.8",
    reviews: String = "2.4k",
    verified: Boolean = true,
    open: Boolean = true,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    VLGlassSurface(
        VLGlassStyle.Surface,
        modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clickable(enabled = enabled, role = Role.Button) { onTap?.invoke() }
            .semantics(mergeDescendants = true) {
                contentDescription = "$name, $category, $rating stars from $reviews reviews, " + if (open) "open" else "closed"
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised),
            ) { VLIconView(VLIcons.storefront, tint = theme.ink, size = VLIcon.large.dp) }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    if (verified) VLIconView(VLIcons.verified, tint = theme.ink, size = VLIcon.medium.dp)
                }
                Text(category, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    VLIconView(VLIcons.star, tint = theme.ink, size = VLIcon.small.dp)
                    Text("$rating ($reviews)", color = theme.inkBody, fontSize = VLTypography.caption.sp)
                }
            }
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(if (open) theme.accent else theme.surfaceRaised)
                    .padding(horizontal = VLSpace.s2.dp, vertical = 4.dp),
            ) {
                Text(
                    if (open) "Open" else "Closed",
                    color = if (open) theme.onAccent else theme.inkMuted,
                    fontSize = (VLTypography.caption - 1).sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
