package com.vectolith.uiux

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Reorderable list with drag handles and move up / move down controls. */
@Composable
fun VLDragReorderList(
    modifier: Modifier = Modifier,
    items: List<String> = listOf("Write the spec", "Build the SwiftUI view", "Build the Compose view", "Update the showcase"),
    enabled: Boolean = true,
    onMove: ((Int, Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var list by remember { mutableStateOf(items) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(Modifier.fillMaxWidth().padding(vertical = VLSpace.s1.dp)) {
            list.forEachIndexed { index, item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = VLSpace.s3.dp),
                ) {
                    VLIconView(VLIcons.dragHandle, tint = theme.inkMuted, size = VLIcon.medium.dp)
                    Text(item, color = theme.ink, fontSize = VLTypography.body.sp, maxLines = 1, modifier = Modifier.weight(1f))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(44.dp)
                            .clickable(enabled = enabled && index > 0, role = Role.Button) {
                                val copy = list.toMutableList()
                                val tmp = copy[index]
                                copy[index] = copy[index - 1]
                                copy[index - 1] = tmp
                                list = copy
                                onMove?.invoke(index, index - 1)
                            }
                            .semantics { contentDescription = "Move $item up" },
                    ) { VLIconView(VLIcons.arrowUp, tint = if (index == 0) theme.inkFaint else theme.ink, size = VLIcon.medium.dp) }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(44.dp)
                            .clickable(enabled = enabled && index < list.size - 1, role = Role.Button) {
                                val copy = list.toMutableList()
                                val tmp = copy[index]
                                copy[index] = copy[index + 1]
                                copy[index + 1] = tmp
                                list = copy
                                onMove?.invoke(index, index + 1)
                            }
                            .semantics { contentDescription = "Move $item down" },
                    ) { VLIconView(VLIcons.arrowDown, tint = if (index == list.size - 1) theme.inkFaint else theme.ink, size = VLIcon.medium.dp) }
                }
                if (index < list.size - 1) {
                    Box(Modifier.fillMaxWidth().height(1.dp).then(Modifier))
                }
            }
        }
    }
}
