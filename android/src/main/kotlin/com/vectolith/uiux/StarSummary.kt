package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Rating summary with average score, star row, total count and a five-bar distribution. */
@Composable
fun VLStarSummary(
    modifier: Modifier = Modifier,
    rating: Double = 4.6,
    count: Int = 128,
    distribution: List<Double> = listOf(0.7, 0.12, 0.08, 0.05, 0.05),
    loading: Boolean = false,
) {
    val theme = LocalVLTheme.current
    fun share(index: Int): Float = distribution.getOrNull(index)?.coerceIn(0.0, 1.0)?.toFloat() ?: 0f
    val label = if (count == 0) "No ratings yet" else "Rated " + String.format(java.util.Locale.US, "%.1f", rating) + " out of 5 from $count ratings"
    VLGlassSurface(VLGlassStyle.Surface, modifier.semantics(mergeDescendants = true) { contentDescription = label }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s4.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Column(modifier = Modifier.widthIn(min = 92.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    String.format(java.util.Locale.US, "%.1f", rating),
                    color = theme.ink,
                    fontSize = VLTypography.display.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    repeat(5) { VLIconView(VLIcons.star, tint = theme.ink, size = VLIcon.small.dp) }
                }
                Text(if (count == 0) "No ratings yet" else "$count ratings", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f).alpha(if (loading) VLOpacity.disabled else 1f),
            ) {
                (0..4).forEach { index ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(28.dp)) {
                            Text("${5 - index}", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                            VLIconView(VLIcons.star, tint = theme.inkMuted, size = 10.dp)
                        }
                        Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(50)).background(theme.line)) {
                            Box(
                                Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(share(index))
                                    .clip(RoundedCornerShape(50))
                                    .background(theme.accent),
                            )
                        }
                        Text("${Math.round(share(index) * 100)}%", color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.width(36.dp))
                    }
                }
            }
        }
    }
}
