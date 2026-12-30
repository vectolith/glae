package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Section header that pins to the top of a scrolling list and condenses once content scrolls under it. */
@Composable
fun VLStickyHeader(
    modifier: Modifier = Modifier,
    title: String = "Activity",
    subtitle: String? = "12 updates",
    actionTitle: String? = null,
    condensed: Boolean = false,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val shape = RoundedCornerShape(VLRadius.large.dp)
    VLGlassSurface(VLGlassStyle.Surface, modifier.semantics(mergeDescendants = true) {
        contentDescription = if (subtitle != null && !condensed) "$title, $subtitle" else title
    }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VLSpace.s4.dp, vertical = if (condensed) VLSpace.s2.dp else VLSpace.s3.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = theme.ink,
                    fontSize = if (condensed) (VLTypography.title * 0.82f).sp else VLTypography.title.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                if (subtitle != null && !condensed) {
                    Text(subtitle, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
                }
            }
            if (actionTitle != null && onAction != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .border(1.dp, theme.line, shape)
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = actionTitle },
                ) {
                    Text(actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
