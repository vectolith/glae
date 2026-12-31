package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Grid of developer icons from the shared icon map, each tile a button with glyph and name. */
data class VLIconGridItem(val name: String, val icon: ImageVector)

@Composable
fun VLIconGrid(
    modifier: Modifier = Modifier,
    icons: List<VLIconGridItem> = listOf(
        VLIconGridItem("terminal", VLIcons.`terminal`),
        VLIconGridItem("code", VLIcons.`code`),
        VLIconGridItem("gitBranch", VLIcons.`gitBranch`),
        VLIconGridItem("gitCommit", VLIcons.`gitCommit`),
        VLIconGridItem("gitMerge", VLIcons.`gitMerge`),
        VLIconGridItem("gitDiff", VLIcons.`gitDiff`),
        VLIconGridItem("bug", VLIcons.`bug`),
        VLIconGridItem("build", VLIcons.`build`),
        VLIconGridItem("science", VLIcons.`science`),
        VLIconGridItem("package", VLIcons.`package`),
        VLIconGridItem("rocket", VLIcons.`rocket`),
        VLIconGridItem("container", VLIcons.`container`),
        VLIconGridItem("database", VLIcons.`database`),
        VLIconGridItem("server", VLIcons.`server`),
        VLIconGridItem("cloud", VLIcons.`cloud`),
        VLIconGridItem("webhook", VLIcons.`webhook`),
        VLIconGridItem("api", VLIcons.`api`),
        VLIconGridItem("lockOpen", VLIcons.`lockOpen`),
        VLIconGridItem("memory", VLIcons.`memory`),
        VLIconGridItem("wifi", VLIcons.`wifi`),
        VLIconGridItem("network", VLIcons.`network`),
        VLIconGridItem("pipeline", VLIcons.`pipeline`),
        VLIconGridItem("checklist", VLIcons.`checklist`),
        VLIconGridItem("key", VLIcons.`key`),
    ),
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf<String?>(null) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        icons.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { item ->
                    val active = selected == item.name
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 64.dp)
                            .clip(RoundedCornerShape(VLRadius.medium.dp))
                            .background(if (active) theme.accent else theme.surfaceRaised)
                            .clickable(enabled = enabled, role = Role.Button) {
                                selected = item.name
                                onSelect?.invoke(item.name)
                            }
                            .padding(4.dp)
                            .semantics {
                                contentDescription = "Icon ${item.name}"
                                this.selected = active
                            },
                    ) {
                        VLIconView(item.icon, tint = if (active) theme.onAccent else theme.ink, size = VLIcon.large.dp)
                        Text(item.name, color = if (active) theme.onAccent else theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, maxLines = 1)
                    }
                }
                if (row.size < 4) {
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
