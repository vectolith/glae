package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Numeric keypad for PIN entry with masked dots and backspace. */
@Composable
fun VLPinPad(
    pin: String,
    onPinChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 4,
    error: Boolean = false,
    enabled: Boolean = true,
    onComplete: (String) -> Unit = {},
) {
    val theme = LocalVLTheme.current
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.semantics { contentDescription = "PIN, ${pin.length} of $length digits entered${if (error) ", incorrect" else ""}" }) {
            repeat(length) { i ->
                val filled = i < pin.length
                Box(Modifier.size(12.dp).clip(CircleShape)
                    .background(if (filled) (if (error) theme.danger else theme.accent) else Color.Transparent)
                    .border(1.dp, theme.lineStrong, CircleShape))
            }
        }
        val keys = listOf("1","2","3","4","5","6","7","8","9","","0","del")
        Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            keys.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                    row.forEach { key ->
                        when (key) {
                            "" -> Spacer(Modifier.weight(1f).height(52.dp))
                            "del" -> Box(Modifier.weight(1f).height(52.dp).clip(CircleShape).clickable(enabled = enabled) {
                                if (pin.isNotEmpty()) onPinChange(pin.dropLast(1))
                            }.semantics { contentDescription = "Delete digit" }, contentAlignment = Alignment.Center) {
                                Text("\u232b", color = theme.ink, fontSize = VLIcon.large.sp)
                            }
                            else -> Box(Modifier.weight(1f).height(52.dp).clip(CircleShape)
                                .background(VLGglassFill(theme)).border(1.dp, theme.glassEdge, CircleShape)
                                .clickable(enabled = enabled && pin.length < length) {
                                    val next = pin + key
                                    onPinChange(next)
                                    if (next.length == length) onComplete(next)
                                }.semantics { contentDescription = "Digit $key" }, contentAlignment = Alignment.Center) {
                                Text(key, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun VLGglassFill(theme: VLTheme) = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom))
