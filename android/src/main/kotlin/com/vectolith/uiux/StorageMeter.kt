package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

/** Storage meter: used and total space with a segmented usage bar, per-category legend and a clear-cache action. */
@Composable
fun VLStorageMeter(
    modifier: Modifier = Modifier,
    used: Double = 128.0,
    total: Double = 256.0,
    unit: String = "GB",
    segments: List<String> = listOf("Photos", "Apps", "Documents", "Cache"),
    segmentValues: List<Double> = listOf(54.0, 38.0, 12.0, 24.0),
    actionTitle: String = "Clear cache",
    enabled: Boolean = true,
    onAction: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val safeUsed = max(used, 0.0)
    val safeTotal = max(total, 1.0)
    val nearlyFull = safeUsed / safeTotal >= 0.9
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
            Text("Storage", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("${safeUsed.toInt()} $unit of ${safeTotal.toInt()} $unit", color = if (nearlyFull) theme.danger else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(4.dp)).background(theme.surfaceRaised),
        ) {
            segments.forEachIndexed { index, _ ->
                val share = (segmentValues.getOrElse(index) { 0.0 } / safeTotal).toFloat().coerceIn(0f, 1f)
                if (share > 0f) {
                    Box(
                        Modifier
                            .weight(share)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index == segments.size - 1) theme.lineStrong else theme.accent),
                    )
                }
            }
            if (segments.size > 0) {
                val usedShare = (segmentValues.sum() / safeTotal).toFloat().coerceIn(0f, 1f)
                if (usedShare < 1f) Spacer(Modifier.weight((1f - usedShare).coerceAtLeast(0.001f)))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            segments.forEachIndexed { index, name ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (index == segments.size - 1) theme.lineStrong else theme.ink))
                    Text(name, color = theme.inkBody, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                    Text("${segmentValues.getOrElse(index) { 0.0 }.toInt()} $unit", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
            }
        }
        if (actionTitle.isNotEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) { onAction?.invoke() }
                    .semantics { contentDescription = actionTitle },
            ) {
                Text(actionTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
