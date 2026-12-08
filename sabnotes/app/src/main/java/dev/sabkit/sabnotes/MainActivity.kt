package dev.sabkit.sabnotes

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.sabkit.sabnotes.data.RawNote
import dev.sabkit.sabnotes.data.SabNotesRepository
import dev.sabkit.sabnotes.ui.PermissionHandler
import dev.sabkit.sabnotes.ui.SabNotesScreen
import dev.sabkit.sabnotes.ui.SplashScreen

class MainActivity : ComponentActivity() {

    private lateinit var repository: SabNotesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = SabNotesRepository(this)

        handleIncomingIntent(intent)

        setContent {
            var isDarkMode by remember { mutableStateOf(isDarkThemeGlobal) }

            SabkitTheme(darkTheme = isDarkMode) {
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
                            SabNotesScreen(
                                repository = repository,
                                isDarkMode = isDarkMode,
                                onToggleTheme = { isDarkMode = !isDarkMode }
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
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action == Intent.ACTION_SEND) {
            val textContent = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!textContent.isNullOrBlank()) {
                repository.saveNote(RawNote(content = textContent.trim()))
                Toast.makeText(this, "Idée capturée dans SABNOTES !", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
