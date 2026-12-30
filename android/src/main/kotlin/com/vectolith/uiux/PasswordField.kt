package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Secure password field with reveal toggle, optional hint or error and a 44dp touch target. */
@Composable
fun VLPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Password",
    hint: String? = null,
    error: String? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var revealed by remember { mutableStateOf(false) }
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
                .padding(start = VLSpace.s4.dp, end = VLSpace.s1.dp),
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.medium.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                interactionSource = interaction,
                visualTransformation = if (revealed) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                cursorBrush = SolidColor(theme.accent),
                textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .semantics {
                        contentDescription = label
                        stateDescription = if (revealed) "Shown" else "Hidden"
                    },
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth().heightIn(min = 44.dp), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) Text(placeholder, color = theme.inkMuted, fontSize = VLTypography.body.sp)
                        inner()
                    }
                },
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { revealed = !revealed }
                    .semantics {
                        contentDescription = if (revealed) "Hide $label" else "Show $label"
                    },
            ) {
                Icon(
                    if (revealed) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = null,
                    tint = if (revealed) theme.ink else theme.inkMuted,
                    modifier = Modifier.size(VLIcon.medium.dp),
                )
            }
        }
        val helper = error ?: hint
        if (helper != null) {
            Spacer(Modifier.height(VLSpace.s1.dp))
            Text(
                helper,
                color = if (error != null) theme.danger else theme.inkMuted,
                fontSize = VLTypography.caption.sp,
                modifier = Modifier.semantics { if (error != null) contentDescription = "Error: $error" },
            )
        }
    }
}
