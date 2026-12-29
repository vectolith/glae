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

/** CopyField: glass capsule with a monospaced value and a circular copy button. */
@Composable
fun VLCopyField(value: String, onCopy: (() -> Unit)? = null) {
    VLGlassSurface(VLGlassStyle.Pill, Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 16.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
        ) {
            Text(
                value,
                color = VLColor.white,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier.size(28.dp).background(VLColor.white, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = VLColor.black, modifier = Modifier.size(13.dp))
            }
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

/** QRPanel: QR block, short address, and Share / Copy glass buttons with icons. */
@Composable
fun VLQRPanel(address: String, onShare: (() -> Unit)? = null, onCopy: (() -> Unit)? = null) {
    val short = if (address.length > 10) address.take(6) + "…" + address.takeLast(4) else address
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    ) {
        Box(
            Modifier.size(148.dp).background(VLColor.white, RoundedCornerShape(12.dp)).padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val matrix = qrMatrix(address)
                val n = matrix.size
                val cell = size.minDimension / n
                for (r in 0 until n) {
                    for (c in 0 until n) {
                        if (matrix[r][c]) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell + 0.5f, cell + 0.5f),
                            )
                        }
                    }
                }
            }
        }
        Text(short, color = VLColor.mute, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VLGlassSurface(VLGlassStyle.Pill) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = VLColor.white, modifier = Modifier.size(12.dp))
                    Text("Share", color = VLColor.white, fontSize = 12.sp)
                }
            }
            VLGlassSurface(VLGlassStyle.Pill) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = VLColor.white, modifier = Modifier.size(12.dp))
                    Text("Copy", color = VLColor.white, fontSize = 12.sp)
                }
            }
        }
    }
}
