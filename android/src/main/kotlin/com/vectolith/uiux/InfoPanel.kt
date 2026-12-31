package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLInfoPanelTone { Info, Tip, Warning }

/** Inline information panel with an icon, title, body text and optional action and dismiss controls. */
@Composable
fun VLInfoPanel(
    modifier: Modifier = Modifier,
    title: String = "Heads up",
    body: String = "Your trial ends in 3 days.",
    tone: VLInfoPanelTone = VLInfoPanelTone.Info,
    actionTitle: String? = null,
    dismissible: Boolean = true,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var gone by remember { mutableStateOf(false) }
    if (gone) return
    val glyph = when (tone) {
        VLInfoPanelTone.Info -> VLIcons.info
        VLInfoPanelTone.Tip -> VLIcons.sparkle
        VLInfoPanelTone.Warning -> VLIcons.warning
    }
    VLGlassSurface(VLGlassStyle.Surface, modifier) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(24.dp).clip(CircleShape).background(if (tone == VLInfoPanelTone.Warning) theme.danger else theme.accent)) {
                VLIconView(glyph, tint = if (tone == VLInfoPanelTone.Warning) theme.onDanger else theme.onAccent, size = VLIcon.small.dp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text(body, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                if (actionTitle != null && onAction != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(top = VLSpace.s1.dp)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.surfaceRaised)
                            .border(1.dp, theme.line, RoundedCornerShape(50))
                            .clickable(role = Role.Button, onClick = onAction)
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = actionTitle },
                    ) {
                        Text(actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (dismissible) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(role = Role.Button) {
                            gone = true
                            onDismiss?.invoke()
                        }
                        .semantics { contentDescription = "Dismiss" },
                ) {
                    VLIconView(VLIcons.close, tint = theme.inkMuted, size = VLIcon.small.dp)
                }
            }
        }
    }
}
