package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Share sheet with an item preview, a row of share destinations and secondary actions such as copy link and cancel. */
@Composable
fun VLShareSheet(
    modifier: Modifier = Modifier,
    title: String = "GLÆ — Components",
    subtitle: String = "glae.pages.dev · 24 items",
    targets: List<String> = listOf("Copy", "Messages", "Mail", "Save"),
    enabled: Boolean = true,
    onShare: ((String) -> Unit)? = null,
    onCopyLink: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var picked by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf(subtitle) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(VLRadius.small.dp)).background(theme.surfaceRaised),
                ) { Text("Æ", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold) }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    Text(status, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
            Row(
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                targets.forEach { target ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                        modifier = Modifier
                            .widthIn(min = 56.dp)
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                picked = target
                                status = "Shared to $target"
                                onShare?.invoke(target)
                            }
                            .semantics {
                                contentDescription = "Share to $target"
                                this.selected = picked == target
                            },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(VLRadius.medium.dp))
                                .background(if (picked == target) theme.accent else theme.surfaceRaised),
                        ) {
                            Text(
                                target.take(1),
                                color = if (picked == target) theme.onAccent else theme.ink,
                                fontSize = VLTypography.body.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Text(target, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 1)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Button) {
                            status = "Link copied"
                            onCopyLink?.invoke()
                        }
                        .padding(horizontal = VLSpace.s3.dp),
                ) {
                    Text("Copy link", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            status = "Cancelled"
                            onCancel?.invoke()
                        }
                        .padding(horizontal = VLSpace.s3.dp),
                ) {
                    Text("Cancel", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
