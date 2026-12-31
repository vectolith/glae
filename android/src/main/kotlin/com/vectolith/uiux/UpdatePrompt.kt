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

/** Update prompt with version number, a release note list and later / update actions. */
@Composable
fun VLUpdatePrompt(
    modifier: Modifier = Modifier,
    version: String = "Version 1.1.0",
    notes: List<String> = listOf("New components and layouts", "Faster showcase search", "Bug fixes and polish"),
    enabled: Boolean = true,
    onLater: (() -> Unit)? = null,
    onUpdate: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var dismissed by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            if (dismissed) {
                Text("Update postponed", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            } else {
                Text("Update available", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text(version, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                    notes.forEach { note ->
                        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                            Text("•", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                            Text(note, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                        }
                    }
                }
                if (downloading) {
                    Box(
                        Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)).background(theme.line),
                    ) {
                        Box(Modifier.fillMaxWidth(if (ready) 1f else 0.6f).height(4.dp).background(theme.accent))
                    }
                    Text(
                        if (ready) "Update ready — restart to apply" else "Downloading update…",
                        color = theme.inkBody,
                        fontSize = VLTypography.caption.sp,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (downloading) theme.inkMuted else theme.accent)
                            .clickable(enabled = enabled && !downloading, role = Role.Button) {
                                onUpdate?.invoke()
                                downloading = true
                                ready = true
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = "Update now" },
                    ) {
                        if (ready) {
                            VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            if (ready) "Update ready" else if (downloading) "Downloading…" else "Update",
                            color = theme.onAccent,
                            fontSize = VLTypography.caption.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled && !downloading, role = Role.Button) {
                                onLater?.invoke()
                                dismissed = true
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = "Remind me later" },
                    ) {
                        Text("Later", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
