package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Multi-select checklist: a titled glass card of toggleable rows with a selected count. */
@Composable
fun VLMultiSelectList(
    title: String,
    options: List<String>,
    selected: List<String>,
    onSelectionChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    fun toggle(option: String) {
        val next = selected.toMutableList()
        if (!next.remove(option)) next.add(option)
        onSelectionChange(next)
    }
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(title, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text("${selected.size} of ${options.size} selected", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Spacer(Modifier.height(VLSpace.s2.dp))
        VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(vertical = VLSpace.s1.dp)) {
                options.forEachIndexed { index, option ->
                    val on = selected.contains(option)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Checkbox) { toggle(option) }
                            .padding(horizontal = VLSpace.s4.dp)
                            .semantics {
                                contentDescription = option
                                this.selected = on
                                stateDescription = if (on) "Selected" else "Not selected"
                            },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(VLRadius.small.dp))
                                .background(if (on) theme.accent else Color.Transparent)
                                .border(1.dp, if (on) Color.Transparent else theme.lineStrong, RoundedCornerShape(VLRadius.small.dp)),
                        ) {
                            if (on) Icon(Icons.Filled.Check, contentDescription = null, tint = theme.onAccent, modifier = Modifier.size(13.dp))
                        }
                        Text(option, color = theme.ink, fontSize = VLTypography.body.sp)
                    }
                    if (index < options.lastIndex) {
                        Box(Modifier.padding(start = VLSpace.s4.dp).fillMaxWidth().height(1.dp).background(theme.line))
                    }
                }
            }
        }
    }
}
