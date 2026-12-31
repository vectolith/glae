package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

enum class VLPasswordStrengthStrength { Weak, Fair, Good, Strong }

/** Password strength meter: a four-segment score bar, a strength label and the requirement
 *  checklist with met and unmet rows, plus an optional generate action. */
@Composable
fun VLPasswordStrength(
    modifier: Modifier = Modifier,
    strength: VLPasswordStrengthStrength = VLPasswordStrengthStrength.Fair,
    requirements: List<String> = listOf("8+ characters", "Upper and lowercase", "A number", "A symbol"),
    met: List<Boolean> = listOf(true, true, false, false),
    enabled: Boolean = true,
    onGenerate: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val score = when (strength) {
        VLPasswordStrengthStrength.Weak -> 1
        VLPasswordStrengthStrength.Fair -> 2
        VLPasswordStrengthStrength.Good -> 3
        VLPasswordStrengthStrength.Strong -> 4
    }
    val label = when (strength) {
        VLPasswordStrengthStrength.Weak -> "Weak"
        VLPasswordStrengthStrength.Fair -> "Fair"
        VLPasswordStrengthStrength.Good -> "Good"
        VLPasswordStrengthStrength.Strong -> "Strong"
    }
    val tone = if (strength == VLPasswordStrengthStrength.Weak) theme.danger else theme.accent
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            VLIconView(VLIcons.lock, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Text("Password strength", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(label, color = tone, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Password strength $label, $score of 4" },
        ) {
            for (index in 0 until 4) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (index < score) tone else theme.line),
                )
            }
        }
        requirements.forEachIndexed { index, text ->
            val ok = index < met.size && met[index]
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.semantics { contentDescription = "$text, ${if (ok) "met" else "not met"}" },
            ) {
                VLIconView(if (ok) VLIcons.check else VLIcons.close, tint = if (ok) theme.ink else theme.inkMuted, size = VLIcon.small.dp)
                Text(text, color = if (ok) theme.inkBody else theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        if (onGenerate != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(50))
                    .clickable(enabled = enabled, role = Role.Button) { onGenerate() }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "Suggest strong password" },
            ) {
                VLIconView(VLIcons.sparkle, tint = theme.ink, size = VLIcon.small.dp)
                Text("Suggest strong password", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
