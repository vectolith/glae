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

/** Five-point survey scale with endpoint labels, a selectable value and a skip action. */
@Composable
fun VLSurveyScale(
    modifier: Modifier = Modifier,
    question: String = "How easy was setup?",
    lowLabel: String = "Very hard",
    highLabel: String = "Very easy",
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
    onSkip: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var value by remember { mutableStateOf<Int?>(null) }
    var skipped by remember { mutableStateOf(false) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            if (skipped) {
                Text("Question skipped", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            } else {
                Text(question, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                    (1..5).forEach { n ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(VLRadius.medium.dp))
                                .background(if (value == n) theme.accent else theme.surfaceRaised)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    value = n
                                    onSelect?.invoke(n)
                                }
                                .semantics {
                                    contentDescription = "$n of 5"
                                    this.selected = value == n
                                },
                        ) {
                            Text("$n", color = if (value == n) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Row {
                    Text(lowLabel, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                    Text(highLabel, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        value?.let { "Selected $it of 5" } ?: "Pick a number",
                        color = if (value == null) theme.inkMuted else theme.ink,
                        fontSize = VLTypography.caption.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                onSkip?.invoke()
                                skipped = true
                            }
                            .padding(horizontal = VLSpace.s2.dp)
                            .semantics { contentDescription = "Skip question" },
                    ) {
                        Text("Skip", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
