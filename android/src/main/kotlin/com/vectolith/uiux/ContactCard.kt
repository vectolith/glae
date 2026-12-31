package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

/** Contact card with avatar, name, role, company, contact actions and expandable details. */
@Composable
fun VLContactCard(
    modifier: Modifier = Modifier,
    name: String = "Maya Rivera",
    role: String = "Product Designer",
    company: String = "GLÆ Studio",
    email: String = "maya@example.com",
    phone: String? = null,
    expanded: Boolean = false,
    enabled: Boolean = true,
    onEmail: (() -> Unit)? = null,
    onCall: (() -> Unit)? = null,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var open by remember { mutableStateOf(expanded) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(theme.surfaceRaised).border(1.dp, theme.line, CircleShape),
                ) {
                    Text(name.take(1), color = theme.ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(name, color = theme.ink, fontSize = (VLTypography.title * 0.8f).sp, fontWeight = FontWeight.SemiBold)
                    Text("$role · $company", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(role = Role.Button) {
                            open = !open
                            onToggle?.invoke(open)
                        }
                        .semantics { contentDescription = if (open) "Hide details" else "Show details" },
                ) {
                    VLIconView(if (open) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
                }
            }
            if (open) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(email, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                    if (phone != null) Text(phone, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) { onEmail?.invoke() }
                        .semantics { contentDescription = "Email $name" },
                ) {
                    Text("Email", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                if (onCall != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.surfaceRaised)
                            .border(1.dp, theme.line, RoundedCornerShape(50))
                            .clickable(enabled = enabled, role = Role.Button, onClick = onCall)
                            .semantics { contentDescription = "Call $name" },
                    ) {
                        Text("Call", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
