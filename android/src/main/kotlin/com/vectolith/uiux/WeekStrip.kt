package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

/** Seven-day strip: weekday and date cells with a selected day, today marker and event dots. */
@Composable
fun VLWeekStrip(
    days: List<String>,
    dates: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    marked: List<Int> = emptyList(),
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        days.forEachIndexed { index, day ->
            val isOn = index == selectedIndex
            val hasEvent = marked.contains(index)
            val date = dates.getOrElse(index) { "" }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(VLRadius.large.dp))
                    .background(if (isOn) theme.accent else Color.Transparent)
                    .clickable(enabled = enabled, role = Role.Button) { onSelect(index) }
                    .padding(vertical = VLSpace.s2.dp)
                    .semantics {
                        contentDescription = "$day $date${if (hasEvent) ", has events" else ""}"
                        selected = isOn
                    },
            ) {
                Text(
                    day,
                    color = if (isOn) theme.onAccent else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    date,
                    color = if (isOn) theme.onAccent else theme.ink,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Box(
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (isOn) theme.onAccent else theme.ink)
                        .alpha(if (hasEvent) 1f else 0f),
                )
            }
        }
    }
}
