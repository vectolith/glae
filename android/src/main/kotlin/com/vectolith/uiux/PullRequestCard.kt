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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pull request card with number, title, branches, checks summary and merge action. */
@Composable
fun VLPullRequestCard(
    modifier: Modifier = Modifier,
    number: String = "#42",
    title: String = "Add icon system",
    source: String = "feat/icons",
    target: String = "main",
    checks: String = "3/3 passed",
    diffStat: String = "+240 -18",
    merged: Boolean = false,
    enabled: Boolean = true,
    onMerge: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var done by remember { mutableStateOf(merged) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                VLIconView(VLIcons.gitMerge, tint = if (done) theme.inkMuted else theme.ink, size = VLIcon.medium.dp)
                Text(number, color = theme.inkMuted, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text(title, color = if (done) theme.inkMuted else theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(if (done) theme.surfaceRaised else theme.accent)
                        .padding(horizontal = VLSpace.s2.dp, vertical = 3.dp),
                ) {
                    Text(if (done) "Merged" else "Open", color = if (done) theme.inkMuted else theme.onAccent, fontSize = (VLTypography.caption - 1).sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                Text(source, color = theme.inkBody, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
                VLIconView(VLIcons.arrowForward, tint = theme.inkMuted, size = VLIcon.small.dp)
                Text(target, color = theme.inkBody, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                Text(diffStat, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                VLIconView(VLIcons.checkCircle, tint = theme.ink, size = VLIcon.small.dp)
                Text(checks, color = theme.inkBody, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (done) theme.surfaceRaised else theme.accent)
                        .clickable(enabled = enabled && !done, role = Role.Button) {
                            done = true
                            onMerge?.invoke()
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = if (done) "Pull request merged" else "Merge pull request $number" },
                ) {
                    Text(if (done) "Merged" else "Merge", color = if (done) theme.inkMuted else theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
