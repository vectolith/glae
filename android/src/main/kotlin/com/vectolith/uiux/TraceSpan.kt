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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Trace span: service, operation and duration bar positioned on a timeline, with error state and selection. */
@Composable
fun VLTraceSpan(
    modifier: Modifier = Modifier,
    service: String = "api-gateway",
    operation: String = "GET /v1/items",
    duration: String = "128 ms",
    start: Float = 0.08f,
    width: Float = 0.42f,
    error: Boolean = false,
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var selected by remember { mutableStateOf(false) }
    val safeStart = start.coerceIn(0f, 1f)
    val safeWidth = width.coerceIn(0.04f, 1f - safeStart)
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (selected) theme.surfaceRaised else theme.surface)
            .border(1.dp, if (selected) theme.lineStrong else theme.line, shape)
            .clickable(enabled = enabled, role = Role.Button) {
                selected = !selected
                onSelect?.invoke(operation)
            }
            .padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s2.dp)
            .semantics {
                contentDescription = "$service, $operation, $duration" + if (error) ", error" else ""
                this.selected = selected
            },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            Text(service, color = if (error) theme.danger else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(operation, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace, maxLines = 1, modifier = Modifier.weight(1f))
            Text(duration, color = theme.inkBody, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
        }
        Box(modifier = Modifier.fillMaxWidth().height(14.dp).clip(CircleShape).background(theme.surfaceRaised)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.weight(safeStart.coerceAtLeast(0.001f)))
                Box(
                    Modifier
                        .weight(safeWidth.coerceAtLeast(0.001f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(if (error) theme.danger else if (selected) theme.accent else theme.lineStrong),
                )
                Spacer(Modifier.weight((1f - safeStart - safeWidth).coerceAtLeast(0.001f)))
            }
        }
    }
}
