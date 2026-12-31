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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Payment card face: brand mark, masked number, holder name and expiry on a rounded card with a
 *  frozen overlay toggled on tap. */
@Composable
fun VLCardFace(
    modifier: Modifier = Modifier,
    brand: VLBrand = VLBrand.VISA,
    last4: String = "4242",
    holder: String = "A. SHITTU",
    expiry: String = "08/29",
    frozenInitially: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var frozen by remember { mutableStateOf(frozenInitially) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button) {
                frozen = !frozen
                onToggle?.invoke(frozen)
            }
            .semantics {
                contentDescription = "${brand.displayName} ending $last4, $holder, expires $expiry"
                stateDescription = if (frozen) "Frozen" else "Active"
            },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(theme.surfaceRaised)
                .border(1.dp, theme.lineStrong, shape)
                .padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VLBrandMark(brand, height = 22.dp, labelled = false)
                Spacer(Modifier.weight(1f))
                Text(if (frozen) "Frozen" else "Active", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                "\u2022\u2022\u2022\u2022 \u2022\u2022\u2022\u2022 \u2022\u2022\u2022\u2022 $last4",
                color = theme.ink,
                fontSize = VLTypography.title.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(VLSpace.s4.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Card holder", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    Text(holder, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Expires", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    Text(expiry, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (frozen) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.matchParentSize().clip(shape).background(theme.scrim.copy(alpha = VLOpacity.thumb)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    VLIconView(VLIcons.lock, tint = theme.ink, size = VLIcon.large.dp)
                    Text("Frozen \u00B7 tap to unfreeze", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
