package com.vectolith.uiux

import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Infinite scrolling strip: the content is duplicated and scrolls horizontally on a continuous
 * loop, paused by a 44dp tap or when reduced motion is on.
 */
@Composable
fun VLMarquee(
    durationMillis: Int = VLMotion.loop,
    content: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    val context = LocalContext.current
    val reduceMotion = remember {
        try {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        } catch (_: Exception) {
            false
        }
    }
    var userPaused by remember { mutableStateOf(false) }
    val paused = reduceMotion || userPaused
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val phase = remember { mutableStateOf(0f) }

    LaunchedEffect(paused, durationMillis) {
        if (paused || durationMillis <= 0) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val delta = (now - last) / 1_000_000_000f
                    phase.value = (phase.value + delta * 1000f / durationMillis) % 1f
                }
                last = now
            }
        }
    }

    fun toggle() {
        if (!reduceMotion) userPaused = !userPaused
    }

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
            .alpha(if (pressed) 0.75f else 1f)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .border(
                if (focused) VLFocus.width.dp else 0.dp,
                if (focused) theme.accent else Color.Transparent,
                RoundedCornerShape(VLRadius.medium.dp),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = if (paused) "Resume" else "Pause",
            ) { toggle() }
            .focusable(interactionSource = interaction)
            .semantics {
                contentDescription = "Scrolling content"
                stateDescription = if (paused) "Paused" else "Running"
            },
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(28.dp).clipToBounds()) {
            val width = constraints.maxWidth
            Row(
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.graphicsLayer { translationX = -phase.value * width },
            ) {
                content()
                content()
            }
        }
    }
}

/**
 * Stat tile: a small label over a tabular value on the glass surface, with an optional trend
 * line, loading placeholder and interactive pressed, focused and disabled states.
 */
@Composable
fun VLStatTile(
    label: String,
    value: String,
    delta: String? = null,
    deltaUp: Boolean = true,
    accent: Boolean = false,
    loading: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = VLMotion.fast, easing = VLMotion.easing),
        label = "stat-press",
    )
    val shape = RoundedCornerShape(VLRadius.large.dp)
    val spoken = if (loading) {
        "Loading"
    } else {
        buildList {
            add(label)
            add(value)
            if (delta != null) add(if (deltaUp) "up $delta" else "down $delta")
        }.joinToString(", ")
    }
    val content: @Composable () -> Unit = {
        Column(
            verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
            modifier = Modifier.fillMaxWidth().padding(VLSpace.s3.dp),
        ) {
            Text(label, color = if (accent) theme.onAccent.copy(alpha = 0.7f) else theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
            if (loading) {
                Box(Modifier.width(88.dp).height(20.dp).clip(CircleShape).background(theme.line))
            } else {
                Text(
                    value,
                    color = if (accent) theme.onAccent else theme.ink,
                    fontSize = VLTypography.title.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                )
            }
            if (delta != null && !loading) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        if (deltaUp) "↗" else "↘",
                        color = if (accent) theme.onAccent.copy(alpha = 0.7f) else if (deltaUp) theme.inkBody else theme.danger,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        delta,
                        color = if (accent) theme.onAccent.copy(alpha = 0.7f) else if (deltaUp) theme.inkBody else theme.danger,
                        fontSize = VLTypography.caption.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(if (accent) theme.accent else theme.glassFillTop)
            .border(
                when {
                    focused -> VLFocus.width.dp
                    accent -> 0.dp
                    else -> 1.dp
                },
                when {
                    focused -> theme.accent
                    accent -> Color.Transparent
                    else -> theme.glassEdge
                },
                shape,
            )
            .then(
                if (onTap != null) Modifier
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled && !loading,
                        role = Role.Button,
                    ) { onTap() }
                    .focusable(enabled = enabled && !loading, interactionSource = interaction)
                else Modifier
            )
            .semantics(mergeDescendants = true) { contentDescription = spoken },
    ) {
        content()
    }
}

/**
 * Round icon with an initial and an optional badge at the bottom corner; supports compact and
 * large sizes with pressed, focused, selected and disabled states.
 */
