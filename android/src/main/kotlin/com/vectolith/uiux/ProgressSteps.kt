package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Step progress with numbered or checked markers, labels, a current step and an error state. */
@Composable
fun VLProgressSteps(
    modifier: Modifier = Modifier,
    steps: List<String> = listOf("Account", "Payment", "Review"),
    current: Int = 1,
    failed: Boolean = false,
    vertical: Boolean = false,
) {
    val theme = LocalVLTheme.current

    @Composable
    fun Marker(index: Int) {
        val done = index < current
        val isCurrent = index == current
        val error = failed && isCurrent
        val state = if (done) ", complete" else if (error) ", error" else if (isCurrent) ", current" else ""
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (done) theme.accent else if (error) theme.danger else if (isCurrent) theme.surfaceRaised else Color.Transparent)
                .border(
                    if (isCurrent) 2.dp else 1.dp,
                    if (done || error) Color.Transparent else if (isCurrent) theme.accent else theme.line,
                    CircleShape,
                )
                .semantics { contentDescription = "Step ${index + 1}, ${steps.getOrNull(index) ?: ""}$state" },
        ) {
            if (done) {
                VLIconView(VLIcons.check, tint = theme.onAccent, size = VLIcon.small.dp)
            } else {
                Text(
                    "${index + 1}",
                    color = if (error) theme.onDanger else if (isCurrent) theme.ink else theme.inkMuted,
                    fontSize = VLTypography.caption.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }

    @Composable
    fun Label(index: Int) {
        val done = index < current
        val isCurrent = index == current
        Text(
            steps.getOrNull(index) ?: "",
            color = if (failed && isCurrent) theme.danger else if (isCurrent) theme.ink else if (done) theme.inkMuted else theme.inkFaint,
            fontSize = VLTypography.caption.sp,
            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }

    if (vertical) {
        Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp), modifier = modifier) {
            steps.indices.forEach { index ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                    Marker(index)
                    Label(index)
                }
            }
        }
    } else {
        Row(verticalAlignment = Alignment.Top, modifier = modifier.fillMaxWidth()) {
            steps.indices.forEach { index ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(if (index <= current) theme.accent else theme.line)
                                .then(if (index == 0) Modifier.weight(1f) else Modifier),
                        )
                        Marker(index)
                        Box(
                            Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(if (index < current) theme.accent else theme.line),
                        )
                    }
                    Label(index)
                }
            }
        }
    }
}
