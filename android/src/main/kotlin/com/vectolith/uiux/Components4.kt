package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Row for a token, collection or setting: leading icon, name, subtitle and trailing value on a
 * 44dp minimum height, with pressed feedback when tappable and one combined screen-reader label.
 */
@Composable
fun VLListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leading: @Composable () -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val label = listOfNotNull(title, subtitle, trailing).joinToString(", ")
    val rowModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(VLRadius.large.dp))
            .background(if (pressed) Color.White.copy(alpha = 0.06f) else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        modifier.fillMaxWidth().heightIn(min = 44.dp)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = rowModifier
            .padding(vertical = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        leading()
        Column {
            Text(title, color = VLColor.white, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, color = VLColor.mute, fontSize = VLTypography.caption.sp)
        }
        Spacer(Modifier.weight(1f))
        if (trailing != null) Text(trailing, color = VLColor.white, fontSize = VLTypography.body.sp)
    }
}

/** Square artwork tile with rounded edges and a hairline border. */
@Composable
fun VLImageTile(modifier: Modifier = Modifier, content: @Composable () -> Unit = {}) {
    val shape = RoundedCornerShape(VLRadius.large.dp)
    Box(
        modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
            .background(VLColor.surface2).border(1.dp, VLColor.line, shape)
    ) { content() }
}

/** Liquid Glass bottom sheet over a scrim, with a grabber and a title row. */
@Composable
fun VLSheet(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier.matchParentSize()
                .background(Color.Black.copy(alpha = VLOpacity.scrim))
                .clickable(onClick = onDismiss)
        )
        VLGlassSurface(VLGlassStyle.Surface, Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.padding(top = 8.dp).size(width = 36.dp, height = 4.dp)
                        .background(VLColor.mute, RoundedCornerShape(50))
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = VLColor.white, fontSize = VLTypography.title.sp)
                }
                content()
            }
        }
    }
}
