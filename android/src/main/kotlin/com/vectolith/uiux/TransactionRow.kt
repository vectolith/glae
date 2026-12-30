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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Transaction row with a category icon, merchant name, date and signed amount. */
@Composable
fun VLTransactionRow(
    modifier: Modifier = Modifier,
    title: String = "Coffee Lab",
    subtitle: String = "Today · 09:24",
    amount: String = "-$4.80",
    incoming: Boolean = false,
    pending: Boolean = false,
    icon: ImageVector = VLIcons.receipt,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .clickable(enabled = enabled, role = Role.Button) { onTap?.invoke() }
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp)
            .heightIn(min = 44.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$title, $subtitle, $amount" + if (pending) ", pending" else ""
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised),
        ) {
            VLIconView(icon, tint = if (incoming) theme.ink else theme.inkMuted, size = VLIcon.medium.dp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                amount,
                color = if (incoming) theme.ink else if (pending) theme.inkMuted else theme.inkBody,
                fontSize = VLTypography.body.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (pending) {
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(theme.surfaceRaised)
                        .padding(horizontal = VLSpace.s2.dp, vertical = 2.dp),
                ) {
                    Text("Pending", color = theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
