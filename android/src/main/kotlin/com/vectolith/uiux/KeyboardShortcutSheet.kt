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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Keyboard shortcut sheet listing shortcuts grouped by section with key caps. */
@Composable
fun VLKeyboardShortcutSheet(
    modifier: Modifier = Modifier,
    sections: List<String> = listOf("General", "Editing"),
    keys: List<String> = listOf("⌘K", "⌘/", "⌘S", "⇧⌘Z"),
    labels: List<String> = listOf("Search components", "Toggle shortcuts", "Save note", "Redo"),
    splitAt: Int = 2,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var section by remember { mutableStateOf(sections.firstOrNull() ?: "General") }
    val first = sections.firstOrNull() == section
    val indices = keys.indices.filter { if (first) it < splitAt else it >= splitAt }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Text("Keyboard shortcuts", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                sections.forEach { item ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (section == item) theme.accent else theme.surfaceRaised)
                            .clickable(enabled = enabled, role = Role.Button) { section = item }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics {
                                contentDescription = "$item shortcuts"
                                this.selected = section == item
                            },
                    ) {
                        Text(item, color = if (section == item) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Column {
                indices.forEachIndexed { n, i ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                        Text(labels.getOrElse(i) { "" }, color = theme.inkBody, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(VLRadius.small.dp))
                                .background(theme.surfaceRaised)
                                .border(1.dp, theme.line, RoundedCornerShape(VLRadius.small.dp))
                                .padding(horizontal = VLSpace.s2.dp, vertical = 4.dp),
                        ) {
                            Text(keys.getOrElse(i) { "" }, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (n < indices.size - 1) Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                }
            }
        }
    }
}
