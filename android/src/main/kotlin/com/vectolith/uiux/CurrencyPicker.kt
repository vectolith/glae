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

/** Currency picker that expands to a selectable list of currencies. */
@Composable
fun VLCurrencyPicker(
    modifier: Modifier = Modifier,
    label: String = "Currency",
    selected: String = "USD",
    currencies: List<Pair<String, String>> = listOf(
        "USD" to "US Dollar",
        "EUR" to "Euro",
        "GBP" to "British Pound",
        "JPY" to "Japanese Yen",
    ),
    expanded: Boolean = false,
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var pick by remember { mutableStateOf(selected) }
    var expandedState by remember { mutableStateOf(expanded) }
    val currentName = currencies.firstOrNull { it.first == pick }?.second ?: pick
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(VLRadius.card.dp))
                .background(theme.surface)
                .clickable(enabled = enabled, role = Role.Button) { expandedState = !expandedState }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = "$label, $pick, $currentName" },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised),
            ) { VLIconView(VLIcons.swapHoriz, tint = theme.ink, size = VLIcon.medium.dp) }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                Text("$pick · $currentName", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            }
            VLIconView(if (expandedState) VLIcons.chevronUp else VLIcons.chevronUpDown, tint = theme.inkMuted, size = VLIcon.medium.dp)
        }
        if (expandedState) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised)
                    .padding(vertical = VLSpace.s1.dp),
            ) {
                currencies.forEach { (code, name) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                pick = code
                                expandedState = false
                                onSelect?.invoke(code)
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics {
                                contentDescription = "$code, $name"
                                this.selected = code == pick
                            },
                    ) {
                        Text(code, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                        Text(name, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                        if (code == pick) VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.medium.dp)
                    }
                }
            }
        }
    }
}
