package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** One node in a tree view: a stable id, a title and its children. */
data class VLTreeNode(
    val id: String,
    val title: String,
    val children: List<VLTreeNode> = emptyList(),
)

/**
 * Collapsible tree: nested rows with a disclosure chevron, indentation per depth, single selection
 * and a leaf or branch icon on 44dp rows.
 */
@Composable
fun VLTreeView(
    roots: List<VLTreeNode>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Set<String> = emptySet(),
    enabled: Boolean = true,
) {
    val theme = LocalVLTheme.current
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var selected by remember { mutableStateOf<String?>(null) }
    val rows = mutableListOf<Pair<VLTreeNode, Int>>()
    fun flatten(nodes: List<VLTreeNode>, depth: Int) {
        nodes.forEach { node ->
            rows.add(node to depth)
            if (expanded.contains(node.id)) flatten(node.children, depth + 1)
        }
    }
    flatten(roots, 0)
    Column(modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        rows.forEach { (node, depth) ->
            val leaf = node.children.isEmpty()
            val open = expanded.contains(node.id)
            val on = selected == node.id
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .background(if (on) theme.surfaceRaised else Color.Transparent)
                    .clickable(enabled = enabled, role = Role.Button) { selected = node.id }
                    .semantics {
                        contentDescription = node.title
                        this.selected = on
                    }
                    .padding(start = (depth * 16).dp, end = VLSpace.s3.dp),
            ) {
                if (leaf) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.width(28.dp).height(44.dp)) {
                        Icon(Icons.Filled.Description, contentDescription = null, tint = theme.inkMuted, modifier = Modifier.size(VLIcon.small.dp))
                    }
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(28.dp)
                            .height(44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                expanded = if (open) expanded - node.id else expanded + node.id
                            }
                            .semantics { contentDescription = if (open) "Collapse ${node.title}" else "Expand ${node.title}" },
                    ) {
                        Icon(
                            if (open) Icons.Filled.KeyboardArrowDown else Icons.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = theme.inkMuted,
                            modifier = Modifier.size(VLIcon.small.dp),
                        )
                    }
                }
                Text(
                    node.title,
                    color = if (on) theme.ink else theme.inkBody,
                    fontSize = VLTypography.body.sp,
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}
