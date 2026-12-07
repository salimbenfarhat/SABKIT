package dev.sabkit.sabprompter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.sabkit.sabprompter.data.RecordingEntry
import dev.sabkit.sabprompter.data.RecordingRepository
import dev.sabkit.sabprompter.data.Script
import dev.sabkit.sabprompter.data.ScriptRepository
import dev.sabkit.sabprompter.ui.PermissionHandler
import dev.sabkit.sabprompter.ui.RecordingHistoryScreen
import dev.sabkit.sabprompter.ui.ScriptListScreen
import dev.sabkit.sabprompter.ui.SplashScreen
import dev.sabkit.sabprompter.ui.TeleprompterScreen
import dev.sabkit.sabprompter.ui.VideoShareDialog

sealed interface Screen {
    data object ScriptList : Screen
    data class History(val filterScriptId: String? = null) : Screen
    data class Teleprompter(val script: Script) : Screen
    data class VideoShare(val videoUri: Uri, val script: Script) : Screen
}

class MainActivity : ComponentActivity() {

    private lateinit var scriptRepository: ScriptRepository
    private lateinit var recordingRepository: RecordingRepository

    private var importedScriptState = mutableStateOf<Script?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scriptRepository = ScriptRepository(this)
        recordingRepository = RecordingRepository(this)

        handleImportIntent(intent)

        setContent {
            SabkitTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SabBg),
                    color = SabBg
                ) {
                    var showSplash by remember { mutableStateOf(true) }
                    if (showSplash) {
                        SplashScreen(
                            onSplashFinished = { showSplash = false }
                        )
                    } else {
                        PermissionHandler {
                            SabPrompterApp(
                                scriptRepository = scriptRepository,
                                recordingRepository = recordingRepository,
                                initialImportedScript = importedScriptState.value
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleImportIntent(intent)
    }

    private fun handleImportIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        val isImportAction = action == "dev.sabkit.sabprompter.IMPORT" || action == Intent.ACTION_SEND
        if (isImportAction) {
            val textContent = intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra(Intent.EXTRA_PROCESS_TEXT)
            if (!textContent.isNullOrBlank()) {
                val title = intent.getStringExtra(Intent.EXTRA_TITLE)
                    ?: intent.getStringExtra(Intent.EXTRA_SUBJECT)
                    ?: "Script Importé"
                
                val newScript = Script(
                    title = title.trim(),
                    content = textContent.trim()
                )
                scriptRepository.saveScript(newScript)
                importedScriptState.value = newScript
                Toast.makeText(this, "Script \"$title\" importé dans SABPROMPTER !", Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
fun SabPrompterApp(
    scriptRepository: ScriptRepository,
    recordingRepository: RecordingRepository,
    initialImportedScript: Script? = null
) {
    var currentScreen by remember {
        mutableStateOf<Screen>(
            if (initialImportedScript != null) Screen.Teleprompter(initialImportedScript) else Screen.ScriptList
        )
    }

    when (val screen = currentScreen) {
        is Screen.ScriptList -> {
            ScriptListScreen(
                repository = scriptRepository,
                recordingRepository = recordingRepository,
                onSelectScript = { selectedScript ->
                    currentScreen = Screen.Teleprompter(selectedScript)
                },
                onOpenHistory = { filterId ->
                    currentScreen = Screen.History(filterId)
                }
            )
        }
        is Screen.History -> {
            RecordingHistoryScreen(
                recordingRepository = recordingRepository,
                filterScriptId = screen.filterScriptId,
                onBack = {
                    currentScreen = Screen.ScriptList
                },
                onPlayVideo = { uri ->
                    val foundScript = screen.filterScriptId?.let { id ->
                        scriptRepository.getAllScripts().find { it.id == id }
                    } ?: scriptRepository.getAllScripts().firstOrNull() ?: Script(title = "Vidéo", content = "")
                    
                    currentScreen = Screen.VideoShare(uri, foundScript)
                }
            )
        }
        is Screen.Teleprompter -> {
            TeleprompterScreen(
                script = screen.script,
                onBack = {
                    currentScreen = Screen.ScriptList
                },
                onRecordingFinished = { videoUri, durationMs ->
                    recordingRepository.saveRecording(
                        RecordingEntry(
                            scriptId = screen.script.id,
                            scriptTitle = screen.script.title,
                            scriptContent = screen.script.content,
                            videoUriString = videoUri.toString(),
                            durationMs = durationMs
                        )
                    )
                    currentScreen = Screen.VideoShare(videoUri, screen.script)
                }
            )
        }
        is Screen.VideoShare -> {
            VideoShareDialog(
                videoUri = screen.videoUri,
                onRetake = {
                    currentScreen = Screen.Teleprompter(screen.script)
                },
                onDone = {
                    currentScreen = Screen.ScriptList
                }
            )
        }
    }
}
