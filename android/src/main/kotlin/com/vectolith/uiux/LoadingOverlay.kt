package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Loading overlay with a spinner or progress bar, a status message and a cancel action over dimmed content. */
@Composable
fun VLLoadingOverlay(
    modifier: Modifier = Modifier,
    message: String = "Uploading…",
    progress: Double? = null,
    visible: Boolean = true,
    onCancel: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    if (!visible) return
    val fraction = progress?.coerceIn(0.0, 1.0)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(theme.scrim.copy(alpha = VLOpacity.scrim)),
    ) {
        VLGlassSurface(VLGlassStyle.Surface) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier.widthIn(min = 220.dp).padding(VLSpace.s4.dp),
            ) {
                if (fraction != null) {
                    Box(Modifier.width(160.dp).height(6.dp).clip(RoundedCornerShape(50)).background(theme.line)) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction.toFloat())
                                .clip(RoundedCornerShape(50))
                                .background(theme.accent),
                        )
                    }
                    Text(
                        "${Math.round(fraction * 100)}%",
                        color = theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                } else {
                    CircularProgressIndicator(color = theme.accent, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                }
                Text(
                    message,
                    color = theme.ink,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                if (onCancel != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.surfaceRaised)
                            .border(1.dp, theme.line, RoundedCornerShape(50))
                            .clickable(role = Role.Button, onClick = onCancel)
                            .padding(horizontal = VLSpace.s4.dp)
                            .semantics { contentDescription = "Cancel $message" },
                    ) {
                        Text("Cancel", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
