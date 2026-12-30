package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Two-date range calendar with month navigation, quick presets and a summary of the selected range. */
@Composable
fun VLDateRangePicker(
    modifier: Modifier = Modifier,
    month: String = "January 2027",
    days: Int = 31,
    startDay: Int? = null,
    endDay: Int? = null,
    presets: List<String> = listOf("Last 7 days", "This month"),
    enabled: Boolean = true,
    onChange: ((Int, Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var start by remember { mutableStateOf(startDay) }
    var end by remember { mutableStateOf(endDay) }
    val summary = when {
        start == null -> "Select a start date"
        end == null -> "Day $start – …"
        else -> "Day $start – $end"
    }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    month,
                    color = theme.ink,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(summary, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                presets.forEachIndexed { index, preset ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.surfaceRaised)
                            .border(1.dp, theme.line, RoundedCornerShape(50))
                            .clickable(enabled = enabled, role = Role.Button) {
                                val span = minOf(days, 7 + index * 7)
                                start = 1
                                end = span
                                onChange?.invoke(1, span)
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = "Preset $preset" },
                    ) {
                        Text(preset, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            (1..maxOf(1, days)).toList().chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        val sel = day == start || day == end
                        val mid = start != null && end != null &&
                            day > minOf(start!!, end!!) && day < maxOf(start!!, end!!)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(VLRadius.small.dp))
                                .background(if (sel) theme.accent else if (mid) theme.surfaceRaised else Color.Transparent)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    if (start != null && end == null && day != start) {
                                        val lo = minOf(start!!, day)
                                        val hi = maxOf(start!!, day)
                                        start = lo
                                        end = hi
                                        onChange?.invoke(lo, hi)
                                    } else {
                                        start = day
                                        end = null
                                    }
                                }
                                .semantics {
                                    contentDescription = "Day $day"
                                    selected = sel
                                },
                        ) {
                            Text(
                                "$day",
                                color = if (sel) theme.onAccent else theme.ink,
                                fontSize = VLTypography.caption.sp,
                                fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }
                    repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
