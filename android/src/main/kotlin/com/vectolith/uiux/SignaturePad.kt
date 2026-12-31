package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Signature pad: an empty signing area with a baseline and hint, a drawn signature stroke once
 *  signed with a Clear action, and signed and unsigned states. */
@Composable
fun VLSignaturePad(
    modifier: Modifier = Modifier,
    title: String = "Signature",
    hint: String = "Sign inside the box",
    clearLabel: String = "Clear",
    signedInitially: Boolean = false,
    enabled: Boolean = true,
    onChange: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var signed by remember { mutableStateOf(signedInitially) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val padShape = RoundedCornerShape(VLRadius.medium.dp)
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
            Text(title, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (signed) "Signed" else "Unsigned", color = if (signed) theme.inkBody else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Medium)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(padShape)
                .background(theme.surface)
                .border(1.dp, if (signed) theme.lineStrong else theme.line, padShape)
                .clickable(enabled = enabled && !signed, role = Role.Button) {
                    signed = true
                    onChange?.invoke(true)
                }
                .semantics { contentDescription = "$title, ${if (signed) "signed" else "empty, $hint"}" },
        ) {
            if (signed) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val path = Path()
                    path.moveTo(w * 0.10f, h * 0.66f)
                    path.cubicTo(w * 0.16f, h * 0.40f, w * 0.24f, h * 0.74f, w * 0.30f, h * 0.42f)
                    path.cubicTo(w * 0.38f, h * 0.30f, w * 0.44f, h * 0.78f, w * 0.52f, h * 0.56f)
                    path.cubicTo(w * 0.62f, h * 0.34f, w * 0.76f, h * 0.70f, w * 0.88f, h * 0.44f)
                    drawPath(path, theme.ink, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            } else {
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(VLSpace.s3.dp)) {
                    Text(hint, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                    Spacer(Modifier.height(VLSpace.s2.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(theme.lineStrong))
                }
            }
        }
        if (signed) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .border(1.dp, theme.line, RoundedCornerShape(50))
                        .clickable(enabled = enabled, role = Role.Button) {
                            signed = false
                            onChange?.invoke(false)
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = clearLabel },
                ) {
                    VLIconView(VLIcons.undo, tint = theme.ink, size = VLIcon.small.dp)
                    Text(clearLabel, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
