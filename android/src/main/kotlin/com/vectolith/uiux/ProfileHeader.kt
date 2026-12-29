package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Profile header: avatar, name with an optional verified mark, handle, bio, a row of stats and primary
 * and secondary actions on 44dp targets, with compact, loading and disabled states.
 */
@Composable
fun VLProfileHeader(
    name: String,
    handle: String,
    initial: String,
    modifier: Modifier = Modifier,
    bio: String = "",
    verified: Boolean = false,
    stats: List<Pair<String, String>> = emptyList(),
    primaryTitle: String = "Follow",
    secondaryTitle: String? = "Message",
    compact: Boolean = false,
    loading: Boolean = false,
    enabled: Boolean = true,
    onPrimary: () -> Unit = {},
    onSecondary: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val avatarSize = if (compact) 44.dp else 64.dp
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier.fillMaxWidth().padding(VLSpace.s4.dp).alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, CircleShape),
            ) {
                Text(initial, color = theme.ink, fontSize = if (compact) 15.sp else 20.sp, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                    Text(name, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    if (verified) {
                        VLVerifiedMark(size = VLIcon.medium)
                    }
                }
                Text(handle, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        if (!compact && bio.isNotEmpty()) {
            Text(bio, color = theme.inkBody, fontSize = VLTypography.body.sp)
        }
        if (stats.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s4.dp)) {
                stats.forEach { (label, value) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(value, color = theme.ink, fontSize = VLTypography.numeric.sp, fontWeight = FontWeight.SemiBold)
                        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onPrimary)
                    .semantics {
                        contentDescription = primaryTitle
                        if (loading) stateDescription = "Loading"
                    },
            ) {
                Text(if (loading) "$primaryTitle\u2026" else primaryTitle, color = theme.onAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (secondaryTitle != null && onSecondary != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.ink.copy(alpha = 0.08f))
                        .border(1.dp, theme.line, RoundedCornerShape(50))
                        .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onSecondary)
                        .semantics { contentDescription = secondaryTitle },
                ) {
                    Text(secondaryTitle, color = theme.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
