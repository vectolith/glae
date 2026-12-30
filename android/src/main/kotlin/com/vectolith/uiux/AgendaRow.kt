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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Agenda row with a time column, event bar, title, location and a current highlight. */
@Composable
fun VLAgendaRow(
    modifier: Modifier = Modifier,
    time: String = "10:00",
    title: String = "Design review",
    location: String = "Room 2",
    current: Boolean = true,
    past: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .clickable(enabled = enabled, role = Role.Button) { onTap?.invoke() }
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$time, $title, $location" + if (current) ", now" else ""
            },
    ) {
        Text(
            time,
            color = if (current) theme.ink else theme.inkMuted,
            fontSize = VLTypography.body.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(52.dp),
        )
        Box(Modifier.width(3.dp).height(36.dp).clip(RoundedCornerShape(2.dp)).background(if (current) theme.accent else theme.line))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = if (past) theme.inkMuted else theme.ink,
                fontSize = VLTypography.body.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (past) TextDecoration.LineThrough else null,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                VLIconView(VLIcons.mapPin, tint = theme.inkMuted, size = VLIcon.small.dp)
                Text(location, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        if (current) {
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(theme.accent)
                    .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
            ) {
                Text("Now", color = theme.onAccent, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
