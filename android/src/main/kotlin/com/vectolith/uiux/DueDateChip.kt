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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Due date chip: calendar icon, due date and relative status that toggles done when tapped. */
@Composable
fun VLDueDateChip(
    modifier: Modifier = Modifier,
    date: String = "Jan 4",
    label: String = "Due soon",
    urgent: Boolean = true,
    done: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isDone by remember { mutableStateOf(done) }
    val shape = RoundedCornerShape(50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (isDone) theme.accent else theme.surfaceRaised)
            .border(1.dp, if (urgent && !isDone) theme.danger else theme.line, shape)
            .clickable(enabled = enabled, role = Role.Button) {
                isDone = !isDone
                onToggle?.invoke(isDone)
            }
            .padding(horizontal = VLSpace.s3.dp)
            .semantics {
                contentDescription = "$date, ${if (isDone) "done" else label}"
                this.selected = isDone
            },
    ) {
        VLIconView(
            if (isDone) VLIcons.checkCircle else VLIcons.calendar,
            tint = if (isDone) theme.onAccent else if (urgent) theme.danger else theme.ink,
            size = VLIcon.small.dp,
        )
        Text(date, color = if (isDone) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Text(if (isDone) "Done" else label, color = if (isDone) theme.onAccent else if (urgent) theme.danger else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
    }
}
