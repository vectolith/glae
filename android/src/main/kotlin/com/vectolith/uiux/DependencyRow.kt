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

/** Dependency row: package name, current and latest versions, update badge and an update action. */
@Composable
fun VLDependencyRow(
    modifier: Modifier = Modifier,
    name: String = "gradle",
    current: String = "8.7",
    latest: String = "8.9",
    scope: String = "build tool",
    enabled: Boolean = true,
    onUpdate: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var version by remember { mutableStateOf(current) }
    val outdated = version != latest
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s1.dp),
    ) {
        VLIconView(VLIcons.`package`, tint = theme.inkMuted, size = VLIcon.medium.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
            Text("$version → $latest · $scope", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
        }
        if (outdated) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .clickable(enabled = enabled, role = Role.Button) {
                        version = latest
                        onUpdate?.invoke(latest)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "Update $name to $latest" },
            ) {
                Text("Update", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier.heightIn(min = 44.dp),
            ) {
                VLIconView(VLIcons.checkCircle, tint = theme.inkMuted, size = VLIcon.small.dp)
                Text("Up to date", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

