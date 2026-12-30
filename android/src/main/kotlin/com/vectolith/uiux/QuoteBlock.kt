package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pull quote block with a quotation mark, quote text, attribution and an optional cite action. */
@Composable
fun VLQuoteBlock(
    modifier: Modifier = Modifier,
    text: String = "Simplicity is the ultimate sophistication.",
    attribution: String = "GLÆ Manifesto",
    citeTitle: String? = null,
    onCite: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .height(IntrinsicSize.Min)
            .semantics(mergeDescendants = true) { contentDescription = "$text — $attribution" },
    ) {
        Box(
            Modifier
                .width(2.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(VLRadius.small.dp))
                .background(theme.accent),
        )
        Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.weight(1f)) {
            Text("“", color = theme.inkMuted, fontSize = (VLTypography.title * 1.6f).sp, fontWeight = FontWeight.Bold)
            Text(
                text,
                color = theme.ink,
                fontSize = VLTypography.body.sp,
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Text("— $attribution", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
                if (citeTitle != null && onCite != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clickable(role = Role.Button, onClick = onCite)
                            .padding(horizontal = VLSpace.s2.dp)
                            .semantics { contentDescription = citeTitle },
                    ) {
                        Text(citeTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
