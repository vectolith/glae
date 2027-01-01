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

/** Bundle offer card: the items grouped in a deal, the bundle total and saving, and an add button
 *  that switches to an added state. */
@Composable
fun VLBundleCard(
    modifier: Modifier = Modifier,
    title: String = "Frequently bought together",
    items: List<String> = listOf("Glass tumbler", "Pour-over kettle", "Filter pack"),
    total: String = "$64.00",
    saving: String = "Save $8.00",
    enabled: Boolean = true,
    onAdd: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var added by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        if (items.isEmpty()) {
            Text("No items in this bundle", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        } else {
            items.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier.heightIn(min = 28.dp).fillMaxWidth(),
                ) {
                    VLIconView(VLIcons.check, tint = theme.accent, size = VLIcon.small.dp)
                    Text(item, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 1, modifier = Modifier.weight(1f))
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(total, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                if (saving.isNotEmpty()) {
                    Text(saving, color = theme.accent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (added) theme.surfaceRaised else theme.accent)
                    .border(1.dp, if (added) theme.line else theme.accent, RoundedCornerShape(50))
                    .clickable(enabled = enabled, role = Role.Button) {
                        added = true
                        onAdd?.invoke()
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = if (added) "Bundle added" else "Add bundle to cart" },
            ) {
                VLIconView(if (added) VLIcons.check else VLIcons.add, tint = if (added) theme.ink else theme.onAccent, size = VLIcon.small.dp)
                Text(if (added) "Added" else "Add bundle", color = if (added) theme.ink else theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
