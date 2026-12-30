package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Currency amount field: a fixed symbol, decimal input and optional error line. */
@Composable
fun VLCurrencyField(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    currency: String = "$",
    error: String? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var draft by remember { mutableStateOf(String.format("%.2f", value)) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(50)
    val edge = when {
        error != null -> theme.danger
        focused -> theme.accent
        else -> theme.glassEdge
    }
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(VLSpace.s1.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom)))
                .border(if (error != null || focused) VLStroke.underline.dp else VLStroke.hairline.dp, edge, shape)
                .padding(horizontal = VLSpace.s4.dp),
        ) {
            Text(currency, color = theme.inkMuted, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            BasicTextField(
                value = draft,
                onValueChange = { next ->
                    val cleaned = next.filter { it.isDigit() || it == '.' }
                    draft = cleaned
                    onValueChange(cleaned.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0)
                },
                enabled = enabled,
                singleLine = true,
                interactionSource = interaction,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(theme.accent),
                textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .semantics { contentDescription = "$label, $currency${String.format("%.2f", value)}" },
            )
        }
        if (error != null) {
            Spacer(Modifier.height(VLSpace.s1.dp))
            Text(
                error,
                color = theme.danger,
                fontSize = VLTypography.caption.sp,
                modifier = Modifier.semantics { contentDescription = "Error: $error" },
            )
        }
    }
}
