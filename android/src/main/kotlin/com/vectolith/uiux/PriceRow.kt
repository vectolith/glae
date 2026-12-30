package com.vectolith.uiux

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Summary price row: a label and a tabular amount, with emphasis and discount tones. */
@Composable
fun VLPriceRow(
    label: String,
    amount: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    discount: Boolean = false,
) {
    val theme = LocalVLTheme.current
    val size = if (emphasized) VLTypography.title else VLTypography.body
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 28.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label: $amount" },
    ) {
        Text(
            label,
            color = if (discount) theme.inkMuted else if (emphasized) theme.ink else theme.inkBody,
            fontSize = size.sp,
            fontWeight = if (emphasized) FontWeight.SemiBold else FontWeight.Normal,
        )
        Spacer(Modifier.weight(1f))
        Text(
            amount,
            color = if (discount) theme.inkMuted else theme.ink,
            fontSize = size.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
