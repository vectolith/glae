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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Activity row for a workout: type icon, title, duration, calories and distance, expanding to
 *  show pace and heart-rate zone details on tap. */
@Composable
fun VLWorkoutRow(
    modifier: Modifier = Modifier,
    icon: ImageVector = VLIcons.run,
    title: String = "Morning run",
    duration: String = "32:10",
    calories: String = "284 kcal",
    distance: String = "5.2 km",
    detail: String = "Avg pace 6:11 /km · Zone 3",
    expandedInitially: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var expanded by remember { mutableStateOf(expandedInitially) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    expanded = !expanded
                    onToggle?.invoke(expanded)
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics {
                    contentDescription = "$title, $duration, $calories, $distance"
                    stateDescription = if (expanded) "Expanded" else "Collapsed"
                },
        ) {
            VLIconView(icon, tint = theme.ink, size = VLIcon.large.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("$duration · $calories · $distance", color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
            }
            VLIconView(if (expanded) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
        }
        if (expanded) {
            Text(
                detail,
                color = theme.inkBody,
                fontSize = VLTypography.caption.sp,
                modifier = Modifier.fillMaxWidth().padding(start = VLSpace.s3.dp, end = VLSpace.s3.dp, bottom = VLSpace.s3.dp),
            )
        }
    }
}
