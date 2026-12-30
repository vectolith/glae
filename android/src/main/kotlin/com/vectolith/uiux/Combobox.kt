package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Editable combo box: a glass input that filters a glass list of suggestions as you type. */
@Composable
fun VLCombobox(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>,
    modifier: Modifier = Modifier,
    placeholder: String = "Search\u2026",
    onSelect: (String) -> Unit = {},
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var open by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(50)
    val query = value.trim().lowercase()
    val matches = if (query.isEmpty()) options else options.filter { it.lowercase().contains(query) }
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        Spacer(Modifier.height(VLSpace.s1.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom)))
                .border(if (focused) VLStroke.underline.dp else VLStroke.hairline.dp, if (focused) theme.accent else theme.glassEdge, shape)
                .padding(start = VLSpace.s4.dp, end = VLSpace.s1.dp),
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.medium.dp))
            BasicTextField(
                value = value,
                onValueChange = { onValueChange(it); open = true },
                enabled = enabled,
                singleLine = true,
                interactionSource = interaction,
                cursorBrush = SolidColor(theme.accent),
                textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .onFocusChanged { if (it.isFocused) open = true }
                    .semantics { contentDescription = "$label, ${options.size} options" },
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) Text(placeholder, color = theme.inkMuted, fontSize = VLTypography.body.sp)
                        inner()
                    }
                },
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = enabled, role = Role.Button) { open = !open }
                    .semantics { contentDescription = if (open) "Hide options" else "Show options" },
            ) {
                Icon(
                    if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = theme.inkMuted,
                    modifier = Modifier.size(VLIcon.small.dp),
                )
            }
        }
        if (open) {
            Spacer(Modifier.height(VLSpace.s1.dp))
            VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(vertical = VLSpace.s1.dp)) {
                    if (matches.isEmpty()) {
                        Text(
                            "No matches",
                            color = theme.inkMuted,
                            fontSize = VLTypography.caption.sp,
                            modifier = Modifier.padding(horizontal = VLSpace.s4.dp).heightIn(min = 44.dp),
                        )
                    } else {
                        matches.take(6).forEach { option ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                                    .clickable(enabled = enabled, role = Role.Button) {
                                        onValueChange(option)
                                        onSelect(option)
                                        open = false
                                    }
                                    .padding(horizontal = VLSpace.s4.dp),
                            ) {
                                Text(option, color = theme.ink, fontSize = VLTypography.body.sp)
                                Spacer(Modifier.weight(1f))
                                if (option == value) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.small.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
