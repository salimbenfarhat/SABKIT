package dev.sabkit.sabshare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val SabBg = Color(0xFF0F0F11)
val SabSurface = Color(0xFF18181B)
val SabSurfaceElevated = Color(0xFF242428)
val SabAccent = Color(0xFFFFC107)
val SabAccentSoft = Color(0x26FFC107)
val SabBorder = Color(0xFF3F3F46)
val SabTextPrimary = Color(0xFFFAFAFA)
val SabTextMuted = Color(0xFFA1A1AA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = ShareManager(this)

        setContent {
            MaterialTheme {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = { showSplash = false }
                    )
                } else {
                    SabShareApp(manager)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SabShareApp(manager: ShareManager) {
    var selectedTab by remember { mutableStateOf(0) }
    var loans by remember { mutableStateOf(manager.getLoans()) }
    var sharedNotes by remember { mutableStateOf(manager.getSharedNotes()) }

    var showAddDialog by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = SabBg) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = SabAccent)
                        Spacer(Modifier.padding(4.dp))
                        Text("SABSHARE", style = MaterialTheme.typography.titleLarge, color = SabAccent, fontWeight = FontWeight.Bold)
                    }

                    Surface(color = SabAccentSoft, shape = RoundedCornerShape(8.dp), modifier = Modifier.border(1.dp, SabAccent, RoundedCornerShape(8.dp))) {
                        Text("Prêts & Notes", color = SabAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))

                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SabSurface,
                    contentColor = SabAccent
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Prêts & Emprunts (${loans.size})", color = if (selectedTab == 0) SabAccent else SabTextMuted) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Notes Partagées (${sharedNotes.size})", color = if (selectedTab == 1) SabAccent else SabTextMuted) }
                    )
                }

                Spacer(Modifier.height(16.dp))

                if (selectedTab == 0) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(loans) { loan ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SabSurface),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(loan.itemName, color = SabTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(if (loan.isLentByMe) "Prêté à ${loan.friendName}" else "Emprunté à ${loan.friendName}", color = SabTextMuted, fontSize = 12.sp)
                                    }
                                    Surface(
                                        color = if (loan.isReturned) Color(0x264CAF50) else Color(0x26FFC107),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            if (loan.isReturned) "✓ Rendu" else "En cours",
                                            color = if (loan.isReturned) Color(0xFF4CAF50) else SabAccent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sharedNotes) { note ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SabSurface),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, SabBorder, RoundedCornerShape(10.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(note.title, color = SabTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("🤝 ${note.sharedWith}", color = SabAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(note.content, color = SabTextMuted, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = SabAccent,
                contentColor = Color.Black,
                modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter")
            }

            if (showAddDialog) {
                var titleInput by remember { mutableStateOf("") }
                var friendInput by remember { mutableStateOf("") }

                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    containerColor = SabSurfaceElevated,
                    title = { Text(if (selectedTab == 0) "Nouveau prêt d'objet" else "Nouvelle note partagée", color = SabTextPrimary) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = titleInput,
                                onValueChange = { titleInput = it },
                                label = { Text(if (selectedTab == 0) "Objet (ex: Perceuse)" else "Titre de la note", color = SabTextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = SabTextPrimary, unfocusedTextColor = SabTextPrimary)
                            )
                            OutlinedTextField(
                                value = friendInput,
                                onValueChange = { friendInput = it },
                                label = { Text(if (selectedTab == 0) "Nom de l'ami" else "Contenu / Partagé avec", color = SabTextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = SabTextPrimary, unfocusedTextColor = SabTextPrimary)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (titleInput.isNotBlank() && friendInput.isNotBlank()) {
                                    if (selectedTab == 0) {
                                        val newList = loans + LoanItem(System.currentTimeMillis().toString(), titleInput, friendInput, isLentByMe = true)
                                        loans = newList
                                        manager.saveLoans(newList)
                                    } else {
                                        val newList = sharedNotes + SharedNoteItem(System.currentTimeMillis().toString(), titleInput, friendInput, "Groupe")
                                        sharedNotes = newList
                                        manager.saveSharedNotes(newList)
                                    }
                                }
                                showAddDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SabAccent, contentColor = Color.Black)
                        ) {
                            Text("Ajouter", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) { Text("Annuler", color = SabTextMuted) }
                    }
                )
            }
        }
    }
}
