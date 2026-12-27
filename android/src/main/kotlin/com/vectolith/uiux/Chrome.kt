package com.vectolith.uiux

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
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
            .border(1.dp, VLColor.line)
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
            .border(1.dp, VLColor.line)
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
        Text(name, color = VLColor.white, fontSize = VLTypography.title.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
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
        Text(title, color = VLColor.white, fontSize = VLTypography.display.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        if (lead != null) Text(lead, color = VLColor.body, fontSize = VLTypography.body.sp)
    }
}

/** Side drawer over a scrim: glass panel with a title and a close control. */
@Composable
fun VLDrawer(title: String, open: Boolean, onClose: () -> Unit, content: @Composable () -> Unit) {
    if (!open) return
    Box(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = VLOpacity.scrim))) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .width(320.dp)
                .clip(RoundedCornerShape(VLRadius.card.dp))
                .background(VLGlass.fill.first())
                .border(1.dp, VLGlass.edge, RoundedCornerShape(VLRadius.card.dp))
                .padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(title, color = VLColor.white, fontSize = VLTypography.title.sp)
                Spacer(Modifier.weight(1f))
                Text("Close", color = VLColor.mute, fontSize = VLTypography.caption.sp, modifier = Modifier.padding(4.dp))
            }
            content()
        }
    }
}
