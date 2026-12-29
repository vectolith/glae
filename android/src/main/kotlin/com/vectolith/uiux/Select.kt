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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Single-choice select field: glass capsule showing the current value with an options list. */
@Composable
fun VLSelect(
    label: String,
    options: List<String>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Text(label, color = VLColor.mute, fontSize = VLTypography.caption.sp)
        Spacer(Modifier.height(VLSpace.s1.dp))
        val shape = RoundedCornerShape(50)
        Row(Modifier.fillMaxWidth().height(44.dp).clip(shape).background(VLGlass.fill.first())
            .border(1.dp, if (error != null) VLColor.danger else VLGlass.edge, shape)
            .clickable(enabled = enabled) { open = !open }
            .padding(horizontal = VLSpace.s4.dp)
            .semantics { contentDescription = "$label: ${selectedIndex?.let { options.getOrNull(it) } ?: "none"}"; }, verticalAlignment = Alignment.CenterVertically) {
            Text(selectedIndex?.let { options.getOrNull(it) } ?: "Choose", color = if (selectedIndex == null) VLColor.mute else VLColor.white,
                fontSize = VLTypography.body.sp, modifier = Modifier.weight(1f))
            Text(if (open) "\u2303" else "\u2304", color = VLColor.mute, fontSize = VLIcon.small.sp)
        }
        if (error != null) Text(error, color = VLColor.danger, fontSize = VLTypography.caption.sp)
        if (open) {
            Column(Modifier.padding(top = VLSpace.s1.dp).fillMaxWidth().clip(RoundedCornerShape(VLRadius.card.dp))
                .background(VLColor.surface).border(1.dp, VLGlass.edge, RoundedCornerShape(VLRadius.card.dp))) {
                options.forEachIndexed { i, o ->
                    val on = selectedIndex == i
                    Row(Modifier.fillMaxWidth().height(44.dp).clickable { onSelect(i); open = false }
                        .padding(horizontal = VLSpace.s3.dp).semantics { selected = on }, verticalAlignment = Alignment.CenterVertically) {
                        Text(o, color = VLColor.white, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                        if (on) Text("\u2713", color = VLColor.white, fontSize = VLIcon.small.sp)
                    }
                }
            }
        }
    }
}
