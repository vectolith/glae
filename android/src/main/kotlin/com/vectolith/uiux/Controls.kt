package com.vectolith.uiux
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import java.time.YearMonth
import java.time.LocalDate

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Horizontal range track with a white fill and a round thumb, drawn in the black and white palette:
 * a 44dp touch target, tap and drag to set, a focus ring and adjustable accessibility semantics.
 */
@Composable
fun VLSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    valueLabel: String? = null,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val span = (range.endInclusive - range.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - range.start) / span).coerceIn(0f, 1f)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val description = label ?: "Slider"
    val readout = valueLabel ?: String.format("%.2f", value)
    val density = LocalDensity.current
    val thumbPx = with(density) { 22.dp.toPx() }

    fun setFromX(x: Float, width: Float) {
        val usable = (width - thumbPx).coerceAtLeast(1f)
        val f = ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
        currentOnValueChange(range.start + f * span)
    }

    Column(modifier.fillMaxWidth().alpha(if (enabled) 1f else VLOpacity.disabled)) {
        if (label != null || valueLabel != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (label != null) Text(label, color = theme.ink, fontSize = VLTypography.body.sp)
                Spacer(Modifier.weight(1f))
                if (valueLabel != null) Text(valueLabel, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .focusable(enabled = enabled, interactionSource = interaction)
                .then(if (focused) Modifier.border(VLFocus.width.dp, theme.accent, RoundedCornerShape(12.dp)) else Modifier)
                .pointerInput(enabled, range) {
                    if (enabled) {
                        detectDragGestures(
                            onDragStart = { position -> setFromX(position.x, size.width.toFloat()) },
                            onDrag = { change, _ -> setFromX(change.position.x, size.width.toFloat()) },
                        )
                    }
                }
                .pointerInput(enabled, range) {
                    if (enabled) {
                        detectTapGestures { position -> setFromX(position.x, size.width.toFloat()) }
                    }
                }
                .semantics {
                    contentDescription = description
                    stateDescription = readout
                    progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                    if (enabled) {
                        setProgress { target ->
                            currentOnValueChange(target.coerceIn(range.start, range.endInclusive))
                            true
                        }
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val thumb = 22.dp.toPx()
                val usable = (size.width - thumb).coerceAtLeast(1f)
                val cy = size.height / 2f
                val track = 4.dp.toPx()
                val radius = CornerRadius(track / 2f, track / 2f)
                drawRoundRect(
                    color = theme.line,
                    topLeft = Offset(0f, cy - track / 2f),
                    size = Size(size.width, track),
                    cornerRadius = radius,
                )
                drawRoundRect(
                    color = theme.ink,
                    topLeft = Offset(0f, cy - track / 2f),
                    size = Size(fraction * size.width, track),
                    cornerRadius = radius,
                )
                drawCircle(
                    color = theme.ink,
                    radius = thumb / 2f,
                    center = Offset(thumb / 2f + fraction * usable, cy),
                )
            }
        }
    }
}

/**
 * Minus and plus glass buttons around a numeric value for small step changes, on 44dp targets with
 * labelled step controls and a readable value.
 */
@Composable
fun VLStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    range: IntRange = 0..99,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        if (title != null) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp)
            Spacer(Modifier.weight(1f))
        }
        VLStepButton(VLIcons.remove, contentDescription = "Decrease ${title ?: "value"}", enabled = enabled && value > range.first) {
            onValueChange((value - 1).coerceAtLeast(range.first))
        }
        Text(
            value.toString(),
            color = theme.ink,
            fontSize = VLTypography.body.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(28.dp).semantics { contentDescription = "Value $value" },
            textAlign = TextAlign.Center,
        )
        VLStepButton(VLIcons.add, contentDescription = "Increase ${title ?: "value"}", enabled = enabled && value < range.last) {
            onValueChange((value + 1).coerceAtMost(range.last))
        }
    }
}

@Composable
private fun VLStepButton(icon: ImageVector, contentDescription: String, enabled: Boolean, onClick: () -> Unit) {
    val theme = LocalVLTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(theme.ink.copy(alpha = 0.08f))
            .border(1.dp, theme.line, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics { this.contentDescription = contentDescription },
    ) {
        Icon(icon, contentDescription = null, tint = theme.ink, modifier = Modifier.size(VLIcon.medium.dp))
    }
}

/**
 * Pill track of options with one active segment filled white: 44dp targets, tab semantics with
 * selected state, pressed feedback and disabled state.
 */
