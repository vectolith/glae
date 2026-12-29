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

/** Anchor that opens a floating Liquid Glass menu with selectable actions. */
@Composable
fun VLDropdownMenu(
    title: String,
    items: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var open by remember { mutableStateOf(false) }
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Box(Modifier.clip(RoundedCornerShape(50)).background(theme.glassFillTop)
            .border(1.dp, theme.glassEdge, RoundedCornerShape(50))
            .clickable(enabled = enabled) { open = !open }
            .padding(horizontal = VLSpace.s4.dp).height(44.dp)
            .semantics { contentDescription = "$title, menu" }, contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text(if (open) "\u2303" else "\u2304", color = theme.ink, fontSize = VLIcon.small.sp)
            }
        }
        if (open) {
            Column(Modifier.padding(top = VLSpace.s2.dp).widthIn(min = 200.dp).clip(RoundedCornerShape(VLRadius.card.dp))
                .background(theme.surface).border(1.dp, theme.glassEdge, RoundedCornerShape(VLRadius.card.dp))) {
                items.forEachIndexed { i, item ->
                    val on = selectedIndex == i
                    Row(Modifier.fillMaxWidth().height(44.dp).clickable {
                        onSelect(i); open = false
                    }.padding(horizontal = VLSpace.s3.dp).semantics { selected = on }, verticalAlignment = Alignment.CenterVertically) {
                        Text(item, color = theme.ink, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                        if (on) Text("\u2713", color = theme.ink, fontSize = VLIcon.small.sp)
                    }
                    if (i < items.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                }
            }
        }
    }
}
