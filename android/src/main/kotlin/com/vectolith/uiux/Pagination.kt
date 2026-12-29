package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Page stepper with previous/next buttons and numbered page pills. */
@Composable
fun VLPagination(
    page: Int,
    totalPages: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val theme = LocalVLTheme.current
    val total = totalPages.coerceAtLeast(1)
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
        Arrow("\u2039", "Previous page", page > 1) { onChange((page - 1).coerceAtLeast(1)) }
        if (!compact) {
            val span = 2
            for (value in (page - span).coerceAtLeast(1)..(page + span).coerceAtMost(total)) {
                val on = value == page
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (on) theme.accent else Color.Transparent)
                        .clickable { onChange(value) }
                        .semantics { contentDescription = "Page $value"; selected = on },
                ) {
                    Text("$value", color = if (on) theme.onAccent else theme.ink,
                        fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.heightIn(min = 44.dp)) {
                Text("Page $page of $total", color = theme.ink, fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { contentDescription = "Page $page of $total" })
            }
        }
        Arrow("\u203a", "Next page", page < total) { onChange((page + 1).coerceAtMost(total)) }
    }
}

@Composable
private fun Arrow(glyph: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    val theme = LocalVLTheme.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(CircleShape)
            .background(theme.ink.copy(alpha = 0.06f))
            .border(1.dp, theme.line, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = label },
    ) {
        Text(glyph, color = theme.ink, fontSize = VLIcon.large.sp)
    }
}
