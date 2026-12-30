package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Settings row with an optional glyph tile, detail line, value, toggle or chevron accessory. */
@Composable
fun VLSettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    icon: String = "",
    value: String? = null,
    destructive: Boolean = false,
    showsChevron: Boolean = true,
    checked: Boolean? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onTap: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled && onTap != null, role = Role.Button) { onTap?.invoke() }
            .padding(horizontal = VLSpace.s4.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        if (icon.isNotEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp)),
            ) {
                Text(icon, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = if (destructive) theme.danger else theme.ink,
                fontSize = VLTypography.body.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (detail != null) {
                Text(
                    detail,
                    color = theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (value != null) {
            Text(
                value,
                color = theme.inkMuted,
                fontSize = VLTypography.caption.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (checked != null && onCheckedChange != null) {
            val isOn = checked
            Box(
                contentAlignment = if (isOn) Alignment.CenterEnd else Alignment.CenterStart,
                modifier = Modifier
                    .size(width = 52.dp, height = 44.dp)
                    .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!isOn) }
                    .semantics {
                        contentDescription = title
                        stateDescription = if (isOn) "On" else "Off"
                    },
            ) {
                Box(
                    Modifier
                        .size(width = 46.dp, height = 28.dp)
                        .clip(CircleShape)
                        .background(if (isOn) theme.accent else theme.lineStrong),
                )
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (isOn) theme.onAccent else theme.ink),
                )
            }
        } else if (showsChevron && onTap != null) {
            Text("\u203A", color = theme.inkMuted, fontSize = 18.sp)
        }
    }
}
