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

/** Quiz question card with answer options, a check action and correct or incorrect feedback. */
@Composable
fun VLQuizCard(
    modifier: Modifier = Modifier,
    question: String = "Which component shows a short message over the screen?",
    options: List<String> = listOf("Popover", "Toast", "Sheet"),
    correctIndex: Int = 1,
    enabled: Boolean = true,
    onCheck: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf<Int?>(null) }
    var checked by remember { mutableStateOf(false) }
    val isCorrect = selected == correctIndex
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Text(question, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            options.forEachIndexed { i, option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(VLRadius.medium.dp))
                        .background(theme.surfaceRaised)
                        .border(
                            if (selected == i) 2.dp else 1.dp,
                            if (selected == i) theme.accent else theme.line,
                            RoundedCornerShape(VLRadius.medium.dp),
                        )
                        .clickable(enabled = enabled && !checked, role = Role.Button) { selected = i }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics {
                            contentDescription = option
                            this.selected = selected == i
                        },
                ) {
                    Text(
                        option,
                        color = theme.ink,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = if (selected == i) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f),
                    )
                    if (checked && i == correctIndex) VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                    else if (checked && selected == i) VLIconView(VLIcons.close, tint = theme.danger, size = VLIcon.small.dp)
                }
            }
            if (checked) {
                Text(
                    if (isCorrect) "Correct — nice work" else "Not quite — the answer is ${options.getOrNull(correctIndex) ?: ""}",
                    color = if (isCorrect) theme.ink else theme.danger,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (checked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Button) {
                            selected = null
                            checked = false
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Try again" },
                ) {
                    Text("Try again", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected == null) theme.inkMuted else theme.accent)
                        .clickable(enabled = enabled && selected != null, role = Role.Button) {
                            checked = true
                            onCheck?.invoke(isCorrect)
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Check answer" },
                ) {
                    Text("Check answer", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
