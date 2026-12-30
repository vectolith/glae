package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

/** Feedback form with category chips, a message field, a character count and a send action. */
@Composable
fun VLFeedbackForm(
    modifier: Modifier = Modifier,
    categories: List<String> = listOf("Bug", "Idea", "Other"),
    limit: Int = 240,
    enabled: Boolean = true,
    onSend: ((String, String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var category by remember { mutableStateOf(categories.firstOrNull() ?: "Idea") }
    var message by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            if (sent) {
                Text("Thanks for the feedback", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    categories.forEach { item ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (category == item) theme.accent else theme.surfaceRaised)
                                .clickable(enabled = enabled, role = Role.Button) { category = item }
                                .padding(horizontal = VLSpace.s3.dp)
                                .semantics {
                                    contentDescription = "Category $item"
                                    this.selected = category == item
                                },
                        ) {
                            Text(item, color = if (category == item) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 88.dp)
                        .clip(RoundedCornerShape(VLRadius.medium.dp))
                        .background(theme.surfaceRaised)
                        .border(
                            if (message.isEmpty()) 1.dp else 2.dp,
                            if (message.isEmpty()) theme.line else theme.accent,
                            RoundedCornerShape(VLRadius.medium.dp),
                        )
                        .padding(VLSpace.s3.dp),
                ) {
                    Text(
                        if (message.isEmpty()) "Tell us what happened" else message.take(limit),
                        color = if (message.isEmpty()) theme.inkMuted else theme.ink,
                        fontSize = VLTypography.body.sp,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${message.length.coerceAtMost(limit)} / $limit",
                        color = theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        modifier = Modifier.weight(1f),
                    )
                    if (message.isEmpty()) {
                        Text("Add a short message", color = theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (message.isEmpty()) theme.inkMuted else theme.accent)
                        .clickable(enabled = enabled && message.isNotEmpty(), role = Role.Button) {
                            onSend?.invoke(category, message)
                            sent = true
                        }
                        .semantics { contentDescription = "Send feedback" },
                ) {
                    Text("Send feedback", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
