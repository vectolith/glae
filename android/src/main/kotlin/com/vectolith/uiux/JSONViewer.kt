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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Collapsible JSON object viewer with key and value rows. */
@Composable
fun VLJSONViewer(
    modifier: Modifier = Modifier,
    rootKey: String = "response",
    pairs: List<Pair<String, String>> = listOf("id" to "\"gl_1042\"", "count" to "12", "ok" to "true"),
    expanded: Boolean = true,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var expandedState by remember { mutableStateOf(expanded) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clickable(enabled = enabled, role = Role.Button) { expandedState = !expandedState }
                .semantics { contentDescription = "$rootKey, object with ${pairs.size} entries" },
        ) {
            VLIconView(if (expandedState) VLIcons.unfoldLess else VLIcons.unfoldMore, tint = theme.inkMuted, size = VLIcon.small.dp)
            Text(rootKey, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
            Text("{${pairs.size}}", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
        }
        if (expandedState) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised)
                    .padding(VLSpace.s3.dp),
            ) {
                pairs.forEachIndexed { index, pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        Text("${index + 1}", color = theme.inkFaint, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                        Text("${pair.first}:", color = theme.syntaxKeyword, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                        Text(pair.second, color = theme.syntaxString, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
