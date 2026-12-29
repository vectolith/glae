package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Onboarding callout pointing at a control: a bubble with a pointer, step counter, title, one line
 * of body, step dots and skip and next actions on 44dp targets.
 */
@Composable
fun VLCoachMark(
    step: Int,
    total: Int,
    title: String,
    message: String,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    pointerTop: Boolean = true,
    nextTitle: String = "Next",
) {
    val theme = LocalVLTheme.current
    val count = total.coerceAtLeast(1)
    val current = step.coerceIn(1, count)
    val last = current >= count
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.semantics { contentDescription = "Step $current of $count, $title" },
    ) {
        if (pointerTop) vlCoachPointer()
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .widthIn(max = 340.dp)
                .shadow(14.dp, shape)
                .background(theme.surfaceRaised, shape)
                .border(1.dp, theme.line, shape)
                .padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Step $current of $count", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (index in 0 until count) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .background(if (index < current) theme.accent else theme.line, CircleShape)
                        )
                    }
                }
            }
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(message, color = theme.inkBody, fontSize = VLTypography.caption.sp)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(role = Role.Button) { onSkip() }
                        .semantics { contentDescription = "Skip" }
                        .padding(horizontal = VLSpace.s1.dp),
                ) {
                    Text("Skip", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .background(theme.accent, CircleShape)
                        .clickable(role = Role.Button) { onNext() }
                        .padding(horizontal = VLSpace.s4.dp)
                        .semantics { contentDescription = if (last) "Done" else nextTitle },
                ) {
                    Text(if (last) "Done" else nextTitle, color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (!pointerTop) vlCoachPointer()
    }
}

@Composable
private fun vlCoachPointer() {
    val theme = LocalVLTheme.current
    Box(
        Modifier
            .size(12.dp)
            .rotate(45f)
            .background(theme.surfaceRaised, RectangleShape)
            .border(1.dp, theme.line, RectangleShape)
    )
}
