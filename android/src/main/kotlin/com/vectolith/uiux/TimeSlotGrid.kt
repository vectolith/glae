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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Grid of available meeting time slots with selected and unavailable states. */
@Composable
fun VLTimeSlotGrid(
    modifier: Modifier = Modifier,
    slots: List<String> = listOf("09:00", "09:30", "10:00", "10:30", "11:00", "11:30"),
    selected: String = "10:00",
    unavailable: List<String> = listOf("09:30"),
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var pick by remember { mutableStateOf(selected) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        slots.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { slot ->
                    val off = unavailable.contains(slot)
                    val active = slot == pick
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(VLRadius.medium.dp))
                            .background(if (active) theme.accent else theme.surfaceRaised)
                            .clickable(enabled = enabled && !off, role = Role.Button) {
                                pick = slot
                                onSelect?.invoke(slot)
                            }
                            .alpha(if (off) 0.55f else 1f)
                            .semantics {
                                contentDescription = if (off) "$slot, unavailable" else slot
                                this.selected = active
                            },
                    ) {
                        Text(
                            slot,
                            color = if (active) theme.onAccent else if (off) theme.inkFaint else theme.ink,
                            fontSize = VLTypography.body.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                if (row.size < 3) {
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
