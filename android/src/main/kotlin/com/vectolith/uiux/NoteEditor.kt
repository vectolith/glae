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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Note editor with title and body fields, a live word count and save / discard actions. */
@Composable
fun VLNoteEditor(
    modifier: Modifier = Modifier,
    title: String = "Release notes",
    body: String = "Added new components and refreshed the showcase.",
    enabled: Boolean = true,
    onSave: ((String, String) -> Unit)? = null,
    onDiscard: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var titleText by remember { mutableStateOf(title) }
    var bodyText by remember { mutableStateOf(body) }
    var saved by remember { mutableStateOf(false) }
    val words = bodyText.split(" ", "\n").count { it.isNotEmpty() }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Text(titleText, color = theme.ink, fontSize = (VLTypography.title * 0.8f).sp, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp))
                    .padding(VLSpace.s3.dp),
            ) {
                Text(bodyText, color = theme.inkBody, fontSize = VLTypography.body.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$words words · ${bodyText.length} characters",
                    color = theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    modifier = Modifier.weight(1f),
                )
                if (saved) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                        Text("Saved", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (bodyText.isEmpty()) theme.inkMuted else theme.accent)
                        .clickable(enabled = enabled && bodyText.isNotEmpty(), role = Role.Button) {
                            onSave?.invoke(titleText, bodyText)
                            saved = true
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Save note" },
                ) {
                    Text("Save note", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) { onDiscard?.invoke() }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Discard changes" },
                ) {
                    Text("Discard", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
