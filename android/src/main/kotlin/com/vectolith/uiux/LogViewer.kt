package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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

/** Log viewer with level filter chips and a monospace list of timestamped log lines. */
@Composable
fun VLLogViewer(
    modifier: Modifier = Modifier,
    entries: List<String> = listOf("12:04:01 INFO  build started", "12:04:03 WARN  cache cold", "12:04:07 ERROR deploy failed", "12:04:09 INFO  retry queued"),
    enabled: Boolean = true,
    onFilter: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var filter by remember { mutableStateOf("All") }
    val levels = listOf("All", "Info", "Warn", "Error")
    val visible = if (filter == "All") entries else entries.filter { it.contains(filter.uppercase()) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            levels.forEach { level ->
                val active = filter == level
                Box(
                    contentAlignment = androidx.compose.ui.Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (active) theme.accent else theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Button) {
                            filter = level
                            onFilter?.invoke(level)
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics {
                            contentDescription = "Show $level logs"
                            this.selected = active
                        },
                ) {
                    Text(level, color = if (active) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised)
                .padding(VLSpace.s3.dp),
        ) {
            visible.forEach { line ->
                val tone: Color = when {
                    line.contains("ERROR") -> theme.danger
                    line.contains("WARN") -> theme.ink
                    else -> theme.inkBody
                }
                Text(line, color = tone, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
            }
            if (visible.isEmpty()) {
                Text("No ${filter.lowercase()} logs", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
    }
}
