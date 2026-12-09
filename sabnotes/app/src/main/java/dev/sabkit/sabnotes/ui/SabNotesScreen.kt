package dev.sabkit.sabnotes.ui

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import dev.sabkit.sabnotes.SabAccent
import dev.sabkit.sabnotes.SabAccentSoft
import dev.sabkit.sabnotes.SabAccentText


import dev.sabkit.sabnotes.SabBg
import dev.sabkit.sabnotes.SabBorder
import dev.sabkit.sabnotes.SabBorderControl
import dev.sabkit.sabnotes.SabOnAccent
import dev.sabkit.sabnotes.SabSurface
import dev.sabkit.sabnotes.SabSurfaceElevated
import dev.sabkit.sabnotes.SabTextMuted
import dev.sabkit.sabnotes.SabTextPrimary
import dev.sabkit.sabnotes.SabTextSecondary
import dev.sabkit.sabnotes.data.NoteStatus
import dev.sabkit.sabnotes.data.RawNote
import dev.sabkit.sabnotes.data.SabNotesRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SabNotesScreen(
    repository: SabNotesRepository,
    isDarkMode: Boolean = dev.sabkit.sabnotes.isDarkThemeGlobal,
    onToggleTheme: () -> Unit = {}
) {
    val context = LocalContext.current

    var notes by remember { mutableStateOf(repository.getAllNotes()) }
    var noteInput by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<NoteStatus?>(NoteStatus.INBOX) }

    val filteredNotes = remember(notes, selectedFilter) {
        if (selectedFilter == null) notes else notes.filter { it.status == selectedFilter }
    }

    // Speech-To-Text Dictation Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                noteInput = if (noteInput.isBlank()) spokenText else "$noteInput $spokenText"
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
                                imageVector = Icons.AutoMirrored.Filled.NoteAdd,
                                contentDescription = null,
                                tint = SabOnAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "SABNOTES",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SabTextPrimary,
                                letterSpacing = 1.2.sp
                            )
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Text(if (isDarkMode) "☀️" else "🌙", fontSize = 16.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SabBg)
            )
        },
        containerColor = SabBg
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Instant Capture Input Box (1-Tap Creation)
            Surface(
                color = SabSurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SabAccent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        placeholder = { Text("Capturez une idée au vol...", color = SabTextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SabAccent,
                            unfocusedBorderColor = SabBorderControl,
                            focusedTextColor = SabTextPrimary,
                            unfocusedTextColor = SabTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.FRANCE.language)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Parlez pour dicter votre note...")
                                }
                                try {
                                    speechLauncher.launch(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "La dictée vocale n'est pas disponible.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SabSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Dictée Vocale",
                                tint = SabAccent
                            )
                        }

                        Button(
                            onClick = {
                                if (noteInput.isNotBlank()) {
                                    repository.saveNote(RawNote(content = noteInput.trim()))
                                    notes = repository.getAllNotes()
                                    noteInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SabAccent,
                                contentColor = SabOnAccent
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Capturer", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips (Inbox, Traités, Archivés, Tous)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipItem(
                    label = "Inbox (${notes.count { it.status == NoteStatus.INBOX }})",
                    isSelected = selectedFilter == NoteStatus.INBOX,
                    onClick = { selectedFilter = NoteStatus.INBOX }
                )
                FilterChipItem(
                    label = "Archivés",
                    isSelected = selectedFilter == NoteStatus.ARCHIVED,
                    onClick = { selectedFilter = NoteStatus.ARCHIVED }
                )
                FilterChipItem(
                    label = "Toutes",
                    isSelected = selectedFilter == null,
                    onClick = { selectedFilter = null }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Raw Notes List
            if (filteredNotes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune note dans cette catégorie.\nUtilisez la boîte ci-dessus pour capturer votre première idée !",
                        color = SabTextMuted,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        RawNoteCard(
                            note = note,
                            onStatusChange = { newStatus ->
                                repository.updateStatus(note.id, newStatus)
                                notes = repository.getAllNotes()
                            },
                            onDelete = {
                                repository.deleteNote(note.id)
                                notes = repository.getAllNotes()
                            },
                            onExportToSabbox = {
                                exportToSabbox(context, note.content)
                            },
                            onExportToSabprompter = {
                                exportToSabprompter(context, note.content)
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) SabAccentSoft else SabSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .border(1.dp, if (isSelected) SabAccent else SabBorder, RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) SabAccentText else SabTextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun RawNoteCard(
    note: RawNote,
    onStatusChange: (NoteStatus) -> Unit,
    onDelete: () -> Unit,
    onExportToSabbox: () -> Unit,
    onExportToSabprompter: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE) }

    Card(
        colors = CardDefaults.cardColors(containerColor = SabSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SabBorder, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateFormat.format(Date(note.createdAt)),
                    style = MaterialTheme.typography.labelSmall.copy(color = SabTextMuted)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = when (note.status) {
                            NoteStatus.INBOX -> SabAccentSoft
                            NoteStatus.PROCESSED -> Color(0x334CAF50)
                            NoteStatus.ARCHIVED -> SabSurfaceElevated
                        },
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.border(
                            1.dp,
                            if (note.status == NoteStatus.INBOX) SabAccent else SabBorder,
                            RoundedCornerShape(6.dp)
                        )
                    ) {
                        Text(
                            text = note.status.name,
                            color = if (note.status == NoteStatus.INBOX) SabAccentText else SabTextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = SabTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium.copy(color = SabTextPrimary),
                maxLines = 6,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Action Row: Export to SABBOX / PROMPTER / Archive Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onExportToSabbox,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SabAccent,
                            contentColor = SabOnAccent
                        ),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("⚡ SABBOX", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onExportToSabprompter,
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("🎥 Prompter", fontSize = 11.sp, color = SabTextPrimary)
                    }
                }

                IconButton(
                    onClick = {
                        val nextStatus = if (note.status == NoteStatus.INBOX) NoteStatus.ARCHIVED else NoteStatus.INBOX
                        onStatusChange(nextStatus)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Archive,
                        contentDescription = "Archiver",
                        tint = if (note.status == NoteStatus.ARCHIVED) SabAccent else SabTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun exportToSabbox(context: Context, content: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, content)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(Intent.createChooser(shareIntent, "Traiter avec SABBOX"))
    } catch (_: Exception) {
        Toast.makeText(context, "Impossible de partager vers SABBOX.", Toast.LENGTH_SHORT).show()
    }
}

private fun exportToSabprompter(context: Context, content: String) {
    val intent = Intent("dev.sabkit.sabprompter.IMPORT").apply {
        setPackage("dev.sabkit.sabprompter")
        putExtra(Intent.EXTRA_TITLE, "Note SABNOTES")
        putExtra(Intent.EXTRA_TEXT, content)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Note SABNOTES")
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
