package com.vectolith.uiux
import androidx.compose.ui.unit.Dp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Data grid: a pinned header row over vertically scrollable rows on a shared column grid, numeric
 * alignment for value columns, a selectable cell highlight and hairlines on every edge.
 */
@Composable
fun VLDataGrid(
    columns: List<String>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
    height: Dp = 240.dp,
    compact: Boolean = false,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val rowHeight = if (compact) 36.dp else 44.dp
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(Modifier.fillMaxWidth()) {
            columns.forEachIndexed { column, name ->
                Box(
                    contentAlignment = if (column == 0) Alignment.CenterStart else Alignment.CenterEnd,
                    modifier = Modifier.weight(1f).heightIn(min = rowHeight).padding(horizontal = VLSpace.s2.dp),
                ) {
                    Text(name, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(theme.lineStrong))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            rows.forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth()) {
                    columns.forEachIndexed { column, name ->
                        val key = rowIndex to column
                        val on = selected == key
                        val value = row.getOrElse(column) { "" }
                        Box(
                            contentAlignment = if (column == 0) Alignment.CenterStart else Alignment.CenterEnd,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = rowHeight)
                                .background(if (on) theme.surfaceRaised else Color.Transparent)
                                .clickable(enabled = enabled, role = Role.Button) { selected = if (on) null else key }
                                .semantics {
                                    contentDescription = "$name, $value"
                                    this.selected = on
                                }
                                .padding(horizontal = VLSpace.s2.dp),
                        ) {
                            Text(
                                value,
                                color = if (on) theme.ink else theme.inkBody,
                                fontSize = VLTypography.numeric.sp,
                                fontFamily = FontFamily.Monospace,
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
