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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Water intake tracker: a row of glass fill markers that fill as you log water, with the count,
 *  daily goal and add and remove controls. */
@Composable
fun VLWaterTracker(
    modifier: Modifier = Modifier,
    count: Int = 4,
    goal: Int = 8,
    enabled: Boolean = true,
    onCountChange: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val safeGoal = goal.coerceAtLeast(1)
    var logged by remember { mutableStateOf(count.coerceIn(0, safeGoal)) }
    fun set(next: Int) {
        val clamped = next.coerceIn(0, safeGoal)
        logged = clamped
        onCountChange?.invoke(clamped)
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .border(1.dp, theme.line, RoundedCornerShape(VLRadius.card.dp))
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.waterDrop, tint = theme.ink, size = VLIcon.medium.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text("Water", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                Text("$logged of $safeGoal glasses", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled && logged > 0, role = Role.Button) { set(logged - 1) }
                    .semantics { contentDescription = "Remove a glass" },
            ) { VLIconView(VLIcons.remove, tint = theme.ink, size = VLIcon.medium.dp) }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(theme.accent)
                    .clickable(enabled = enabled && logged < safeGoal, role = Role.Button) { set(logged + 1) }
                    .semantics { contentDescription = "Add a glass" },
            ) { VLIconView(VLIcons.add, tint = theme.onAccent, size = VLIcon.medium.dp) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(safeGoal) { index ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(if (index < logged) theme.accent else theme.surfaceRaised),
                )
            }
        }
    }
}
