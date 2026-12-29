package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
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

/** One event on a timeline. */
data class VLTimelineEvent(
    val title: String,
    val time: String,
    val detail: String? = null,
    val done: Boolean = false,
    val active: Boolean = false,
)

/** Vertical event rail with hairline connector, dots, titles and timestamps. */
@Composable
fun VLTimeline(
    events: List<VLTimelineEvent>,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val theme = LocalVLTheme.current
    Column(modifier) {
        events.forEachIndexed { index, event ->
            val lit = event.active || event.done
            val label = event.title + ", " + event.time +
                (event.detail?.let { ", $it" } ?: "") +
                (if (event.active) ", current" else if (event.done) ", done" else "")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = label },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(12.dp)) {
                    Spacer(Modifier.height(5.dp))
                    Spacer(
                        Modifier
                            .width(if (compact) 8.dp else 10.dp)
                            .height(if (compact) 8.dp else 10.dp)
                            .clip(CircleShape)
                            .background(if (lit) theme.accent else theme.surfaceRaised)
                            .border(1.dp, if (lit) Color.Transparent else theme.lineStrong, CircleShape),
                    )
                    if (index < events.size - 1) {
                        Spacer(
                            Modifier
                                .width(1.dp)
                                .height(if (compact) 28.dp else 44.dp)
                                .background(theme.line),
                        )
                    }
                }
                Column(
                    Modifier
                        .padding(start = VLSpace.s3.dp)
                        .padding(bottom = if (index < events.size - 1) VLSpace.s2.dp else 0.dp),
                ) {
                    Text(
                        event.title,
                        color = if (lit) theme.ink else theme.inkBody,
                        fontSize = (if (compact) VLTypography.caption else VLTypography.body).sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (event.detail != null && !compact) {
                        Text(event.detail, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    }
                    Text(event.time, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
            }
        }
    }
}
