package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Monospaced code panel with a language label, optional line numbers, horizontal scroll and a copy
 * control that confirms with a check and a "Copied" accessibility label.
 */
@Composable
fun VLCodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    language: String = "text",
    numbered: Boolean = false,
    enabled: Boolean = true,
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    val lines = remember(code) { code.split("\n") }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(VLColor.black)
            .border(1.dp, VLColor.line, shape)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics { contentDescription = "Code block, $language" },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = VLSpace.s3.dp, end = VLSpace.s2.dp, top = VLSpace.s2.dp),
        ) {
            Text(
                language.uppercase(),
                color = VLColor.mute,
                fontSize = VLTypography.caption.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (copied) VLColor.white else Color.White.copy(alpha = 0.08f))
                    .border(1.dp, if (copied) Color.Transparent else VLColor.line, CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    }
                    .semantics { contentDescription = if (copied) "Copied" else "Copy code" },
            ) {
                Text(
                    if (copied) "\u2713" else "\u2398",
                    color = if (copied) VLColor.black else VLColor.white,
                    fontSize = VLIcon.small.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = VLSpace.s3.dp, end = VLSpace.s3.dp, bottom = VLSpace.s3.dp),
        ) {
            if (numbered) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    lines.indices.forEach { index ->
                        Text(
                            (index + 1).toString(),
                            color = VLColor.mute,
                            fontSize = VLTypography.numeric.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
            Text(
                code,
                color = VLColor.white,
                fontSize = VLTypography.numeric.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}
