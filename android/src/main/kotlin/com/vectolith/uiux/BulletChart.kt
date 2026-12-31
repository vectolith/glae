package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Bullet chart: a horizontal bar for the current value against a target tick, with the value and
 *  target written above. */
@Composable
fun VLBulletChart(
    modifier: Modifier = Modifier,
    label: String = "Monthly revenue",
    value: Double = 18400.0,
    target: Double = 25000.0,
    max: Double = 30000.0,
    valueText: String = "$18.4k",
    targetText: String = "$25k target",
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    fun fraction(amount: Double): Float = if (max <= 0.0) 0f else (amount / max).coerceIn(0.0, 1.0).toFloat()
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp)
            .semantics { contentDescription = "$label, $valueText, $targetText" },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            Text(label, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
            Text(valueText, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(24.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(50))
                    .background(theme.line),
            )
            Box(
                Modifier
                    .width((maxWidth * fraction(value)).coerceAtLeast(12.dp))
                    .height(12.dp)
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(50))
                    .background(if (value >= target) theme.accent else theme.ink.copy(alpha = 0.55f)),
            )
            Box(
                Modifier
                    .offset(x = (maxWidth * fraction(target) - 1.dp).coerceAtLeast(0.dp))
                    .width(2.dp)
                    .height(24.dp)
                    .align(Alignment.CenterStart)
                    .background(theme.ink),
            )
        }
        Text(targetText, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
    }
}
