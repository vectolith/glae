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

/** Medication row: pill icon, medicine name, dose and schedule, with a taken toggle that logs the dose. */
@Composable
fun VLMedicationRow(
    modifier: Modifier = Modifier,
    name: String = "Vitamin D",
    dose: String = "1000 IU",
    schedule: String = "Daily · 08:00",
    taken: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isTaken by remember { mutableStateOf(taken) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(40.dp).clip(CircleShape).background(if (isTaken) theme.accent else theme.surfaceRaised),
        ) {
            VLIconView(VLIcons.monitorHeart, tint = if (isTaken) theme.onAccent else theme.ink, size = VLIcon.medium.dp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            Text("$dose · $schedule", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(if (isTaken) theme.accent else theme.surfaceRaised)
                .clickable(enabled = enabled, role = Role.Button) {
                    isTaken = !isTaken
                    onToggle?.invoke(isTaken)
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics {
                    contentDescription = if (isTaken) "$name taken, tap to undo" else "Mark $name taken"
                    this.selected = isTaken
                },
        ) {
            if (isTaken) VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
            Text(if (isTaken) "Taken" else "Take", color = if (isTaken) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
