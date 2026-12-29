package com.vectolith.uiux

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun vlMarkdownInline(text: String, body: Color = VLColor.body): AnnotatedString = buildAnnotatedString {
    var i = 0
    fun styled(style: SpanStyle, content: String) {
        pushStyle(style)
        append(content)
        pop()
    }
    while (i < text.length) {
        val rest = text.substring(i)
        when {
            rest.startsWith("**") && text.indexOf("**", i + 2) > i -> {
                val end = text.indexOf("**", i + 2)
                styled(SpanStyle(fontWeight = FontWeight.SemiBold, color = VLColor.white), text.substring(i + 2, end))
                i = end + 2
            }
            rest.startsWith("`") && text.indexOf("`", i + 1) > i -> {
                val end = text.indexOf("`", i + 1)
                styled(SpanStyle(fontFamily = FontFamily.Monospace, color = VLColor.white, background = VLColor.surface2), text.substring(i + 1, end))
                i = end + 1
            }
            rest.startsWith("[") && text.indexOf("](", i) > i && text.indexOf(")", text.indexOf("](", i)) > text.indexOf("](", i) -> {
                val close = text.indexOf("](", i)
                val end = text.indexOf(")", close)
                styled(SpanStyle(color = VLColor.white, textDecoration = TextDecoration.Underline), text.substring(i + 1, close))
                i = end + 1
            }
            rest.startsWith("*") && text.indexOf("*", i + 1) > i -> {
                val end = text.indexOf("*", i + 1)
                styled(SpanStyle(fontStyle = FontStyle.Italic), text.substring(i + 1, end))
                i = end + 1
            }
            else -> {
                pushStyle(SpanStyle(color = body))
                append(text[i])
                pop()
                i++
            }
        }
    }
}

/** Read-only markdown renderer: headings, paragraphs, lists, quotes, code spans and links in the type scale, with hairline rules and selectable text. */
@Composable
fun VLMarkdownView(
    source: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val bodySize = if (compact) VLTypography.caption else VLTypography.body
    val shape = RoundedCornerShape(VLRadius.card.dp)
    Column(
        verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(VLColor.black)
            .border(1.dp, VLColor.line, shape)
            .padding(if (compact) VLSpace.s2.dp else VLSpace.s4.dp),
    ) {
        SelectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(VLSpace.s3.dp)) {
                source.split("\n").forEach { raw ->
                    val line = raw.trim()
                    when {
                        line.startsWith("### ") -> Text(vlMarkdownInline(line.drop(4)), color = VLColor.white, fontSize = bodySize.sp, fontWeight = FontWeight.SemiBold)
                        line.startsWith("## ") -> Text(vlMarkdownInline(line.drop(3)), color = VLColor.white, fontSize = VLTypography.title.sp, fontWeight = FontWeight.SemiBold)
                        line.startsWith("# ") -> Text(vlMarkdownInline(line.drop(2)), color = VLColor.white, fontSize = (if (compact) VLTypography.title else VLTypography.display).sp, fontWeight = FontWeight.SemiBold)
                        line.startsWith("- ") || line.startsWith("* ") -> Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                            Text("\u2022", color = VLColor.mute, fontSize = bodySize.sp)
                            Text(vlMarkdownInline(line.drop(2)), fontSize = bodySize.sp)
                        }
                        line.startsWith("> ") -> Row(horizontalArrangement = Arrangement.spacedBy(VLSpace.s2.dp)) {
                            Box(Modifier.width(2.dp).height(18.dp).background(VLColor.line))
                            Text(vlMarkdownInline(line.drop(2), VLColor.mute), fontSize = bodySize.sp)
                        }
                        line == "---" -> Box(Modifier.fillMaxWidth().height(1.dp).background(VLColor.line))
                        line.isEmpty() -> Spacer(Modifier.height(VLSpace.s1.dp))
                        else -> Text(vlMarkdownInline(line, VLColor.body), fontSize = bodySize.sp)
                    }
                }
            }
        }
    }
}
