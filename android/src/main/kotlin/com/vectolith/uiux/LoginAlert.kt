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

/** New sign-in alert: device, location and time of a sign-in with approve and deny buttons that
 *  resolve the card to a result line. */
@Composable
fun VLLoginAlert(
    modifier: Modifier = Modifier,
    device: String = "MacBook Air",
    location: String = "Lagos, NG",
    time: String = "Today, 14:02",
    enabled: Boolean = true,
    onApprove: (() -> Unit)? = null,
    onDeny: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var outcome by remember { mutableStateOf<Int?>(null) }
    val resultText = when (outcome) {
        1 -> "Approved. Other sessions were signed out."
        2 -> "Secured. Every session was signed out and a password reset is on its way."
        else -> null
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val iconShape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(iconShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, iconShape),
            ) {
                VLIconView(VLIcons.shield, tint = if (outcome == 2) theme.danger else theme.accent, size = VLIcon.large.dp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("New sign-in", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text("$device \u00B7 $location", color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 1)
                Text(time, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        if (resultText != null) {
            Text(resultText, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) {
                            outcome = 1
                            onApprove?.invoke()
                        }
                        .semantics { contentDescription = "This was me, approve the sign-in" },
                ) {
                    Text("This was me", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .border(1.dp, theme.line, RoundedCornerShape(50))
                        .clickable(enabled = enabled, role = Role.Button) {
                            outcome = 2
                            onDeny?.invoke()
                        }
                        .semantics { contentDescription = "Not me, secure the account" },
                ) {
                    Text("Not me", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
