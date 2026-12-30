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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Subtask list: checklist items with completion progress and toggles. */
@Composable
fun VLSubtaskList(
    modifier: Modifier = Modifier,
    items: List<String> = listOf("Draft outline", "Write copy", "Review with team"),
    done: List<Boolean> = listOf(true, false, false),
    enabled: Boolean = true,
    onToggle: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val state = remember { mutableStateListOf<Boolean>().apply { items.indices.forEach { add(done.getOrElse(it) { false }) } } }
    val completed = state.count { it }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Text("$completed of ${items.size} done", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        items.forEachIndexed { index, item ->
            val isDone = state.getOrElse(index) { false }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clickable(enabled = enabled, role = Role.Checkbox) {
                        if (index < state.size) state[index] = !state[index]
                        onToggle?.invoke(index)
                    }
                    .semantics {
                        contentDescription = item
                        this.selected = isDone
                    },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isDone) theme.accent else theme.surface)
                        .border(2.dp, if (isDone) theme.accent else theme.lineStrong, RoundedCornerShape(6.dp)),
                ) {
                    if (isDone) VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
                }
                Text(
                    item,
                    color = if (isDone) theme.inkMuted else theme.ink,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (isDone) TextDecoration.LineThrough else null,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
