package com.vectolith.uiux

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Round or extended Liquid Glass floating action button. */
@Composable
fun VLFloatingActionButton(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    extended: Boolean = false,
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "fabScale")
    val shape = RoundedCornerShape(50)
    Row(modifier.scale(scale).height(56.dp)
        .clip(shape).background(theme.glassFillTop).border(1.dp, theme.glassEdge, shape)
        .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
        .padding(horizontal = if (extended) VLSpace.s4.dp else 16.dp)
        .alpha(if (enabled) 1f else VLOpacity.disabled)
        .semantics { this.contentDescription = contentDescription },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Text(if (extended) "+  $label" else "+", color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
    }
}
