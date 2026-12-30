package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLCouponStatus { Idle, Loading, Applied, Invalid }

/** Promo code field with an apply button and idle, loading, applied and invalid states. */
@Composable
fun VLCouponField(
    modifier: Modifier = Modifier,
    code: String = "",
    onCodeChange: ((String) -> Unit)? = null,
    status: VLCouponStatus = VLCouponStatus.Idle,
    message: String? = null,
    enabled: Boolean = true,
    onApply: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            VLGlassSurface(VLGlassStyle.Pill, Modifier.weight(1f)) {
                Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = VLSpace.s4.dp)) {
                    if (code.isEmpty()) {
                        Text("Promo code", color = theme.inkMuted, fontSize = VLTypography.body.sp)
                    }
                    BasicTextField(
                        value = code,
                        onValueChange = { onCodeChange?.invoke(it) },
                        singleLine = true,
                        textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.body.sp),
                        cursorBrush = SolidColor(theme.accent),
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Promo code" },
                    )
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.accent)
                    .clickable(enabled = enabled && status != VLCouponStatus.Loading && code.isNotBlank(), role = Role.Button) { onApply?.invoke() }
                    .padding(horizontal = VLSpace.s4.dp)
                    .semantics { contentDescription = "Apply promo code" },
            ) {
                Text(
                    if (status == VLCouponStatus.Loading) "Applying…" else "Apply",
                    color = theme.onAccent,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (message != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                Text(
                    when (status) {
                        VLCouponStatus.Invalid -> "!"
                        VLCouponStatus.Applied -> "✓"
                        else -> "i"
                    },
                    color = if (status == VLCouponStatus.Invalid) theme.danger else if (status == VLCouponStatus.Applied) theme.accent else theme.inkMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    message,
                    color = if (status == VLCouponStatus.Invalid) theme.danger else if (status == VLCouponStatus.Applied) theme.ink else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                )
            }
        }
    }
}
