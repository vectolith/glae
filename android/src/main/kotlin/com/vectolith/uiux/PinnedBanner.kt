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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pinned message banner: a push-pin icon, the pinned note on one line that expands to the full text
 *  on tap and collapses again. */
@Composable
fun VLPinnedBanner(
    modifier: Modifier = Modifier,
    title: String = "Pinned message",
    message: String = "Meet at the north gate at 6, bring the projector",
    expandedInitially: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var expanded by remember { mutableStateOf(expandedInitially) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .clickable(enabled = enabled, role = Role.Button) {
                expanded = !expanded
                onToggle?.invoke(expanded)
            }
            .padding(VLSpace.s3.dp)
            .semantics {
                contentDescription = "$title: $message"
                stateDescription = if (expanded) "Expanded" else "Collapsed"
            },
    ) {
        VLIconView(VLIcons.pushPin, tint = theme.accent, size = VLIcon.medium.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = theme.accent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            Text(
                message,
                color = theme.inkBody,
                fontSize = VLTypography.caption.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        VLIconView(if (expanded) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
    }
}
