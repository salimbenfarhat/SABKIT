package dev.sabkit.sabbrain

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

data class GraphNode(
    val doc: SabBrainDocument,
    val position: Offset
)

data class GraphEdge(
    val from: Offset,
    val to: Offset
)

@Composable
fun SabbrainGraphView(
    documents: List<SabBrainDocument>,
    onNodeClick: (SabBrainDocument) -> Unit
) {
    val textMeasurer = rememberTextMeasurer()
    val textPrimaryColor = SabTextPrimary
    val accentColor = SabAccent
    val surfaceColor = SabSurface
    val borderColor = SabBorder

    // 1. Calculate positions and connections
    val (nodes, edges) = remember(documents) {
        if (documents.isEmpty()) {
            return@remember Pair(emptyList<GraphNode>(), emptyList<GraphEdge>())
        }

        val nodePositions = mutableMapOf<String, Offset>()
        val nodeList = mutableListOf<GraphNode>()
        val edgeList = mutableListOf<GraphEdge>()

        val center = Offset(500f, 600f)
        val radius = 320f
        val count = documents.size

        documents.forEachIndexed { index, doc ->
            val angle = (2 * Math.PI * index / count).toFloat()
            val x = center.x + radius * cos(angle)
            val y = center.y + radius * sin(angle)
            val pos = Offset(x, y)

            val cleanName = doc.fileName.removeSuffix(".md").lowercase()
            nodePositions[cleanName] = pos
            nodeList.add(GraphNode(doc, pos))
        }

        // Parse backlinks [[WikiLinks]] for edge connections
        val wikiRegex = Regex("\\[\\[([^\\]]+)\\]\\]")
        documents.forEach { doc ->
            val fromPos = nodePositions[doc.fileName.removeSuffix(".md").lowercase()]
            if (fromPos != null) {
                wikiRegex.findAll(doc.content).forEach { match ->
                    val targetName = match.groupValues[1].trim().lowercase()
                    val toPos = nodePositions[targetName]
                    if (toPos != null) {
                        edgeList.add(GraphEdge(fromPos, toPos))
                    }
                }
            }
        }

        Pair(nodeList, edgeList)
    }

    Surface(
        color = surfaceColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(nodes) {
                    detectTapGestures { tapOffset ->
                        val clicked = nodes.find { node ->
                            (node.position - tapOffset).getDistance() < 50f
                        }
                        if (clicked != null) {
                            onNodeClick(clicked.doc)
                        }
                    }
                }
        ) {
            // Draw edges (connections)
            edges.forEach { edge ->
                drawLine(
                    color = accentColor.copy(alpha = 0.6f),
                    start = edge.from,
                    end = edge.to,
                    strokeWidth = 3f
                )
            }

            // Draw nodes
            nodes.forEach { node ->
                val color = when (node.doc.type) {
                    SabBrainDocType.RACINE -> accentColor
                    SabBrainDocType.SAVOIR -> Color(0xFF4CAF50)
                    SabBrainDocType.MILIEU -> Color(0xFF2196F3)
                }

                // Node circle outer glow
                drawCircle(
                    color = color.copy(alpha = 0.3f),
                    radius = 36f,
                    center = node.position
                )

                // Node circle
                drawCircle(
                    color = color,
                    radius = 24f,
                    center = node.position
                )

                // Label text
                val label = node.doc.fileName.removeSuffix(".md")
                val textLayoutResult = textMeasurer.measure(
                    text = label,
                    style = TextStyle(
                        color = textPrimaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(
                        node.position.x - textLayoutResult.size.width / 2,
                        node.position.y + 32f
                    )
                )
            }
        }
    }
}
