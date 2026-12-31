package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Diff view for a changed file: header with counts and a collapsible list of add, remove and context lines. */
@Composable
fun VLDiffView(
    modifier: Modifier = Modifier,
    filename: String = "Sources/App.swift",
    additions: String = "2",
    deletions: String = "1",
    lines: List<String> = listOf("+ let theme = VLTheme()", "- let color = Color.black", "  import SwiftUI", "+ VLButton(\"Continue\") { }"),
    collapsed: Boolean = false,
    enabled: Boolean = true,
    onToggle: ((Boolean) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var collapsedState by remember { mutableStateOf(collapsed) }
    val shape = RoundedCornerShape(VLRadius.medium.dp)
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(enabled = enabled, role = Role.Button) {
                    collapsedState = !collapsedState
                    onToggle?.invoke(collapsedState)
                }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = "$filename, $additions added, $deletions removed" },
        ) {
            VLIconView(VLIcons.gitDiff, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Text(filename, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
            Text("+$additions", color = theme.syntaxSuccess, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            Text("-$deletions", color = theme.danger, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
            VLIconView(if (collapsedState) VLIcons.chevronRight else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
        }
        if (!collapsedState) {
            lines.forEach { line ->
                val tone: Color = when {
                    line.startsWith("+") -> theme.syntaxString
                    line.startsWith("-") -> theme.syntaxComment
                    else -> theme.inkBody
                }
                Text(
                    line,
                    color = tone,
                    fontSize = VLTypography.caption.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (line.startsWith("+")) theme.surfaceRaised else Color.Transparent)
                        .padding(horizontal = VLSpace.s3.dp, vertical = 4.dp),
                )
            }
        }
    }
}
