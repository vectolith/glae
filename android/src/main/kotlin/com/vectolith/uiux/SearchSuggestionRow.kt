package com.vectolith.uiux

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Search suggestion row with a leading icon, highlighted match, category label and recent-search state. */
@Composable
fun VLSearchSuggestionRow(
    modifier: Modifier = Modifier,
    query: String = "gl",
    suggestion: String = "glass surface",
    category: String = "Components",
    recent: Boolean = false,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    val matched = query.isNotEmpty() && suggestion.lowercase().startsWith(query.lowercase())
    val label: AnnotatedString = if (matched) {
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = theme.ink)) {
                append(suggestion.take(query.length))
            }
            withStyle(SpanStyle(color = theme.inkBody)) {
                append(suggestion.drop(query.length))
            }
        }
    } else {
        buildAnnotatedString { withStyle(SpanStyle(color = theme.ink)) { append(suggestion) } }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(VLRadius.medium.dp))
            .background(theme.surfaceRaised.copy(alpha = 0.55f))
            .clickable(enabled = enabled, role = Role.Button) { onTap?.invoke() }
            .padding(horizontal = VLSpace.s3.dp)
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .semantics(mergeDescendants = true) { contentDescription = "$suggestion, $category" },
    ) {
        VLIconView(if (recent) VLIcons.history else VLIcons.search, tint = theme.inkMuted, size = VLIcon.medium.dp)
        Text(label, fontSize = VLTypography.body.sp, maxLines = 1, modifier = Modifier.weight(1f))
        Text(category, color = theme.inkMuted, fontSize = VLTypography.caption.sp, maxLines = 1)
    }
}
