package com.vectolith.uiux

import androidx.compose.foundation.background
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Inline upgrade banner with a short pitch, an upgrade button and a dismiss control. */
@Composable
fun VLPaywallBanner(
    modifier: Modifier = Modifier,
    message: String = "Unlock every GLÆ component",
    detail: String = "One licence, both platforms, all themes.",
    action: String = "Upgrade",
    enabled: Boolean = true,
    onUpgrade: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var dismissed by remember { mutableStateOf(false) }
    if (dismissed) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) { dismissed = false }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = "Show upgrade banner" },
        ) {
            Text("Show banner", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    } else {
        VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(message, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    Text(detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) { onUpgrade?.invoke() }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = action },
                ) {
                    Text(action, color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp).clickable(enabled = enabled, role = Role.Button) {
                        onDismiss?.invoke()
                        dismissed = true
                    }.semantics { contentDescription = "Dismiss banner" },
                ) {
                    VLIconView(VLIcons.close, tint = theme.inkMuted, size = VLIcon.small.dp)
                }
            }
        }
    }
}
