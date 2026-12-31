package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/** Leaderboard row with rank, avatar, name, score and a rank movement indicator. */
@Composable
fun VLLeaderboardRow(
    modifier: Modifier = Modifier,
    rank: Int = 1,
    name: String = "Maya R.",
    score: String = "2,480",
    delta: Int = 2,
    highlighted: Boolean = false,
) {
    val theme = LocalVLTheme.current
    val deltaIcon = when {
        delta > 0 -> VLIcons.arrowUp
        delta < 0 -> VLIcons.arrowDown
        else -> null
    }
    val deltaText = if (delta == 0) "—" else "${abs(delta)}"
    val label = "Rank $rank, $name, $score points, " + when {
        delta > 0 -> "up $delta"
        delta < 0 -> "down ${abs(delta)}"
        else -> "no change"
    }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (highlighted) theme.surfaceRaised else Color.Transparent)
            .border(1.dp, if (highlighted) theme.lineStrong else Color.Transparent, shape)
            .padding(horizontal = VLSpace.s3.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (rank <= 3) theme.accent else theme.surfaceRaised),
        ) {
            Text("$rank", color = if (rank <= 3) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(34.dp).clip(CircleShape).background(theme.surfaceRaised).border(1.dp, theme.line, CircleShape),
        ) {
            Text(name.take(1), color = theme.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                if (deltaIcon != null) VLIconView(deltaIcon, tint = if (delta < 0) theme.danger else theme.inkMuted, size = 10.dp)
                Text(deltaText, color = if (delta < 0) theme.danger else theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        Text(score, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
    }
}
