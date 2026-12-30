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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Install command: package-manager tabs, the matching install command in monospace and a copy action. */
@Composable
fun VLInstallCommand(
    modifier: Modifier = Modifier,
    managers: List<String> = listOf("npm", "pnpm", "yarn"),
    commands: List<String> = listOf("npm install glae", "pnpm add glae", "yarn add glae"),
    enabled: Boolean = true,
    onCopy: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val safeManagers = if (managers.isEmpty()) listOf("npm") else managers
    var tab by remember { mutableStateOf(0) }
    var copied by remember { mutableStateOf(false) }
    val activeIndex = if (commands.isEmpty()) 0 else tab.coerceIn(0, commands.size - 1)
    val activeCommand = commands.getOrElse(activeIndex) { "" }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier.fillMaxWidth().padding(start = VLSpace.s2.dp, end = VLSpace.s2.dp, top = VLSpace.s1.dp),
        ) {
            commands.forEachIndexed { index, _ ->
                val label = safeManagers.getOrElse(index) { "tab ${index + 1}" }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (index == activeIndex) theme.accent else Color.Transparent)
                        .clickable(enabled = enabled, role = Role.Tab) {
                            tab = index
                            copied = false
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics {
                            contentDescription = "$label command"
                            this.selected = index == activeIndex
                        },
                ) {
                    Text(label, color = if (index == activeIndex) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.weight(1f))
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(VLSpace.s2.dp)
                .clip(RoundedCornerShape(VLRadius.medium.dp))
                .background(theme.surfaceRaised)
                .padding(start = VLSpace.s3.dp),
        ) {
            VLIconView(VLIcons.terminal, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Text(activeCommand, color = theme.ink, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace, maxLines = 1, modifier = Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clickable(enabled = enabled && activeCommand.isNotEmpty(), role = Role.Button) {
                        copied = true
                        onCopy?.invoke(activeCommand)
                    }
                    .semantics { contentDescription = if (copied) "Command copied" else "Copy command" },
            ) {
                VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = if (copied) theme.ink else theme.inkMuted, size = VLIcon.medium.dp)
            }
        }
    }
}
