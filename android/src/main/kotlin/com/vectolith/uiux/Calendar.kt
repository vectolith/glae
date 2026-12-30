package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

/** Month grid with one selected day filled white and today outlined. */
@Composable
fun VLCalendar(
    selection: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    month: YearMonth = YearMonth.from(selection),
    enabledRange: ClosedRange<LocalDate>? = null,
) {
    val theme = LocalVLTheme.current
    var shown by remember(month) { mutableStateOf(month) }
    val labels = listOf("S", "M", "T", "W", "T", "F", "S")
    VLGlassSurface(VLGlassStyle.Surface, modifier.fillMaxWidth()) {
        Column(Modifier.padding(VLSpace.s4.dp), verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VLBareIconButton("chevron_left", "Previous month") { shown = shown.minusMonths(1) }
                Text("${shown.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${shown.year}",
                    color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).semantics { heading() }, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                VLBareIconButton("chevron_right", "Next month") { shown = shown.plusMonths(1) }
            }
            Row(Modifier.fillMaxWidth()) {
                labels.forEach { l -> Text(l, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f)) }
            }
            val first = shown.atDay(1)
            val lead = first.dayOfWeek.value % 7
            val days = shown.lengthOfMonth()
            var day = 1
            while (day <= days) {
                Row(Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val index = (day - 1) + lead
                        if (col < lead || day > days) {
                            Spacer(Modifier.weight(1f).height(36.dp))
                        } else {
                            val date = shown.atDay(day)
                            val isSelected = date == selection
                            val today = date == LocalDate.now()
                            val enabled = enabledRange?.let { date in it } ?: true
                            Box(Modifier.weight(1f).height(44.dp).clip(CircleShape)
                                .background(if (isSelected) theme.accent else Color.Transparent)
                                .then(if (today && !isSelected) Modifier.border(1.dp, theme.lineStrong, CircleShape) else Modifier)
                                .clickable(enabled = enabled) { onSelect(date) }
                                .semantics { contentDescription = date.toString(); this.selected = isSelected },
                                contentAlignment = Alignment.Center) {
                                Text("$day", color = if (isSelected) theme.onAccent else theme.ink,
                                    fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                            }
                            day++
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VLBareIconButton(label: String, description: String, onClick: () -> Unit) {
    val theme = LocalVLTheme.current
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick)
        .semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Text(if (label == "chevron_left") "\u2039" else "\u203a", color = theme.ink, fontSize = 20.sp)
    }
}
