package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Sortable table: a header row whose columns toggle ascending and descending order with a sort
 * chevron, hairlines between rows, an optional selected row and an empty state.
 */
@Composable
fun VLTable(
    columns: List<String>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
    selectable: Boolean = false,
    emptyMessage: String = "Nothing to show",
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var sortColumn by remember { mutableStateOf(-1) }
    var ascending by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf(-1) }
    val order = remember(rows, sortColumn, ascending) {
        if (sortColumn < 0) rows.indices.toList()
        else rows.indices.sortedWith { a, b ->
            val left = rows[a].getOrElse(sortColumn) { "" }
            val right = rows[b].getOrElse(sortColumn) { "" }
            val ln = left.toDoubleOrNull()
            val rn = right.toDoubleOrNull()
            val cmp = if (ln != null && rn != null) ln.compareTo(rn) else left.compareTo(right, ignoreCase = true)
            if (ascending) cmp else -cmp
        }
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(Modifier.fillMaxWidth()) {
            columns.forEachIndexed { index, name ->
                val active = sortColumn == index
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            if (active) {
                                if (ascending) ascending = false else sortColumn = -1
                            } else {
                                sortColumn = index
                                ascending = true
                            }
                        }
                        .semantics {
                            contentDescription = "Sort by $name"
                            stateDescription = if (active) (if (ascending) "Ascending" else "Descending") else "Unsorted"
                        }
                        .padding(horizontal = VLSpace.s3.dp),
                ) {
                    Text(
                        name,
                        color = if (active) theme.ink else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                    if (active) Text(if (ascending) "\u25B2" else "\u25BC", color = theme.ink, fontSize = 9.sp)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
        if (rows.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp)) {
                Text(emptyMessage, color = theme.inkMuted, fontSize = VLTypography.body.sp)
            }
        } else {
            order.forEach { index ->
                val on = selectable && selected == index
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (on) theme.surfaceRaised else Color.Transparent)
                        .clickable(enabled = selectable && enabled, role = Role.Button) { selected = if (on) -1 else index }
                        .semantics { this.selected = on },
                ) {
                    columns.forEachIndexed { column, _ ->
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp).padding(horizontal = VLSpace.s3.dp),
                        ) {
                            Text(
                                rows[index].getOrElse(column) { "" },
                                color = if (column == 0) theme.ink else theme.inkBody,
                                fontSize = VLTypography.numeric.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
            }
        }
    }
}
