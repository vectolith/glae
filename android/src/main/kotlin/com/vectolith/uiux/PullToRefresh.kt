package com.vectolith.uiux

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Scroll container that triggers a refresh when pulled past a threshold. */
@Composable
fun VLPullToRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    content: @Composable () -> Unit,
) {
    val theme = LocalVLTheme.current
    var pulled by remember { mutableFloatStateOf(0f) }
    val progress = (pulled / 90f).coerceIn(0f, 1f)
    val rotation by animateFloatAsState(if (refreshing) 360f else progress * 180f, label = "pullRotate")
    val connection = remember(refreshing, state) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (!refreshing && available.y > 0f && state.firstVisibleItemIndex == 0) {
                    pulled = (pulled + available.y).coerceAtMost(110f)
                    if (pulled >= 90f) {
                        pulled = 0f
                        onRefresh()
                    }
                }
                return Offset.Zero
            }
        }
    }
    Column(modifier.nestedScroll(connection)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .semantics { contentDescription = if (refreshing) "Refreshing" else "Pull down to refresh" },
        ) {
            if (refreshing) {
                Text("\u21bb", color = theme.ink, fontSize = VLTypography.body.sp,
                    modifier = Modifier.graphicsLayer { rotationZ = rotation })
            } else {
                Text("\u2193", color = theme.inkMuted, fontSize = VLIcon.medium.sp,
                    modifier = Modifier
                        .graphicsLayer { rotationZ = rotation; alpha = (progress * 2f).coerceAtMost(1f) })
            }
        }
        content()
    }
}
