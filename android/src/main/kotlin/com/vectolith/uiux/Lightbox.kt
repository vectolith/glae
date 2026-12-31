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

/** Full-screen image viewer with a page counter, previous and next controls and a close action. */
@Composable
fun VLLightbox(
    modifier: Modifier = Modifier,
    images: List<String> = listOf("cover.png", "detail.png", "wide.png"),
    startIndex: Int = 0,
    enabled: Boolean = true,
    onClose: (() -> Unit)? = null,
    onChange: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var index by remember { mutableStateOf(startIndex.coerceIn(0, maxOf(0, images.size - 1))) }
    var open by remember { mutableStateOf(true) }
    fun step(delta: Int) {
        if (images.isEmpty()) return
        index = (index + delta + images.size) % images.size
        onChange?.invoke(index)
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        if (open) {
            VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().height(180.dp).background(theme.surfaceRaised),
                    ) {
                        Text(
                            images.getOrElse(index) { "Image" },
                            color = theme.inkMuted,
                            fontSize = VLTypography.caption.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = VLSpace.s2.dp)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(44.dp).clickable(enabled = enabled && images.size > 1, role = Role.Button) { step(-1) }
                                .semantics { contentDescription = "Previous image" },
                        ) { VLIconView(VLIcons.chevronLeft, tint = theme.ink, size = VLIcon.large.dp) }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${index + 1} / ${maxOf(1, images.size)}",
                            color = theme.inkBody,
                            fontSize = VLTypography.caption.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.weight(1f))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(44.dp).clickable(enabled = enabled && images.size > 1, role = Role.Button) { step(1) }
                                .semantics { contentDescription = "Next image" },
                        ) { VLIconView(VLIcons.chevronRight, tint = theme.ink, size = VLIcon.large.dp) }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(44.dp).clickable(enabled = enabled, role = Role.Button) {
                                open = false
                                onClose?.invoke()
                            }.semantics { contentDescription = "Close viewer" },
                        ) { VLIconView(VLIcons.close, tint = theme.ink, size = VLIcon.small.dp) }
                    }
                }
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) { open = true }
                    .padding(horizontal = VLSpace.s3.dp),
            ) {
                Text("Reopen viewer", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
