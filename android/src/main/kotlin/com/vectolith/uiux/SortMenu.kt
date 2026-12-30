package com.vectolith.uiux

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sort control that opens a menu of sort options with the active choice marked and a direction toggle. */
@Composable
fun VLSortMenu(
    modifier: Modifier = Modifier,
    options: List<String> = listOf("Newest", "Price", "Rating"),
    selected: Int = 0,
    ascending: Boolean = true,
    enabled: Boolean = true,
    onSelect: ((Int, Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var open by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf(selected) }
    var asc by remember { mutableStateOf(ascending) }
    val currentLabel = options.getOrElse(current) { options.firstOrNull() ?: "Newest" }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, RoundedCornerShape(50))
                .clickable(enabled = enabled, role = Role.Button) { open = !open }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = "Sort by $currentLabel" },
        ) {
            Text("Sort · $currentLabel", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            Text(if (open) "▴" else "▾", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
        }
        if (open) {
            Column(
                modifier = Modifier
                    .widthIn(min = 200.dp)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surface)
                    .border(1.dp, theme.line, RoundedCornerShape(VLRadius.medium.dp)),
            ) {
                options.forEachIndexed { index, option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(role = Role.Button) {
                                current = index
                                open = false
                                onSelect?.invoke(index, asc)
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics {
                                contentDescription = option
                                this.selected = index == current
                            },
                    ) {
                        Text(
                            option,
                            color = theme.ink,
                            fontSize = VLTypography.body.sp,
                            fontWeight = if (index == current) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                        if (index == current) {
                            Text("✓", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .clickable(role = Role.Button) {
                            asc = !asc
                            onSelect?.invoke(current, asc)
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = if (asc) "Sort ascending" else "Sort descending" },
                ) {
                    Text(if (asc) "↑" else "↓", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (asc) "Ascending" else "Descending", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
