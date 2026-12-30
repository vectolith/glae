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

/** Address card: label, recipient, address lines and a default badge with a select action. */
@Composable
fun VLAddressCard(
    modifier: Modifier = Modifier,
    label: String = "Home",
    recipient: String = "Ganiyu Shittu",
    lines: List<String> = listOf("128 King Street", "Jacksonville, FL 32202"),
    isDefault: Boolean = false,
    enabled: Boolean = true,
    onSelect: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isPrimary by remember { mutableStateOf(isDefault) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, if (isPrimary) theme.lineStrong else theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.home, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Text(label, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (isPrimary) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(theme.accent).padding(horizontal = VLSpace.s2.dp, vertical = 3.dp)) {
                    Text("Default", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Text(recipient, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Text(lines.joinToString("\n"), color = theme.inkBody, fontSize = VLTypography.caption.sp)
        if (!isPrimary) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) {
                        isPrimary = true
                        onSelect?.invoke(true)
                    }
                    .semantics {
                        contentDescription = "Set $label as default address"
                        this.selected = isPrimary
                    },
            ) {
                Text("Set as default", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
