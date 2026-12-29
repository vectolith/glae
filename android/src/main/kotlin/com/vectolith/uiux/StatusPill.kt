package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLStatus { Live, Pending, Error, Neutral }

/** Small status capsule with a leading dot and short label. */
@Composable
fun VLStatusPill(
    label: String,
    modifier: Modifier = Modifier,
    status: VLStatus = VLStatus.Neutral,
) {
    val theme = LocalVLTheme.current
    val dot = when (status) {
        VLStatus.Live -> theme.ink
        VLStatus.Pending -> theme.inkMuted
        VLStatus.Error -> theme.danger
        VLStatus.Neutral -> theme.inkFaint
    }
    Row(modifier.heightIn(min = 26.dp).border(1.dp, if (status == VLStatus.Error) theme.danger.copy(alpha = 0.5f) else theme.line, RoundedCornerShape(50))
        .background(androidx.compose.ui.graphics.Color(0x0FFFFFFF), RoundedCornerShape(50))
        .padding(horizontal = VLSpace.s3.dp)
        .semantics { contentDescription = "$label, ${status.name.lowercase()}" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
        Box(Modifier.size(6.dp).background(dot, CircleShape))
        Text(label, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
    }
}
