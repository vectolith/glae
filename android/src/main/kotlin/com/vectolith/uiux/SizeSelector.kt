package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Row of size chips with selected and sold-out states. */
@Composable
fun VLSizeSelector(
    modifier: Modifier = Modifier,
    label: String = "Size",
    sizes: List<String> = listOf("XS", "S", "M", "L", "XL"),
    selected: String = "M",
    soldOut: List<String> = listOf("XS"),
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var pick by remember { mutableStateOf(selected) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Row(
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            sizes.forEach { size ->
                val unavailable = soldOut.contains(size)
                val active = size == pick
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .widthIn(min = 44.dp)
                        .clip(RoundedCornerShape(VLRadius.medium.dp))
                        .background(if (active) theme.accent else theme.surfaceRaised)
                        .clickable(enabled = enabled && !unavailable, role = Role.Button) {
                            pick = size
                            onSelect?.invoke(size)
                        }
                        .padding(horizontal = VLSpace.s2.dp)
                        .semantics {
                            contentDescription = if (unavailable) "$size, sold out" else size
                            this.selected = active
                        },
                ) {
                    Text(
                        size,
                        color = if (active) theme.onAccent else if (unavailable) theme.inkFaint else theme.ink,
                        fontSize = VLTypography.body.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (unavailable) TextDecoration.LineThrough else null,
                    )
                }
            }
        }
    }
}
