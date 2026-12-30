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

/** Test result row with a status icon, test name, duration and expandable failure message. */
@Composable
fun VLTestResultRow(
    modifier: Modifier = Modifier,
    name: String = "testIconMap",
    suite: String = "icons",
    status: String = "failed",
    duration: String = "12 ms",
    message: String = "Expected 104 icons, found 105",
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var expanded by remember { mutableStateOf(false) }
    val icon = when (status) {
        "failed" -> VLIcons.closeCircle
        "skipped" -> VLIcons.remove
        else -> VLIcons.checkCircle
    }
    val tint = when (status) {
        "failed" -> theme.danger
        "skipped" -> theme.inkMuted
        else -> theme.ink
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surface)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s1.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(enabled = enabled && status == "failed", role = Role.Button) { expanded = !expanded }
                .semantics { contentDescription = "$name, $status, $duration" },
        ) {
            VLIconView(icon, tint = tint, size = VLIcon.medium.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                Text(suite, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Text(duration, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            if (status == "failed") {
                VLIconView(if (expanded) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
            }
        }
        if (expanded && status == "failed") {
            Text(
                message,
                color = theme.danger,
                fontSize = VLTypography.caption.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised)
                    .padding(VLSpace.s3.dp),
            )
        }
    }
}
