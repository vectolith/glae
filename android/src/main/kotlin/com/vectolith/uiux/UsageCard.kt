package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.Modifier as Mod
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Usage meter card showing consumption against a limit with a progress bar, percentage and an upgrade action. */
@Composable
fun VLUsageCard(
    modifier: Modifier = Modifier,
    title: String = "Storage",
    used: Double = 6.4,
    limit: Double = 10.0,
    unit: String = "GB",
    actionTitle: String? = "Upgrade",
    loading: Boolean = false,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val fraction = if (limit > 0) (used / limit).coerceIn(0.0, 1.0) else 0.0
    val hot = fraction >= 0.9
    val percent = Math.round(fraction * 100).toInt()
    VLGlassSurface(
        VLGlassStyle.Surface,
        modifier.semantics(mergeDescendants = true) {
            contentDescription = "$title: $used of $limit $unit used, $percent percent"
        },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(String.format(java.util.Locale.US, "%.1f / %.1f %s", used, limit, unit), color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(theme.line)) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction.toFloat())
                        .clip(RoundedCornerShape(50))
                        .background(if (hot) theme.danger else theme.accent),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "$percent% used" + if (hot) " · almost full" else "",
                    color = if (hot) theme.danger else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    modifier = Modifier.weight(1f),
                )
                if (actionTitle != null && onAction != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.surfaceRaised)
                            .border(1.dp, theme.line, RoundedCornerShape(50))
                            .clickable(enabled = !loading, role = Role.Button, onClick = onAction)
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = actionTitle },
                    ) {
                        Text(if (loading) "Loading…" else actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
