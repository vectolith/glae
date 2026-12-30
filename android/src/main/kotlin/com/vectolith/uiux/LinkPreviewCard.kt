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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Link preview card with a thumbnail, domain, title and summary, with a loading skeleton. */
@Composable
fun VLLinkPreviewCard(
    title: String,
    domain: String,
    modifier: Modifier = Modifier,
    summary: String = "",
    loading: Boolean = false,
    onOpen: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Surface, modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clickable(enabled = onOpen != null, role = Role.Button) { onOpen?.invoke() }
                .padding(VLSpace.s3.dp)
                .semantics {
                    contentDescription = "$domain: ${if (loading) "loading preview" else title}"
                },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp)),
            ) {
                Text("\u2197", color = theme.inkMuted, fontSize = 20.sp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    domain.uppercase(),
                    color = theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (loading) {
                    Box(Modifier.width(160.dp).height(10.dp).clip(RoundedCornerShape(50)).background(theme.line))
                    Box(Modifier.width(110.dp).height(10.dp).clip(RoundedCornerShape(50)).background(theme.line))
                } else {
                    Text(
                        title,
                        color = theme.ink,
                        fontSize = VLTypography.body.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (summary.isNotEmpty()) {
                        Text(
                            summary,
                            color = theme.inkMuted,
                            fontSize = VLTypography.caption.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
