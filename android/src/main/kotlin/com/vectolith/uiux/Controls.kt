package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Horizontal range track with a white fill and a round thumb. */
@Composable
fun VLSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    label: String? = null,
    valueLabel: String? = null,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
) {
    Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
        if (label != null || valueLabel != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (label != null) Text(label, color = VLColor.white, fontSize = VLTypography.body.sp)
                Spacer(Modifier.weight(1f))
                if (valueLabel != null) Text(valueLabel, color = VLColor.mute, fontSize = VLTypography.caption.sp)
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = VLColor.white,
                activeTrackColor = VLColor.white,
                inactiveTrackColor = VLColor.line,
            ),
        )
    }
}

/** Minus and plus glass buttons around a numeric value for small step changes. */
@Composable
fun VLStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    title: String? = null,
    range: IntRange = 0..99,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
        if (title != null) {
            Text(title, color = VLColor.white, fontSize = VLTypography.body.sp)
            Spacer(Modifier.weight(1f))
        }
        VLStepButton(Icons.Filled.Remove, enabled = value > range.first) {
            onValueChange((value - 1).coerceAtLeast(range.first))
        }
        Text(
            value.toString(),
            color = VLColor.white,
            fontSize = VLTypography.body.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(24.dp),
            textAlign = TextAlign.Center,
        )
        VLStepButton(Icons.Filled.Add, enabled = value < range.last) {
            onValueChange((value + 1).coerceAtMost(range.last))
        }
    }
}

@Composable
private fun VLStepButton(icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, VLColor.line, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Icon(icon, contentDescription = null, tint = VLColor.white, modifier = Modifier.size(VLIcon.medium.dp))
    }
}

/** Pill track of options with one active segment filled white. */
@Composable
fun VLSegmentedControl(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(VLColor.surface2)
            .border(1.dp, VLColor.line, CircleShape)
            .padding(3.dp),
    ) {
        items.forEachIndexed { index, title ->
            val active = index == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (active) VLColor.white else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 7.dp),
            ) {
                Text(
                    title,
                    color = if (active) VLColor.black else VLColor.mute,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** Glass search field with a magnifier, a clear control and a cancel action while editing. */
@Composable
fun VLSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Search",
    onCancel: (() -> Unit)? = null,
) {
    VLGlassSurface(VLGlassStyle.Pill, Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = VLColor.mute, modifier = Modifier.size(15.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(color = VLColor.white, fontSize = 14.sp),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(placeholder, color = VLColor.mute, fontSize = 14.sp)
                    inner()
                },
            )
            if (value.isNotEmpty()) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Clear",
                    tint = VLColor.mute,
                    modifier = Modifier.size(15.dp).clickable {
                        onValueChange("")
                        onCancel?.invoke()
                    },
                )
            }
        }
    }
}

/** Glass date row and month grid: the chosen day is filled white. */
@Composable
fun VLDatePicker(
    title: String,
    dateLabel: String,
    monthLabel: String,
    days: List<Int?>,
    selected: Int?,
    onSelect: (Int) -> Unit,
    today: Int? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp), modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = VLColor.body, fontSize = VLTypography.body.sp)
            Spacer(Modifier.weight(1f))
            Text(dateLabel, color = VLColor.white, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(monthLabel, color = VLColor.white, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { symbol ->
                    Text(
                        symbol,
                        color = VLColor.mute,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            days.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    week.forEach { day ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.weight(1f).height(30.dp),
                        ) {
                            if (day != null) {
                                val isSelected = day == selected
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) VLColor.white else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (day == today && !isSelected) VLColor.line else Color.Transparent,
                                            CircleShape,
                                        )
                                        .clickable { onSelect(day) },
                                ) {
                                    Text(
                                        day.toString(),
                                        color = if (isSelected) VLColor.black else if (day == today) VLColor.white else VLColor.body,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }
                    }
                    repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
