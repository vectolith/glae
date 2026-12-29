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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Numeric field with minus/plus steppers, clamped range and tabular digits. */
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
    var text by remember(value) { mutableStateOf(value.toString()) }
    val shape = RoundedCornerShape(50)
    fun apply(next: Int) { onValueChange(next.coerceIn(range.first, range.last)) }
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        Spacer(Modifier.height(VLSpace.s1.dp))
        Row(Modifier.fillMaxWidth().height(44.dp).clip(shape).background(theme.glassFillTop)
            .border(1.dp, theme.glassEdge, shape).padding(horizontal = VLSpace.s2.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showsStepper) {
                StepBtn("\u2212", "Decrease $label", enabled && value > range.first) { apply(value - step) }
            }
            BasicTextField(text, { s -> text = s.filter { it.isDigit() }.take(6); intOrNull(text)?.let { apply(it) } },
                enabled = enabled, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = theme.ink,
                    fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(theme.accent),
                modifier = Modifier.weight(1f).semantics { contentDescription = "$label, $value" })
            if (showsStepper) {
                StepBtn("+", "Increase $label", enabled && value < range.last) { apply(value + step) }
            }
        }
    }
}

private fun intOrNull(s: String): Int? = s.toIntOrNull()

@Composable
private fun StepBtn(glyph: String, hint: String, enabled: Boolean, onClick: () -> Unit) {
    val theme = LocalVLTheme.current
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(enabled = enabled, onClick = onClick)
        .semantics { contentDescription = hint }, contentAlignment = Alignment.Center) {
        Text(glyph, color = if (enabled) theme.ink else theme.inkMuted, fontSize = 16.sp)
    }
}
