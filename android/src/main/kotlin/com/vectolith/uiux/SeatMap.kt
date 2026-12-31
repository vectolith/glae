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

/** Seat map: rows of seats across an aisle with taken seats disabled, the selected seat highlighted
 *  and a live seat readout. */
@Composable
fun VLSeatMap(
    modifier: Modifier = Modifier,
    rows: Int = 8,
    letters: List<String> = listOf("A", "B", "C", "D", "E", "F"),
    aisleAfter: Int = 3,
    taken: List<String> = listOf("1A", "2C", "3B", "4A", "5F", "6C", "7D", "8B"),
    selected: String = "4D",
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(selected) }
    fun stateOf(id: String): String = when {
        taken.contains(id) -> "taken"
        current == id -> "selected"
        else -> "available"
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val seatShape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            letters.forEachIndexed { index, letter ->
                if (index == aisleAfter) Spacer(Modifier.width(16.dp))
                Text(letter, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.width(44.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (row in 1..rows.coerceAtLeast(1)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    letters.forEachIndexed { index, letter ->
                        if (index == aisleAfter) Spacer(Modifier.width(16.dp))
                        val id = "$row$letter"
                        val state = stateOf(id)
                        val isTaken = state == "taken"
                        val isOn = state == "selected"
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(seatShape)
                                .background(if (isOn) theme.accent else theme.surfaceRaised)
                                .border(1.dp, if (isOn) theme.accent else theme.line, seatShape)
                                .clickable(enabled = enabled && !isTaken, role = Role.Button) {
                                    current = id
                                    onSelect?.invoke(id)
                                }
                                .semantics { contentDescription = "Seat $id, $state" },
                        ) {
                            Text(letter, color = if (isOn) theme.onAccent else if (isTaken) theme.inkFaint else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        Text(
            if (current.isEmpty()) "Pick a seat" else "Seat $current",
            color = if (current.isEmpty()) theme.inkMuted else theme.ink,
            fontSize = VLTypography.caption.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = VLSpace.s1.dp),
        )
    }
}
