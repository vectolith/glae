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

/** Flashcard with a question face, a reveal toggle and right / again review buttons. */
@Composable
fun VLFlashcard(
    modifier: Modifier = Modifier,
    question: String = "What does GLÆ stand for?",
    answer: String = "A black-and-white Liquid Glass component library for SwiftUI and Compose.",
    enabled: Boolean = true,
    onAgain: (() -> Unit)? = null,
    onKnow: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var revealed by remember { mutableStateOf(false) }
    var reviewed by remember { mutableStateOf<Boolean?>(null) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp).then(
                if (reviewed == true) Modifier else Modifier
            ),
        ) {
            Text(
                if (revealed) "ANSWER" else "QUESTION",
                color = theme.inkMuted,
                fontSize = (VLTypography.caption - 1).sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (revealed) answer else question,
                color = theme.ink,
                fontSize = VLTypography.body.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
            )
            if (!revealed) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) { revealed = true }
                        .semantics { contentDescription = "Show answer" },
                ) {
                    Text("Show answer", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.surfaceRaised)
                            .clickable(enabled = enabled, role = Role.Button) {
                                reviewed = false
                                revealed = false
                                onAgain?.invoke()
                            }
                            .semantics { contentDescription = "Review again" },
                    ) {
                        Text("Again", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(theme.accent)
                            .clickable(enabled = enabled, role = Role.Button) {
                                reviewed = true
                                onKnow?.invoke()
                            }
                            .semantics {
                                contentDescription = "Mark as known"
                                this.selected = reviewed == true
                            },
                    ) {
                        if (reviewed == true) { VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp); Spacer(Modifier.width(4.dp)) }
                        Text("Got it", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
