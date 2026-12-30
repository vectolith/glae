package com.vectolith.uiux

import androidx.compose.foundation.background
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

/** Read receipt: message delivery state with check marks, timestamp and a tap to cycle state. */
@Composable
fun VLReadReceipt(
    modifier: Modifier = Modifier,
    status: String = "Read",
    time: String = "09:41",
    enabled: Boolean = true,
    onTap: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val states = listOf("Sent", "Delivered", "Read")
    var current by remember { mutableStateOf(status) }
    val index = states.indexOfFirst { it.equals(current, ignoreCase = true) }.let { if (it < 0) states.size - 1 else it }
    val icon = when {
        index >= 2 -> VLIcons.verified
        index == 1 -> VLIcons.checkCircle
        else -> VLIcons.check
    }
    val shape = RoundedCornerShape(50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(theme.surfaceRaised)
            .clickable(enabled = enabled, role = Role.Button) {
                val next = states[(index + 1) % states.size]
                current = next
                onTap?.invoke(next)
            }
            .padding(horizontal = VLSpace.s3.dp)
            .semantics { contentDescription = "$current at $time" },
    ) {
        Text(time, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        VLIconView(icon, tint = if (index >= 2) theme.ink else theme.inkMuted, size = VLIcon.small.dp)
        Text(current, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
    }
}
