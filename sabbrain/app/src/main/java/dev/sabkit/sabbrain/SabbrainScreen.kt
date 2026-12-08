package dev.sabkit.sabbrain

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val SabBg = Color(0xFF000000)
val SabSurface = Color(0xFF121212)
val SabSurfaceElevated = Color(0xFF1C1C1C)
val SabBorder = Color(0xFF353535)
val SabTextPrimary = Color(0xFFFFFFFF)
val SabTextSecondary = Color(0xFFCCCCCC)
val SabTextMuted = Color(0xFFA3A3A3)
val SabAccent = Color(0xFFD4AF37)
val SabAccentText = Color(0xFFD4AF37)

fun exportToSabPrompter(context: Context, title: String, content: String) {
    val intent = Intent("dev.sabkit.sabprompter.IMPORT").apply {
        setPackage("dev.sabkit.sabprompter")
        putExtra(Intent.EXTRA_TITLE, title)
        putExtra(Intent.EXTRA_TEXT, content)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, "Exporter vers SABPROMPTER"))
        } catch (_: Exception) {
            Toast.makeText(context, "Erreur lors de l'exportation.", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun SabbrainScreen() {
    val context = LocalContext.current
    val brainReader = remember { SabBrainReader(context) }
    var isGraphView by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf<String?>(null) }

    var documents by remember { mutableStateOf(brainReader.loadAllDocuments()) }
    var selectedDoc by remember { mutableStateOf<SabBrainDocument?>(null) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editingDoc by remember { mutableStateOf<SabBrainDocument?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val allTags = remember(documents) { brainReader.getAllTags() }

    fun refreshDocs() {
        documents = brainReader.searchDocuments(searchQuery, selectedTag)
    }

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { isGraphView = !isGraphView }
                    ) {
                        Text(if (isGraphView) "📋 Liste" else "🕸️ Graphe", color = SabAccentText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = {
                            editingDoc = null
                            showEditDialog = true
                        }
                    ) {
                        Text("+ Note", color = SabAccentText, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(
                        onClick = {
                            searchQuery = ""
                            selectedTag = null
                            documents = brainReader.loadAllDocuments()
                        }
                    ) {
                        Text("Actualiser", color = SabTextMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }


            Spacer(Modifier.height(4.dp))
            Text(
                "Base documentaire Markdown — Notion souverain",
                style = MaterialTheme.typography.bodySmall,
                color = SabTextMuted
            )

            Spacer(Modifier.height(12.dp))

            if (selectedDoc != null) {
                val doc = selectedDoc!!
                // Document View Mode (Rich Markdown & Backlinks)
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { selectedDoc = null }) {
                            Text("← Retour aux documents", color = SabAccentText)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {
                                    exportToSabPrompter(context, doc.fileName.removeSuffix(".md"), doc.content)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SabAccent,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("🎥 Prompter", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Spacer(Modifier.width(4.dp))

                            TextButton(onClick = { showRenameDialog = true }) {
                                Text("Renommer", color = SabAccentText, style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(
                                onClick = {
                                    editingDoc = doc
                                    showEditDialog = true
                                }
                            ) {
                                Text("Éditer", color = SabAccentText, style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = { showDeleteConfirmDialog = true }) {
                                Text("Supprimer", color = SabTextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            doc.fileName,
                            style = MaterialTheme.typography.titleMedium,
                            color = SabTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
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

                    if (doc.tags.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            doc.tags.forEach { tag ->
                                Surface(
                                    color = SabSurfaceElevated,
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.border(1.dp, SabBorder, RoundedCornerShape(4.dp))
                                ) {
                                    Text(
                                        "#$tag",
                                        color = SabAccentText,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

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
                            SabbrainMarkdownText(
                                text = doc.content,
                                onWikiLinkClick = { targetTitle ->
                                    val found = documents.find {
                                        it.fileName.removeSuffix(".md").equals(targetTitle.trim(), ignoreCase = true) ||
                                        it.fileName.equals(targetTitle.trim(), ignoreCase = true)
                                    }
                                    if (found != null) {
                                        selectedDoc = found
                                    } else {
                                        Toast.makeText(context, "Note \"$targetTitle\" introuvable.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }
            } else if (isGraphView) {
                // Interactive Mind Map / Knowledge Graph View (Issue #26)
                SabbrainGraphView(
                    documents = documents,
                    onNodeClick = { doc ->
                        selectedDoc = doc
                        isGraphView = false
                    }
                )
            } else {
                // Search Bar
                OutlinedTextField(

                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query
                        refreshDocs()
                    },
                    placeholder = { Text("Rechercher dans les notes...", color = SabTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SabAccent,
                        unfocusedBorderColor = SabBorder,
                        focusedTextColor = SabTextPrimary,
                        unfocusedTextColor = SabTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Tag Chips Filter Row (Issue #22)
                if (allTags.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            Surface(
                                color = if (selectedTag == null) SabAccent else SabSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .border(1.dp, SabAccent, RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedTag = null
                                        refreshDocs()
                                    }
                            ) {
                                Text(
                                    "Tous",
                                    color = if (selectedTag == null) Color.Black else SabTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        items(allTags) { tag ->
                            val isSelected = selectedTag == tag
                            Surface(
                                color = if (isSelected) SabAccent else SabSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .border(1.dp, if (isSelected) SabAccent else SabBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedTag = if (isSelected) null else tag
                                        refreshDocs()
                                    }
                            ) {
                                Text(
                                    "#$tag",
                                    color = if (isSelected) Color.Black else SabAccentText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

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

                                    if (doc.tags.isNotEmpty()) {
                                        Spacer(Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            doc.tags.take(3).forEach { tag ->
                                                Text(
                                                    "#$tag",
                                                    color = SabAccentText,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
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

                                    Spacer(Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            exportToSabPrompter(context, doc.fileName.removeSuffix(".md"), doc.content)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SabAccent,
                                            contentColor = Color.Black
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("🎥 Prompter", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditNoteDialog(
            document = editingDoc,
            onDismiss = { showEditDialog = false },
            onSave = { title, type, content ->
                val success = brainReader.createOrUpdateDocument(
                    title = title,
                    type = type,
                    content = content,
                    existingRelPath = editingDoc?.relativePath
                )
                if (success) {
                    refreshDocs()
                    selectedDoc = documents.find { it.fileName.contains(title.trim().lowercase().replace(" ", "-")) }
                    showEditDialog = false
                    Toast.makeText(context, "Note enregistrée avec succès !", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Échec de l'enregistrement de la note.", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showRenameDialog && selectedDoc != null) {
        val docToRename = selectedDoc!!
        RenameNoteDialog(
            currentTitle = docToRename.fileName.removeSuffix(".md"),
            onDismiss = { showRenameDialog = false },
            onRename = { newTitle ->
                val success = brainReader.renameDocument(docToRename.relativePath, newTitle)
                if (success) {
                    refreshDocs()
                    selectedDoc = documents.find { it.fileName.contains(newTitle.trim().lowercase().replace(" ", "-")) }
                    showRenameDialog = false
                    Toast.makeText(context, "Note renommée avec succès !", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Échec du renommage.", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showDeleteConfirmDialog && selectedDoc != null) {
        val docToDelete = selectedDoc!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Supprimer cette note ?", color = SabTextPrimary) },
            text = { Text("Voulez-vous vraiment supprimer ${docToDelete.fileName} ?", color = SabTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val success = brainReader.deleteDocument(docToDelete.relativePath)
                        if (success) {
                            refreshDocs()
                            selectedDoc = null
                            showDeleteConfirmDialog = false
                            Toast.makeText(context, "Note supprimée.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Échec de la suppression.", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Supprimer", color = SabAccentText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Annuler", color = SabTextMuted)
                }
            },
            containerColor = SabSurfaceElevated
        )
    }
}

@Composable
fun RenameNoteDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onRename: (newTitle: String) -> Unit
) {
    var newTitle by remember { mutableStateOf(currentTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renommer la note", color = SabTextPrimary) },
        text = {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("Nouveau titre", color = SabTextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (newTitle.isNotBlank()) {
                        onRename(newTitle)
                    }
                }
            ) {
                Text("Renommer", color = SabAccentText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = SabTextMuted)
            }
        },
        containerColor = SabSurfaceElevated
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditNoteDialog(
    document: SabBrainDocument?,
    onDismiss: () -> Unit,
    onSave: (title: String, type: SabBrainDocType, content: String) -> Unit
) {
    var title by remember { mutableStateOf(document?.fileName?.removeSuffix(".md") ?: "") }
    var type by remember { mutableStateOf(document?.type ?: SabBrainDocType.SAVOIR) }
    var content by remember { mutableStateOf(document?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (document == null) "Nouvelle Note" else "Éditer la Note", color = SabTextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (document == null) {
                    Text("Modèles prédéfinis (Templates)", style = MaterialTheme.typography.bodySmall, color = SabAccentText)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        NoteTemplates.list.forEach { tmpl ->
                            Surface(
                                color = SabSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .border(1.dp, SabAccent, RoundedCornerShape(8.dp))
                                    .clickable {
                                        title = tmpl.defaultFileName
                                        type = tmpl.defaultType
                                        content = tmpl.content
                                    }
                            ) {
                                Text(
                                    text = "${tmpl.icon} ${tmpl.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = SabTextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre de la note", color = SabTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Type de note (Rôle pour SABBOX)", style = MaterialTheme.typography.bodySmall, color = SabTextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SabBrainDocType.entries.forEach { t ->
                        val active = t == type
                        Surface(
                            color = if (active) Color(0x33D4AF37) else SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .border(1.dp, if (active) SabAccent else SabBorder, MaterialTheme.shapes.small)
                                .clickable { type = t }
                        ) {
                            Text(
                                t.name,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (active) SabAccentText else SabTextSecondary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Contenu Markdown", color = SabTextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    maxLines = 10
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, type, content)
                    }
                }
            ) {
                Text("Enregistrer", color = SabAccentText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = SabTextMuted)
            }
        },
        containerColor = SabSurfaceElevated
    )
}
