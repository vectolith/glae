package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Small keycaps showing a keyboard shortcut. */
@Composable
fun VLKbd(
    keys: List<String>,
    modifier: Modifier = Modifier,
) {
    val theme = LocalVLTheme.current
    Row(modifier.semantics { contentDescription = "Shortcut " + keys.joinToString(" ") },
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), verticalAlignment = Alignment.CenterVertically) {
        keys.forEach { key ->
            Box(Modifier.heightIn(min = 24.dp).widthIn(min = 24.dp)
                .background(androidx.compose.ui.graphics.Color(0x0FFFFFFF), RoundedCornerShape(VLRadius.small.dp))
                .border(1.dp, theme.line, RoundedCornerShape(VLRadius.small.dp))
                .padding(horizontal = VLSpace.s2.dp), contentAlignment = Alignment.Center) {
                Text(key, color = theme.inkBody, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace)
            }
        }
    }
}
