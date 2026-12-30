package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Order status tracker: horizontal or vertical steps with done, active, failed and pending states. */
@Composable
fun VLOrderStatusTracker(
    steps: List<String>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
    failed: Boolean = false,
    vertical: Boolean = false,
) {
    val theme = LocalVLTheme.current
    fun state(index: Int): String = when {
        index < currentIndex -> "done"
        index == currentIndex -> if (failed) "failed" else "active"
        else -> "pending"
    }
    fun label(index: Int): String = when (state(index)) {
        "done" -> "Done"
        "failed" -> "Failed"
        "active" -> "In progress"
        else -> "Pending"
    }
    if (vertical) {
        Column(modifier) {
            steps.forEachIndexed { index, step ->
                val status = state(index)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                    modifier = Modifier.semantics {
                        contentDescription = "Step ${index + 1} of ${steps.size}: $step, ${label(index).lowercase()}"
                    },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        TrackerDot(status)
                        if (index < steps.lastIndex) {
                            Box(Modifier.width(2.dp).height(28.dp).background(if (index < currentIndex) theme.accent else theme.line))
                        }
                    }
                    Column(Modifier.padding(bottom = if (index < steps.lastIndex) VLSpace.s4.dp else 0.dp)) {
                        Text(
                            step,
                            color = if (index <= currentIndex) theme.ink else theme.inkMuted,
                            fontSize = VLTypography.body.sp,
                            fontWeight = if (index == currentIndex) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        Text(
                            label(index),
                            color = if (status == "failed") theme.danger else theme.inkMuted,
                            fontSize = VLTypography.caption.sp,
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = modifier.semantics {
                contentDescription = steps.indices.joinToString(", ") { "${steps[it]}: ${label(it).lowercase()}" }
            },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                steps.forEachIndexed { index, _ ->
                    TrackerDot(state(index))
                    if (index < steps.lastIndex) {
                        Box(Modifier.weight(1f).height(2.dp).background(if (index < currentIndex) theme.accent else theme.line))
                    }
                }
            }
            Spacer(Modifier.height(VLSpace.s2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s1.dp)) {
                steps.forEachIndexed { index, step ->
                    Text(
                        step,
                        color = if (index <= currentIndex) theme.ink else theme.inkMuted,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = if (index == currentIndex) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackerDot(status: String) {
    val theme = LocalVLTheme.current
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(22.dp)) {
        when (status) {
            "done" -> {
                Box(Modifier.size(22.dp).background(theme.accent, CircleShape), contentAlignment = Alignment.Center) {
                    Text("\u2713", color = theme.onAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            "failed" -> {
                Box(Modifier.size(22.dp).background(theme.danger, CircleShape), contentAlignment = Alignment.Center) {
                    Text("\u2715", color = theme.onDanger, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            "active" -> {
                Box(Modifier.size(22.dp).border(2.dp, theme.accent, CircleShape), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(8.dp).background(theme.accent, CircleShape))
                }
            }
            else -> {
                Box(Modifier.size(22.dp).border(1.dp, theme.lineStrong, CircleShape))
            }
        }
    }
}
