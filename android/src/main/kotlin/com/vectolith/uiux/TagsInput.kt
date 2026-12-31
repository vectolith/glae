package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Tag field holding removable chips with an inline input. */
@Composable
fun VLTagsInput(
    tags: List<String>,
    onTagsChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Add a tag",
    enabled: Boolean = true,
    error: Boolean = false,
) {
    val theme = LocalVLTheme.current
    var draft by remember { mutableStateOf("") }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    fun commit() {
        val tag = draft.trim()
        if (tag.isNotEmpty() && tag !in tags) onTagsChange(tags + tag)
        draft = ""
    }
    FlowRowCompat(Modifier.fillMaxWidth().clip(shape).background(theme.glassFillTop)
        .border(1.dp, if (error) theme.danger else theme.glassEdge, shape).padding(VLSpace.s3.dp),
        horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp), verticalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
        tags.forEach { tag ->
            Row(Modifier.clip(RoundedCornerShape(50)).background(theme.accent).padding(start = VLSpace.s3.dp).heightIn(min = 44.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(tag, color = theme.onAccent, fontSize = VLTypography.caption.sp)
                Box(Modifier.size(44.dp).clickable(enabled = enabled, role = Role.Button) { onTagsChange(tags - tag) }
                    .semantics { contentDescription = "Remove $tag" }, contentAlignment = Alignment.Center) {
                    VLIconView(VLIcons.close, tint = theme.onAccent, size = VLIcon.small.dp)
                }
            }
        }
        BasicTextField(draft, { draft = it }, enabled = enabled, singleLine = true,
            textStyle = TextStyle(color = theme.ink, fontSize = VLTypography.caption.sp),
            cursorBrush = SolidColor(theme.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { commit() }),
            modifier = Modifier.widthIn(min = 100.dp).height(44.dp).semantics { contentDescription = "Add a tag" })
    }
    if (tags.isNotEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(top = VLSpace.s1.dp)
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(50))
                .clickable(enabled = enabled, role = Role.Button) { onTagsChange(emptyList()) }
                .semantics { contentDescription = "Clear all tags" },
        ) {
            Text("Clear all", color = theme.inkMuted, fontSize = VLTypography.caption.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowCompat(modifier: Modifier = Modifier, horizontalArrangement: Arrangement.Horizontal, verticalArrangement: Arrangement.Vertical, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.FlowRow(modifier, horizontalArrangement = horizontalArrangement, verticalArrangement = verticalArrangement) { content() }
}
