package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val vlCountryAll = listOf(
    Triple("NG", "Nigeria", "+234"), Triple("GH", "Ghana", "+233"), Triple("KE", "Kenya", "+254"),
    Triple("ZA", "South Africa", "+27"), Triple("EG", "Egypt", "+20"), Triple("GB", "United Kingdom", "+44"),
    Triple("US", "United States", "+1"), Triple("CA", "Canada", "+1"), Triple("FR", "France", "+33"),
    Triple("DE", "Germany", "+49"), Triple("IN", "India", "+91"), Triple("JP", "Japan", "+81"),
    Triple("BR", "Brazil", "+55"), Triple("AU", "Australia", "+61"), Triple("AE", "United Arab Emirates", "+971"),
    Triple("CN", "China", "+86"),
)

/** Country picker: a search field over a list of countries with their dial codes, a check on the
 *  selected row and a no-results state. */
@Composable
fun VLCountryPicker(
    modifier: Modifier = Modifier,
    selected: String = "NG",
    title: String = "Country",
    placeholder: String = "Search country",
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(selected) }
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val matches = if (q.isEmpty()) vlCountryAll else vlCountryAll.filter {
        it.second.lowercase().contains(q) || it.first.lowercase().contains(q) || it.third.contains(q)
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Text(title.uppercase(), color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .background(theme.surfaceRaised)
                .border(1.dp, theme.line, RoundedCornerShape(50))
                .padding(start = VLSpace.s3.dp, end = if (query.isEmpty()) VLSpace.s3.dp else 0.dp),
        ) {
            VLIconView(VLIcons.search, tint = theme.inkMuted, size = VLIcon.medium.dp)
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                enabled = enabled,
                singleLine = true,
                textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
                cursorBrush = SolidColor(theme.accent),
                modifier = Modifier.weight(1f).semantics { contentDescription = placeholder },
                decorationBox = { inner ->
                    if (query.isEmpty()) Text(placeholder, color = theme.inkMuted, fontSize = VLTypography.body.sp)
                    inner()
                },
            )
            if (query.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = enabled, role = Role.Button) { query = "" }
                        .semantics { contentDescription = "Clear search" },
                ) {
                    VLIconView(VLIcons.close, tint = theme.inkMuted, size = VLIcon.small.dp)
                }
            }
        }
        if (matches.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
            ) {
                VLIconView(VLIcons.search, tint = theme.inkMuted, size = VLIcon.large.dp)
                Text("No countries match \u201C$query\u201D", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().height(220.dp).verticalScroll(rememberScrollState())) {
                matches.forEachIndexed { index, item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                current = item.first
                                onSelect?.invoke(item.first)
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics { contentDescription = "${item.second}, ${item.third}" },
                    ) {
                        Text(item.second, color = theme.ink, fontSize = VLTypography.body.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(item.third, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                        if (current == item.first) {
                            VLIconView(VLIcons.check, tint = theme.accent, size = VLIcon.medium.dp)
                        }
                    }
                    if (index < matches.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
                    }
                }
            }
        }
    }
}
