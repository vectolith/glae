package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Square box that fills white with a check mark when on: 44dp row, checkbox semantics with
 * checked/unchecked state, focused ring and disabled state.
 */
@Composable
fun VLCheckbox(
    label: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(VLRadius.small.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interaction,
                indication = null,
            )
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics(mergeDescendants = true) {
                contentDescription = label ?: "Checkbox"
                stateDescription = if (checked) "Checked" else "Unchecked"
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(shape)
                .background(if (checked) theme.accent else Color.Transparent)
                .border(
                    width = if (focused) VLFocus.width.dp else 1.dp,
                    color = when {
                        focused -> theme.accent
                        checked -> Color.Transparent
                        else -> theme.lineStrong
                    },
                    shape = shape,
                ),
        ) {
            if (checked) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = theme.onAccent, modifier = Modifier.size(13.dp))
            }
        }
        if (label != null) Text(label, color = theme.ink, fontSize = VLTypography.body.sp)
    }
}

/**
 * Radio option: a ring that fills white with a centered dot when selected, on a 44dp row with
 * radio-button semantics. A focus ring marks keyboard focus.
 */
@Composable
fun VLRadio(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .selectable(
                selected = selected,
                onClick = onSelect,
                enabled = enabled,
                role = Role.RadioButton,
                interactionSource = interaction,
                indication = null,
            )
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                this.selected = selected
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(
                    width = when {
                        focused -> VLFocus.width.dp
                        selected -> 2.dp
                        else -> 1.dp
                    },
                    color = when {
                        focused -> theme.accent
                        selected -> theme.accent
                        else -> theme.lineStrong
                    },
                    shape = CircleShape,
                ),
        ) {
            if (selected) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(theme.accent))
            }
        }
        Text(label, color = if (selected) theme.ink else theme.inkBody, fontSize = VLTypography.body.sp)
    }
}

/** Multiline glass text box with a placeholder and an optional character counter. */
@Composable
fun VLTextArea(value: String, onValueChange: (String) -> Unit, placeholder: String = "", limit: Int? = null) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.padding(VLSpace.s3.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = { next -> onValueChange(if (limit != null) next.take(limit) else next) },
                modifier = Modifier.fillMaxWidth().height(88.dp),
                textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(placeholder, color = theme.inkMuted, fontSize = VLTypography.body.sp)
                    inner()
                },
            )
            if (limit != null) {
                Text(
                    "${value.length}/$limit",
                    color = if (value.length > limit) theme.danger else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}
