package dev.sabkit.sabbrain

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
    // NoteEditor imports adjustments inside the file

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SabbrainScreen() {
    val context = LocalContext.current
    val brainReader = remember { SabBrainReader(context) }
    var documents by remember { mutableStateOf(brainReader.loadAllDocuments()) }

    var selectedDoc by remember { mutableStateOf<SabBrainDocument?>(null) }
    var isEditing by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SabBg,
        floatingActionButton = {
            if (selectedDoc == null && !isEditing) {
                FloatingActionButton(
                    onClick = {
                        selectedDoc = null
                        isEditing = true
                    },
                    containerColor = SabAccent,
                    contentColor = SabBg
                ) {
                    Text("+", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
        ) {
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
                if (!isEditing && selectedDoc == null) {
                    TextButton(onClick = { documents = brainReader.loadAllDocuments() }) {
                        Text("Actualiser", color = SabAccentText)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            if (!isEditing && selectedDoc == null) {
                Text(
                    "Base documentaire Markdown — Notion souverain",
                    style = MaterialTheme.typography.bodySmall,
                    color = SabTextMuted
                )
            }
            Spacer(Modifier.height(16.dp))

            if (isEditing) {
                NoteEditor(
                    initialDoc = selectedDoc,
                    onSave = { fileName, type, content ->
                        val savedDoc = brainReader.saveDocument(fileName, type, content)
                        documents = brainReader.loadAllDocuments()
                        selectedDoc = savedDoc
                        isEditing = false
                    },
                    onCancel = {
                        isEditing = false
                    }
                )
            } else if (selectedDoc != null) {
                // Document View Mode
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { selectedDoc = null }) {
                            Text("← Retour", color = SabAccentText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                selectedDoc!!.type.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = SabAccentText,
                                modifier = Modifier.padding(end = 16.dp)
                            )
                            Button(
                                onClick = { isEditing = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SabSurfaceElevated, contentColor = SabAccentText),
                                border = borderStroke(1.dp, SabAccent)
                            ) {
                                Text("Éditer")
                            }
                        }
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

private fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) =
    androidx.compose.foundation.BorderStroke(width, color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditor(
    initialDoc: SabBrainDocument?,
    onSave: (fileName: String, type: SabBrainDocType, content: String) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(initialDoc?.fileName?.removeSuffix(".md") ?: "") }
    var content by remember { mutableStateOf(initialDoc?.content ?: "") }
    var selectedType by remember { mutableStateOf(initialDoc?.type ?: SabBrainDocType.SAVOIR) }
    var expandedTypeDropdown by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) {
                Text("Annuler", color = SabTextMuted)
            }
            Button(
                onClick = { onSave(title.ifBlank { "nouvelle_note" }, selectedType, content) },
                colors = ButtonDefaults.buttonColors(containerColor = SabAccent, contentColor = SabBg)
            ) {
                Text("Enregistrer")
            }
        }

        Spacer(Modifier.height(16.dp))

        // Dossier (Type)
        ExposedDropdownMenuBox(
            expanded = expandedTypeDropdown,
            onExpandedChange = { expandedTypeDropdown = !expandedTypeDropdown }
        ) {
            OutlinedTextField(
                value = selectedType.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Dossier", color = SabTextMuted) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTypeDropdown) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SabAccent,
                    unfocusedBorderColor = SabBorder,
                    focusedTextColor = SabTextPrimary,
                    unfocusedTextColor = SabTextPrimary
                )
            )
            ExposedDropdownMenu(
                expanded = expandedTypeDropdown,
                onDismissRequest = { expandedTypeDropdown = false },
                modifier = Modifier.background(SabSurfaceElevated)
            ) {
                SabBrainDocType.entries.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type.name, color = SabTextPrimary) },
                        onClick = {
                            selectedType = type
                            expandedTypeDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Titre
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Nom du fichier (sans .md)", color = SabTextMuted) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SabAccent,
                unfocusedBorderColor = SabBorder,
                focusedTextColor = SabTextPrimary,
                unfocusedTextColor = SabTextPrimary
            )
        )

        Spacer(Modifier.height(16.dp))

        // Contenu
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Contenu Markdown", color = SabTextMuted) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SabAccent,
                unfocusedBorderColor = SabBorder,
                focusedTextColor = SabTextPrimary,
                unfocusedTextColor = SabTextPrimary
            )
        )
    }
}
