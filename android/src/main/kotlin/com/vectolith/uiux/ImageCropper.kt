package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Image crop frame with aspect ratio presets, a rotate control and a reset action. */
@Composable
fun VLImageCropper(
    modifier: Modifier = Modifier,
    aspects: List<String> = listOf("1:1", "4:3", "16:9"),
    selectedAspect: String = "1:1",
    rotated: Boolean = false,
    enabled: Boolean = true,
    onAspect: ((String) -> Unit)? = null,
    onRotate: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var aspect by remember { mutableStateOf(selectedAspect) }
    var turned by remember { mutableStateOf(rotated) }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .fillMaxWidth()
                    .aspectRatio(
                        when (aspect) {
                            "4:3" -> 1.333f
                            "16:9" -> 1.777f
                            else -> 1f
                        }
                    )
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .background(theme.surfaceRaised),
            ) {
                Text("Crop area · $aspect", color = theme.inkMuted, fontSize = VLTypography.caption.sp)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                aspects.forEach { item ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (aspect == item) theme.accent else theme.surfaceRaised)
                            .clickable(enabled = enabled, role = Role.Button) {
                                aspect = item
                                onAspect?.invoke(item)
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics {
                                contentDescription = "Aspect ratio $item"
                                this.selected = aspect == item
                            },
                    ) {
                        Text(item, color = if (aspect == item) theme.onAccent else theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled, role = Role.Button) {
                            turned = !turned
                            onRotate?.invoke()
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Rotate image" },
                ) {
                    Text(if (turned) "Rotated 90°" else "Rotate", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            aspect = aspects.firstOrNull() ?: "1:1"
                            turned = false
                            onReset?.invoke()
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics { contentDescription = "Reset crop" },
                ) {
                    Text("Reset", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
