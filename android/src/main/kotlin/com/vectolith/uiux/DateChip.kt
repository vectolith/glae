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

/** Date chip: compact day tile with weekday, day number and month, selectable as a date picker. */
@Composable
fun VLDateChip(
    modifier: Modifier = Modifier,
    weekday: String = "Sat",
    day: String = "4",
    month: String = "Jan",
    selected: Boolean = false,
    enabled: Boolean = true,
    onSelect: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isSelected by remember { mutableStateOf(selected) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .width(56.dp)
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(if (isSelected) theme.accent else theme.surface)
            .border(1.dp, if (isSelected) theme.accent else theme.line, shape)
            .clickable(enabled = enabled, role = Role.Button) {
                isSelected = !isSelected
                onSelect?.invoke(isSelected)
            }
            .padding(vertical = VLSpace.s1.dp)
            .semantics {
                contentDescription = "$weekday $month $day"
                this.selected = isSelected
            },
    ) {
        Text(weekday.uppercase(), color = if (isSelected) theme.onAccent else theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
        Text(day, color = if (isSelected) theme.onAccent else theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
        Text(month, color = if (isSelected) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp)
    }
}
