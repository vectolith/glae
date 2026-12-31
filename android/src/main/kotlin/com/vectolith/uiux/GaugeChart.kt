package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Semicircular gauge: a rounded arc filled to a percentage, the reading and unit in the centre and
 *  a caption below. */
@Composable
fun VLGaugeChart(
    modifier: Modifier = Modifier,
    percent: Double = 72.0,
    value: String = "72",
    caption: String = "Mbps upload",
    label: String = "Connection speed",
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val clamped = percent.coerceIn(0.0, 100.0)
    val tone = if (clamped < 30.0) theme.danger else theme.accent
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp)
            .fillMaxWidth()
            .semantics { contentDescription = "$label, $value $caption, ${clamped.roundToInt()} percent" },
    ) {
        Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.fillMaxWidth().height(126.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val inset = 14.dp.toPx() / 2f + 1f
                val r = (size.height - inset).coerceAtLeast(1f)
                val cx = size.width / 2f
                val topLeft = Offset(cx - r, inset)
                val arcSize = Size(r * 2f, r * 2f)
                val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                drawArc(theme.line, 180f, 180f, false, topLeft, arcSize, style = stroke)
                if (clamped > 0.0) {
                    drawArc(tone, 180f, 180f * (clamped / 100.0).toFloat(), false, topLeft, arcSize, style = stroke)
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(bottom = VLSpace.s1.dp),
            ) {
                Text(value, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
                Text(caption, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        }
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
    }
}
