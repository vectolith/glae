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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Accordion of questions and answers: one section open at a time, with a chevron that turns and a
 *  toggle callback. */
@Composable
fun VLAccordion(
    modifier: Modifier = Modifier,
    items: List<String> = listOf("How do refunds work?", "Can I change my order?", "When does it ship?"),
    bodies: List<String> = listOf(
        "Refunds go back to the original payment method within 5 working days.",
        "Orders can be changed until they are packed; open the order to edit items.",
        "Orders placed before 2pm ship the same working day.",
    ),
    openIndex: Int = 0,
    enabled: Boolean = true,
    onToggle: ((Int) -> Unit)? = null,
) {
    val theme = LocalVLTheme.current
    var open by remember { mutableStateOf(if (openIndex in items.indices) openIndex else null) }
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        modifier = modifier
            .alpha(if (enabled) 1f else VLOpacity.disabled)
            .clip(shape)
            .background(theme.surface)
            .border(1.dp, theme.line, shape),
    ) {
        items.forEachIndexed { index, item ->
            val isOpen = open == index
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable(enabled = enabled, role = Role.Button) {
                            open = if (isOpen) null else index
                            onToggle?.invoke(index)
                        }
                        .padding(horizontal = VLSpace.s3.dp)
                        .semantics {
                            contentDescription = item
                            stateDescription = if (isOpen) "Expanded" else "Collapsed"
                        },
                ) {
                    Text(
                        item,
                        color = theme.ink,
                        fontSize = VLTypography.body.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    VLIconView(if (isOpen) VLIcons.chevronUp else VLIcons.chevronDown, tint = theme.inkMuted, size = VLIcon.small.dp)
                }
                if (isOpen && index < bodies.size) {
                    Text(
                        bodies[index],
                        color = theme.inkBody,
                        fontSize = VLTypography.caption.sp,
                        modifier = Modifier.fillMaxWidth().padding(start = VLSpace.s3.dp, end = VLSpace.s3.dp, bottom = VLSpace.s3.dp),
                    )
                }
            }
            if (index < items.lastIndex) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(theme.line))
            }
        }
    }
}
