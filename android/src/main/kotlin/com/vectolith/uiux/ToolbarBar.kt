package com.vectolith.uiux

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Glass toolbar with a leading title, optional back control and trailing action buttons. */
@Composable
fun VLToolbarBar(
    modifier: Modifier = Modifier,
    title: String = "Library",
    actions: List<String> = listOf("Share", "Filter"),
    backTitle: String? = null,
    enabled: Boolean = true,
    onBack: (() -> Unit)? = null,
    onAction: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    VLGlassSurface(VLGlassStyle.Pill, modifier.alpha(if (enabled) 1f else VLOpacity.disabled)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
            modifier = Modifier.padding(horizontal = VLSpace.s3.dp, vertical = VLSpace.s1.dp),
        ) {
            if (backTitle != null && onBack != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button, onClick = onBack)
                        .padding(horizontal = VLSpace.s2.dp)
                        .semantics { contentDescription = "Back to $backTitle" },
                ) {
                    Text("‹", color = theme.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(backTitle, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            Text(
                title,
                color = theme.ink,
                fontSize = VLTypography.title.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.weight(0.001f))
            actions.forEachIndexed { index, action ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = enabled, role = Role.Button) { onAction?.invoke(index) }
                        .padding(horizontal = VLSpace.s2.dp)
                        .semantics { contentDescription = action },
                ) {
                    Text(action, color = theme.ink, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
