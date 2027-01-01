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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Kanban column: a titled glass column with a count against its work-in-progress limit, a collapse
 *  control, an add button and card content. */
@Composable
fun VLKanbanColumn(
    modifier: Modifier = Modifier,
    title: String = "In progress",
    count: Int = 3,
    limit: Int = 5,
    collapsed: Boolean = false,
    enabled: Boolean = true,
    onAdd: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalVLTheme.current
    var isCollapsed by remember { mutableStateOf(collapsed) }
    val atLimit = limit > 0 && count >= limit
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(VLSpace.s3.dp)
                .semantics { contentDescription = "$title column, $count of $limit cards" },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .border(1.dp, theme.line, RoundedCornerShape(50))
                        .padding(horizontal = VLSpace.s2.dp, vertical = 2.dp),
                ) {
                    Text(if (limit > 0) "$count/$limit" else "$count", color = if (atLimit) theme.danger else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                if (onAdd != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable(enabled = enabled, role = Role.Button) { onAdd() }
                            .semantics { contentDescription = "Add card to $title" },
                    ) {
                        VLIconView(VLIcons.add, tint = theme.ink, size = VLIcon.medium.dp)
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(enabled = enabled, role = Role.Button) { isCollapsed = !isCollapsed }
                        .semantics { contentDescription = if (isCollapsed) "Expand $title" else "Collapse $title" },
                ) {
                    VLIconView(if (isCollapsed) VLIcons.chevronRight else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
                }
            }
            if (!isCollapsed) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier.fillMaxWidth(),
                    content = content,
                )
            }
        }
    }
}
