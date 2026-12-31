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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Customer review card with author, star rating, date, body text and a helpful action. */
@Composable
fun VLReviewCard(
    modifier: Modifier = Modifier,
    author: String = "Maya R.",
    rating: Int = 4,
    date: String = "Dec 28",
    text: String = "Solid build and quick delivery.",
    helpfulCount: Int = 12,
    onHelpful: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val stars = rating.coerceIn(0, 5)
    var helpful by remember { mutableStateOf(false) }
    var count by remember { mutableStateOf(helpfulCount) }
    VLGlassSurface(VLGlassStyle.Surface, modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(theme.surfaceRaised).border(1.dp, theme.line, CircleShape),
                ) {
                    Text(author.take(1), color = theme.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(author, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    Text(date, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                Row(
                    modifier = Modifier.semantics { contentDescription = "Rated $stars out of 5" },
                ) {
                    (1..5).forEach { index ->
                        VLIconView(VLIcons.star, tint = if (index <= stars) theme.ink else theme.inkFaint, size = VLIcon.small.dp)
                    }
                }
            }
            Text(text, color = theme.inkBody, fontSize = VLTypography.body.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (helpful) theme.surfaceRaised else Color.Transparent)
                    .border(1.dp, theme.line, RoundedCornerShape(50))
                    .clickable(role = Role.Button) {
                        helpful = !helpful
                        count += if (helpful) 1 else -1
                        if (helpful) onHelpful?.invoke()
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics {
                        contentDescription = "Mark review helpful, $count found this helpful"
                        selected = helpful
                    },
            ) {
                Text("▲", color = if (helpful) theme.ink else theme.inkMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                Text("Helpful · $count", color = if (helpful) theme.ink else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
