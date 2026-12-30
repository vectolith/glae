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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Error stack trace block with exception message, location, frame list and copy button. */
@Composable
fun VLStackTraceBlock(
    modifier: Modifier = Modifier,
    message: String = "TypeError: cannot read property 'theme'",
    location: String = "App.swift:42",
    frames: List<String> = listOf("App.view(_:) · App.swift:42", "App.body · App.swift:18", "SwiftUI · run()"),
    enabled: Boolean = true,
    onCopy: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var copied by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(true) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.danger.copy(alpha = 0.35f), shape)
            .padding(VLSpace.s3.dp),
    ) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.bug, tint = theme.danger, size = VLIcon.medium.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(message, color = theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                Text(location, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clickable(enabled = enabled, role = Role.Button) {
                        copied = true
                        onCopy?.invoke()
                    }
                    .semantics { contentDescription = if (copied) "Trace copied" else "Copy stack trace" },
            ) {
                VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = if (copied) theme.ink else theme.inkMuted, size = VLIcon.medium.dp)
            }
        }
        if (expanded) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised)
                    .padding(VLSpace.s3.dp),
            ) {
                frames.forEachIndexed { index, frame ->
                    Text("${index + 1}  $frame", color = if (index == 0) theme.ink else theme.inkBody, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clickable(enabled = enabled, role = Role.Button) { expanded = !expanded }
                .semantics { contentDescription = if (expanded) "Hide stack frames" else "Show stack frames" },
        ) {
            Text(if (expanded) "Hide frames" else "Show ${frames.size} frames", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
