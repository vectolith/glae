package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

/** Weekly streak calendar: a row of day tiles marking active days and today, with the running
 *  streak count; tap a day to select it. */
@Composable
fun VLStreakCalendar(
    modifier: Modifier = Modifier,
    days: List<String> = listOf("M", "T", "W", "T", "F", "S", "S"),
    activeDays: List<Int> = listOf(0, 1, 2, 3, 4),
    today: Int = 4,
    streak: Int = 5,
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf<Int?>(null) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .border(1.dp, theme.line, RoundedCornerShape(VLRadius.card.dp))
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.fire, tint = theme.ink, size = VLIcon.medium.dp)
            Text("$streak day streak", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("This week", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), verticalAlignment = Alignment.CenterVertically) {
            days.forEachIndexed { index, label ->
                val isActive = activeDays.contains(index)
                val isSelected = selected == index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = enabled, role = Role.Button) {
                            selected = index
                            onSelect?.invoke(index)
                        }
                        .semantics {
                            contentDescription = "$label${if (isActive) ", active" else ", rest day"}${if (index == today) ", today" else ""}"
                            this.selected = isSelected
                        },
                ) {
                    Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isActive) theme.accent else theme.surfaceRaised),
                        ) {
                            if (isActive) {
                                VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
                            } else {
                                Box(Modifier.size(4.dp).clip(CircleShape).background(theme.line))
                            }
                        }
                        if (index == today) {
                            Box(Modifier.size(38.dp).clip(CircleShape).border(VLStroke.underline.dp, theme.lineStrong, CircleShape))
                        }
                    }
                }
            }
        }
    }
}
