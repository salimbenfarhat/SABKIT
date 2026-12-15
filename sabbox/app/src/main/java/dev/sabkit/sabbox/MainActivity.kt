package dev.sabkit.sabbox

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

enum class Screen { CHAT, SETTINGS }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleDeepLinkIntent(intent)

        setContent {
            val context = LocalContext.current
            val settingsManager = remember { SettingsManager(context) }
            var isDarkMode by remember { mutableStateOf(settingsManager.isDarkModeEnabled) }

            SabkitTheme(darkTheme = isDarkMode) {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = { showSplash = false }
                    )
                } else {
                    MainApp(
                        isDarkMode = isDarkMode,
                        onToggleTheme = {
                            isDarkMode = !isDarkMode
                            settingsManager.isDarkModeEnabled = isDarkMode
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        val uri: Uri = intent?.data ?: return
        if (uri.scheme == "dev.sabkit.sabbox" && uri.host == "oauth2redirect") {
            val token = CloudOAuthManager.parseAccessTokenFromUri(uri)
            if (!token.isNullOrBlank()) {
                val googleSync = GoogleDriveSync(this)
                googleSync.authToken = token
                lifecycleScope.launch {
                    val jsonBackup = BackupManager.generateBackupJson(this@MainActivity)
                    val result = googleSync.syncBackupToDrive(jsonBackup)
                    val msg = if (result.isSuccess) "Sauvegarde Drive réussie" else "Erreur Drive: ${result.exceptionOrNull()?.message}"
                    Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val historyManager = remember { HistoryManager(context) }
    val profileManager = remember { ProfileManager(context) }

    var currentScreen by remember { mutableStateOf(Screen.CHAT) }
    var isIncognitoMode by remember { mutableStateOf(false) }

    val incognitoMessages = remember { mutableStateListOf<ChatMessage>() }

    var activeThread by remember {
        mutableStateOf(historyManager.getThreads().firstOrNull() ?: historyManager.createNewThread())
    }

    var showModelGuide by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isIncognitoMode,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SabSurfaceElevated
            ) {
                HistoryDrawerContent(
                    historyManager = historyManager,
                    activeThreadId = activeThread.id,
                    isIncognitoActive = isIncognitoMode,
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme,
                    onOpenGuide = {
                        showModelGuide = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenSettings = {
                        currentScreen = Screen.SETTINGS
                        scope.launch { drawerState.close() }
                    },
                    onExportChat = {
                        ChatExportHelper.exportChatThread(context, activeThread)
                        scope.launch { drawerState.close() }
                    },
                    onIncognitoToggled = { enabled ->
                        isIncognitoMode = enabled
                        if (enabled && incognitoMessages.isEmpty()) {
                            incognitoMessages.add(
                                ChatMessage(
                                    role = "Système",
                                    text = "🕵️ Mode Éphémère (Incognito) activé. Vos questions et réponses ne seront pas enregistrées."
                                )
                            )
                        }
                        scope.launch { drawerState.close() }
                    },
                    onThreadSelected = { selected ->
                        activeThread = selected
                        isIncognitoMode = false
                        scope.launch { drawerState.close() }
                    },
                    onNewThreadClicked = {
                        val newThread = historyManager.createNewThread()
                        activeThread = newThread
                        isIncognitoMode = false
                        scope.launch { drawerState.close() }
                    },
                    onCloseDrawer = { scope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        when (currentScreen) {
            Screen.CHAT -> {
                SabboxScreen(
                    activeThread = activeThread,
                    isIncognitoMode = isIncognitoMode,
                    incognitoMessages = incognitoMessages,
                    profileManager = profileManager,
                    historyManager = historyManager,
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme,
                    onToggleIncognito = { enabled ->
                        isIncognitoMode = enabled
                        if (enabled && incognitoMessages.isEmpty()) {
                            incognitoMessages.add(
                                ChatMessage(
                                    role = "Système",
                                    text = "🕵️ Mode Éphémère (Incognito) activé. Vos questions et réponses ne seront pas enregistrées."
                                )
                            )
                        }
                    },
                    onNewChatClicked = {
                        val newThread = historyManager.createNewThread()
                        activeThread = newThread
                        isIncognitoMode = false
                    },
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onOpenSettings = { currentScreen = Screen.SETTINGS },
                    onThreadUpdated = { updated -> activeThread = updated }
                )
            }
            Screen.SETTINGS -> {
                SettingsScreen(
                    onBackClicked = { currentScreen = Screen.CHAT },
                    onClearHistoryClicked = {
                        val newThread = historyManager.createNewThread()
                        activeThread = newThread
                        incognitoMessages.clear()
                    }
                )
            }
        }
    }
}

@Composable
fun SabboxScreen(
    activeThread: ChatThread,
    isIncognitoMode: Boolean,
    incognitoMessages: MutableList<ChatMessage>,
    profileManager: ProfileManager,
    historyManager: HistoryManager,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onToggleIncognito: (Boolean) -> Unit,
    onNewChatClicked: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onThreadUpdated: (ChatThread) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var isRagEnabled by remember { mutableStateOf(false) }
    var targetedNotes by remember { mutableStateOf<List<String>>(emptyList()) }
    var showNoteSelectionDialog by remember { mutableStateOf(false) }

    var activeProfile by remember { mutableStateOf(profileManager.getActiveProfile()) }
    var profileMenuExpanded by remember { mutableStateOf(false) }

    var currentProvider by remember(activeProfile) { mutableStateOf(activeProfile.provider) }
    var currentModel by remember(activeProfile) { mutableStateOf(activeProfile.model) }
    var chipMenuExpanded by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showModelGuide by remember { mutableStateOf(false) }
    var attachedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                input = if (input.isBlank()) spokenText else "$input $spokenText"
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                attachedImageBitmap = BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur lors du chargement de l'image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val currentMessages = if (isIncognitoMode) incognitoMessages else activeThread.messages

    Surface(modifier = Modifier.fillMaxSize(), color = SabBg) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            // Header Bar (Aligné 100% avec Stitch page_1.1_sabbox_chatscreen/code.html)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Hamburger Button
                    Surface(
                        color = SabSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .border(1.dp, SabBorder, RoundedCornerShape(10.dp))
                            .clickable { onOpenDrawer() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Menu, contentDescription = "Tiroir d'historique", tint = SabTextPrimary, modifier = Modifier.size(20.dp))
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Column {
                        Text(
                            "SABBOX",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = SabAccentText
                        )

                        if (isIncognitoMode) {
                            Surface(
                                color = SabAccentSoft,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .border(1.dp, SabAccent, RoundedCornerShape(6.dp))
                                    .clickable { onToggleIncognito(false) }
                            ) {
                                Text(
                                    "INCOGNITO ✕",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = SabAccentText
                                )
                            }
                        } else {
                            Box {
                                Row(
                                    modifier = Modifier.clickable { profileMenuExpanded = true },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${activeProfile.name} ▾",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 12.sp,
                                        color = SabTextMuted
                                    )
                                }

                                DropdownMenu(
                                    expanded = profileMenuExpanded,
                                    onDismissRequest = { profileMenuExpanded = false }
                                ) {
                                    Text(
                                        "PROFIL ACTIF",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SabTextMuted,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                    profileManager.getProfiles().forEach { profile ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    profile.name,
                                                    color = if (profile.id == activeProfile.id) SabAccentText else SabTextPrimary
                                                )
                                            },
                                            onClick = {
                                                profileManager.activeProfileId = profile.id
                                                activeProfile = profile
                                                currentProvider = profile.provider
                                                currentModel = profile.model
                                                profileMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Action Buttons Right: (+) New Chat & (Share) Export
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Button (+) New Chat
                    Surface(
                        color = SabAccent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onNewChatClicked() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Nouvelle conversation", tint = Color.Black, modifier = Modifier.size(22.dp))
                        }
                    }

                    // Button (Share) Export Chat
                    Surface(
                        color = SabSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .border(1.dp, SabBorder, RoundedCornerShape(10.dp))
                            .clickable { ChatExportHelper.exportChatThread(context, activeThread) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Share, contentDescription = "Exporter la discussion active", tint = SabTextPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Sub-header Conversation Title
            if (!isIncognitoMode) {
                Text(
                    text = activeThread.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = SabTextMuted,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)
                )
            }

            // Chat Messages List
            LazyColumn(
                modifier = Modifier.weight(1f),
                state = listState,
                verticalArrangement = Arrangement.Bottom
            ) {
                items(currentMessages) { msg ->
                    MessageBubble(msg.role, msg.text, msg.sources)
                    Spacer(Modifier.height(8.dp))
                }

                if (loading) {
                    item {
                        ThinkingBubble(
                            providerName = currentProvider.displayName,
                            modelName = currentModel
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Input Column
            Column(modifier = Modifier.fillMaxWidth()) {

                // Slash Command Autocompletion Popup (Scrollable & Clean UI)
                if (input.startsWith("/")) {
                    val matchingActions = McpActionExecutor.availableActions().filter {
                        it.command.startsWith(input.trim().lowercase()) || input.trim() == "/"
                    }

                    if (matchingActions.isNotEmpty()) {
                        Surface(
                            color = SabSurfaceElevated,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .border(1.dp, SabAccent, MaterialTheme.shapes.medium)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .heightIn(max = 180.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    "ACTIONS MCP DISPONIBLES (SLASH COMMANDS)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SabAccentText,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                matchingActions.forEach { action ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                input = "${action.command} "
                                            }
                                            .padding(vertical = 4.dp, horizontal = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(action.command, fontWeight = FontWeight.Bold, color = SabAccentText, fontSize = 13.sp)
                                        Text(action.description, color = SabTextMuted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Surface(
                            color = SabAccentSoft,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .border(1.dp, SabAccent, MaterialTheme.shapes.small)
                                .clickable { chipMenuExpanded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚡ $currentModel ▾", style = MaterialTheme.typography.bodySmall, color = SabAccentText)
                            }
                        }

                        DropdownMenu(
                            expanded = chipMenuExpanded,
                            onDismissRequest = { chipMenuExpanded = false }
                        ) {
                            BrainProvider.entries.forEach { p ->
                                Text(
                                    p.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SabTextMuted,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                                p.getModels().forEach { model ->
                                    DropdownMenuItem(
                                        text = { Text(model, color = if (p == currentProvider && model == currentModel) SabAccentText else SabTextPrimary) },
                                        onClick = {
                                            currentProvider = p
                                            currentModel = model
                                            chipMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Targeted Notes Chip Button (📎)
                        Surface(
                            color = if (targetedNotes.isNotEmpty()) SabAccentSoft else SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .border(1.dp, if (targetedNotes.isNotEmpty()) SabAccent else SabBorder, MaterialTheme.shapes.small)
                                .clickable { showNoteSelectionDialog = true }
                        ) {
                            Text(
                                text = if (targetedNotes.isEmpty()) "📎 Joindre" else "📎 (${targetedNotes.size})",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (targetedNotes.isNotEmpty()) SabAccentText else SabTextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }

                        // RAG SABBRAIN Toggle Chip
                        Surface(
                            color = if (isRagEnabled) SabAccentSoft else SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .border(1.dp, if (isRagEnabled) SabAccent else SabBorder, MaterialTheme.shapes.small)
                                .clickable { isRagEnabled = !isRagEnabled }
                        ) {
                            Text(
                                text = if (isRagEnabled) "🧠 SABBRAIN : ON" else "🧠 SABBRAIN : OFF",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRagEnabled) SabAccentText else SabTextMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                if (attachedImageBitmap != null) {
                    Surface(
                        color = SabSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .border(1.dp, SabAccent, MaterialTheme.shapes.small)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                bitmap = attachedImageBitmap!!.asImageBitmap(),
                                contentDescription = "Image jointe",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Image / Document OCR prêt", style = MaterialTheme.typography.bodySmall, color = SabAccentText)
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = { attachedImageBitmap = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Text("✕", color = SabTextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Minimalist Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("📷", fontSize = 18.sp)
                    }

                    IconButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.FRANCE.language)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Parlez à SABBOX...")
                            }
                            try {
                                speechLauncher.launch(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "La dictée vocale n'est pas disponible.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("🎙️", fontSize = 18.sp)
                    }

                    Spacer(Modifier.width(4.dp))

                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        placeholder = { Text("Ta question ou /action...", color = SabTextMuted) },
                        enabled = !loading,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SabSurface,
                            unfocusedContainerColor = SabSurface,
                            disabledContainerColor = SabSurface,
                            focusedBorderColor = SabAccent,
                            unfocusedBorderColor = SabBorderControl,
                            focusedTextColor = SabTextPrimary,
                            unfocusedTextColor = SabTextPrimary
                        ),
                        shape = MaterialTheme.shapes.small
                    )

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val q = input.trim()
                            val imageToAnalyze = attachedImageBitmap

                            if ((q.isNotEmpty() || imageToAnalyze != null) && !loading) {
                                val activeProvider = currentProvider
                                val activeModel = currentModel
                                val systemPrompt = activeProfile.systemPrompt

                                val promptLabel = if (q.isNotBlank()) q else "Analyse cette image / ce document"
                                val userMsg = ChatMessage(role = "Toi", text = promptLabel)

                                // Parse McpAction
                                val (mcpAction, actionArgs) = McpActionExecutor.parseAction(q)

                                if (mcpAction != null) {
                                    val localResult = McpActionExecutor.executeLocalAction(mcpAction, actionArgs, context)
                                    if (localResult != null) {
                                        if (isIncognitoMode) {
                                            incognitoMessages.add(userMsg)
                                            incognitoMessages.add(ChatMessage(role = "Action MCP", text = localResult))
                                        } else {
                                            val updatedList = activeThread.messages.toMutableList().apply {
                                                add(userMsg)
                                                add(ChatMessage(role = "Action MCP", text = localResult))
                                            }
                                            val updatedThread = activeThread.copy(messages = updatedList, updatedAt = System.currentTimeMillis())
                                            historyManager.updateThread(updatedThread)
                                            onThreadUpdated(updatedThread)
                                        }
                                        input = ""
                                        return@Button
                                    }
                                }

                                val finalPrompt = if (mcpAction == McpAction.GRAS) {
                                    "[DIRECTIVE STYLE IMPÉRATIVE: Rédige absolument TOUTE ta réponse en texte GRAS Markdown (**texte**)]\n$actionArgs"
                                } else promptLabel

                                if (isIncognitoMode) {
                                    incognitoMessages.add(userMsg)
                                    val aiPlaceholder = ChatMessage(role = activeProvider.displayName, text = "...")
                                    incognitoMessages.add(aiPlaceholder)
                                    val aiIndex = incognitoMessages.size - 1

                                    input = ""
                                    attachedImageBitmap = null
                                    loading = true
                                    scope.launch {
                                        val streamFlow = if (imageToAnalyze != null) {
                                            BrainRouter.askWithImageStream(context, finalPrompt, imageToAnalyze, activeModel, systemPrompt)
                                        } else {
                                            BrainRouter.askStreamWithRagContext(
                                                context = context,
                                                provider = activeProvider,
                                                question = finalPrompt,
                                                modelName = activeModel,
                                                baseSystemPrompt = systemPrompt,
                                                isRagEnabled = isRagEnabled || targetedNotes.isNotEmpty(),
                                                targetedFileNames = targetedNotes
                                            )
                                        }
                                        streamFlow.collect { (chunkText, sources) ->
                                            incognitoMessages[aiIndex] = ChatMessage(role = activeProvider.displayName, text = chunkText, sources = sources)
                                        }
                                        loading = false
                                    }
                                } else {
                                    val initialMessages = activeThread.messages.toMutableList().apply {
                                        add(userMsg)
                                        add(ChatMessage(role = activeProvider.displayName, text = "..."))
                                    }
                                    val aiIndex = initialMessages.size - 1

                                    val autoTitle = if (activeThread.messages.isEmpty()) {
                                        if (promptLabel.length > 28) promptLabel.take(28) + "..." else promptLabel
                                    } else {
                                        activeThread.title
                                    }

                                    var updatedThread = activeThread.copy(
                                        title = autoTitle,
                                        messages = initialMessages,
                                        updatedAt = System.currentTimeMillis()
                                    )
                                    historyManager.updateThread(updatedThread)
                                    onThreadUpdated(updatedThread)

                                    input = ""
                                    attachedImageBitmap = null
                                    loading = true
                                    scope.launch {
                                        val streamFlow = if (imageToAnalyze != null) {
                                            BrainRouter.askWithImageStream(context, finalPrompt, imageToAnalyze, activeModel, systemPrompt)
                                        } else {
                                            BrainRouter.askStreamWithRagContext(
                                                context = context,
                                                provider = activeProvider,
                                                question = finalPrompt,
                                                modelName = activeModel,
                                                baseSystemPrompt = systemPrompt,
                                                isRagEnabled = isRagEnabled || targetedNotes.isNotEmpty(),
                                                targetedFileNames = targetedNotes
                                            )
                                        }
                                        streamFlow.collect { (chunkText, sources) ->
                                            val streamList = updatedThread.messages.toMutableList()
                                            if (streamList.size > aiIndex) {
                                                streamList[aiIndex] = ChatMessage(role = activeProvider.displayName, text = chunkText, sources = sources)
                                            } else {
                                                streamList.add(ChatMessage(role = activeProvider.displayName, text = chunkText, sources = sources))
                                            }
                                            updatedThread = updatedThread.copy(
                                                messages = streamList,
                                                updatedAt = System.currentTimeMillis()
                                            )
                                            historyManager.updateThread(updatedThread)
                                            onThreadUpdated(updatedThread)
                                        }
                                        loading = false
                                    }
                                }
                            }
                        },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SabAccent,
                            contentColor = SabOnAccent
                        ),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("➤", color = SabOnAccent, fontSize = 16.sp)
                    }
                }
            }

            if (showNoteSelectionDialog) {
                val availableNotes = remember { MemoryRetriever(context).fetchAllNotes() }
                NoteSelectionDialog(
                    availableNotes = availableNotes,
                    initialSelected = targetedNotes,
                    onDismiss = { showNoteSelectionDialog = false },
                    onConfirm = { selected ->
                        targetedNotes = selected
                        showNoteSelectionDialog = false
                        if (selected.isNotEmpty()) {
                            isRagEnabled = true
                        }
                    }
                )
            }

            if (showModelGuide) {
                ModelGuideDialog(
                    onDismiss = { showModelGuide = false }
                )
            }
        }
    }
}

fun exportResponseToSabPrompter(context: Context, responseText: String) {
    val intent = Intent("dev.sabkit.sabprompter.IMPORT").apply {
        setPackage("dev.sabkit.sabprompter")
        putExtra(Intent.EXTRA_TITLE, "Script IA SABBOX")
        putExtra(Intent.EXTRA_TEXT, responseText)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Script IA SABBOX")
            putExtra(Intent.EXTRA_TEXT, responseText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, "Exporter vers SABPROMPTER"))
        } catch (_: Exception) {
            Toast.makeText(context, "Impossible de trouver l'application SABPROMPTER", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun MessageBubble(role: String, text: String, sources: List<String> = emptyList()) {
    val context = LocalContext.current

    val isMe = role == "Toi"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isMe) SabAccent else SabSurfaceElevated,
            shape = if (isMe) RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
                    else RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp),
            modifier = Modifier
                .widthIn(max = 320.dp)
                .border(
                    1.dp,
                    if (isMe) SabAccent else SabBorder,
                    if (isMe) RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
                    else RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
                )
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isMe) "Toi" else "IA · $role",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isMe) SabOnAccent.copy(alpha = 0.8f) else SabAccentText
                    )

                    if (!isMe) {
                        Surface(
                            color = SabAccentSoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .border(1.dp, SabAccent, RoundedCornerShape(12.dp))
                                .clickable {
                                    exportResponseToSabPrompter(context, text)
                                }
                        ) {
                            Text(
                                text = "🎥 Prompter",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                color = SabAccentText
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                FormattedMessageText(
                    text = text,
                    textColor = if (isMe) SabOnAccent else SabTextPrimary
                )

                if (sources.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = SabBorder, thickness = 0.5.dp)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "📚 ",
                            fontSize = 12.sp
                        )
                        Text(
                            sources.joinToString(" | "),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            color = SabTextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ThinkingBubble(providerName: String, modelName: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "thinking_glow")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            color = SabSurfaceElevated,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp),
            modifier = Modifier
                .widthIn(max = 320.dp)
                .border(1.dp, SabBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp))
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    providerName,
                    style = MaterialTheme.typography.bodySmall,
                    color = SabTextMuted
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer(alpha = alpha)
                            .background(SabAccent, shape = CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Réflexion en cours avec $modelName...",
                        style = MaterialTheme.typography.bodySmall,
                        color = SabAccentText.copy(alpha = alpha)
                    )
                }
            }
        }
    }
}
