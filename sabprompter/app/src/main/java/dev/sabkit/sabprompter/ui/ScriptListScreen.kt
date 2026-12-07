package dev.sabkit.sabprompter.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sabkit.sabprompter.SabAccent
import dev.sabkit.sabprompter.SabBg
import dev.sabkit.sabprompter.SabBorder
import dev.sabkit.sabprompter.SabBorderControl
import dev.sabkit.sabprompter.SabOnAccent
import dev.sabkit.sabprompter.SabSurface
import dev.sabkit.sabprompter.SabSurfaceElevated
import dev.sabkit.sabprompter.SabTextMuted
import dev.sabkit.sabprompter.SabTextPrimary
import dev.sabkit.sabprompter.SabTextSecondary
import dev.sabkit.sabprompter.data.RecordingRepository
import dev.sabkit.sabprompter.data.Script
import dev.sabkit.sabprompter.data.ScriptRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptListScreen(
    repository: ScriptRepository,
    recordingRepository: RecordingRepository,
    onSelectScript: (Script) -> Unit,
    onOpenHistory: (filterScriptId: String?) -> Unit
) {
    val context = LocalContext.current
    var scripts by remember { mutableStateOf(repository.getAllScripts()) }
    var scriptToEdit by remember { mutableStateOf<Script?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val imported = repository.importScriptFromUri(it)
            if (imported != null) {
                scripts = repository.getAllScripts()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SabAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = null,
                                tint = SabOnAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "SABPROMPTER",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SabTextPrimary,
                                letterSpacing = 1.2.sp
                            )
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onOpenHistory(null) }) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = "Historique Vidéos",
                            tint = SabAccent
                        )
                    }
                    IconButton(onClick = { filePickerLauncher.launch("*/*") }) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Importer Script",
                            tint = SabTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SabBg
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = SabAccent,
                contentColor = SabOnAccent,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Nouveau Script")
            }
        },
        containerColor = SabBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mes Notes & Scripts",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SabTextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Text(
                    text = "Vidéos: ${recordingRepository.getAllRecordings().size}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SabAccent,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SabAccent.copy(alpha = 0.15f))
                        .clickable { onOpenHistory(null) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            if (scripts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucun script disponible.\nCréez un nouveau script ou importez un fichier texte pour commencer.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SabTextMuted,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(scripts, key = { it.id }) { script ->
                        val videoCount = remember(script.id) {
                            recordingRepository.getRecordingsForScript(script.id).size
                        }
                        ScriptItemCard(
                            script = script,
                            videoCount = videoCount,
                            onStartPrompter = { onSelectScript(script) },
                            onViewVideos = { onOpenHistory(script.id) },
                            onEdit = { scriptToEdit = script },
                            onDelete = {
                                repository.deleteScript(script.id)
                                scripts = repository.getAllScripts()
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        ScriptEditDialog(
            script = null,
            onDismiss = { showCreateDialog = false },
            onSave = { newScript ->
                repository.saveScript(newScript)
                scripts = repository.getAllScripts()
                showCreateDialog = false
            }
        )
    }

    scriptToEdit?.let { script ->
        ScriptEditDialog(
            script = script,
            onDismiss = { scriptToEdit = null },
            onSave = { updated ->
                repository.saveScript(updated)
                scripts = repository.getAllScripts()
                scriptToEdit = null
            }
        )
    }
}

@Composable
fun ScriptItemCard(
    script: Script,
    videoCount: Int,
    onStartPrompter: () -> Unit,
    onViewVideos: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE) }

    Card(
        colors = CardDefaults.cardColors(containerColor = SabSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SabBorder, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = script.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = SabTextPrimary,
                        fontSize = 18.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Modifier",
                            tint = SabTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = SabTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = script.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = SabTextMuted,
                    fontSize = 14.sp
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateFormat.format(Date(script.createdAt)),
                    style = MaterialTheme.typography.labelSmall.copy(color = SabTextMuted)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (videoCount > 0) {
                        OutlinedButton(
                            onClick = onViewVideos,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = null,
                                tint = SabAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$videoCount vidéo(s)",
                                color = SabTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = onStartPrompter,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SabAccent,
                            contentColor = SabOnAccent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Téléprompteur",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScriptEditDialog(
    script: Script?,
    onDismiss: () -> Unit,
    onSave: (Script) -> Unit
) {
    var title by remember { mutableStateOf(script?.title ?: "") }
    var content by remember { mutableStateOf(script?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SabSurfaceElevated,
        title = {
            Text(
                text = if (script == null) "Nouveau Script" else "Modifier le Script",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = SabTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titre du Script", color = SabTextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SabAccent,
                        unfocusedBorderColor = SabBorderControl,
                        focusedTextColor = SabTextPrimary,
                        unfocusedTextColor = SabTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Texte / Script à défiler", color = SabTextSecondary) },
                    minLines = 6,
                    maxLines = 12,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SabAccent,
                        unfocusedBorderColor = SabBorderControl,
                        focusedTextColor = SabTextPrimary,
                        unfocusedTextColor = SabTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        val result = script?.copy(
                            title = title.trim(),
                            content = content.trim()
                        ) ?: Script(
                            title = title.trim(),
                            content = content.trim()
                        )
                        onSave(result)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SabAccent,
                    contentColor = SabOnAccent
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Enregistrer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = SabTextSecondary)
            }
        }
    )
}
