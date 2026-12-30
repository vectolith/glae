package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Person row with avatar, name, subtitle, presence dot, selection and a trailing action. */
@Composable
fun VLPersonRow(
    modifier: Modifier = Modifier,
    name: String = "Maya Rivera",
    subtitle: String = "@maya · Designer",
    online: Boolean = true,
    selected: Boolean = false,
    actionTitle: String? = null,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(selected) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(if (on) theme.surfaceRaised else Color.Transparent)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .padding(horizontal = VLSpace.s3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .weight(1f)
                .clickable(enabled = enabled, role = Role.Button) {
                    on = !on
                    onTap?.invoke()
                }
                .semantics {
                    contentDescription = "$name, $subtitle, " + if (online) "online" else "offline"
                    this.selected = on
                },
        ) {
            Box(contentAlignment = Alignment.BottomEnd, modifier = Modifier.size(40.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(theme.surfaceRaised).border(1.dp, theme.line, CircleShape),
                ) {
                    Text(name.take(1), color = theme.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (online) theme.accent else theme.inkFaint),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(subtitle, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
            }
        }
        if (actionTitle != null && onAction != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(50))
                    .clickable(enabled = enabled, role = Role.Button, onClick = onAction)
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "$actionTitle $name" },
            ) {
                Text(actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
