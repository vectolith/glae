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
@Composable
fun VLIconGrid(
    modifier: Modifier = Modifier,
    icons: List<Pair<String, ImageVector>> = listOf(
        "terminal" to VLIcons.terminal,
        "code" to VLIcons.code,
        "gitBranch" to VLIcons.gitBranch,
        "gitCommit" to VLIcons.gitCommit,
        "gitMerge" to VLIcons.gitMerge,
        "gitDiff" to VLIcons.gitDiff,
        "bug" to VLIcons.bug,
        "build" to VLIcons.build,
        "science" to VLIcons.science,
        "package" to VLIcons.`package`,
        "rocket" to VLIcons.rocket,
        "container" to VLIcons.container,
        "database" to VLIcons.database,
        "server" to VLIcons.server,
        "cloud" to VLIcons.cloud,
        "webhook" to VLIcons.webhook,
        "api" to VLIcons.api,
        "lockOpen" to VLIcons.lockOpen,
        "memory" to VLIcons.memory,
        "wifi" to VLIcons.wifi,
        "network" to VLIcons.network,
        "pipeline" to VLIcons.pipeline,
        "checklist" to VLIcons.checklist,
        "key" to VLIcons.key,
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
                row.forEach { (name, vector) ->
                    val active = selected == name
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 64.dp)
                            .clip(RoundedCornerShape(VLRadius.medium.dp))
                            .background(if (active) theme.accent else theme.surfaceRaised)
                            .clickable(enabled = enabled, role = Role.Button) {
                                selected = name
                                onSelect?.invoke(name)
                            }
                            .padding(4.dp)
                            .semantics {
                                contentDescription = "Icon $name"
                                this.selected = active
                            },
                    ) {
                        VLIconView(vector, tint = if (active) theme.onAccent else theme.ink, size = VLIcon.large.dp)
                        Text(name, color = if (active) theme.onAccent else theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, maxLines = 1)
                    }
                }
                if (row.size < 4) {
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
