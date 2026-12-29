package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Wheel-style hour and minute selector in a glass panel. */
@Composable
fun VLTimePicker(
    hour: Int,
    minute: Int,
    onChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    use24Hour: Boolean = true,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val pill = RoundedCornerShape(50)
    val hours = if (use24Hour) (0 until 24).toList() else (1..12).toList()
    val shownHour = if (use24Hour) hour else hour % 12.let { if (it == 0) 12 else it }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            Modifier.padding(VLSpace.s4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        ) {
            Wheel(hours, shownHour, "Hour", enabled, Modifier.weight(1f)) { v ->
                val h = if (use24Hour) v else (v % 12) + if (hour >= 12) 12 else 0
                onChange(h, minute)
            }
            Text(":", color = theme.inkMuted, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
            Wheel((0 until 60).toList(), minute, "Minute", enabled, Modifier.weight(1f)) { v ->
                onChange(hour, v)
            }
            if (!use24Hour) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(pill)
                        .background(theme.accent)
                        .clickable(enabled = enabled) { onChange((hour + 12) % 24, minute) }
                        .height(44.dp)
                        .width(52.dp)
                        .semantics { contentDescription = "AM or PM, currently " + if (hour < 12) "AM" else "PM" },
                ) {
                    Text(if (hour < 12) "AM" else "PM", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Wheel(
    values: List<Int>,
    selected: Int,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onPick: (Int) -> Unit,
) {
    val theme = LocalVLTheme.current
    val state = rememberLazyListState()
    val pill = RoundedCornerShape(50)
    LazyColumn(state = state, modifier = modifier.height(154.dp)) {
        items(values) { v ->
            val on = v == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(pill)
                    .background(if (on) theme.accent else Color.Transparent)
                    .clickable(enabled = enabled) { onPick(v) }
                    .semantics { contentDescription = "$label $v"; this.selected = on },
            ) {
                Text(
                    v.toString().padStart(2, '0'),
                    color = if (on) theme.onAccent else theme.ink,
                    fontSize = VLTypography.title.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
    LaunchedEffect(selected) {
        val index = values.indexOf(selected)
        if (index >= 0) state.animateScrollToItem(index)
    }
}
