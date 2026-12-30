package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLAttachmentKind { File, Image, Audio }
enum class VLAttachmentState { Done, Uploading, Failed }

/** Attachment row tile with a kind icon, file name, meta and upload, failed or remove states. */
@Composable
fun VLAttachmentTile(
    name: String,
    modifier: Modifier = Modifier,
    meta: String = "1.2 MB",
    kind: VLAttachmentKind = VLAttachmentKind.File,
    state: VLAttachmentState = VLAttachmentState.Done,
    onRemove: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val glyph = when (kind) {
        VLAttachmentKind.File -> "\u25A4"
        VLAttachmentKind.Image -> "\u25A3"
        VLAttachmentKind.Audio -> "\u266A"
    }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(start = VLSpace.s3.dp, end = if (onRemove != null && state == VLAttachmentState.Done) VLSpace.s1.dp else VLSpace.s4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp)),
            ) {
                Text(glyph, color = theme.inkMuted, fontSize = 18.sp)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    color = theme.ink,
                    fontSize = VLTypography.body.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (state == VLAttachmentState.Uploading) "Uploading\u2026" else meta,
                    color = if (state == VLAttachmentState.Failed) theme.danger else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            when (state) {
                VLAttachmentState.Uploading -> Text("\u2191", color = theme.inkMuted, fontSize = 18.sp)
                VLAttachmentState.Failed -> Text("!", color = theme.danger, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                VLAttachmentState.Done -> if (onRemove != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(enabled = enabled, role = Role.Button) { onRemove() }
                            .semantics { contentDescription = "Remove $name" },
                    ) {
                        Text("\u2715", color = theme.inkMuted, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
