package com.vectolith.uiux

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Star rating control with selectable stars and screen-reader state. */
@Composable
fun VLRating(
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maximum: Int = 5,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    Row(modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), verticalAlignment = Alignment.CenterVertically) {
        for (star in 1..maximum) {
            val on = star <= value
            Box(Modifier.size(44.dp).clip(CircleShape).clickable(enabled = enabled) { onChange(star) }
                .semantics { contentDescription = "$star star${if (star == 1) "" else "s"}"; selected = on },
                contentAlignment = Alignment.Center) {
                Text(if (on) "\u2605" else "\u2606", color = if (on) theme.ink else theme.inkMuted, fontSize = VLIcon.large.sp)
            }
        }
    }
}