@Composable
fun VLSegmentedControl(
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(theme.surfaceRaised)
            .border(1.dp, theme.line, RoundedCornerShape(50))
            .padding(3.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        items.forEachIndexed { index, title ->
            val active = index == selected
            val interaction = remember { MutableInteractionSource() }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) theme.accent else Color.Transparent)
                    .selectable(
                        selected = active,
                        onClick = { onSelect(index) },
                        enabled = enabled,
                        role = Role.Tab,
                        interactionSource = interaction,
                        indication = null,
                    )
                    .semantics {
                        contentDescription = title
                        this.selected = active
                    },
            ) {
                Text(
                    title,
                    color = if (active) theme.onAccent else theme.inkMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Glass search field with a magnifier, a 44dp clear control, a focus ring and a cancel action while
 * editing or filled.
 */
@Composable
fun VLSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    onSubmit: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val showCancel = focused || value.isNotEmpty()
    val shape = RoundedCornerShape(50)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Box(
            Modifier
                .weight(1f)
                .padding(VLFocus.offset.dp)
                .border(VLFocus.width.dp, if (focused) theme.accent else Color.Transparent, shape)
                .padding(VLFocus.offset.dp)
                .heightIn(min = 44.dp),
        ) {
            VLGlassSurface(VLGlassStyle.Pill, Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = if (value.isEmpty()) 14.dp else 0.dp)
                        .heightIn(min = 44.dp),
                ) {
                    Icon(
                        VLIcons.search,
                        contentDescription = null,
                        tint = if (focused) theme.ink else theme.inkMuted,
                        modifier = Modifier.size(15.dp),
                    )
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(color = theme.ink, fontSize = 14.sp),
                        interactionSource = interaction,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSubmit?.invoke() }),
                        decorationBox = { inner ->
                            if (value.isEmpty()) Text(placeholder, color = theme.inkMuted, fontSize = 14.sp)
                            inner()
                        },
                    )
                    if (value.isNotEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(enabled = enabled) { onValueChange("") }
                                .semantics { contentDescription = "Clear search" },
                        ) {
                            Icon(VLIcons.close, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
        if (showCancel && onCancel != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = enabled) {
                        onValueChange("")
                        onCancel?.invoke()
                    }
                    .padding(horizontal = VLSpace.s1.dp)
                    .semantics { contentDescription = "Cancel search" },
            ) {
                Text("Cancel", color = theme.inkMuted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Glass date row and month grid: the chosen day is filled white. */
@Composable
fun VLDatePicker(
    title: String,
    date: LocalDate,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalVLTheme.current
    val month = remember(date) { mutableStateOf(java.time.YearMonth.from(date)) }
    val monthValue = month.value
    val dateFormatter = remember { java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d", java.util.Locale.US) }
    val monthFormatter = remember { java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", java.util.Locale.US) }
    val weekdaySymbols = listOf("S", "M", "T", "W", "T", "F", "S")
    val leading = monthValue.atDay(1).dayOfWeek.value % 7
    val dayCount = monthValue.lengthOfMonth()
    val cells: List<Int?> = List(leading) { null } + (1..dayCount).toList()
    val selectedDay = if (java.time.YearMonth.from(date) == monthValue) date.dayOfMonth else null
    val todayDate = LocalDate.now()
    val todayDay = if (java.time.YearMonth.from(todayDate) == monthValue) todayDate.dayOfMonth else null
    Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp), modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = theme.inkBody, fontSize = VLTypography.body.sp)
            Spacer(Modifier.weight(1f))
            Text(date.format(dateFormatter), color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(monthValue.format(monthFormatter), color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button) { month.value = monthValue.minusMonths(1) }
                    .semantics { contentDescription = "Previous month" },
            ) { VLIconView(VLIcons.chevronLeft, tint = theme.ink, size = 12.dp) }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(44.dp).clip(CircleShape).clickable(role = Role.Button) { month.value = monthValue.plusMonths(1) }
                    .semantics { contentDescription = "Next month" },
            ) { VLIconView(VLIcons.chevronRight, tint = theme.ink, size = 12.dp) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                weekdaySymbols.forEach { symbol ->
                    Text(symbol, color = theme.inkMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
            cells.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    week.forEach { day ->
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).heightIn(min = 44.dp)) {
                            if (day != null) {
                                val isSelected = day == selectedDay
                                val isToday = day == todayDay
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) theme.accent else Color.Transparent)
                                        .border(1.dp, if (isToday && !isSelected) theme.line else Color.Transparent, CircleShape)
                                        .clickable(role = Role.Button) { onSelect(monthValue.atDay(day)) }
                                        .semantics { contentDescription = "Day $day" },
                                ) {
                                    Text("$day",
                                        color = if (isSelected) theme.onAccent else if (isToday) theme.ink else theme.inkBody,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
