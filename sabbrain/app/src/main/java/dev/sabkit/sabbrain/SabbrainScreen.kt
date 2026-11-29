package dev.sabkit.sabbrain

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

val SabBg = Color(0xFF000000)
val SabSurface = Color(0xFF121212)
val SabSurfaceElevated = Color(0xFF1C1C1C)
val SabBorder = Color(0xFF353535)
val SabTextPrimary = Color(0xFFFFFFFF)
val SabTextSecondary = Color(0xFFCCCCCC)
val SabTextMuted = Color(0xFFA3A3A3)
val SabAccent = Color(0xFFD4AF37)
val SabAccentText = Color(0xFFD4AF37)

@Composable
fun SabbrainScreen() {
    val context = LocalContext.current
    val brainReader = remember { SabBrainReader(context) }
    var documents by remember { mutableStateOf(brainReader.loadAllDocuments()) }
    var selectedDoc by remember { mutableStateOf<SabBrainDocument?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = SabBg) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "SABBRAIN",
                    style = MaterialTheme.typography.titleLarge,
                    color = SabAccent
                )
                TextButton(onClick = { documents = brainReader.loadAllDocuments() }) {
                    Text("Actualiser", color = SabAccentText)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Base documentaire Markdown — Notion souverain",
                style = MaterialTheme.typography.bodySmall,
                color = SabTextMuted
            )

            Spacer(Modifier.height(16.dp))

            if (selectedDoc != null) {
                // Document View Mode
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { selectedDoc = null }) {
                            Text("← Retour aux documents", color = SabAccentText)
                        }
                        Text(
                            selectedDoc!!.type.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = SabAccentText
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        selectedDoc!!.fileName,
                        style = MaterialTheme.typography.titleMedium,
                        color = SabTextPrimary
                    )

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        color = SabSurface,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, SabBorder, MaterialTheme.shapes.medium)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = selectedDoc!!.content,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                color = SabTextPrimary
                            )
                        }
                    }
                }
            } else {
                // List Mode
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(documents, key = { it.relativePath }) { doc ->
                        Surface(
                            color = SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                                .clickable { selectedDoc = doc }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        doc.fileName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SabTextPrimary
                                    )
                                    Text(
                                        doc.relativePath,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SabTextMuted
                                    )
                                }
                                Surface(
                                    color = SabSurface,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.border(1.dp, SabAccent, MaterialTheme.shapes.small)
                                ) {
                                    Text(
                                        doc.type.name,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SabAccentText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
