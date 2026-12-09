package dev.sabkit.sabbox

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NoteSelectionDialog(
    availableNotes: List<BrainNote>,
    initialSelected: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (List<String>) -> Unit
) {
    val selectedNotes = remember { mutableStateListOf<String>().apply { addAll(initialSelected) } }
    var searchQuery by remember { mutableStateOf("") }

    val filteredNotes = remember(searchQuery, availableNotes) {
        if (searchQuery.isBlank()) {
            availableNotes
        } else {
            val q = searchQuery.trim().lowercase()
            availableNotes.filter {
                it.fileName.lowercase().contains(q) || it.relativePath.lowercase().contains(q)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SabSurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = SabAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Cibler / Joindre des Notes RAG",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SabTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Cochez les notes spécifiques dans lesquelles SABBOX doit chercher.",
                    style = MaterialTheme.typography.bodySmall.copy(color = SabTextMuted)
                )

                // Search Filter TextField
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    placeholder = { Text("Rechercher un document...", color = SabTextMuted, fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = SabAccentText,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SabSurface,
                        unfocusedContainerColor = SabSurface,
                        focusedBorderColor = SabAccent,
                        unfocusedBorderColor = SabBorderControl,
                        focusedTextColor = SabTextPrimary,
                        unfocusedTextColor = SabTextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (filteredNotes.isEmpty()) {
                        Text(
                            text = if (availableNotes.isEmpty()) "Aucune note disponible." else "Aucun document ne correspond à la recherche.",
                            style = MaterialTheme.typography.bodySmall.copy(color = SabTextMuted),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        filteredNotes.forEach { note ->
                            val isChecked = selectedNotes.contains(note.fileName)
                            Surface(
                                color = if (isChecked) SabAccentSoft else SabSurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (isChecked) SabAccent else SabBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (isChecked) {
                                            selectedNotes.remove(note.fileName)
                                        } else {
                                            selectedNotes.add(note.fileName)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                if (!selectedNotes.contains(note.fileName)) selectedNotes.add(note.fileName)
                                            } else {
                                                selectedNotes.remove(note.fileName)
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = SabAccent,
                                            uncheckedColor = SabTextMuted
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = note.fileName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = SabTextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        )
                                        Text(
                                            text = "Dossier : ${note.relativePath}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = SabTextMuted,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedNotes.toList()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SabAccent,
                    contentColor = SabOnAccent
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Valider (${selectedNotes.size})", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = {
                selectedNotes.clear()
                onConfirm(emptyList())
            }) {
                Text("Effacer le filtre", color = SabTextMuted)
            }
        }
    )
}
