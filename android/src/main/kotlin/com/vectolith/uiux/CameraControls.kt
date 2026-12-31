package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class VLCameraControlsFlash { Off, Auto, On }
enum class VLCameraControlsMode { Photo, Video }

/** Camera capture controls: a mode switch between photo and video, a cycling flash control, a
 *  zoom readout, a large shutter with busy state and a flip-camera button on glass pills. */
@Composable
fun VLCameraControls(
    modifier: Modifier = Modifier,
    flash: VLCameraControlsFlash = VLCameraControlsFlash.Auto,
    mode: VLCameraControlsMode = VLCameraControlsMode.Photo,
    zoomLabel: String = "1\u00D7",
    busy: Boolean = false,
    enabled: Boolean = true,
    onShutter: (() -> Unit)? = null,
    onFlip: (() -> Unit)? = null,
    onFlashChange: ((VLCameraControlsFlash) -> Unit)? = null,
    onModeChange: ((VLCameraControlsMode) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var flashState by remember { mutableStateOf(flash) }
    var modeState by remember { mutableStateOf(mode) }
    val active = enabled && !busy
    val flashLabel = when (flashState) {
        VLCameraControlsFlash.Off -> "Off"
        VLCameraControlsFlash.Auto -> "Auto"
        VLCameraControlsFlash.On -> "On"
    }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp)
            .fillMaxWidth(),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, RoundedCornerShape(50))
                    .clickable(enabled = active, role = Role.Button) {
                        flashState = when (flashState) {
                            VLCameraControlsFlash.Off -> VLCameraControlsFlash.Auto
                            VLCameraControlsFlash.Auto -> VLCameraControlsFlash.On
                            VLCameraControlsFlash.On -> VLCameraControlsFlash.Off
                        }
                        onFlashChange?.invoke(flashState)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = "Flash $flashLabel" },
            ) {
                VLIconView(VLIcons.bolt, tint = if (flashState == VLCameraControlsFlash.On) theme.accent else theme.ink, size = VLIcon.small.dp)
                Text(flashLabel, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
            VLGlassSurface(VLGlassStyle.Pill) {
                Text(zoomLabel, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = VLSpace.s3.dp, vertical = 12.dp).semantics { contentDescription = "Zoom $zoomLabel" })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            for (item in listOf(VLCameraControlsMode.Photo, VLCameraControlsMode.Video)) {
                val isOn = modeState == item
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (isOn) theme.accent else theme.surfaceRaised)
                        .border(1.dp, if (isOn) theme.accent else theme.line, RoundedCornerShape(50))
                        .clickable(enabled = active, role = Role.Button) {
                            modeState = item
                            onModeChange?.invoke(item)
                        }
                        .padding(horizontal = VLSpace.s4.dp)
                        .semantics { contentDescription = if (item == VLCameraControlsMode.Photo) "Photo mode" else "Video mode" },
                ) {
                    Text(if (item == VLCameraControlsMode.Photo) "Photo" else "Video", color = if (isOn) theme.onAccent else theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(1.dp, theme.line, CircleShape)
                    .clickable(enabled = active, role = Role.Button) { onFlip?.invoke() }
                    .semantics { contentDescription = "Flip camera" },
            ) {
                VLIconView(VLIcons.refresh, tint = theme.ink, size = VLIcon.large.dp)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .clickable(enabled = active, role = Role.Button) { onShutter?.invoke() }
                    .semantics { contentDescription = if (busy) "Capturing" else if (modeState == VLCameraControlsMode.Video) "Start recording" else "Take photo" },
            ) {
                Box(Modifier.size(76.dp).clip(CircleShape).border(4.dp, theme.ink, CircleShape))
                if (busy) {
                    VLSpinner(color = theme.ink, size = 28.dp, strokeWidth = 3.dp)
                } else if (modeState == VLCameraControlsMode.Video) {
                    Box(Modifier.size(30.dp).clip(RoundedCornerShape(6.dp)).background(theme.danger))
                } else {
                    Box(Modifier.size(58.dp).clip(CircleShape).background(theme.accent))
                }
            }
            Spacer(Modifier.size(48.dp))
        }
    }
}
