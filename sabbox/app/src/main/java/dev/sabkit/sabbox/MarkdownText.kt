package dev.sabkit.sabbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FormattedMessageText(
    text: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val blocks = remember(text) { splitMarkdownBlocks(text) }
    val accentColor = SabAccentText

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Code -> {
                    Surface(
                        color = SabSurface,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            if (block.language.isNotEmpty()) {
                                Text(
                                    block.language.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontSize = 10.sp
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(
                                text = block.code,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    color = SabTextPrimary
                                )
                            )
                        }
                    }
                }
                is MarkdownBlock.Text -> {
                    val annotated = remember(block.content, textColor, accentColor) {
                        parseMarkdownToAnnotatedString(block.content, textColor, accentColor)
                    }
                    Text(
                        text = annotated,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )
                }
            }
        }
    }
}

sealed class MarkdownBlock {
    data class Text(val content: String) : MarkdownBlock()
    data class Code(val language: String, val code: String) : MarkdownBlock()
}

fun splitMarkdownBlocks(markdown: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val codeBlockRegex = Regex("```(\\w*)\\n?([\\s\\S]*?)```")

    var lastIndex = 0
    for (match in codeBlockRegex.findAll(markdown)) {
        if (match.range.first > lastIndex) {
            val textContent = markdown.substring(lastIndex, match.range.first).trim()
            if (textContent.isNotEmpty()) {
                blocks.add(MarkdownBlock.Text(textContent))
            }
        }

        val language = match.groupValues[1].trim()
        val codeContent = match.groupValues[2].trim()
        blocks.add(MarkdownBlock.Code(language, codeContent))

        lastIndex = match.range.last + 1
    }

    if (lastIndex < markdown.length) {
        val remainingText = markdown.substring(lastIndex).trim()
        if (remainingText.isNotEmpty()) {
            blocks.add(MarkdownBlock.Text(remainingText))
        }
    }

    if (blocks.isEmpty()) {
        blocks.add(MarkdownBlock.Text(markdown))
    }

    return blocks
}

fun parseMarkdownToAnnotatedString(
    markdown: String,
    defaultTextColor: Color,
    accentTextColor: Color
): AnnotatedString {
    return buildAnnotatedString {
        val lines = markdown.split("\n")
        lines.forEachIndexed { index, line ->
            var processedLine = line

            val isH1 = processedLine.startsWith("# ")
            val isH2 = processedLine.startsWith("## ")
            val isH3 = processedLine.startsWith("### ")

            if (isH1) processedLine = processedLine.removePrefix("# ")
            else if (isH2) processedLine = processedLine.removePrefix("## ")
            else if (isH3) processedLine = processedLine.removePrefix("### ")

            val isBullet = processedLine.startsWith("- ") || processedLine.startsWith("* ")
            if (isBullet) {
                processedLine = "• " + processedLine.substring(2)
            }

            val startPos = length
            parseInlineStyles(processedLine, accentTextColor)
            val endPos = length

            if (isH1) {
                addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, color = accentTextColor), startPos, endPos)
            } else if (isH2) {
                addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = defaultTextColor), startPos, endPos)
            } else if (isH3) {
                addStyle(SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = defaultTextColor), startPos, endPos)
            }

            if (index < lines.size - 1) {
                append("\n")
            }
        }
    }
}

private fun AnnotatedString.Builder.parseInlineStyles(line: String, accentTextColor: Color) {
    val regex = Regex("(\\*\\*.*?\\*\\*)|(\\*.*?\\*)|(`.*?`)")
    var lastIndex = 0

    for (match in regex.findAll(line)) {
        if (match.range.first > lastIndex) {
            append(line.substring(lastIndex, match.range.first))
        }

        val token = match.value
        when {
            token.startsWith("**") && token.endsWith("**") && token.length >= 4 -> {
                val content = token.substring(2, token.length - 2)
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append(content)
                pop()
            }
            token.startsWith("`") && token.endsWith("`") && token.length >= 2 -> {
                val content = token.substring(1, token.length - 1)
                pushStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        background = Color(0x22888888),
                        color = accentTextColor
                    )
                )
                append(content)
                pop()
            }
            token.startsWith("*") && token.endsWith("*") && token.length >= 2 -> {
                val content = token.substring(1, token.length - 1)
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                append(content)
                pop()
            }
            else -> {
                append(token)
            }
        }
        lastIndex = match.range.last + 1
    }

    if (lastIndex < line.length) {
        append(line.substring(lastIndex))
    }
}
