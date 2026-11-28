package dev.sabkit.sabbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SabkitTheme {
                SabboxScreen()
            }
        }
    }
}

@Composable
fun SabboxScreen() {
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var provider by remember { mutableStateOf(BrainProvider.GEMINI) }
    val messages = remember { mutableStateListOf<Pair<String, String>>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Surface(modifier = Modifier.fillMaxSize(), color = SabBg) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                "SABBOX",
                style = MaterialTheme.typography.headlineSmall,
                color = SabAccent
            )
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BrainProvider.entries.forEach { p ->
                    val active = p == provider
                    Surface(
                        color = if (active) SabAccentSoft else SabSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .padding(2.dp)
                            .clickable { provider = p }
                    ) {
                        Text(
                            p.name.lowercase().replaceFirstChar { it.uppercase() },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (active) SabAccentText else SabTextSecondary
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                state = listState,
                verticalArrangement = Arrangement.Bottom
            ) {
                items(messages) { (role, text) ->
                    MessageBubble(role, text)
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ta question...") },
                    enabled = !loading
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        val q = input.trim()
                        if (q.isNotEmpty() && !loading) {
                            val activeProvider = provider
                            messages.add("Toi" to q)
                            input = ""
                            loading = true
                            scope.launch {
                                val answer = BrainRouter.get(activeProvider).ask(q)
                                messages.add(activeProvider.name to answer)
                                loading = false
                            }
                        }
                    },
                    enabled = !loading
                ) {
                    Text("➤")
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
                    color = if (isMe) Color.White.copy(alpha = 0.7f) else SabTextMuted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMe) Color.White else SabTextPrimary
                )
            }
        }
    }
}
