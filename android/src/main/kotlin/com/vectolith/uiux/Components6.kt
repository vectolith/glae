package com.vectolith.uiux

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.toMutableStateList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.clearAndSetSemantics

/**
 * Glass capsule holding a monospaced value with a 44dp copy control; copying flips the icon to a
 * check and announces "Copied", with focused, disabled and error states.
 */
@Composable
fun VLCopyField(
    value: String,
    onCopy: (() -> Unit)? = null,
    label: String? = null,
    inline: Boolean = false,
    enabled: Boolean = true,
    error: Boolean = false,
) {
    val theme = LocalVLTheme.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val tint = if (error) theme.danger else theme.ink

    val copyButton: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (error) theme.danger else theme.accent)
                .border(if (focused) VLFocus.width.dp else 0.dp, if (focused) theme.accent else Color.Transparent, CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled && !error,
                    role = Role.Button,
                ) {
                    clipboard.setText(AnnotatedString(value))
                    onCopy?.invoke()
                    copied = true
                    scope.launch {
                        delay(1500)
                        copied = false
                    }
                }
                .focusable(enabled = enabled, interactionSource = interaction)
                .semantics {
                    contentDescription = "Copy"
                    stateDescription = when {
                        error -> "Error"
                        copied -> "Copied"
                        else -> ""
                    }
                },
        ) {
            Icon(
                if (error) Icons.Filled.Warning else if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                contentDescription = null,
                tint = if (error) theme.danger else theme.onAccent,
                modifier = Modifier.size(VLIcon.medium.dp),
            )
        }
    }

    if (inline) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
        ) {
            Text(
                value,
                color = tint,
                fontSize = VLTypography.caption.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            copyButton()
        }
        return
    }

    VLGlassSurface(
        VLGlassStyle.Pill,
        Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .border(
                if (focused) VLFocus.width.dp else 1.dp,
                when {
                    focused -> theme.accent
                    error -> theme.danger
                    else -> theme.line
                },
                CircleShape,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 16.dp, end = 2.dp, top = 0.dp, bottom = 0.dp),
        ) {
            if (label != null) {
                Text(label, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
            }
            Text(
                value,
                color = tint,
                fontSize = VLTypography.caption.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
                modifier = Modifier.weight(1f),
            )
            copyButton()
        }
    }
}

private fun qrMatrix(address: String): List<List<Boolean>> {
    val n = 25
    var state = -2128831035
    for (ch in address) state = (state xor ch.code) * 16777619
    return List(n) { row ->
        List(n) { col ->
            val inFinder = (row < 7 && col < 7) || (row < 7 && col >= n - 7) || (row >= n - 7 && col < 7)
            if (inFinder) {
                val r = if (row >= n - 7) row - (n - 7) else row
                val c = if (col >= n - 7) col - (n - 7) else col
                val border = r == 0 || r == 6 || c == 0 || c == 6
                val core = r in 2..4 && c in 2..4
                border || core
            } else {
                var x = state xor (row + 1) * 73856093 xor (col + 1) * 19349663
                x = x xor (x ushr 13)
                x *= 1274126177
                x = x xor (x ushr 16)
                (x and 1) == 1
            }
        }
    }
}

/**
 * QRPanel: QR block, short address, and Share / Copy 44dp glass buttons with icons.
 * Copy confirms in place; a blank address shows an error state; loading shows a placeholder.
 */
@Composable
fun VLQRPanel(
    address: String,
    onShare: (() -> Unit)? = null,
    onCopy: (() -> Unit)? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val theme = LocalVLTheme.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(false) }
    val hasError = address.isBlank()
    val interactionShare = remember { MutableInteractionSource() }
    val shareFocused by interactionShare.collectIsFocusedAsState()
    val interactionCopy = remember { MutableInteractionSource() }
    val copyFocused by interactionCopy.collectIsFocusedAsState()
    val short = if (address.length > 10) address.take(6) + "…" + address.takeLast(4) else address
    val active = enabled && !hasError && !loading

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(VLRadius.card.dp))
            .background(theme.glassFillTop)
            .border(1.dp, if (hasError) theme.danger else theme.glassEdge, RoundedCornerShape(VLRadius.card.dp))
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .padding(16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(148.dp)
                .background(theme.qrBackground, RoundedCornerShape(12.dp))
                .semantics {
                    contentDescription = when {
                        hasError -> "No address to show"
                        loading -> "Loading QR code"
                        else -> "QR code for $address"
                    }
                },
        ) {
            when {
                loading -> Box(Modifier.size(24.dp).clip(CircleShape).background(theme.qrForeground.copy(alpha = 0.2f)))
                hasError -> Icon(Icons.Filled.Warning, contentDescription = null, tint = theme.qrForeground, modifier = Modifier.size(VLIcon.large.dp))
                else -> Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                    val matrix = qrMatrix(address)
                    val n = matrix.size
                    val cell = size.minDimension / n
                    for (r in 0 until n) {
                        for (c in 0 until n) {
                            if (matrix[r][c]) {
                                drawRect(
                                    color = theme.qrForeground,
                                    topLeft = Offset(c * cell, r * cell),
                                    size = Size(cell + 0.5f, cell + 0.5f),
                                )
                            }
                        }
                    }
                }
            }
        }
        Text(
            if (hasError) "No address to show" else short,
            color = if (hasError) theme.danger else theme.inkMuted,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.semantics {
                contentDescription = if (hasError) "Error, no address to show" else "Address $address"
            },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
            val shareModifier = Modifier
                .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                .clip(CircleShape)
                .background(theme.glassFillTop)
                .border(
                    if (shareFocused) VLFocus.width.dp else 1.dp,
                    if (shareFocused) theme.accent else theme.glassEdge,
                    CircleShape,
                )
                .clickable(interactionSource = interactionShare, indication = null, enabled = active, role = Role.Button) { onShare?.invoke() }
                .focusable(enabled = active, interactionSource = interactionShare)
                .semantics { contentDescription = "Share address" }
                .padding(horizontal = 16.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = shareModifier,
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = theme.ink, modifier = Modifier.size(VLIcon.small.dp))
                Text("Share", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
            val copyModifier = Modifier
                .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                .clip(CircleShape)
                .background(theme.glassFillTop)
                .border(
                    if (copyFocused) VLFocus.width.dp else 1.dp,
                    if (copyFocused) theme.accent else theme.glassEdge,
                    CircleShape,
                )
                .clickable(interactionSource = interactionCopy, indication = null, enabled = active, role = Role.Button) {
                    clipboard.setText(AnnotatedString(address))
                    onCopy?.invoke()
                    copied = true
                    scope.launch {
                        delay(1500)
                        copied = false
                    }
                }
                .focusable(enabled = active, interactionSource = interactionCopy)
                .semantics {
                    contentDescription = "Copy address"
                    if (copied) stateDescription = "Copied"
                }
                .padding(horizontal = 16.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = copyModifier,
            ) {
                Icon(
                    if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = null,
                    tint = theme.ink,
                    modifier = Modifier.size(VLIcon.small.dp),
                )
                Text(if (copied) "Copied" else "Copy", color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
