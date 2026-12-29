package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Square glass box that fills white with a check mark when on, with a label beside it. */
@Composable
fun VLCheckbox(label: String? = null, checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(VLRadius.small.dp))
                .background(if (checked) VLColor.white else Color.Transparent)
                .border(1.dp, if (checked) Color.Transparent else VLColor.line, RoundedCornerShape(VLRadius.small.dp)),
        ) {
            if (checked) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = VLColor.black, modifier = Modifier.size(13.dp))
            }
        }
        if (label != null) Text(label, color = VLColor.white, fontSize = VLTypography.body.sp)
    }
}

/** Radio option: a ring that fills white with a centered dot when selected. */
@Composable
fun VLRadio(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = Modifier.fillMaxWidth().clickable { onSelect() },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(if (selected) 2.dp else 1.dp, if (selected) VLColor.white else VLColor.line, CircleShape),
        ) {
            if (selected) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(VLColor.white))
            }
        }
        Text(label, color = if (selected) VLColor.white else VLColor.body, fontSize = VLTypography.body.sp)
    }
}

/** Multiline glass text box with a placeholder and an optional character counter. */
@Composable
fun VLTextArea(value: String, onValueChange: (String) -> Unit, placeholder: String = "", limit: Int? = null) {
    VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.padding(VLSpace.s3.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = { next -> onValueChange(if (limit != null) next.take(limit) else next) },
                modifier = Modifier.fillMaxWidth().height(88.dp),
                textStyle = TextStyle(color = VLColor.white, fontSize = VLTypography.body.sp),
                decorationBox = { inner ->
                    if (value.isEmpty()) Text(placeholder, color = VLColor.mute, fontSize = VLTypography.body.sp)
                    inner()
                },
            )
            if (limit != null) {
                Text(
                    "${value.length}/$limit",
                    color = if (value.length > limit) VLColor.danger else VLColor.mute,
                    fontSize = VLTypography.caption.sp,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}
