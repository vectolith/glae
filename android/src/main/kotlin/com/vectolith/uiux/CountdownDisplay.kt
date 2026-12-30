package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import kotlin.math.max

/** Countdown display: tabular time remaining with progress bar and start, pause and reset controls. */
@Composable
fun VLCountdownDisplay(
    modifier: Modifier = Modifier,
    seconds: Int = 125,
    total: Int = 300,
    label: String = "Focus session",
    running: Boolean = false,
    enabled: Boolean = true,
    onToggle: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val safeSeconds = max(seconds, 0)
    val safeTotal = max(total, 1)
    val fraction = (safeSeconds.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val finished = safeSeconds <= 0
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .fillMaxWidth()
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape)
            .padding(VLSpace.s4.dp),
    ) {
        Text(
            vlClock(safeSeconds.toFloat()),
            color = if (finished) theme.danger else theme.ink,
            fontSize = VLTypography.display.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
        )
        Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(theme.surfaceRaised)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                if (fraction > 0f) {
                    Box(Modifier.weight(fraction.coerceAtLeast(0.01f)).fillMaxHeight().clip(CircleShape).background(theme.accent))
                }
                if (fraction < 1f) Spacer(Modifier.weight((1f - fraction).coerceAtLeast(0.01f)))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(enabled = enabled && !finished, role = Role.Button) { onToggle?.invoke() }
                    .semantics { contentDescription = if (running) "Pause countdown" else "Start countdown" },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp).clip(CircleShape).background(theme.accent)) {
                    VLIconView(if (running) VLIcons.pause else VLIcons.play, tint = theme.onAccent, size = VLIcon.medium.dp)
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) { onReset?.invoke() }
                    .semantics { contentDescription = "Reset countdown" },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp).clip(CircleShape).background(theme.surfaceRaised)) {
                    VLIconView(VLIcons.refresh, tint = theme.ink, size = VLIcon.medium.dp)
                }
            }
        }
    }
}
