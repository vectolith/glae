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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Recovery codes: a two-column grid of one-time backup codes with a copy-all button that confirms
 *  with a check and a copied label. */
@Composable
fun VLRecoveryCodes(
    modifier: Modifier = Modifier,
    title: String = "Backup codes",
    codes: List<String> = listOf("4F2K-9QMA", "7XPD-2LRT", "J8WN-5VBC", "Q3ZK-8HFM", "B6TR-1YUE", "M9CA-4WSD"),
    copiedLabel: String = "Copied",
    enabled: Boolean = true,
    onCopy: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var copied by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val cellShape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.key, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (copied) theme.surfaceRaised else theme.accent)
                    .border(1.dp, if (copied) theme.line else theme.accent, RoundedCornerShape(50))
                    .clickable(enabled = enabled, role = Role.Button) {
                        copied = true
                        onCopy?.invoke()
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = if (copied) copiedLabel else "Copy all codes" },
            ) {
                VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = if (copied) theme.ink else theme.onAccent, size = VLIcon.small.dp)
                Text(if (copied) copiedLabel else "Copy all", color = if (copied) theme.ink else theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (codes.isEmpty()) {
            Text("No codes left", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        } else {
            val rows = (codes.size + 1) / 2
            Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                for (row in 0 until rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        for (col in 0 until 2) {
                            val index = row * 2 + col
                            if (index < codes.size) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 40.dp)
                                        .clip(cellShape)
                                        .background(theme.surfaceRaised)
                                        .border(1.dp, theme.line, cellShape),
                                ) {
                                    Text(codes[index], color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center)
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
        Text("Each code works once. Keep them somewhere safe.", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
    }
}
