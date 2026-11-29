package dev.sabkit.sabbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryDrawerContent(
    historyManager: HistoryManager,
    activeThreadId: String?,
    onThreadSelected: (ChatThread) -> Unit,
    onNewThreadClicked: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var threadsList by remember { mutableStateOf(historyManager.getThreads()) }

    var renamingThread by remember { mutableStateOf<ChatThread?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }

    val filteredThreads = remember(searchQuery, threadsList) {
        if (searchQuery.isBlank()) {
            threadsList
        } else {
            threadsList.filter { it.title.contains(searchQuery, ignoreCase = true) }
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = SabSurface,
        drawerContentColor = SabTextPrimary,
        modifier = Modifier.width(300.dp).fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header: App Name & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "HISTORIQUE",
                    style = MaterialTheme.typography.titleMedium,
                    color = SabAccent
                )
                IconButton(onClick = onCloseDrawer) {
                    Text("✕", style = MaterialTheme.typography.titleMedium, color = SabTextMuted)
                }
            }

            Spacer(Modifier.height(12.dp))

            // New Conversation Button
            Button(
                onClick = {
                    onNewThreadClicked()
                    threadsList = historyManager.getThreads()
                    onCloseDrawer()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SabAccent,
                    contentColor = SabOnAccent
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Nouvelle conversation", color = SabOnAccent, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(12.dp))

            // Search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Rechercher...", color = SabTextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SabSurfaceElevated,
                    unfocusedContainerColor = SabSurfaceElevated,
                    focusedBorderColor = SabAccent,
                    unfocusedBorderColor = SabBorder
                ),
                shape = MaterialTheme.shapes.small
            )

            Spacer(Modifier.height(16.dp))

            // Conversations List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredThreads, key = { it.id }) { thread ->
                    val isActive = thread.id == activeThreadId
                    val dateFormatted = remember(thread.updatedAt) {
                        SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(thread.updatedAt))
                    }

                    Surface(
                        color = if (isActive) SabAccentSoft else SabSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isActive) SabAccent else SabBorder, MaterialTheme.shapes.small)
                            .clickable {
                                onThreadSelected(thread)
                                onCloseDrawer()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = thread.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isActive) SabAccentText else SabTextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = dateFormatted,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SabTextMuted
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        renamingThread = thread
                                        showRenameDialog = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("✏️", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(
                                    onClick = {
                                        historyManager.deleteThread(thread.id)
                                        threadsList = historyManager.getThreads()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("🗑️", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog && renamingThread != null) {
        RenameThreadDialog(
            currentTitle = renamingThread!!.title,
            onDismiss = { showRenameDialog = false },
            onRenameConfirmed = { newTitle ->
                historyManager.renameThread(renamingThread!!.id, newTitle)
                threadsList = historyManager.getThreads()
                showRenameDialog = false
            }
        )
    }
}

@Composable
fun RenameThreadDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onRenameConfirmed: (String) -> Unit
) {
    var titleInput by remember { mutableStateOf(currentTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renommer la conversation", color = SabTextPrimary) },
        text = {
            OutlinedTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = { Text("Titre", color = SabTextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (titleInput.isNotBlank()) {
                        onRenameConfirmed(titleInput.trim())
                    }
                }
            ) {
                Text("Valider", color = SabAccentText)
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
