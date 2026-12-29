package com.vectolith.uiux

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** One step in a breadcrumb trail. */
data class VLBreadcrumbItem(val title: String, val id: String = title)

/** Horizontal path trail ending in the current page. */
@Composable
fun VLBreadcrumb(
    items: List<VLBreadcrumbItem>,
    modifier: Modifier = Modifier,
    onSelect: (VLBreadcrumbItem) -> Unit = {},
) {
    val theme = LocalVLTheme.current
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .semantics { contentDescription = "Breadcrumb" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
    ) {
        items.forEachIndexed { index, item ->
            val current = index == items.size - 1
            if (index > 0) {
                Text("\u203a", color = theme.inkMuted, fontSize = VLIcon.small.sp)
            }
            Text(
                item.title,
                color = if (current) theme.ink else theme.inkBody,
                fontSize = VLTypography.caption.sp,
                fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier
                    .clickable(enabled = !current) { onSelect(item) }
                    .heightIn(min = 44.dp)
                    .padding(horizontal = VLSpace.s2.dp)
                    .semantics {
                        contentDescription = if (current) item.title + ", current page" else "Go to " + item.title
                        this.selected = current
                    },
            )
        }
    }
}
