package dev.sabkit.sabbox

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


enum class CloudProvider(val displayName: String, val iconResId: Int) {
    GOOGLE_DRIVE("Google Drive", R.drawable.ic_google_drive),
    ONEDRIVE("OneDrive", R.drawable.ic_onedrive),
    PCLOUD("pCloud", R.drawable.ic_pcloud),
    DROPBOX("Dropbox", R.drawable.ic_dropbox),
    LOCAL_STORAGE("Stockage Local", R.drawable.ic_local_storage)
}

@Composable
fun SettingsScreen(
    onBackClicked: () -> Unit,
    onClearHistoryClicked: () -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val profileManager = remember { ProfileManager(context) }
    val historyManager = remember { HistoryManager(context) }

    var selectedProvider by remember { mutableStateOf(settingsManager.defaultProvider) }
    var selectedModel by remember {
        mutableStateOf(settingsManager.getDefaultModelFor(selectedProvider))
    }
    var isDarkMode by remember { mutableStateOf(settingsManager.isDarkModeEnabled) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var modelDropdownExpanded by remember { mutableStateOf(false) }

    var profilesList by remember { mutableStateOf(profileManager.getProfiles()) }
    var activeProfile by remember { mutableStateOf(profileManager.getActiveProfile()) }

    var editingProfile by remember { mutableStateOf<Profile?>(null) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    // Launcher for exporting file to local storage
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            val jsonContent = BackupManager.generateBackupJson(context)
            val success = BackupManager.writeBackupToUri(context, uri, jsonContent)
            if (success) {
                Toast.makeText(context, "Sauvegarde enregistrée avec succès sur le stockage local.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Échec de l'enregistrement de la sauvegarde.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher for importing backup file
    val importDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val jsonContent = BackupManager.readBackupFromUri(context, uri)
            if (jsonContent != null) {
                val success = BackupManager.restoreBackupJson(context, jsonContent)
                if (success) {
                    profilesList = profileManager.getProfiles()
                    activeProfile = profileManager.getActiveProfile()
                    selectedProvider = settingsManager.defaultProvider
                    selectedModel = settingsManager.getDefaultModelFor(selectedProvider)
                    Toast.makeText(context, "Restauration effectuée avec succès !", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Format de fichier invalide.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Impossible de lire le fichier.", Toast.LENGTH_SHORT).show()
            }
        }
    }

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
                TextButton(onClick = onBackClicked) {
                    Text("← Retour", style = MaterialTheme.typography.titleMedium, color = SabAccent)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "PARAMÈTRES",
                    style = MaterialTheme.typography.titleLarge,
                    color = SabTextPrimary
                )
            }

            Spacer(Modifier.height(24.dp))

            // Section PROFILS & PERSONAS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "PROFILS & PERSONAS",
                    style = MaterialTheme.typography.labelSmall,
                    color = SabAccentText
                )
                TextButton(
                    onClick = {
                        editingProfile = Profile(
                            id = "custom_${System.currentTimeMillis()}",
                            name = "Nouveau Profil",
                            systemPrompt = "Tu es un assistant virtuel serviable.",
                            provider = BrainProvider.GEMINI,
                            model = "gemini-2.5-flash"
                        )
                        showEditProfileDialog = true
                    }
                ) {
                    Text("+ Nouveau Profil", color = SabAccentText, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(8.dp))

            Surface(
                color = SabSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, MaterialTheme.shapes.medium)
            ) {
                Column(Modifier.padding(12.dp)) {
                    profilesList.forEach { profile ->
                        val isActive = profile.id == activeProfile.id
                        Surface(
                            color = if (isActive) SabAccentSoft else SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(1.dp, if (isActive) SabAccent else SabBorder, MaterialTheme.shapes.small)
                                .clickable {
                                    profileManager.activeProfileId = profile.id
                                    activeProfile = profile
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        profile.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isActive) SabAccentText else SabTextPrimary
                                    )
                                    Text(
                                        "${profile.provider.displayName} • ${profile.model}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SabTextMuted
                                    )
                                }

                                Row {
                                    TextButton(
                                        onClick = {
                                            editingProfile = profile
                                            showEditProfileDialog = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 4.dp)
                                    ) {
                                        Text("Éditer", style = MaterialTheme.typography.bodySmall, color = SabTextSecondary)
                                    }
                                    if (profile.id != "default") {
                                        TextButton(
                                            onClick = {
                                                profileManager.deleteProfile(profile.id)
                                                profilesList = profileManager.getProfiles()
                                                activeProfile = profileManager.getActiveProfile()
                                            },
                                            contentPadding = PaddingValues(horizontal = 4.dp)
                                        ) {
                                            Text("Supprimer", style = MaterialTheme.typography.bodySmall, color = SabTextMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Section CERVEAU
            Text(
                "CERVEAU PAR DÉFAUT",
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

            // Section LOCALBRAIN (MODÈLES LOCAUX HORS-LIGNE)
            Text(
                "LOCALBRAIN (IA LOCAL HORS-LIGNE)",
                style = MaterialTheme.typography.labelSmall,
                color = SabAccentText
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = SabSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, MaterialTheme.shapes.medium)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Model 1: Llama 3.2 1B
                    val isLlamaDownloaded = remember { LocalBrain.isModelDownloaded(context, "llama") }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Llama 3.2 1B (GGUF)", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                            Text(
                                if (isLlamaDownloaded) "✓ Modèle prêt sur l'appareil" else "Modèle compact ultra-rapide (800 Mo)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isLlamaDownloaded) SabAccentText else SabTextMuted
                            )
                        }

                        Button(
                            onClick = {
                                val url = "https://huggingface.co/bartowski/Llama-3.2-1B-Instruct-GGUF/resolve/main/Llama-3.2-1B-Instruct-Q4_K_M.gguf"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                try {
                                    context.startActivity(intent)
                                    Toast.makeText(context, "Téléchargement de Llama 3.2 1B lancé...", Toast.LENGTH_LONG).show()
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Impossible d'ouvrir le navigateur.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SabAccent,
                                contentColor = SabOnAccent
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(if (isLlamaDownloaded) "Re-télécharger" else "Télécharger (800 Mo)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(color = SabBorder)

                    // Model 2: Phi-3 Mini 4K
                    val isPhiDownloaded = remember { LocalBrain.isModelDownloaded(context, "phi") }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Phi-3 Mini 4K (GGUF)", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                            Text(
                                if (isPhiDownloaded) "✓ Modèle prêt sur l'appareil" else "Modèle haute précision Microsoft (2.2 Go)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isPhiDownloaded) SabAccentText else SabTextMuted
                            )
                        }

                        Button(
                            onClick = {
                                val url = "https://huggingface.co/microsoft/Phi-3-mini-4k-instruct-gguf/resolve/main/Phi-3-mini-4k-instruct-q4.gguf"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                try {
                                    context.startActivity(intent)
                                    Toast.makeText(context, "Téléchargement de Phi-3 Mini lancé...", Toast.LENGTH_LONG).show()
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Impossible d'ouvrir le navigateur.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SabAccent,
                                contentColor = SabOnAccent
                            ),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(if (isPhiDownloaded) "Re-télécharger" else "Télécharger (2.2 Go)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }


            Spacer(Modifier.height(24.dp))

            // Section SAUVEGARDE & RESTAURATION

            Text(
                "SAUVEGARDE & RESTAURATION",
                style = MaterialTheme.typography.labelSmall,
                color = SabAccentText
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = SabSurface,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, MaterialTheme.shapes.medium)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Surface(
                        color = SabSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                            .clickable { showExportDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Exporter la sauvegarde", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                                Text("Google Drive, OneDrive, pCloud, Dropbox ou local", style = MaterialTheme.typography.bodySmall, color = SabTextMuted)
                            }
                            Text("↑", style = MaterialTheme.typography.bodyMedium, color = SabAccentText)
                        }
                    }

                    Surface(
                        color = SabSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                            .clickable { importDocumentLauncher.launch("*/*") }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Importer une sauvegarde", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                                Text("Restaurer vos conversations et profils depuis un fichier .sabbox / .json", style = MaterialTheme.typography.bodySmall, color = SabTextMuted)
                            }
                            Text("↓", style = MaterialTheme.typography.bodyMedium, color = SabAccentText)
                        }
                    }

                    Surface(
                        color = SabSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                            .clickable { showClearConfirmDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Effacer tout l'historique", style = MaterialTheme.typography.bodyMedium, color = SabTextPrimary)
                            Text("Effacer", style = MaterialTheme.typography.bodySmall, color = SabAccentText)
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

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Exporter la sauvegarde", color = SabTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sélectionnez le stockage vers lequel exporter :", color = SabTextSecondary)

                    Spacer(Modifier.height(4.dp))

                    CloudProvider.entries.forEach { provider ->
                        Surface(
                            color = SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                                .clickable {
                                    showExportDialog = false
                                    if (provider == CloudProvider.LOCAL_STORAGE) {
                                        val fileName = "sabbox_backup_${System.currentTimeMillis()}.sabbox"
                                        createDocumentLauncher.launch(fileName)
                                    } else {
                                        BackupManager.shareBackupToCloud(context, provider.displayName)
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = provider.iconResId),
                                    contentDescription = provider.displayName,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        provider.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SabTextPrimary
                                    )
                                    Text(
                                        if (provider == CloudProvider.LOCAL_STORAGE) "Sauvegarde locale (.sabbox)" else "Exportation vers ${provider.displayName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SabTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Annuler", color = SabTextMuted)
                }
            },
            containerColor = SabSurfaceElevated
        )
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text("Effacer tout l'historique ?", color = SabTextPrimary) },
            text = { Text("Cette action supprimera définitivement toutes vos conversations sauvegardées.", color = SabTextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        historyManager.clearAllHistory()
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

    if (showEditProfileDialog && editingProfile != null) {
        EditProfileDialog(
            profile = editingProfile!!,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updatedProfile ->
                profileManager.addOrUpdateProfile(updatedProfile)
                profilesList = profileManager.getProfiles()
                activeProfile = profileManager.getActiveProfile()
                showEditProfileDialog = false
            }
        )
    }
}

@Composable
fun EditProfileDialog(
    profile: Profile,
    onDismiss: () -> Unit,
    onSave: (Profile) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var prompt by remember { mutableStateOf(profile.systemPrompt) }
    var provider by remember { mutableStateOf(profile.provider) }
    var model by remember { mutableStateOf(profile.model) }
    var modelDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Éditer le profil", color = SabTextPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom du profil", color = SabTextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Instructions système (System Prompt)", color = SabTextMuted) },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    maxLines = 5
                )

                Text("Provider", style = MaterialTheme.typography.bodySmall, color = SabTextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrainProvider.entries.forEach { p ->
                        val active = p == provider
                        Surface(
                            color = if (active) SabAccentSoft else SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .border(1.dp, if (active) SabAccent else SabBorder, MaterialTheme.shapes.small)
                                .clickable {
                                    provider = p
                                    model = p.getDefaultModel()
                                }
                        ) {
                            Text(
                                p.displayName,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (active) SabAccentText else SabTextSecondary
                            )
                        }
                    }
                }

                Text("Modèle", style = MaterialTheme.typography.bodySmall, color = SabTextMuted)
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(model, style = MaterialTheme.typography.bodySmall, color = SabAccentText)
                            Text("▾", style = MaterialTheme.typography.bodySmall, color = SabTextMuted)
                        }
                    }

                    DropdownMenu(
                        expanded = modelDropdownExpanded,
                        onDismissRequest = { modelDropdownExpanded = false }
                    ) {
                        provider.getModels().forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m, color = if (m == model) SabAccentText else SabTextPrimary) },
                                onClick = {
                                    model = m
                                    modelDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name,
                            systemPrompt = prompt,
                            provider = provider,
                            model = model
                        )
                    )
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
