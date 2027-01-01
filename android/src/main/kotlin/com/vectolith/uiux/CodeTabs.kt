package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Tabbed code block: language tabs over a monospaced code panel with a copy button that confirms
 *  with a check. */
@Composable
fun VLCodeTabs(
    modifier: Modifier = Modifier,
    titles: List<String> = listOf("Swift", "Kotlin"),
    codes: List<String> = listOf("let button = VLButton(\"Continue\") { }", "VLButton(title = \"Continue\", onClick = { })"),
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var index by remember { mutableStateOf(0) }
    var copied by remember { mutableStateOf(false) }
    val active = if (codes.isEmpty()) 0 else index.coerceIn(0, codes.lastIndex)
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val panelShape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
            titles.forEachIndexed { tab, title ->
                val isOn = tab == active
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            index = tab
                            copied = false
                            onSelect?.invoke(tab)
                        }
                        .padding(horizontal = VLSpace.s2.dp)
                        .semantics { contentDescription = title },
                ) {
                    Text(title, color = if (isOn) theme.ink else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = if (isOn) FontWeight.SemiBold else FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.width(28.dp).height(VLStroke.underline.dp).background(if (isOn) theme.accent else theme.line))
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clickable(enabled = enabled, role = Role.Button) { copied = true }
                    .semantics { contentDescription = if (copied) "Copied" else "Copy code" },
            ) {
                VLIconView(if (copied) VLIcons.check else VLIcons.copy, tint = if (copied) theme.accent else theme.inkMuted, size = VLIcon.medium.dp)
            }
        }
        if (codes.isEmpty()) {
            Box(Modifier.fillMaxWidth().heightIn(min = 72.dp), contentAlignment = Alignment.Center) {
                Text("No code", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(panelShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, panelShape)
                    .horizontalScroll(rememberScrollState())
                    .padding(VLSpace.s3.dp)
                    .semantics { contentDescription = "${titles.getOrElse(active) { "Code" }} sample: ${codes[active]}" },
            ) {
                Text(codes[active], color = theme.inkBody, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
            }
        }
    }
}
