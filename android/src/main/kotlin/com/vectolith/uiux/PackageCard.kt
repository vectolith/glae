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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Package card: package name, version, license, download count and an install toggle. */
@Composable
fun VLPackageCard(
    modifier: Modifier = Modifier,
    name: String = "glae",
    version: String = "1.0.0",
    license: String = "MIT",
    downloads: String = "12.4k",
    installed: Boolean = false,
    enabled: Boolean = true,
    onInstall: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isInstalled by remember { mutableStateOf(installed) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.`package`, tint = theme.ink, size = VLIcon.medium.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                Text("v$version · $license", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isInstalled) theme.accent else theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) {
                        isInstalled = !isInstalled
                        onInstall?.invoke(isInstalled)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics {
                        contentDescription = if (isInstalled) "Uninstall $name" else "Install $name"
                        this.selected = isInstalled
                    },
            ) {
                if (isInstalled) VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
                Text(if (isInstalled) "Installed" else "Install", color = if (isInstalled) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            VLIconView(VLIcons.download, tint = theme.inkMuted, size = VLIcon.small.dp)
            Text("$downloads downloads", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
    }
}

