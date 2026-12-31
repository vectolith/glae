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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Task row with a checkbox, title, due date and priority indicator. */
@Composable
fun VLTaskRow(
    modifier: Modifier = Modifier,
    title: String = "Review component specs",
    due: String = "Due today",
    priority: String = "High",
    overdue: Boolean = false,
    done: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var checked by remember { mutableStateOf(done) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled || checked) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s1.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    checked = !checked
                    onToggle?.invoke(checked)
                }
                .semantics {
                    contentDescription = if (checked) "Mark $title not done" else "Mark $title done"
                    this.selected = checked
                },
        ) {
            VLIconView(if (checked) VLIcons.record else VLIcons.radioOutline, tint = if (checked) theme.accent else theme.inkMuted, size = VLIcon.large.dp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = if (checked) theme.inkMuted else theme.ink,
                fontSize = VLTypography.body.sp,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
            )
            Text(
                due,
                color = if (overdue && !checked) theme.danger else theme.inkMuted,
                fontSize = VLTypography.caption.sp,
            )
        }
        Box(
            Modifier.clip(RoundedCornerShape(50)).background(if (overdue && !checked) theme.danger else theme.surfaceRaised)
                .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
        ) {
            Text(
                priority,
                color = if (overdue && !checked) theme.onDanger else theme.inkBody,
                fontSize = (VLTypography.caption - 1).sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
