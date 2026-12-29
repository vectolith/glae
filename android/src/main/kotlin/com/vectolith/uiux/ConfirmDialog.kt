package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/**
 * Modal dialog over a scrim asking the user to confirm a choice: title, message, a primary or
 * destructive confirm button and cancel, with loading and disabled states.
 */
@Composable
fun VLConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    confirmTitle: String = "Confirm",
    cancelTitle: String = "Cancel",
    destructive: Boolean = false,
    loading: Boolean = false,
    presented: Boolean = true,
) {
    val theme = LocalVLTheme.current
    if (!presented) return
    Dialog(onDismissRequest = { if (!loading) onCancel() }) {
        VLGlassSurface(VLGlassStyle.Surface, modifier.widthIn(max = 320.dp).fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier.padding(VLSpace.s4.dp),
            ) {
                Text(
                    title,
                    color = theme.ink,
                    fontSize = VLTypography.title.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics { contentDescription = title },
                )
                Text(message, color = theme.inkBody, fontSize = VLTypography.body.sp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (destructive) theme.danger else theme.accent)
                        .clickable(enabled = !loading, role = Role.Button, onClick = onConfirm)
                        .alpha(if (loading) VLOpacity.disabled else 1f)
                        .semantics {
                            contentDescription = confirmTitle
                            if (loading) stateDescription = "Loading"
                        },
                ) {
                    Text(
                        if (loading) "$confirmTitle\u2026" else confirmTitle,
                        color = if (destructive) theme.onDanger else theme.onAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.ink.copy(alpha = 0.06f))
                        .border(1.dp, theme.line, RoundedCornerShape(50))
                        .clickable(enabled = !loading, role = Role.Button, onClick = onCancel)
                        .alpha(if (loading) VLOpacity.disabled else 1f)
                        .semantics { contentDescription = cancelTitle },
                ) {
                    Text(cancelTitle, color = theme.inkMuted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
