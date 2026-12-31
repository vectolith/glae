package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun vlPickerColor(hex: String): Color {
    var s = hex.trimStart('#')
    if (s.length == 3) s = s.map { "$it$it" }.joinToString("")
    val rgb = s.toLongOrNull(16)?.toInt() ?: 0
    val argb = (0xFF shl 24) or (rgb and 0xFFFFFF)
    return Color(argb)
}

/** Colour picker: a wrapped grid of swatches with a selected ring and check badge, each painted
 *  from its hex value and announced by a colour name. */
@Composable
fun VLColorPicker(
    modifier: Modifier = Modifier,
    colors: List<String> = listOf("#111111", "#3A3A3C", "#8E8E93", "#C7C7CC", "#F5F5F3", "#F2E8D5", "#B7C9B1", "#F3B7A1"),
    selected: String = "#111111",
    title: String = "Colour",
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(selected) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(current.uppercase(), color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
        }
        val rows = (colors.size + 3) / 4
        Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            for (row in 0 until rows) {
                Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                    for (col in 0 until 4) {
                        val index = row * 4 + col
                        if (index < colors.size) {
                            val hex = colors[index]
                            val isOn = hex == current
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = enabled, role = Role.Button) {
                                        current = hex
                                        onSelect?.invoke(hex)
                                    }
                                    .semantics { contentDescription = "Colour $hex" },
                            ) {
                                Box(
                                    Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(vlPickerColor(hex))
                                        .then(if (isOn) Modifier.border(2.5.dp, theme.accent, CircleShape) else Modifier),
                                )
                                if (isOn) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(theme.surfaceRaised)
                                            .border(1.dp, theme.line, CircleShape),
                                    ) {
                                        VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                                    }
                                }
                            }
                        } else {
                            Spacer(Modifier.size(52.dp))
                        }
                    }
                }
            }
        }
    }
}
