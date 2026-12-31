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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sleep stages chart: a block per stage through the night coloured awake, REM, light and deep, with
 *  duration, quality and a goal line. */
@Composable
fun VLSleepChart(
    modifier: Modifier = Modifier,
    title: String = "Sleep",
    duration: String = "7h 24m",
    quality: String = "Good",
    goal: String = "8h goal",
    stages: List<Int> = listOf(0, 2, 3, 3, 2, 1, 2, 3, 2, 1, 0, 1, 2, 3, 2, 2, 1, 2, 0, 1, 2, 2, 1, 0),
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    fun height(stage: Int): Dp = when (stage) {
        0 -> 24.dp
        1 -> 44.dp
        2 -> 64.dp
        else -> 88.dp
    }
    fun tone(stage: Int): Color = when (stage) {
        0 -> theme.inkFaint
        1 -> theme.inkMuted
        2 -> theme.inkBody.copy(alpha = 0.75f)
        else -> theme.accent
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp)
            .semantics { contentDescription = "$title, $duration, $quality, $goal" },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(duration, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxWidth().height(88.dp),
        ) {
            stages.forEach { stage ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(height(stage))
                        .clip(RoundedCornerShape(VLRadius.small.dp))
                        .background(tone(stage)),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            listOf("Awake" to 0, "REM" to 1, "Light" to 2, "Deep" to 3).forEach { pair ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                    Box(Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(tone(pair.second)))
                    Text(pair.first, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(quality, color = theme.accent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(goal, color = theme.inkFaint, fontSize = VLTypography.caption.sp)
    }
}
