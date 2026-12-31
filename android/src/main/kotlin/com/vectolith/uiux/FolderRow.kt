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

/** Folder row with a disclosure chevron and nested items that expand and collapse. */
@Composable
fun VLFolderRow(
    modifier: Modifier = Modifier,
    name: String = "specs",
    count: Int = 12,
    children: List<String> = listOf("components/", "tokens/", "schemas/"),
    expanded: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var open by remember { mutableStateOf(expanded) }
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    open = !open
                    onToggle?.invoke(open)
                }
                .semantics { contentDescription = "$name folder, $count items, ${if (open) "expanded" else "collapsed"}" },
        ) {
            VLIconView(if (open) VLIcons.chevronDown else VLIcons.chevronRight, tint = theme.inkMuted, size = VLIcon.small.dp)
            VLIconView(VLIcons.folder, tint = theme.ink, size = VLIcon.small.dp)
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("$count items", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        if (open) {
            children.forEach { child ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(start = 32.dp),
                ) {
                    Text(child, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                }
            }
        }
    }
}
