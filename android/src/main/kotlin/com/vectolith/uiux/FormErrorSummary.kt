package com.vectolith.uiux

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Form error summary listing invalid fields with fix controls and a dismiss action. */
@Composable
fun VLFormErrorSummary(
    modifier: Modifier = Modifier,
    errors: List<String> = listOf("Email is required", "Password is too short", "Terms must be accepted"),
    enabled: Boolean = true,
    onFix: ((Int) -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var resolved by remember { mutableStateOf(setOf<Int>()) }
    var dismissed by remember { mutableStateOf(false) }
    val allResolved = errors.isNotEmpty() && resolved.size == errors.size
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            if (dismissed) {
                Text("Errors dismissed", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (allResolved) "All errors resolved" else "${errors.size - resolved.size} fields need attention",
                        color = if (allResolved) theme.ink else theme.danger,
                        fontSize = VLTypography.body.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                onDismiss?.invoke()
                                dismissed = true
                            }
                            .padding(horizontal = VLSpace.s2.dp)
                            .semantics { contentDescription = "Dismiss errors" },
                    ) {
                        Text("Dismiss", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                errors.forEachIndexed { i, message ->
                    val done = resolved.contains(i)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        Text(if (done) "✓" else "!", color = if (done) theme.ink else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Bold)
                        Text(
                            message,
                            color = if (done) theme.inkMuted else theme.ink,
                            fontSize = VLTypography.caption.sp,
                            textDecoration = if (done) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                        )
                        if (!done) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clickable(enabled = enabled, role = Role.Button) {
                                        resolved = resolved + i
                                        onFix?.invoke(i)
                                    }
                                    .padding(horizontal = VLSpace.s2.dp)
                                    .semantics { contentDescription = "Fix $message" },
                            ) {
                                Text("Fix", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
