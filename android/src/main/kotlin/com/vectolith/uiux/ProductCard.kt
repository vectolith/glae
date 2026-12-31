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

/** Product card with a media panel, title, price, rating, badge and add-to-cart action. */
@Composable
fun VLProductCard(
    modifier: Modifier = Modifier,
    title: String = "Everyday Tote",
    price: String = "$48.00",
    rating: Double = 4.6,
    badge: String? = "New",
    soldOut: Boolean = false,
    enabled: Boolean = true,
    onAdd: (() -> Unit)? = null,
    onOpen: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var added by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(VLSpace.s3.dp)
                .then(if (onOpen != null) Modifier.clickable(enabled = enabled, onClick = onOpen) else Modifier),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp)),
            ) {
                VLIconView(VLIcons.image, tint = theme.inkMuted, size = 28.dp)
                if (badge != null) {
                    Box(
                        modifier = Modifier.align(Alignment.TopStart).padding(VLSpace.s2.dp)
                            .clip(RoundedCornerShape(50)).background(theme.accent)
                            .padding(horizontal = VLSpace.s2.dp, vertical = 4.dp),
                    ) {
                        Text(badge.uppercase(), color = theme.onAccent, fontSize = (VLTypography.caption - 2).sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.fillMaxWidth()) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(price, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        VLIconView(VLIcons.star, tint = theme.inkMuted, size = VLIcon.small.dp)
                        Text(String.format(java.util.Locale.US, "%.1f", rating), color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    }
                }
            }
            if (soldOut) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                    Text("Sold out", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (added) theme.surfaceRaised else theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) {
                            added = !added
                            onAdd?.invoke()
                        }
                        .semantics { contentDescription = if (added) "$title added to cart" else "Add $title to cart" },
                ) {
                    if (added) {
                        VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        if (added) "Added" else "Add to cart",
                        color = if (added) theme.ink else theme.onAccent,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
