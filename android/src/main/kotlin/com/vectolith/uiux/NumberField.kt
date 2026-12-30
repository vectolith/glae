package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Numeric field with minus and plus step buttons, tabular digits and a clamped range.
 *  Typed text is clamped to the range as you type, so the field always shows a valid value. */
@Composable
fun VLNumberField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 0..999,
    step: Int = 1,
    showsStepper: Boolean = true,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var text by remember(value) { mutableStateOf(value.coerceIn(range.first, range.last).toString()) }
    val shape = RoundedCornerShape(50)
    fun apply(next: Int) { onValueChange(next.coerceIn(range.first, range.last)) }
    fun sanitize(raw: String): String {
        val allowMinus = range.first < 0
        val kept = raw.filterIndexed { index, c ->
            c.isDigit() || (allowMinus && c == '-' && index == 0)
        }
        return kept.take(9)
    }
    fun handle(next: String) {
        val clean = sanitize(next)
        if (clean.isEmpty() || clean == "-") {
            text = clean
            return
        }
        val parsed = clean.toIntOrNull()
        if (parsed == null) {
            text = value.toString()
            return
        }
        val clamped = parsed.coerceIn(range.first, range.last)
        text = clamped.toString()
        apply(clamped)
    }
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        Spacer(Modifier.height(VLSpace.s1.dp))
        Row(Modifier.fillMaxWidth().height(44.dp).clip(shape).background(theme.glassFillTop)
            .border(1.dp, theme.glassEdge, shape).padding(horizontal = VLSpace.s2.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showsStepper) {
                StepBtn("\u2212", "Decrease $label", enabled && value > range.first) { apply(value - step) }
            }
            BasicTextField(text, { s -> handle(s) },
                enabled = enabled,
                keyboardOptions = KeyboardOptions(keyboardType = if (range.first < 0) KeyboardType.Number else KeyboardType.Number),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = theme.ink,
                    fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(theme.accent),
                modifier = Modifier.weight(1f)
                    .onFocusChanged { if (!it.isFocused) text = value.toString() }
                    .semantics { contentDescription = "$label, $value" })
            if (showsStepper) {
                StepBtn("+", "Increase $label", enabled && value < range.last) { apply(value + step) }
            }
        }
    }
}

@Composable
private fun StepBtn(glyph: String, hint: String, enabled: Boolean, onClick: () -> Unit) {
    val theme = LocalVLTheme.current
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(enabled = enabled, onClick = onClick)
        .semantics { contentDescription = hint }, contentAlignment = Alignment.Center) {
        Text(glyph, color = if (enabled) theme.ink else theme.inkMuted, fontSize = 16.sp)
    }
}
