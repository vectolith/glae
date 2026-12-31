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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Media picker strip: square thumbnails with a remove control on each, an add tile and a count label. */
@Composable
fun VLMediaGallery(
    items: List<String>,
    modifier: Modifier = Modifier,
    editable: Boolean = true,
    enabled: Boolean = true,
    onRemove: (Int) -> Unit = {},
    onAdd: () -> Unit = {},
) {
    val theme = LocalVLTheme.current
    val tileShape = RoundedCornerShape(VLRadius.large.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        if (items.isEmpty()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), modifier = Modifier.fillMaxWidth()) {
                vlAddTile(enabled, onAdd)
                Text("No media yet", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                items.forEachIndexed { index, item ->
                    Box {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(tileShape)
                                .background(theme.surfaceRaised)
                                .border(1.dp, theme.line, tileShape)
                                .semantics { contentDescription = item },
                        ) {
                            Text(item.take(1).uppercase(), color = theme.inkMuted, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (editable) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(44.dp)
                                    .clickable(enabled = enabled, role = Role.Button) { onRemove(index) }
                                    .semantics { contentDescription = "Remove $item" },
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(theme.canvas.copy(alpha = 0.75f))
                                        .border(1.dp, theme.line, CircleShape),
                                ) {
                                    VLIconView(VLIcons.close, tint = theme.ink, size = VLIcon.small.dp)
                                }
                            }
                        }
                    }
                }
                if (editable) vlAddTile(enabled, onAdd)
            }
            Text(
                "${items.size} ${if (items.size == 1) "item" else "items"}",
                color = theme.inkMuted,
                fontSize = VLTypography.numeric.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}

@Composable
private fun vlAddTile(enabled: Boolean, onAdd: () -> Unit) {
    val theme = LocalVLTheme.current
    val tileShape = RoundedCornerShape(VLRadius.large.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(88.dp)
            .clip(tileShape)
            .background(theme.accent.copy(alpha = 0.06f))
            .border(1.dp, theme.line, tileShape)
            .clickable(enabled = enabled, role = Role.Button) { onAdd() }
            .semantics { contentDescription = "Add media" },
    ) {
        Icon(VLIcons.add, contentDescription = null, tint = theme.ink, modifier = Modifier.size(VLIcon.medium.dp))
    }
}
