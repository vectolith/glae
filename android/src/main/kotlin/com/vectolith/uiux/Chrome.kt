package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Glass top bar: wordmark on the left, actions on the right, one hairline under it. */
@Composable
fun VLTopBar(
    modifier: Modifier = Modifier,
    leading: @Composable RowScope.() -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(VLGlass.fill.first())
            .drawBehind {
                drawLine(
                    color = VLColor.line,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(horizontal = VLSpace.s4.dp),
    ) {
        leading()
        Spacer(Modifier.weight(1f))
        trailing()
    }
}

/** Footer line centred under the content: a muted legal line and an optional note. */
@Composable
fun VLFooter(text: String, note: String? = null) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawLine(
                    color = VLColor.line,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(vertical = VLSpace.s4.dp),
    ) {
        Text(text, color = VLColor.mute, fontSize = VLTypography.caption.sp)
        if (note != null) Text(note, color = VLColor.faint, fontSize = VLTypography.caption.sp)
    }
}

/** Product wordmark: an optional glyph beside the name in the heading face. */
@Composable
fun VLWordmark(name: String, glyph: ImageVector? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (glyph != null) Icon(glyph, contentDescription = null, tint = VLColor.white, modifier = Modifier.size(VLIcon.medium.dp))
        Text(name, color = VLColor.white, fontSize = VLTypography.title.sp, fontWeight = FontWeight.Bold)
    }
}

/** Page header: an uppercase eyebrow, a large title and an optional one-paragraph lead. */
@Composable
fun VLPageHeader(eyebrow: String, title: String, lead: String? = null) {
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(eyebrow.uppercase(), color = VLColor.mute, fontSize = VLTypography.caption.sp)
        Text(title, color = VLColor.white, fontSize = VLTypography.display.sp, fontWeight = FontWeight.SemiBold)
        if (lead != null) Text(lead, color = VLColor.body, fontSize = VLTypography.body.sp)
    }
}

/** Side drawer over a scrim: glass panel with a title and a close control. */
@Composable
fun VLDrawer(title: String, open: Boolean, onClose: () -> Unit, content: @Composable () -> Unit) {
    if (!open) return
    Box(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = VLOpacity.scrim))) {
        Box(Modifier.matchParentSize().clickable(onClick = onClose))
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .width(320.dp)
                .clip(RoundedCornerShape(VLRadius.card.dp))
                .background(VLGlass.fill.first())
                .drawBehind {
                    drawRoundRect(
                        color = VLGlass.edge,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(VLRadius.card.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                }
                .padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(title, color = VLColor.white, fontSize = VLTypography.title.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    "Close",
                    color = VLColor.mute,
                    fontSize = VLTypography.caption.sp,
                    modifier = Modifier.clickable(onClick = onClose).padding(4.dp),
                )
            }
            content()
        }
    }
}
