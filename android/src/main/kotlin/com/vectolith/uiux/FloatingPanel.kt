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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Floating panel with a header, a collapse toggle and body content that sits over the current screen. */
@Composable
fun VLFloatingPanel(
    modifier: Modifier = Modifier,
    title: String = "Inspector",
    lines: List<String> = listOf("Selected: Card", "Tokens: 10", "Last edited: now"),
    collapsed: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var shut by remember { mutableStateOf(collapsed) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = VLSpace.s3.dp),
            ) {
                Text("•", color = theme.inkMuted, fontSize = 10.sp)
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            shut = !shut
                            onToggle?.invoke(shut)
                        }
                        .semantics { contentDescription = if (shut) "Expand panel" else "Collapse panel" },
                ) {
                    VLIconView(if (shut) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.ink, size = VLIcon.small.dp)
                }
            }
            if (!shut) {
                Box(Modifier.fillMaxWidth().height(1.dp).then(Modifier))
                Column(
                    verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
                ) {
                    lines.forEach { line ->
                        Text(line, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                    }
                }
            }
        }
    }
}
