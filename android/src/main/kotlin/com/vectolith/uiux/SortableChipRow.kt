package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Reorderable row of filter chips with drag handles, selection and move actions. */
@Composable
fun VLSortableChipRow(
    modifier: Modifier = Modifier,
    items: List<String> = listOf("Recent", "Photos", "Notes"),
    selected: Int = 0,
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
    onMove: ((Int, Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var order by remember { mutableStateOf(items) }
    var current by remember { mutableStateOf(selected) }
    fun move(from: Int, to: Int) {
        if (from !in order.indices || to !in order.indices || from == to) return
        val next = order.toMutableList()
        val moved = next.removeAt(from)
        next.add(to, moved)
        order = next
        current = if (current == from) to else if (from < current && to >= current) current - 1 else if (from > current && to <= current) current + 1 else current
        onMove?.invoke(from, to)
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        order.forEachIndexed { index, item ->
            val on = index == current
            val shape = RoundedCornerShape(50)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(shape)
                    .background(if (on) theme.accent else theme.surfaceRaised)
                    .border(1.dp, if (on) Color.Transparent else theme.line, shape)
                    .pointerInput(index, order) {
                        var total = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { total = 0f },
                            onDragEnd = {
                                if (total < -24f) move(index, index + 1) else if (total > 24f) move(index, index - 1)
                                total = 0f
                            },
                        ) { change, dragAmount ->
                            change.consume()
                            total += dragAmount
                        }
                    }
                    .clickable(enabled = enabled, role = Role.Button) {
                        current = index
                        onSelect?.invoke(index)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics {
                        contentDescription = "$item, position ${index + 1} of ${order.size}"
                        this.selected = on
                    },
            ) {
                Text("≡", color = if (on) theme.onAccent.copy(alpha = 0.7f) else theme.inkMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text(item, color = if (on) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
