package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class VLKeyValue(val key: String, val value: String, val mono: Boolean = false)

/** Card of label/value rows with hairline dividers. */
@Composable
fun VLKeyValueList(
    items: List<VLKeyValue>,
    modifier: Modifier = Modifier,
) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Surface, modifier.fillMaxWidth()) {
        Column {
            items.forEachIndexed { i, item ->
                Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = VLSpace.s4.dp)
                    .semantics(mergeDescendants = true) { contentDescription = "${item.key}: ${item.value}" },
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(item.key, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(VLSpace.s3.dp))
                    Text(item.value, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        fontFamily = if (item.mono) FontFamily.Monospace else FontFamily.Default)
                }
                if (i < items.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).padding(start = VLSpace.s4.dp))
            }
        }
    }
}
