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
import androidx.compose.material.icons.filled.Phone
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

/** Phone number field with a country dial-code chip, formatted input and an error state. */
@Composable
fun VLPhoneInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    countryCode: String = "+1",
    error: String? = null,
    onCodeTap: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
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
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(theme.glassFillTop, theme.glassFillBottom)))
                .border(if (error != null || focused) VLStroke.underline.dp else VLStroke.hairline.dp, edge, shape),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(enabled = enabled && onCodeTap != null, role = Role.Button) { onCodeTap?.invoke() }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "Country code $countryCode" },
            ) {
                Text(countryCode, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.small.dp))
            }
            Box(Modifier.width(VLStroke.hairline.dp).height(24.dp).background(theme.line))
            Icon(
                Icons.Filled.Phone,
                contentDescription = null,
                tint = theme.inkMuted,
                modifier = Modifier.padding(start = VLSpace.s3.dp).size(VLIcon.medium.dp),
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                interactionSource = interaction,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                cursorBrush = SolidColor(theme.accent),
                textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .padding(start = VLSpace.s2.dp, end = VLSpace.s4.dp)
                    .semantics { contentDescription = "$label, digits only" },
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) Text("Phone number", color = theme.inkMuted, fontSize = VLTypography.body.sp)
                        inner()
                    }
                },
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
