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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Uptime history strip: one bar per day coloured by status with an uptime figure and the selected
 *  day's state below. */
@Composable
fun VLUptimeBar(
    modifier: Modifier = Modifier,
    title: String = "Uptime \u00B7 30 days",
    uptime: String = "99.94%",
    days: List<Int> = listOf(0, 0, 0, 0, 0, 1, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf<Int?>(null) }
    fun tone(state: Int): Color = when (state) {
        2 -> theme.danger
        1 -> theme.inkMuted
        else -> theme.accent
    }
    fun stateLabel(state: Int): String = when (state) {
        2 -> "Down"
        1 -> "Degraded"
        else -> "Operational"
    }
    val detail = if (selected != null && selected!! < days.size) "Day ${selected!! + 1} \u00B7 ${stateLabel(days[selected!!])}" else "All systems normal"
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
            Text(uptime, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxWidth().height(44.dp),
        ) {
            days.forEachIndexed { index, state ->
                val isOn = selected == index
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp, max = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            selected = index
                            onSelect?.invoke(index)
                        }
                        .semantics { contentDescription = "Day ${index + 1}, ${stateLabel(state)}" },
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(if (isOn) 32.dp else 26.dp)
                            .alpha(if (isOn || selected == null) 1f else 0.45f)
                            .clip(RoundedCornerShape(VLRadius.small.dp))
                            .background(tone(state)),
                    )
                }
            }
        }
        Text(detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
    }
}
