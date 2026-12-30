package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Row of single-character boxes for one-time codes with auto-advancing focus. */
@Composable
fun VLOTPField(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    error: Boolean = false,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val focus = remember { List(length) { FocusRequester() } }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
        for (i in 0 until length) {
            val ch = code.getOrNull(i)?.toString() ?: ""
            BasicTextField(
                value = ch,
                onValueChange = { input ->
                    val digit = input.lastOrNull { it.isDigit() }
                    var chars = code.padEnd(i, ' ').toMutableList()
                    if (digit != null) {
                        if (chars.size <= i) chars.add(digit) else chars[i] = digit
                        onCodeChange(chars.joinToString("").replace(" ", "").take(length))
                        if (i < length - 1) focus[i + 1].requestFocus()
                    } else {
                        val next = code.removeRange(i, minOf(i + 1, code.length))
                        onCodeChange(next)
                        if (i > 0) focus[i - 1].requestFocus()
                    }
                },
                enabled = enabled,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.title.sp,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                cursorBrush = SolidColor(theme.accent),
                modifier = Modifier.width(44.dp).height(52.dp).clip(shape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, if (error) theme.danger else theme.line, shape)
                    .focusRequester(focus[i])
                    .semantics { contentDescription = "Digit ${i + 1} of $length${if (ch.isNotEmpty()) ", $ch" else ", empty"}" },
            )
        }
    }
}
