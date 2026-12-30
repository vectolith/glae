package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToLong

/** Dual-thumb range slider with a highlighted span, tabular value labels and 44dp handles. */
@Composable
fun VLRangeSlider(
    label: String,
    lower: Double,
    upper: Double,
    onRangeChange: (Double, Double) -> Unit,
    modifier: Modifier = Modifier,
    bounds: ClosedRange<Double> = 0.0..100.0,
    step: Double = 1.0,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val span = (bounds.endInclusive - bounds.start).coerceAtLeast(0.0001)
    val safeStep = step.coerceAtLeast(0.0001)
    fun snap(v: Double): Double {
        val snapped = ((v - bounds.start) / safeStep).roundToLong() * safeStep
        return (bounds.start + snapped).coerceIn(bounds.start, bounds.endInclusive)
    }
    fun format(v: Double): String = if (v == v.roundToLong().toDouble()) v.roundToLong().toString() else String.format("%.1f", v)
    val lowState by rememberUpdatedState(lower)
    val upState by rememberUpdatedState(upper)
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text(
                "${format(lower)} \u2013 ${format(upper)}",
                color = theme.ink,
                fontSize = VLTypography.caption.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(VLSpace.s2.dp))
        BoxWithConstraints(Modifier.fillMaxWidth().height(44.dp)) {
            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }.coerceAtLeast(1f)
            val lowFraction = ((lower - bounds.start) / span).toFloat().coerceIn(0f, 1f)
            val highFraction = ((upper - bounds.start) / span).toFloat().coerceIn(0f, 1f)
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.line),
            )
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = maxWidth * lowFraction)
                    .width(maxWidth * (highFraction - lowFraction).coerceAtLeast(0f))
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = maxWidth * lowFraction - 22.dp)
                    .size(44.dp)
                    .pointerInput(widthPx) {
                        var acc = lower
                        detectDragGestures(
                            onDragStart = { acc = lowState },
                            onDrag = { change, drag ->
                                change.consume()
                                acc = snap(acc + drag.x / widthPx * span)
                                onRangeChange(minOf(acc, upState), upState)
                            },
                        )
                    }
                    .semantics { contentDescription = "Minimum $label, ${format(lower)}" },
            ) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(theme.surfaceRaised).border(1.dp, theme.glassEdge, CircleShape))
                Box(Modifier.size(14.dp).clip(CircleShape).background(theme.accent))
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = maxWidth * highFraction - 22.dp)
                    .size(44.dp)
                    .pointerInput(widthPx) {
                        var acc = upper
                        detectDragGestures(
                            onDragStart = { acc = upState },
                            onDrag = { change, drag ->
                                change.consume()
                                acc = snap(acc + drag.x / widthPx * span)
                                onRangeChange(lowState, maxOf(acc, lowState))
                            },
                        )
                    }
                    .semantics { contentDescription = "Maximum $label, ${format(upper)}" },
            ) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(theme.surfaceRaised).border(1.dp, theme.glassEdge, CircleShape))
                Box(Modifier.size(14.dp).clip(CircleShape).background(theme.accent))
            }
        }
        HStack {
            Text(format(bounds.start), color = theme.inkFaint, fontSize = VLTypography.caption.sp)
            Spacer(Modifier.weight(1f))
            Text(format(bounds.endInclusive), color = theme.inkFaint, fontSize = VLTypography.caption.sp)
        }
    }
}
