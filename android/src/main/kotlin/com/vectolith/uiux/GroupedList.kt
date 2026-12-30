package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Inset grouped list of selectable rows with an optional header, footer and separators. */
@Composable
fun VLGroupedList(
    modifier: Modifier = Modifier,
    header: String? = "Account",
    rows: List<String> = listOf("Profile", "Notifications", "Privacy"),
    footer: String? = null,
    selected: Int? = null,
    enabled: Boolean = true,
    onSelect: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var current by remember { mutableStateOf(selected) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        if (header != null) {
            Text(
                header.uppercase(),
                color = theme.inkMuted,
                fontSize = VLTypography.caption.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = VLSpace.s2.dp),
            )
        }
        VLGlassSurface(VLGlassStyle.Surface) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (rows.isEmpty()) {
                    Text(
                        "Nothing here yet",
                        color = theme.inkMuted,
                        fontSize = VLTypography.body.sp,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(VLSpace.s4.dp),
                    )
                } else {
                    rows.forEachIndexed { index, row ->
                        val on = index == current
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .background(if (on) theme.surfaceRaised else androidx.compose.ui.graphics.Color.Transparent)
                                .clickable(enabled = enabled, role = Role.Button) {
                                    current = index
                                    onSelect?.invoke(index)
                                }
                                .padding(horizontal = VLSpace.s4.dp)
                                .semantics {
                                    contentDescription = row
                                    this.selected = on
                                },
                        ) {
                            Text(
                                row,
                                color = theme.ink,
                                fontSize = VLTypography.body.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                if (on) "✓" else "›",
                                color = if (on) theme.ink else theme.inkMuted,
                                fontSize = VLTypography.caption.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (index < rows.size - 1) {
                            Box(Modifier.fillMaxWidth().padding(start = VLSpace.s4.dp).height(1.dp).background(theme.line))
                        }
                    }
                }
            }
        }
        if (footer != null) {
            Text(footer, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.padding(horizontal = VLSpace.s2.dp))
        }
    }
}
