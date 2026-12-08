package dev.sabkit.sabbrain

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

sealed class BrainMarkdownBlock {
    data class Text(val content: String) : BrainMarkdownBlock()
    data class Code(val language: String, val code: String) : BrainMarkdownBlock()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SabbrainMarkdownText(
    text: String,
    onWikiLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val blocks = remember(text) { splitBrainMarkdownBlocks(text) }
    val primaryColor = SabTextPrimary
    val secondaryColor = SabTextSecondary
    val mutedColor = SabTextMuted
    val accentColor = SabAccentText
    val surfaceElevated = SabSurfaceElevated
    val borderColor = SabBorder

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        blocks.forEach { block ->
            when (block) {
                is BrainMarkdownBlock.Code -> {
                    Surface(
                        color = surfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = block.language.ifEmpty { "CODE" }.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                TextButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Code", block.code))
                                        Toast.makeText(context, "Code copié dans le presse-papier", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Text("Copier", style = MaterialTheme.typography.labelSmall, color = mutedColor)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = block.code,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    color = primaryColor
                                )
                            )
                        }
                    }
                }
                is BrainMarkdownBlock.Text -> {
                    val lines = remember(block.content) { block.content.split("\n") }
                    lines.forEach { line ->
                        if (line.contains("[[") && line.contains("]]")) {
                            RenderLineWithWikiLinks(line, onWikiLinkClick, primaryColor, accentColor)
                        } else {
                            val annotated = remember(line, primaryColor, secondaryColor, accentColor) {
                                parseBrainLineToAnnotatedString(line, primaryColor, secondaryColor, accentColor)
                            }
                            Text(
                                text = annotated,
                                style = MaterialTheme.typography.bodyMedium,
                                color = primaryColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RenderLineWithWikiLinks(
    line: String,
    onWikiLinkClick: (String) -> Unit,
    primaryColor: Color,
    accentColor: Color
) {
    val wikiRegex = Regex("\\[\\[(.*?)\\]\\]")
    val matches = wikiRegex.findAll(line).toList()

    if (matches.isEmpty()) {
        Text(
            text = parseBrainLineToAnnotatedString(line, primaryColor, SabTextSecondary, accentColor),
            style = MaterialTheme.typography.bodyMedium,
            color = primaryColor
        )
        return
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        var lastIdx = 0
        matches.forEach { match ->
            if (match.range.first > lastIdx) {
                val prefixText = line.substring(lastIdx, match.range.first)
                Text(
                    text = parseBrainLineToAnnotatedString(prefixText, primaryColor, SabTextSecondary, accentColor),
                    style = MaterialTheme.typography.bodyMedium,
                    color = primaryColor
                )
            }

            val linkTarget = match.groupValues[1]
            Surface(
                color = accentColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .border(1.dp, accentColor, RoundedCornerShape(6.dp))
                    .clickable { onWikiLinkClick(linkTarget) }
            ) {
                Text(
                    text = "🔗 [[$linkTarget]]",
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            lastIdx = match.range.last + 1
        }

        if (lastIdx < line.length) {
            val suffixText = line.substring(lastIdx)
            Text(
                text = parseBrainLineToAnnotatedString(suffixText, primaryColor, SabTextSecondary, accentColor),
                style = MaterialTheme.typography.bodyMedium,
                color = primaryColor
            )
        }
    }
}

fun splitBrainMarkdownBlocks(markdown: String): List<BrainMarkdownBlock> {
    val blocks = mutableListOf<BrainMarkdownBlock>()
    val codeBlockRegex = Regex("```(\\w*)\\n?([\\s\\S]*?)```")

    var lastIndex = 0
    for (match in codeBlockRegex.findAll(markdown)) {
        if (match.range.first > lastIndex) {
            val textContent = markdown.substring(lastIndex, match.range.first).trim()
            if (textContent.isNotEmpty()) {
                blocks.add(BrainMarkdownBlock.Text(textContent))
            }
        }

        val language = match.groupValues[1].trim()
        val codeContent = match.groupValues[2].trim()
        blocks.add(BrainMarkdownBlock.Code(language, codeContent))

        lastIndex = match.range.last + 1
    }

    if (lastIndex < markdown.length) {
        val remainingText = markdown.substring(lastIndex).trim()
        if (remainingText.isNotEmpty()) {
            blocks.add(BrainMarkdownBlock.Text(remainingText))
        }
    }

    if (blocks.isEmpty()) {
        blocks.add(BrainMarkdownBlock.Text(markdown))
    }

    return blocks
}

fun parseBrainLineToAnnotatedString(
    line: String,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color
): AnnotatedString {
    return buildAnnotatedString {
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
        parseBrainInlineStyles(processedLine, primaryColor, secondaryColor, accentColor)
        val endPos = length

        if (isH1) {
            addStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = accentColor), startPos, endPos)
        } else if (isH2) {
            addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = primaryColor), startPos, endPos)
        } else if (isH3) {
            addStyle(SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = secondaryColor), startPos, endPos)
        }
    }
}

private fun AnnotatedString.Builder.parseBrainInlineStyles(
    line: String,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color
) {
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
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primaryColor))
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
                        color = accentColor
                    )
                )
                append(content)
                pop()
            }
            token.startsWith("*") && token.endsWith("*") && token.length >= 2 -> {
                val content = token.substring(1, token.length - 1)
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = secondaryColor))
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
