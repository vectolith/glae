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

/** Balance card with an account label, a large balance, a hide/show toggle and a change indicator. */
@Composable
fun VLBalanceCard(
    modifier: Modifier = Modifier,
    label: String = "Main balance",
    amount: String = "$4,280.50",
    change: String = "+2.4% this month",
    up: Boolean = true,
    hiddenInitially: Boolean = false,
    enabled: Boolean = true,
    onToggleHidden: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var hidden by remember { mutableStateOf(hiddenInitially) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            ) {
                VLIconView(VLIcons.wallet, tint = theme.inkMuted, size = VLIcon.medium.dp)
                Text(
                    label,
                    color = theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            hidden = !hidden
                            onToggleHidden?.invoke(hidden)
                        }
                        .semantics {
                            contentDescription = if (hidden) "Show balance" else "Hide balance"
                            this.selected = hidden
                        },
                ) {
                    VLIconView(
                        if (hidden) VLIcons.visibilityOff else VLIcons.visibility,
                        tint = theme.ink,
                        size = VLIcon.large.dp,
                    )
                }
            }
            Text(
                if (hidden) "••••••" else amount,
                color = theme.ink,
                fontSize = (VLTypography.title + 8).sp,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            ) {
                VLIconView(
                    if (up) VLIcons.trendingUp else VLIcons.arrowDownRight,
                    tint = if (up) theme.ink else theme.danger,
                    size = VLIcon.small.dp,
                )
                Text(
                    change,
                    color = if (up) theme.inkBody else theme.danger,
                    fontSize = VLTypography.caption.sp,
                )
            }
        }
    }
}
