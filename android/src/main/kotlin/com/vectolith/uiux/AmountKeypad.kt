package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Amount keypad: a currency amount display with digits, decimal point and backspace on a keypad grid. */
@Composable
fun VLAmountKeypad(
    modifier: Modifier = Modifier,
    amount: String = "24.00",
    currency: String = "$",
    maxDecimals: Int = 2,
    enabled: Boolean = true,
    onChange: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var text by remember { mutableStateOf(amount) }
    val decimals = maxDecimals.coerceAtLeast(0)
    fun press(key: String) {
        var next = text
        if (key == "\u232B") {
            if (next.isNotEmpty()) next = next.dropLast(1)
        } else if (key == ".") {
            if (!next.contains(".")) next = if (next.isEmpty()) "0." else "$next."
        } else {
            val parts = next.split(".")
            if (parts.size > 1) {
                if (parts[1].length < decimals) next += key
            } else if (next == "0") {
                next = key
            } else if (next.length < 8) {
                next += key
            }
        }
        text = next
        onChange?.invoke(next)
    }
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "\u232B"),
    )
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val keyShape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surfaceRaised)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s3.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(keyShape)
                .background(theme.surfaceRaised)
                .semantics { contentDescription = "Amount $currency${if (text.isEmpty()) "0" else text}" },
        ) {
            Text(
                currency + if (text.isEmpty()) "0" else text,
                color = if (text.isEmpty()) theme.inkMuted else theme.ink,
                fontSize = VLTypography.title.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    row.forEach { key ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clip(keyShape)
                                .background(theme.surface)
                                .border(1.dp, theme.line, keyShape)
                                .clickable(enabled = enabled, role = Role.Button) { press(key) }
                                .semantics {
                                    contentDescription = when (key) {
                                        "\u232B" -> "Delete digit"
                                        "." -> "Decimal point"
                                        else -> key
                                    }
                                },
                        ) {
                            if (key == "\u232B") {
                                VLIconView(VLIcons.backspace, tint = theme.ink, size = VLIcon.medium.dp)
                            } else {
                                Text(key, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}
