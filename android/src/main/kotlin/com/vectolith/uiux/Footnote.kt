package com.vectolith.uiux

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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Quiet footnote line with an optional numbered marker and inline link. */
@Composable
fun VLFootnote(
    modifier: Modifier = Modifier,
    text: String = "Prices include tax.",
    marker: String? = null,
    linkTitle: String? = null,
    onLink: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = text },
    ) {
        if (marker != null) {
            Text(
                marker,
                color = theme.inkFaint,
                fontSize = (VLTypography.caption - 2).sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(text, color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f, fill = false))
        if (linkTitle != null && onLink != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clickable(role = Role.Button, onClick = onLink)
                    .semantics { contentDescription = linkTitle },
            ) {
                Text(
                    linkTitle,
                    color = theme.ink,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                )
            }
        }
    }
}
