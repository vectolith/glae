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

/** Repository card: name, description, language, stars and forks with a star toggle. */
@Composable
fun VLRepoCard(
    modifier: Modifier = Modifier,
    name: String = "glae",
    owner: String = "vectolith",
    summary: String = "Black and white Liquid Glass components for Apple and Android",
    language: String = "Kotlin",
    stars: Int = 1240,
    forks: Int = 84,
    starred: Boolean = false,
    enabled: Boolean = true,
    onStar: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var isStarred by remember { mutableStateOf(starred) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val count = stars + if (isStarred) 1 else 0
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            VLIconView(VLIcons.code, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Text("$owner/$name", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isStarred) theme.accent else theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) {
                        isStarred = !isStarred
                        onStar?.invoke(isStarred)
                    }
                    .padding(horizontal = VLSpace.s2.dp)
                    .semantics {
                        contentDescription = if (isStarred) "Unstar repository" else "Star repository"
                        this.selected = isStarred
                    },
            ) {
                VLIconView(if (isStarred) VLIcons.star else VLIcons.starOutline, tint = if (isStarred) theme.onAccent else theme.ink, size = VLIcon.small.dp)
                Text("$count", color = if (isStarred) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(summary, color = theme.inkBody, fontSize = VLTypography.caption.sp, maxLines = 2)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(theme.inkMuted))
                Text(language, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                VLIconView(VLIcons.fork, tint = theme.inkMuted, size = VLIcon.small.dp)
                Text("$forks", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
    }
}
