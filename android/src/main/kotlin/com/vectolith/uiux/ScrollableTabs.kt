package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

/**
 * Horizontally scrolling tab strip: any number of tabs with an optional count badge on each, an
 * underline on the active tab and 44dp targets, scrolled into view when selected.
 */
@Composable
fun VLScrollableTabs(
    tabs: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    counts: List<String?> = emptyList(),
    disabled: Set<Int> = emptySet(),
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val state = rememberLazyListState()
    LaunchedEffect(selected) {
        if (tabs.isNotEmpty()) state.animateScrollToItem(selected.coerceIn(0, tabs.lastIndex))
    }
    LazyRow(
        state = state,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s6.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        itemsIndexed(tabs) { index, title ->
            val on = index == selected
            val off = disabled.contains(index)
            val active = enabled && !off
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .selectable(
                        selected = on,
                        onClick = { onSelect(index) },
                        enabled = active,
                        role = Role.Tab,
                    )
                    .alpha(if (active) 1f else VLOpacity.disabled)
                    .semantics {
                        contentDescription = title
                        this.selected = on
                    },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        title,
                        color = if (on) theme.ink else theme.inkMuted,
                        fontSize = 13.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                    val count = counts.getOrNull(index)
                    if (!count.isNullOrEmpty()) {
                        Text(
                            count,
                            color = if (on) theme.onAccent else theme.inkMuted,
                            fontSize = VLTypography.numeric.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (on) theme.accent else theme.surfaceRaised)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Box(Modifier.width(24.dp).height(VLStroke.underline.dp).background(if (on) theme.accent else Color.Transparent))
            }
        }
    }
}
