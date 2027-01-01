package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Two-pane layout: sidebar and detail separated by a hairline; stacked when compact. */
@Composable
fun VLSplitView(
    modifier: Modifier = Modifier,
    sidebarWidth: Dp = 280.dp,
    compact: Boolean = false,
    sidebar: @Composable () -> Unit,
    detail: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    if (compact) {
        Column(modifier) {
            sidebar()
            detail()
        }
    } else {
        Row(modifier) {
            Box(Modifier.width(sidebarWidth).fillMaxHeight().semantics { contentDescription = "Sidebar" }) { sidebar() }
            Box(Modifier.width(1.dp).fillMaxHeight().background(theme.line))
            Box(Modifier.fillMaxSize().semantics { contentDescription = "Detail" }) { detail() }
        }
    }
}
