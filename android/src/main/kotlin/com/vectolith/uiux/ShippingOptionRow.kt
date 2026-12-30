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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shipping options: a list of delivery methods with eta and price, each row selectable. */
@Composable
fun VLShippingOptionRow(
    modifier: Modifier = Modifier,
    options: List<String> = listOf("Standard", "Express", "Pickup"),
    details: List<String> = listOf("3–5 days", "1–2 days", "Today"),
    prices: List<String> = listOf("Free", "$12.00", "$4.00"),
    selected: Int = 0,
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var picked by remember { mutableStateOf(if (options.isEmpty()) 0 else selected.coerceIn(0, options.size - 1)) }
    Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        options.forEachIndexed { index, name ->
            val active = index == picked
            val shape = RoundedCornerShape(VLRadius.medium.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(shape)
                    .background(if (active) theme.surfaceRaised else theme.surface)
                    .border(1.dp, if (active) theme.lineStrong else theme.line, shape)
                    .clickable(enabled = enabled, role = Role.RadioButton) {
                        picked = index
                        onSelect?.invoke(index)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics {
                        contentDescription = "$name, ${details.getOrElse(index) { "" }}, ${prices.getOrElse(index) { "" }}"
                        this.selected = active
                    },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (active) theme.accent else theme.lineStrong, CircleShape)) {
                    if (active) Box(Modifier.size(12.dp).clip(CircleShape).background(theme.accent))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    Text(details.getOrElse(index) { "" }, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                Text(prices.getOrElse(index) { "" }, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
