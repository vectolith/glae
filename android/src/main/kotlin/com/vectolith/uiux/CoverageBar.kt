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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Coverage bar: line and branch coverage percentages with a target marker and a metric switch. */
@Composable
fun VLCoverageBar(
    modifier: Modifier = Modifier,
    primaryLabel: String = "Lines",
    secondaryLabel: String = "Branches",
    primaryPercent: Int = 86,
    secondaryPercent: Int = 74,
    target: Int = 80,
    enabled: Boolean = true,
    onChange: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var showSecondary by remember { mutableStateOf(false) }
    val primary = primaryPercent.coerceIn(0, 100)
    val secondary = secondaryPercent.coerceIn(0, 100)
    val goal = target.coerceIn(0, 100)
    val percent = if (showSecondary) secondary else primary
    val label = if (showSecondary) secondaryLabel else primaryLabel
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(label, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("$percent%", color = if (percent >= goal) theme.ink else theme.danger, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text(" / target $goal%", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(theme.surfaceRaised)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                if (percent > 0) {
                    Box(
                        Modifier
                            .weight(percent.toFloat())
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (percent >= goal) theme.accent else theme.danger),
                    )
                }
                if (percent < 100) Spacer(Modifier.weight((100 - percent).toFloat()))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            listOf(primaryLabel to false, secondaryLabel to true).forEach { (title, isSecondary) ->
                val active = showSecondary == isSecondary
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (active) theme.accent else theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Tab) {
                            showSecondary = isSecondary
                            onChange?.invoke(title)
                        }
                        .padding(horizontal = VLSpace.s2.dp)
                        .semantics {
                            contentDescription = "$title coverage"
                            this.selected = active
                        },
                ) {
                    Text(title, color = if (active) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(if (percent >= goal) "On target" else "Below target", color = if (percent >= goal) theme.inkMuted else theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
