package com.vectolith.uiux

import androidx.compose.foundation.background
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

/** Multi-step wizard header: back and close controls, step count, title and segmented progress. */
@Composable
fun VLWizardHeader(
    title: String,
    step: Int,
    total: Int,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val steps = total.coerceAtLeast(1)
    val current = step.coerceIn(1, steps)
    Column(
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            if (onBack != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = enabled, role = Role.Button) { onBack() }
                        .semantics { contentDescription = "Back" },
                ) {
                    Text("\u2039", color = theme.ink, fontSize = 22.sp)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("STEP $current OF $steps", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    title,
                    color = theme.ink,
                    fontSize = VLTypography.title.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { contentDescription = "Step $current of $steps, $title" },
                )
                if (subtitle != null) {
                    Text(subtitle, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (onClose != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = enabled, role = Role.Button) { onClose() }
                        .semantics { contentDescription = "Close" },
                ) {
                    Text("\u2715", color = theme.inkMuted, fontSize = 13.sp)
                }
            }
        }
        Spacer(Modifier.height(VLSpace.s3.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            repeat(steps) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (index < current) theme.accent else theme.line),
                )
            }
        }
    }
}
