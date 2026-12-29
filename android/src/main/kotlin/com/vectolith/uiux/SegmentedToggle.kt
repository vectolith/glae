package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Two-option toggle built as a two-segment pill: a white thumb marks the active option, with
 * optional leading icons, 44dp targets and selected traits.
 */
@Composable
fun VLSegmentedToggle(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector> = emptyList(),
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(theme.surfaceRaised)
            .border(1.dp, theme.line, shape)
            .padding(3.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        options.forEachIndexed { index, title ->
            val on = index == selected
            val interaction = remember { MutableInteractionSource() }
            val focused by interaction.collectIsFocusedAsState()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(shape)
                    .background(if (on) theme.accent else Color.Transparent)
                    .border(if (focused) VLFocus.width.dp else 0.dp, if (focused) theme.accent else Color.Transparent, shape)
                    .selectable(
                        selected = on,
                        onClick = { onSelect(index) },
                        enabled = enabled,
                        role = Role.Tab,
                        interactionSource = interaction,
                        indication = null,
                    )
                    .semantics {
                        contentDescription = title
                        this.selected = on
                    }
                    .padding(horizontal = VLSpace.s3.dp),
            ) {
                if (index < icons.size) {
                    Icon(icons[index], contentDescription = null, tint = if (on) theme.onAccent else theme.inkMuted, modifier = Modifier.size(VLIcon.medium.dp))
                }
                Text(title, color = if (on) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
}
