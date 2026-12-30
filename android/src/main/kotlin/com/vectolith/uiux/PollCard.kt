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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Poll card with answer options that turn into percentage bars after a vote. */
@Composable
fun VLPollCard(
    modifier: Modifier = Modifier,
    question: String = "Which surface do you use most?",
    options: List<String> = listOf("Glass", "Card", "Plain"),
    votes: List<Int> = listOf(12, 7, 3),
    enabled: Boolean = true,
    onVote: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var voted by remember { mutableStateOf<Int?>(null) }
    val counts = options.indices.map { i -> votes.getOrElse(i) { 0 } + if (voted == i) 1 else 0 }
    val total = counts.sum().coerceAtLeast(1)
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Text(question, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            options.forEachIndexed { i, option ->
                val pct = (counts[i] * 100f / total).roundToInt()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(VLRadius.medium.dp))
                        .background(theme.surfaceRaised)
                        .border(1.dp, if (voted == i) theme.accent else theme.line, RoundedCornerShape(VLRadius.medium.dp))
                        .clickable(enabled = enabled && voted == null, role = Role.Button) {
                            voted = i
                            onVote?.invoke(i)
                        }
                        .semantics {
                            contentDescription = if (voted == null) option else "$option, $pct percent"
                            this.selected = voted == i
                        },
                ) {
                    if (voted != null) {
                        Box(
                            Modifier
                                .fillMaxWidth(counts[i] / total.toFloat())
                                .height(44.dp)
                                .background(if (i == voted) theme.accent.copy(alpha = 0.35f) else theme.surfaceRaised)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = VLSpace.s3.dp),
                    ) {
                        Text(option, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = if (voted == i) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.weight(1f))
                        if (voted != null) {
                            Text("$pct%", color = theme.inkBody, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (voted == null) "$total votes" else "Thanks for voting · $total votes",
                    color = theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    modifier = Modifier.weight(1f),
                )
                if (voted != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) { voted = null }
                            .padding(horizontal = VLSpace.s2.dp)
                            .semantics { contentDescription = "Undo vote" },
                    ) {
                        Text("Undo", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