@Composable
fun VLTokenIcon(
    symbol: String,
    badge: String? = null,
    compact: Boolean = false,
    large: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = tween(durationMillis = VLMotion.fast, easing = VLMotion.easing),
        label = "token-press",
    )
    val diameter = if (compact) 24.dp else if (large) 40.dp else 28.dp
    val badgeSize = if (compact) 10.dp else 14.dp
    val label = buildList {
        add(symbol)
        if (badge != null) add("badge $badge")
        if (selected) add("selected")
    }.joinToString(", ")

    val glyph: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(diameter)
                    .clip(CircleShape)
                    .background(theme.surfaceRaised)
                    .border(
                        if (focused || selected) VLFocus.width.dp else 1.dp,
                        if (focused || selected) theme.accent else theme.line,
                        CircleShape,
                    ),
            ) {
                Text(
                    symbol.take(1).uppercase(),
                    color = theme.ink,
                    fontSize = if (large) 16.sp else VLTypography.caption.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (badge != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(badgeSize)
                        .background(theme.canvas, CircleShape)
                        .border(1.dp, theme.line, CircleShape),
                ) {
                    Text(
                        badge.take(1).uppercase(),
                        color = theme.ink,
                        fontSize = (badgeSize.value * 0.58f).sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (onTap != null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                .alpha(if (enabled) 1f else VLOpacity.disabled)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                ) { onTap() }
                .focusable(enabled = enabled, interactionSource = interaction)
                .semantics(mergeDescendants = true) {
                    contentDescription = label
                    this.selected = selected
                },
        ) {
            glyph()
        }
    } else {
        Box(modifier = Modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
            Box(modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = label }) {
                glyph()
            }
        }
    }
}

/** Account chip: glass capsule with the avatar, a short handle and a chevron. */
@Composable
fun VLAccountChip(address: String, open: Boolean = false, action: () -> Unit = {}) {
    val theme = LocalVLTheme.current
    val short = if (address.length > 10) address.take(4) + "…" + address.takeLast(4) else address
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(theme.glassFillTop)
            .border(1.dp, theme.line, CircleShape)
            .clickable(onClick = action)
            .padding(horizontal = VLSpace.s3.dp, vertical = 8.dp),
    ) {
        Box(Modifier.size(18.dp).background(theme.surfaceRaised, CircleShape).border(1.dp, theme.line, CircleShape))
        Text(short, color = theme.ink, fontSize = VLTypography.caption.sp, fontFamily = FontFamily.Monospace)
        Icon(
            Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = theme.inkMuted,
            modifier = Modifier
                .size(VLIcon.small.dp)
                .graphicsLayer { rotationZ = if (open) 180f else 0f },
        )
    }
}

/** Upload target: dashed rounded area with an upload glyph, a title and a muted hint. */
@Composable
fun VLFileDrop(title: String = "Drop a file", hint: String = "PNG, JPG, GIF, SVG or MP4") {
    val theme = LocalVLTheme.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(theme.surface, RoundedCornerShape(VLRadius.card.dp))
            .drawBehind {
                drawRoundRect(
                    color = theme.line,
                    cornerRadius = CornerRadius(VLRadius.card.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
                    ),
                )
            }
            .padding(VLSpace.s4.dp),
    ) {
        Icon(Icons.Filled.Upload, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.large.dp))
        Text(title, color = theme.ink, fontSize = VLTypography.body.sp)
        Text(hint, color = theme.inkMuted, fontSize = VLTypography.caption.sp)
    }
}

/**
 * Numbered steps: a circled index beside a title and a short body, one per row, with active, done
 * and disabled states and 44dp rows.
 */
