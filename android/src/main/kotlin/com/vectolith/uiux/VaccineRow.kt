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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLVaccineRowStatus { Done, Due, Overdue }

/** Immunisation record row: vaccine name, dose and date with a done, due or overdue status and a
 *  mark-done action. */
@Composable
fun VLVaccineRow(
    modifier: Modifier = Modifier,
    name: String = "Hepatitis B",
    dose: String = "Dose 2 of 3",
    date: String = "12 Jan 2027",
    status: VLVaccineRowStatus = VLVaccineRowStatus.Due,
    enabled: Boolean = true,
    onLog: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(status) }
    val icon = when (current) {
        VLVaccineRowStatus.Done -> VLIcons.checkCircle
        VLVaccineRowStatus.Due -> VLIcons.clock
        VLVaccineRowStatus.Overdue -> VLIcons.warning
    }
    val tone = when (current) {
        VLVaccineRowStatus.Done -> theme.accent
        VLVaccineRowStatus.Due -> theme.inkMuted
        VLVaccineRowStatus.Overdue -> theme.danger
    }
    val label = when (current) {
        VLVaccineRowStatus.Done -> "Done"
        VLVaccineRowStatus.Due -> "Due"
        VLVaccineRowStatus.Overdue -> "Overdue"
    }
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
            .padding(VLSpace.s3.dp)
            .semantics { contentDescription = "$name, $dose, $date, $label" },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(iconShape)
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, iconShape),
        ) {
            VLIconView(icon, tint = tone, size = VLIcon.large.dp)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text("$dose \u00B7 $date", color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
        }
        if (current == VLVaccineRowStatus.Done) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 32.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(50))
                    .padding(horizontal = VLSpace.s2.dp),
            ) {
                Text(label, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .clickable(enabled = enabled, role = Role.Button) {
                        current = VLVaccineRowStatus.Done
                        onLog?.invoke()
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "Mark $name $dose done" },
            ) {
                Text("Mark done", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
