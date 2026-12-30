package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

/** Horizontal row of filter chips with counts, single selection and a clear-all action. */
@Composable
fun VLFilterBar(
    modifier: Modifier = Modifier,
    labels: List<String> = listOf("All", "Open", "Closed"),
    counts: List<Int> = emptyList(),
    selected: Int = 0,
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        labels.forEachIndexed { index, label ->
            val on = index == selected
            val count = counts.getOrNull(index)
            val shape = RoundedCornerShape(50)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(shape)
                    .background(if (on) theme.accent else theme.surfaceRaised)
                    .border(1.dp, if (on) Color.Transparent else theme.line, shape)
                    .clickable(enabled = enabled, role = Role.Button) { onSelect?.invoke(index) }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics {
                        contentDescription = if (count != null) "$label, $count items" else label
                        this.selected = on
                    },
            ) {
                Text(
                    label,
                    color = if (on) theme.onAccent else theme.ink,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (count != null) {
                    Text(
                        "$count",
                        color = if (on) theme.onAccent.copy(alpha = 0.75f) else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                    )
                }
            }
        }
    }
}