@Composable
fun VLStepList(
    steps: List<Pair<String, String>>,
    activeIndex: Int? = null,
    done: List<Boolean> = emptyList(),
    plain: Boolean = false,
    enabled: Boolean = true,
    onTap: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s1.dp),
        modifier = Modifier,
    ) {
        steps.forEachIndexed { index, step ->
            val isDone = done.getOrElse(index) { false }
            val active = activeIndex == index
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val focused by interaction.collectIsFocusedAsState()
            val row: @Composable () -> Unit = {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .alpha(if (pressed) 0.7f else 1f)
                        .padding(vertical = VLSpace.s1.dp),
                ) {
                    if (!plain) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(if (isDone || active) theme.accent else theme.surfaceRaised)
                                .border(
                                    if (focused) VLFocus.width.dp else if (isDone || active) 0.dp else 1.dp,
                                    if (focused) theme.accent else if (isDone || active) Color.Transparent else theme.line,
                                    CircleShape,
                                ),
                        ) {
                            if (isDone) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = theme.onAccent, modifier = Modifier.size(12.dp))
                            } else {
                                Text(
                                    "${index + 1}",
                                    color = if (active) theme.onAccent else theme.ink,
                                    fontSize = VLTypography.caption.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            step.first,
                            color = if (isDone) theme.inkMuted else theme.ink,
                            fontSize = VLTypography.body.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            step.second,
                            color = if (isDone) theme.inkFaint else theme.inkBody,
                            fontSize = VLTypography.caption.sp,
                        )
                    }
                }
            }
            if (onTap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (enabled) 1f else VLOpacity.disabled)
                        .clip(RoundedCornerShape(VLRadius.medium.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            enabled = enabled,
                            role = Role.Button,
                        ) { onTap(index) }
                        .focusable(enabled = enabled, interactionSource = interaction)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Step ${index + 1} of ${steps.size}, ${step.first}"
                            stateDescription = if (isDone) "Done" else if (active) "Active" else "Not started"
                        },
                ) { row() }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (enabled) 1f else VLOpacity.disabled)
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Step ${index + 1} of ${steps.size}, ${step.first}"
                            stateDescription = if (isDone) "Done" else if (active) "Active" else "Not started"
                        },
                ) { row() }
            }
        }
    }
}

/**
 * Tick list: a check circle beside each item, filled white when done and a hairline ring when
 * not; each row is a 44dp toggle with pressed, focused and disabled states and an empty state.
 */
@Composable
fun VLChecklist(
    items: List<Pair<String, Boolean>>,
    compact: Boolean = false,
    enabled: Boolean = true,
    emptyMessage: String = "Nothing to do",
    onToggle: ((Int, Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    if (items.isEmpty()) {
        Text(
            emptyMessage,
            color = theme.inkMuted,
            fontSize = VLTypography.caption.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = VLSpace.s3.dp)
                .semantics { contentDescription = emptyMessage },
        )
        return
    }
    var states by remember(items) { mutableStateOf(items.map { it.second }) }
    val circleSize = if (compact) 18.dp else 22.dp
    val fontSize = if (compact) VLTypography.caption.sp else VLTypography.body.sp
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else VLSpace.s1.dp)) {
        items.forEachIndexed { index, item ->
            val isDone = states.getOrElse(index) { item.second }
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val focused by interaction.collectIsFocusedAsState()
            fun toggle() {
                if (!enabled) return
                val next = states.toMutableList()
                while (next.size <= index) next.add(false)
                next[index] = !isDone
                states = next
                onToggle?.invoke(index, next[index])
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                    .alpha((if (enabled) 1f else VLOpacity.disabled) * if (pressed) 0.7f else 1f)
                    .clip(RoundedCornerShape(VLRadius.medium.dp))
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        role = Role.Checkbox,
                    ) { toggle() }
                    .focusable(enabled = enabled, interactionSource = interaction)
                    .semantics(mergeDescendants = true) {
                        contentDescription = item.first
                        stateDescription = if (isDone) "Done" else "Not done"
                    }
                    .padding(vertical = if (compact) 4.dp else 6.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .background(if (isDone) theme.accent else Color.Transparent)
                        .border(
                            if (focused) VLFocus.width.dp else 1.dp,
                            if (focused) theme.accent else if (isDone) Color.Transparent else theme.line,
                            CircleShape,
                        ),
                ) {
                    if (isDone) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = theme.onAccent, modifier = Modifier.size((circleSize.value * 0.5f).dp))
                    }
                }
                Text(
                    item.first,
                    color = if (isDone) theme.inkMuted else theme.inkBody,
                    fontSize = fontSize,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
