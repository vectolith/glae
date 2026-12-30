package com.vectolith.uiux

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLSectionFooterTone { Note, Error }

/** Small caption below a list or form section with an optional link action and note or error tone. */
@Composable
fun VLSectionFooter(
    modifier: Modifier = Modifier,
    text: String = "Used to personalise your feed.",
    actionTitle: String? = null,
    tone: VLSectionFooterTone = VLSectionFooterTone.Note,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = text },
    ) {
        Text(
            text,
            color = if (tone == VLSectionFooterTone.Error) theme.danger else theme.inkMuted,
            fontSize = VLTypography.caption.sp,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (actionTitle != null && onAction != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(role = Role.Button, onClick = onAction)
                    .semantics { contentDescription = actionTitle },
            ) {
                Text(actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.weight(0.001f))
    }
}
