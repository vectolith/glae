package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Video trimmer: a filmstrip with two draggable handles that mark the kept span, with duration and
 *  trimmed length readouts. */
@Composable
fun VLVideoTrimmer(
    modifier: Modifier = Modifier,
    start: Double = 0.15,
    end: Double = 0.85,
    duration: String = "0:42",
    selection: String = "0:24",
    enabled: Boolean = true,
    onTrim: ((Double, Double) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var low by remember { mutableStateOf(start) }
    var high by remember { mutableStateOf(end) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val frameShape = RoundedCornerShape(VLRadius.small.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(duration, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
            Text(selection, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp)) {
            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }.coerceAtLeast(1f)
            val lowFraction = low.toFloat().coerceIn(0f, 1f)
            val highFraction = high.toFloat().coerceIn(0f, 1f)
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp).align(Alignment.Center),
            ) {
                repeat(8) {
                    Box(Modifier.weight(1f).fillMaxHeight().clip(frameShape).background(theme.surfaceRaised))
                }
            }
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = maxWidth * lowFraction)
                    .width(maxWidth * (highFraction - lowFraction).coerceAtLeast(0.02f))
                    .height(56.dp)
                    .border(2.dp, theme.accent, frameShape),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = maxWidth * lowFraction - 22.dp)
                    .size(width = 44.dp, height = 64.dp)
                    .pointerInput(widthPx, enabled) {
                        if (!enabled) return@pointerInput
                        detectDragGestures { change, drag ->
                            change.consume()
                            low = (low + drag.x / widthPx).coerceIn(0.0, high - 0.08)
                            onTrim?.invoke(low, high)
                        }
                    }
                    .semantics { contentDescription = "Trim start" },
            ) {
                Box(Modifier.width(22.dp).height(56.dp).clip(frameShape).background(theme.accent))
                Box(Modifier.width(2.dp).height(18.dp).background(theme.onAccent))
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = maxWidth * highFraction - 22.dp)
                    .size(width = 44.dp, height = 64.dp)
                    .pointerInput(widthPx, enabled) {
                        if (!enabled) return@pointerInput
                        detectDragGestures { change, drag ->
                            change.consume()
                            high = (high + drag.x / widthPx).coerceIn(low + 0.08, 1.0)
                            onTrim?.invoke(low, high)
                        }
                    }
                    .semantics { contentDescription = "Trim end" },
            ) {
                Box(Modifier.width(22.dp).height(56.dp).clip(frameShape).background(theme.accent))
                Box(Modifier.width(2.dp).height(18.dp).background(theme.onAccent))
            }
        }
    }
}
