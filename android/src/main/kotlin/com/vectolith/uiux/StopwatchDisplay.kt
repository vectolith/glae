package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** Stopwatch display with an elapsed time, lap list and start / lap / reset controls. */
@Composable
fun VLStopwatchDisplay(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var elapsed by remember { mutableStateOf(0.0) }
    var running by remember { mutableStateOf(false) }
    var laps by remember { mutableStateOf(listOf<String>()) }
    fun format(seconds: Double): String {
        val tenths = (seconds * 10).roundToInt()
        val mins = tenths / 600
        val secs = (tenths % 600) / 10
        return "%02d:%02d.%d".format(mins, secs, tenths % 10)
    }
    LaunchedEffect(running) {
        while (running) {
            delay(100)
            elapsed += 0.1
        }
    }
    VLGlassSurface(VLGlassStyle.Surface, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s4.dp),
        ) {
            Text(
                format(elapsed),
                color = theme.ink,
                fontSize = 44.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { contentDescription = "Elapsed ${format(elapsed)}" },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .widthIn(min = 88.dp)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (running) theme.inkMuted else theme.accent)
                        .clickable(enabled = enabled, role = Role.Button) {
                            running = !running
                            onToggle?.invoke(running)
                        }
                        .semantics { contentDescription = if (running) "Stop stopwatch" else "Start stopwatch" },
                ) {
                    Text(if (running) "Stop" else if (elapsed > 0) "Resume" else "Start", color = theme.onAccent, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .widthIn(min = 76.dp)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(theme.surfaceRaised)
                        .clickable(enabled = enabled && running, role = Role.Button) { laps = listOf(format(elapsed)) + laps }
                        .semantics { contentDescription = "Record lap" },
                ) {
                    Text("Lap", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .widthIn(min = 76.dp)
                        .heightIn(min = 44.dp)
                        .clickable(enabled = enabled && elapsed > 0, role = Role.Button) {
                            running = false
                            elapsed = 0.0
                            laps = emptyList()
                        }
                        .semantics { contentDescription = "Reset stopwatch" },
                ) {
                    Text("Reset", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (laps.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised).padding(VLSpace.s3.dp),
                ) {
                    laps.forEachIndexed { i, lap ->
                        Row {
                            Text("Lap ${laps.size - i}", color = theme.inkMuted, fontSize = VLTypography.caption.sp, modifier = Modifier.weight(1f))
                            Text(lap, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
