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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Weekly availability grid: one toggle per day and time slot with a header of days and a live count
 *  of open slots. */
@Composable
fun VLAvailabilityGrid(
    modifier: Modifier = Modifier,
    days: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri"),
    slots: List<String> = listOf("9:00", "10:00", "11:00", "13:00", "14:00", "15:00"),
    available: List<Boolean> = listOf(true, true, false, true, false, true, false, true, true, true, true, true, true, false, false, false, true, true, true, true, true, false, true, true, false, false, true, false, true, true),
    enabled: Boolean = true,
    onToggle: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val cells = remember { mutableStateListOf<Boolean>().apply { addAll(available) } }
    val openCount = cells.count { it }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val cellShape = RoundedCornerShape(VLRadius.small.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Text("$openCount slots open this week", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(44.dp))
            days.forEach { day ->
                Text(day, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        slots.forEachIndexed { slot, label ->
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium, modifier = Modifier.width(44.dp))
                days.forEachIndexed { day, name ->
                    val index = slot * days.size + day
                    val isOn = index < cells.size && cells[index]
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                if (index < cells.size) cells[index] = !cells[index]
                                onToggle?.invoke(index)
                            }
                            .semantics { contentDescription = "$name $label, ${if (isOn) "Available" else "Unavailable"}" },
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(cellShape)
                                .background(if (isOn) theme.accent else theme.surfaceRaised)
                                .border(1.dp, if (isOn) theme.accent else theme.line, cellShape),
                        )
                    }
                }
            }
        }
    }
}
