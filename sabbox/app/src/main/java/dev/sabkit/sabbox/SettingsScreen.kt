package dev.sabkit.sabbox

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    onBackClicked: () -> Unit,
    onClearHistoryClicked: () -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }

    var selectedProvider by remember { mutableStateOf(settingsManager.defaultProvider) }
    var selectedModel by remember {
        mutableStateOf(settingsManager.getDefaultModelFor(selectedProvider))
    }
    var isDarkMode by remember { mutableStateOf(settingsManager.isDarkModeEnabled) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var modelDropdownExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = SabBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBackClicked) {
                    Text("←", style = MaterialTheme.typography.titleLarge, color = SabAccent)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "PARAMÈTRES",
                    style = MaterialTheme.typography.titleLarge,
                    color = SabTextPrimary
                )
            }

            Spacer(Modifier.height(24.dp))

            // Section CERVEAU
            Text(
                "CERVEAU",
                style = MaterialTheme.typography.labelSmall,
                color = SabAccentText
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = SabSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, MaterialTheme.shapes.medium)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Provider par défaut", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BrainProvider.entries.forEach { p ->
                            val active = p == selectedProvider
                            Surface(
                                color = if (active) SabAccentSoft else SabSurfaceElevated,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .border(1.dp, if (active) SabAccent else SabBorder, MaterialTheme.shapes.small)
                                    .clickable {
                                        selectedProvider = p
                                        settingsManager.defaultProvider = p
                                        val newModel = settingsManager.getDefaultModelFor(p)
                                        selectedModel = newModel
                                    }
                            ) {
                                Text(
                                    p.displayName,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (active) SabAccentText else SabTextSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("Modèle par défaut", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                    Spacer(Modifier.height(8.dp))

                    Box {
                        Surface(
                            color = SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                                .clickable { modelDropdownExpanded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(selectedModel, style = MaterialTheme.typography.bodyMedium, color = SabAccentText)
                                Text("▾", style = MaterialTheme.typography.bodyMedium, color = SabTextMuted)
                            }
                        }

                        DropdownMenu(
                            expanded = modelDropdownExpanded,
                            onDismissRequest = { modelDropdownExpanded = false }
                        ) {
                            selectedProvider.getModels().forEach { model ->
                                DropdownMenuItem(
                                    text = { Text(model, color = if (model == selectedModel) SabAccentText else SabTextPrimary) },
                                    onClick = {
                                        selectedModel = model
                                        settingsManager.setDefaultModelFor(selectedProvider, model)
                                        modelDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Section APPARENCE
            Text(
                "APPARENCE",
                style = MaterialTheme.typography.labelSmall,
                color = SabAccentText
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = SabSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, MaterialTheme.shapes.medium)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Thème sombre", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = {
                            isDarkMode = it
                            settingsManager.isDarkModeEnabled = it
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SabOnAccent,
                            checkedTrackColor = SabAccent,
                            uncheckedThumbColor = SabTextMuted,
                            uncheckedTrackColor = SabSurfaceElevated
                        )
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Section DONNÉES
            Text(
                "DONNÉES",
                style = MaterialTheme.typography.labelSmall,
                color = SabAccentText
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = SabSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, MaterialTheme.shapes.medium)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showClearConfirmDialog = true }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Effacer l'historique", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                    Text("🗑️", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(24.dp))

            // Section À PROPOS
            Text(
                "À PROPOS",
                style = MaterialTheme.typography.labelSmall,
                color = SabAccentText
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = SabSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, MaterialTheme.shapes.medium)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("SABKIT v0.1", style = MaterialTheme.typography.titleMedium, color = SabTextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Digital Experience Laboratory — Second cerveau personnel, souverain, open-source.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SabTextSecondary
                    )
                }
            }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Effacer l'historique ?", color = SabTextPrimary) },
            text = { Text("Cette action supprimera tous les messages de la conversation en cours.", color = SabTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistoryClicked()
                        showClearConfirmDialog = false
                    }
                ) {
                    Text("Effacer", color = SabAccentText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Annuler", color = SabTextMuted)
                }
            },
            containerColor = SabSurfaceElevated
        )
    }
}
