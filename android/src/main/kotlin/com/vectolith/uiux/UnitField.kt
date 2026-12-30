package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Measurement field: a decimal value with a trailing unit selector. */
@Composable
fun VLUnitField(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier,
    unit: String = "kg",
    units: List<String> = listOf("kg", "lb"),
    onUnitChange: (String) -> Unit = {},
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var draft by remember { mutableStateOf(if (value == value.toInt().toDouble()) value.toInt().toString() else value.toString()) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(50)
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(VLSpace.s1.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom)))
                .border(if (focused) VLStroke.underline.dp else VLStroke.hairline.dp, if (focused) theme.accent else theme.glassEdge, shape),
        ) {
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
                    .padding(start = VLSpace.s4.dp)
                    .semantics { contentDescription = "$label, $value $unit" },
            )
            Box(Modifier.width(VLStroke.hairline.dp).height(24.dp).background(theme.line))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(enabled = enabled && units.size > 1, role = Role.Button) {
                        val index = units.indexOf(unit)
                        if (index >= 0) onUnitChange(units[(index + 1) % units.size])
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "Unit $unit" },
            ) {
                Text(unit, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.small.dp))
            }
        }
    }
}
