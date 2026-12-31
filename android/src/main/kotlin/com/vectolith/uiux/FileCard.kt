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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** File card with a type icon, name, size and a selection toggle. */
@Composable
fun VLFileCard(
    modifier: Modifier = Modifier,
    name: String = "showcase-spec.pdf",
    kind: String = "PDF",
    size: String = "2.4 MB",
    selected: Boolean = false,
    enabled: Boolean = true,
    onSelect: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var on by remember { mutableStateOf(selected) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .border(if (on) 2.dp else 1.dp, if (on) theme.accent else theme.line, RoundedCornerShape(VLRadius.medium.dp))
            .clickable(enabled = enabled, role = Role.Button) {
                on = !on
                onSelect?.invoke(on)
            }
            .padding(VLSpace.s3.dp)
            .semantics {
                contentDescription = "$name, $kind, $size"
                this.selected = on
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(VLRadius.small.dp)).background(theme.surfaceRaised),
        ) {
            Text(kind, color = theme.ink, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text("$kind · $size", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        VLIconView(if (on) VLIcons.record else VLIcons.radioOutline, tint = if (on) theme.accent else theme.inkMuted, size = VLIcon.medium.dp)
    }
}
