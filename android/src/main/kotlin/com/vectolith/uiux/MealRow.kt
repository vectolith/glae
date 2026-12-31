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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Meal log row: meal name and description with calories and macros, and a Log button that switches
 *  to a logged state. */
@Composable
fun VLMealRow(
    modifier: Modifier = Modifier,
    title: String = "Lunch",
    items: String = "Rice, beans and plantain",
    calories: String = "520 kcal",
    protein: String = "21 g",
    carbs: String = "64 g",
    fat: String = "14 g",
    loggedInitially: Boolean = false,
    enabled: Boolean = true,
    onLog: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var logged by remember { mutableStateOf(loggedInitially) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val iconShape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s3.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(iconShape)
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, iconShape),
        ) {
            VLIconView(VLIcons.fire, tint = if (logged) theme.accent else theme.inkMuted, size = VLIcon.large.dp)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(items, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$calories \u00B7 P $protein \u00B7 C $carbs \u00B7 F $fat", color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 1)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(if (logged) theme.surfaceRaised else theme.accent)
                .border(1.dp, if (logged) theme.line else theme.accent, RoundedCornerShape(50))
                .clickable(enabled = enabled, role = Role.Button) {
                    logged = !logged
                    onLog?.invoke(logged)
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = if (logged) "$title logged, tap to undo" else "Log $title" },
        ) {
            VLIconView(if (logged) VLIcons.check else VLIcons.add, tint = if (logged) theme.ink else theme.onAccent, size = VLIcon.small.dp)
            Text(if (logged) "Logged" else "Log", color = if (logged) theme.ink else theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
