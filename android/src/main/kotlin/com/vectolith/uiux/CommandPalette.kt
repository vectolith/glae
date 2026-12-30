package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Command palette: a search field over a filtered list of commands with icons, shortcut hints
 *  and keyboard-style selection. */
@Composable
fun VLCommandPalette(
    modifier: Modifier = Modifier,
    placeholder: String = "Type a command",
    commands: List<String> = listOf("New file", "Search components", "Toggle theme", "Open settings", "Copy link"),
    shortcuts: List<String> = listOf("⌘N", "⌘F", "⌘T", "⌘,", "⌘C"),
    enabled: Boolean = true,
    onRun: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(0) }
    val results = commands.indices.filter { index ->
        val q = query.trim().lowercase()
        q.isEmpty() || commands[index].lowercase().contains(q)
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VLSpace.s3.dp),
        ) {
            VLIconView(VLIcons.search, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Box(modifier = Modifier.weight(1f).heightIn(min = 44.dp), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(placeholder, color = theme.inkFaint, fontSize = VLTypography.body.sp)
                }
                BasicTextField(
                    query,
                    { next ->
                        query = next
                        selected = 0
                    },
                    enabled = enabled,
                    singleLine = true,
                    textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
                    cursorBrush = SolidColor(theme.accent),
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Command search" },
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(enabled = enabled, role = Role.Button) { query = "" }
                        .semantics { contentDescription = "Clear search" },
                ) { VLIconView(VLIcons.closeCircle, tint = theme.inkMuted, size = VLIcon.medium.dp) }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
        if (results.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp),
            ) {
                Spacer(Modifier.height(VLSpace.s4.dp))
                VLIconView(VLIcons.search, tint = theme.inkFaint, size = VLIcon.large.dp)
                Text("No matching commands", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        } else {
            Column(modifier = Modifier.padding(VLSpace.s1.dp)) {
                results.forEachIndexed { position, index ->
                    val isSelected = position == selected
                    val hint = shortcuts.getOrElse(index) { "" }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(VLRadius.small.dp))
                            .background(if (isSelected) theme.accent else theme.surface)
                            .clickable(enabled = enabled, role = Role.Button) {
                                selected = position
                                onRun?.invoke(commands[index])
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics {
                                contentDescription = commands[index] + if (hint.isEmpty()) "" else ", shortcut $hint"
                                this.selected = isSelected
                            },
                    ) {
                        VLIconView(VLIcons.terminal, tint = if (isSelected) theme.onAccent else theme.inkMuted, size = VLIcon.small.dp)
                        Text(commands[index], color = if (isSelected) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
                        if (hint.isNotEmpty()) {
                            Text(hint, color = if (isSelected) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
