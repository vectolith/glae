package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Feature comparison table across plans with check and dash marks and a highlighted plan column. */
@Composable
fun VLComparisonTable(
    modifier: Modifier = Modifier,
    plans: List<String> = listOf("Free", "Pro"),
    features: List<String> = listOf("Components", "Themes", "Support"),
    included: List<List<Boolean>> = listOf(listOf(true, true), listOf(true, true), listOf(false, true)),
    highlight: Int = 1,
    enabled: Boolean = true,
    onSelectPlan: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var picked by remember { mutableStateOf(highlight) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(Modifier.fillMaxWidth().padding(VLSpace.s3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Feature", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                plans.forEachIndexed { i, plan ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(64.dp)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(VLRadius.small.dp))
                            .background(if (picked == i) theme.surfaceRaised else theme.surface)
                            .clickable(enabled = enabled, role = Role.Button) {
                                picked = i
                                onSelectPlan?.invoke(i)
                            }
                            .semantics {
                                contentDescription = "$plan plan column"
                                this.selected = picked == i
                            },
                    ) {
                        Text(plan, color = if (picked == i) theme.ink else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            features.forEachIndexed { row, feature ->
                Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(feature, color = theme.inkBody, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                    plans.forEachIndexed { col, _ ->
                        val has = included.getOrNull(row)?.getOrNull(col) ?: false
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(64.dp)
                                .heightIn(min = 44.dp)
                                .background(if (picked == col) theme.surfaceRaised else theme.surface),
                        ) {
                            VLIconView(
                                if (has) VLIcons.check else VLIcons.remove,
                                tint = if (has) theme.ink else theme.inkMuted,
                                size = VLIcon.small.dp,
                                contentDescription = if (has) "Included" else "Not included",
                            )
                        }
                    }
                }
            }
        }
    }
}
