package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Bottom action bar: a Liquid Glass surface with a short message, an optional action button and a
 * dismiss control, with 44dp targets and a hidden state.
 */
@Composable
enum class VLSnackbarState { Hidden, Visible, Dismissed }

fun VLSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    actionTitle: String? = null,
    state: VLSnackbarState = VLSnackbarState.Visible,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    if (state != VLSnackbarState.Visible) return
    VLGlassSurface(VLGlassStyle.Surface, modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = VLSpace.s4.dp, vertical = VLSpace.s2.dp),
        ) {
            Text(
                message,
                color = theme.ink,
                fontSize = VLTypography.body.sp,
                maxLines = 2,
                modifier = Modifier.weight(1f).semantics { contentDescription = message },
            )
            if (actionTitle != null && onAction != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = 14.dp)
                        .semantics { contentDescription = actionTitle },
                ) {
                    Text(actionTitle, color = theme.onAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            if (onDismiss != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .semantics { contentDescription = "Dismiss" },
                ) {
                    Text("\u2715", color = theme.inkMuted, fontSize = 13.sp)
                }
            }
        }
    }
}
