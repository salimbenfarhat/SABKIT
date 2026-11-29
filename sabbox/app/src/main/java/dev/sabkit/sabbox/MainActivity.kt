package dev.sabkit.sabbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

enum class Screen { CHAT, SETTINGS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SabkitTheme {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = { showSplash = false }
                    )
                } else {
                    MainApp()
                }
            }
        }
    }
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val profileManager = remember { ProfileManager(context) }

    var currentScreen by remember { mutableStateOf(Screen.CHAT) }
    val messages = remember { mutableStateListOf<Pair<String, String>>() }

    when (currentScreen) {
        Screen.CHAT -> {
            SabboxScreen(
                messages = messages,
                settingsManager = settingsManager,
                profileManager = profileManager,
                onOpenSettings = { currentScreen = Screen.SETTINGS }
            )
        }
        Screen.SETTINGS -> {
            SettingsScreen(
                onBackClicked = { currentScreen = Screen.CHAT },
                onClearHistoryClicked = { messages.clear() }
            )
        }
    }
}

@Composable
fun SabboxScreen(
    messages: MutableList<Pair<String, String>>,
    settingsManager: SettingsManager,
    profileManager: ProfileManager,
    onOpenSettings: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    var activeProfile by remember { mutableStateOf(profileManager.getActiveProfile()) }
    var profileMenuExpanded by remember { mutableStateOf(false) }

    var currentProvider by remember(activeProfile) { mutableStateOf(activeProfile.provider) }
    var currentModel by remember(activeProfile) { mutableStateOf(activeProfile.model) }
    var chipMenuExpanded by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize(), color = SabBg) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Header with Title & Profile Selector & Settings Gear Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "SABBOX",
                        style = MaterialTheme.typography.titleLarge,
                        color = SabAccent
                    )
                    Spacer(Modifier.width(12.dp))

                    // Active Profile Badge Selector
                    Box {
                        Surface(
                            color = SabSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .border(1.dp, SabBorder, MaterialTheme.shapes.small)
                                .clickable { profileMenuExpanded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${activeProfile.name} ▾",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SabTextPrimary
                                )
                            }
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

                IconButton(onClick = onOpenSettings) {
                    Text("⚙️", style = MaterialTheme.typography.titleLarge)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Chat Messages List
            LazyColumn(
                modifier = Modifier.weight(1f),
                state = listState,
                verticalArrangement = Arrangement.Bottom
            ) {
                items(messages) { (role, text) ->
                    MessageBubble(role, text)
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

            // Input Column with Model Chip (OpenCode Style)
            Column(modifier = Modifier.fillMaxWidth()) {
                Box {
                    Surface(
                        color = SabAccentSoft,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .border(1.dp, SabAccent, MaterialTheme.shapes.small)
                            .clickable { chipMenuExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ta question...", color = SabTextMuted) },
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
                            if (q.isNotEmpty() && !loading) {
                                val activeProvider = currentProvider
                                val activeModel = currentModel
                                val systemPrompt = activeProfile.systemPrompt
                                messages.add("Toi" to q)
                                input = ""
                                loading = true
                                scope.launch {
                                    val answer = BrainRouter.get(activeProvider).ask(q, activeModel, systemPrompt)
                                    messages.add(activeProvider.displayName to answer)
                                    loading = false
                                }
                            }
                        },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SabAccent,
                            contentColor = SabOnAccent
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text("➤", color = SabOnAccent)
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(role: String, text: String) {
    val isMe = role == "Toi"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isMe) SabAccent else SabSurfaceElevated,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    role,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isMe) SabOnAccent.copy(alpha = 0.7f) else SabTextMuted
                )
                Spacer(Modifier.height(4.dp))
                FormattedMessageText(
                    text = text,
                    textColor = if (isMe) SabOnAccent else SabTextPrimary
                )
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
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .border(1.dp, SabBorder, MaterialTheme.shapes.medium)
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
