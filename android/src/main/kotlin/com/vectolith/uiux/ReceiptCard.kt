package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Receipt card with merchant, date, itemized lines, total and a share action. */
@Composable
fun VLReceiptCard(
    modifier: Modifier = Modifier,
    merchant: String = "GLÆ Store",
    date: String = "Dec 30, 2026",
    lines: List<String> = listOf("2 items · $84.00", "Tax · $6.50"),
    total: String = "$90.50",
    onShare: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Surface, modifier.semantics(mergeDescendants = true) {
        contentDescription = "Receipt from $merchant, $date, total $total"
    }) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Text(merchant, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
                    Text(date, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                }
                if (onShare != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(44.dp).clickable(role = Role.Button, onClick = onShare)
                            .semantics { contentDescription = "Share receipt" },
                    ) {
                        Text("↗", color = theme.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp), modifier = Modifier.fillMaxWidth()) {
                lines.forEach { line ->
                    Text(line, color = theme.inkBody, fontSize = VLTypography.caption.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Total", color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(total, color = theme.ink, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
