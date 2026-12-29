package com.vectolith.uiux

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Infinite ticker strip: the content is duplicated and scrolls horizontally on a continuous loop. */
@Composable
fun VLMarquee(content: @Composable () -> Unit) {
    val transition = rememberInfiniteTransition(label = "marquee")
    val shift = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(VLMotion.loop, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "marquee-shift",
    )
    BoxWithConstraints(Modifier.fillMaxWidth().height(28.dp).clipToBounds()) {
        val width = constraints.maxWidth
        Row(
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.graphicsLayer { translationX = -shift.value * width },
        ) {
            content()
            content()
        }
    }
}

/** Stat tile: a small label over a tabular value on the glass surface. */
@Composable
fun VLStatTile(label: String, value: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(VLRadius.large.dp))
            .background(VLGlass.fill.first())
            .border(1.dp, VLColor.line, RoundedCornerShape(VLRadius.large.dp))
            .padding(VLSpace.s3.dp),
    ) {
        Text(label, color = VLColor.mute, fontSize = VLTypography.caption.sp)
        Text(value, color = VLColor.white, fontSize = VLTypography.title.sp)
    }
}

/** Round token icon with the ticker initial and an optional chain badge at the bottom corner. */
@Composable
fun VLTokenIcon(symbol: String, badge: String? = null) {
    Box(contentAlignment = Alignment.BottomEnd) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .background(VLColor.surface2, CircleShape)
                .border(1.dp, VLColor.line, CircleShape),
        ) {
            Text(symbol.take(1).uppercase(), color = VLColor.white, fontSize = VLTypography.caption.sp)
        }
        if (badge != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(12.dp).background(VLColor.black, CircleShape).border(1.dp, VLColor.line, CircleShape),
            ) {
                Text(badge.take(1).uppercase(), color = VLColor.white, fontSize = 7.sp)
            }
        }
    }
}

/** Account chip: glass capsule with the wallet avatar, a short address and a chevron. */
@Composable
fun VLAccountChip(address: String, open: Boolean = false, action: () -> Unit = {}) {
    val short = if (address.length > 10) address.take(4) + "…" + address.takeLast(4) else address
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(VLGlass.fill.first())
            .border(1.dp, VLColor.line, CircleShape)
            .clickable(onClick = action)
            .padding(horizontal = VLSpace.s3.dp, vertical = 8.dp),
    ) {
        Box(Modifier.size(18.dp).background(VLColor.surface2, CircleShape).border(1.dp, VLColor.line, CircleShape))
        Text(short, color = VLColor.white, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = VLColor.mute, modifier = Modifier.size(VLIcon.small.dp))
    }
}

/** Upload target: dashed rounded area with an upload glyph, a title and a muted hint. */
@Composable
fun VLFileDrop(title: String = "Drop a file", hint: String = "PNG, JPG, GIF, SVG or MP4") {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(VLColor.surface, RoundedCornerShape(VLRadius.card.dp))
            .drawBehind {
                drawRoundRect(
                    color = VLColor.line,
                    cornerRadius = CornerRadius(VLRadius.card.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
                    ),
                )
            }
            .padding(VLSpace.s4.dp),
    ) {
        Icon(Icons.Filled.Upload, contentDescription = null, tint = VLColor.mute, modifier = Modifier.size(VLIcon.large.dp))
        Text(title, color = VLColor.white, fontSize = VLTypography.body.sp)
        Text(hint, color = VLColor.mute, fontSize = VLTypography.caption.sp)
    }
}

/** Numbered steps: a circled index beside a title and a short body, one per row. */
@Composable
fun VLStepList(steps: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
        steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(24.dp).background(VLColor.surface2, CircleShape).border(1.dp, VLColor.line, CircleShape),
                ) {
                    Text("${index + 1}", color = VLColor.white, fontSize = VLTypography.caption.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(step.first, color = VLColor.white, fontSize = VLTypography.body.sp)
                    Text(step.second, color = VLColor.body, fontSize = VLTypography.caption.sp)
                }
            }
        }
    }
}

/** Tick list: a check circle beside each item, filled white when done and a hairline ring when not. */
@Composable
fun VLChecklist(items: List<Pair<String, Boolean>>) {
    Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
        items.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(16.dp)
                        .background(if (item.second) VLColor.white else Color.Transparent, CircleShape)
                        .border(1.dp, if (item.second) Color.Transparent else VLColor.line, CircleShape),
                ) {
                    if (item.second) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VLColor.black, modifier = Modifier.size(10.dp))
                }
                Text(item.first, color = VLColor.body, fontSize = VLTypography.body.sp)
            }
        }
    }
}
