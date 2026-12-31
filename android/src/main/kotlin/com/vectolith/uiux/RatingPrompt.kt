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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** In-app rating prompt with five stars, a short question and not now / submit actions. */
@Composable
fun VLRatingPrompt(
    modifier: Modifier = Modifier,
    question: String = "Enjoying GLÆ?",
    enabled: Boolean = true,
    onRate: ((Int) -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var rating by remember { mutableStateOf(0) }
    var sent by remember { mutableStateOf(false) }
    var dismissed by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            if (dismissed) {
                Text("Prompt dismissed", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            } else if (sent) {
                Text("Thanks for rating $rating of 5", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Text(question, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Row {
                    (1..5).forEach { star ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(44.dp).clickable(enabled = enabled, role = Role.Button) { rating = star }
                                .semantics {
                                    contentDescription = "$star stars"
                                    this.selected = star == rating
                                },
                        ) {
                            VLIconView(if (star <= rating) VLIcons.star else VLIcons.starOutline, tint = if (star <= rating) theme.ink else theme.inkFaint, size = 22.dp)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (rating == 0) theme.inkMuted else theme.accent)
                            .clickable(enabled = enabled && rating > 0, role = Role.Button) {
                                onRate?.invoke(rating)
                                sent = true
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = "Submit rating" },
                    ) {
                        Text("Submit", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                onDismiss?.invoke()
                                dismissed = true
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = "Not now" },
                    ) {
                        Text("Not now", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
