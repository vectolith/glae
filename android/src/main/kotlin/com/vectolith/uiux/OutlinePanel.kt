package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Outline panel: a list of symbols in the current file with icons and selection highlighting. */
@Composable
fun VLOutlinePanel(
    modifier: Modifier = Modifier,
    title: String = "Outline",
    symbols: List<String> = listOf("VLSymbol", "VLIconView", "VLBrandMark", "VLButton", "VLCard"),
    selected: String? = null,
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(selected) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(vertical = VLSpace.s1.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.padding(horizontal = VLSpace.s3.dp).heightIn(min = 36.dp),
        ) {
            VLIconView(VLIcons.viewList, tint = theme.inkMuted, size = VLIcon.small.dp)
            Text(title.uppercase(), color = theme.inkMuted, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
        }
        symbols.forEach { symbol ->
            val isSelected = current == symbol
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(VLRadius.small.dp))
                    .background(if (isSelected) theme.accent else theme.surface)
                    .clickable(enabled = enabled, role = Role.Button) {
                        current = symbol
                        onSelect?.invoke(symbol)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics {
                        contentDescription = "Symbol $symbol"
                        this.selected = isSelected
                    },
            ) {
                VLIconView(VLIcons.code, tint = if (isSelected) theme.onAccent else theme.inkMuted, size = VLIcon.small.dp)
                Text(symbol, color = if (isSelected) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f), maxLines = 1)
                if (isSelected) VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
            }
        }
    }
}
