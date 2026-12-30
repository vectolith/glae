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

/** CI pipeline steps across stages with passed, running, queued and failed states. */
@Composable
fun VLPipelineSteps(
    modifier: Modifier = Modifier,
    steps: List<String> = listOf("Install", "Lint", "Test", "Build", "Deploy"),
    current: Int = 2,
    enabled: Boolean = true,
    onAdvance: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var index by remember { mutableStateOf(current) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.surface)
            .padding(VLSpace.s3.dp),
    ) {
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { i, step ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(24.dp)) {
                        Box(
                            Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (i < index) theme.accent else if (i == index) theme.surfaceRaised else theme.surface)
                                .border(if (i == index) 2.dp else 1.dp, if (i == index) theme.accent else theme.line, CircleShape),
                        )
                        if (i < index) {
                            VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
                        } else if (i == index) {
                            VLIconView(VLIcons.sync, tint = theme.ink, size = VLIcon.small.dp)
                        }
                    }
                    Text(
                        step,
                        color = if (i <= index) theme.ink else theme.inkMuted,
                        fontSize = (VLTypography.caption - 1).sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                (steps.getOrNull(index.coerceIn(0, steps.lastIndex)) ?: "") + " · " + if (index < steps.size) "running" else "done",
                color = theme.inkMuted,
                fontSize = VLTypography.caption.sp,
                modifier = Modifier.weight(1f),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(theme.surfaceRaised)
                    .clickable(enabled = enabled, role = Role.Button) {
                        index = if (index < steps.size) index + 1 else 0
                        onAdvance?.invoke(index)
                    }
                    .padding(horizontal = VLSpace.s3.dp)
                    .semantics { contentDescription = if (index < steps.size) "Run next pipeline step" else "Restart pipeline" },
            ) {
                Text(if (index < steps.size) "Run next" else "Restart", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
