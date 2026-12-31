package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Branch selector button that expands to a list of git branches. */
@Composable
fun VLBranchSelector(
    modifier: Modifier = Modifier,
    branches: List<String> = listOf("main", "feat/icons", "fix/ci"),
    selected: String = "main",
    expanded: Boolean = false,
    enabled: Boolean = true,
    onSelect: ((String) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var pick by remember { mutableStateOf(selected) }
    var expandedState by remember { mutableStateOf(expanded) }
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
        modifier = modifier.alpha(if (enabled) 1f else VLOpacity.disabled),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(VLRadius.medium.dp))
                .background(theme.surface)
                .clickable(enabled = enabled, role = Role.Button) { expandedState = !expandedState }
                .padding(horizontal = VLSpace.s3.dp)
                .semantics { contentDescription = "Branch $pick" },
        ) {
            VLIconView(VLIcons.gitBranch, tint = theme.inkMuted, size = VLIcon.medium.dp)
            Text(pick, color = theme.ink, fontSize = VLTypography.body.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
            VLIconView(if (expandedState) VLIcons.chevronUp else VLIcons.chevronUpDown, tint = theme.inkMuted, size = VLIcon.small.dp)
        }
        if (expandedState) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(VLRadius.medium.dp)).background(theme.surfaceRaised)
                    .padding(vertical = VLSpace.s1.dp),
            ) {
                branches.forEach { branch ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .clickable(enabled = enabled, role = Role.Button) {
                                pick = branch
                                expandedState = false
                                onSelect?.invoke(branch)
                            }
                            .padding(horizontal = VLSpace.s3.dp)
                            .semantics {
                                contentDescription = "Branch $branch"
                                this.selected = branch == pick
                            },
                    ) {
                        VLIconView(VLIcons.gitBranch, tint = theme.inkMuted, size = VLIcon.small.dp)
                        Text(branch, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                        if (branch == pick) VLIconView(VLIcons.check, tint = theme.ink, size = VLIcon.small.dp)
                    }
                }
            }
        }
    }
}
