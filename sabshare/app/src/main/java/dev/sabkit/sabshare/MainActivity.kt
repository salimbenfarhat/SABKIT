package dev.sabkit.sabshare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = ShareManager(this)

        setContent {
            SabkitTheme {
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
    var groupExpenses by remember { mutableStateOf(manager.getGroupExpenses()) }
    var loans by remember { mutableStateOf(manager.getLoans()) }

    var showAddDialog by remember { mutableStateOf(false) }

    val totalGroupSpent = groupExpenses.sumOf { it.totalAmount }

    val chartSlices = remember(groupExpenses) {
        val colors = listOf(SabBrandGold, Color(0xFF4CAF50), Color(0xFFFF5252), Color(0xFF3F51B5))
        groupExpenses.mapIndexed { idx, item ->
            ChartSlice(item.totalAmount.toFloat(), colors[idx % colors.size], item.title)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = SabBg) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = SabAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "SABSHARE",
                            style = MaterialTheme.typography.titleLarge,
                            color = SabAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        color = SabAccentSoft,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(1.dp, SabAccent, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            "Partage Entre Amis",
                            color = SabAccentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Hero Group Summary Card with Animated Donut Chart
                Card(
                    colors = CardDefaults.cardColors(containerColor = SabSurfaceElevated),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SabBorder, RoundedCornerShape(14.dp))
                        .animateContentSize()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TOTAL DÉPENSES DE GROUPE", style = MaterialTheme.typography.labelSmall, color = SabTextMuted)
                            Text(
                                "${String.format(Locale.FRANCE, "%.2f", totalGroupSpent)} €",
                                style = MaterialTheme.typography.titleLarge,
                                color = SabAccentText,
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                "🍕 ${groupExpenses.size} événements partagés",
                                style = MaterialTheme.typography.bodySmall,
                                color = SabTextPrimary,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "💰 ${loans.count { !it.isReturned }} prêts & emprunts en cours",
                                style = MaterialTheme.typography.bodySmall,
                                color = SabTextMuted,
                                fontSize = 11.sp
                            )
                        }

                        // Custom Animated Donut Chart
                        SabDonutChart(
                            slices = chartSlices,
                            centerTitle = "GROUPE",
                            centerValue = totalGroupSpent
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // PrimaryTabRow
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = SabSurface,
                    contentColor = SabAccent
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Frais Partagés (${groupExpenses.size})", color = if (selectedTab == 0) SabAccent else SabTextMuted, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Prêts & Dépannages (${loans.size})", color = if (selectedTab == 1) SabAccent else SabTextMuted, fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                if (selectedTab == 0) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groupExpenses) { exp ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SabSurface),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, SabBorder, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = SabSurfaceElevated,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(exp.iconEmoji, fontSize = 20.sp)
                                            }
                                        }

                                        Spacer(Modifier.width(10.dp))

                                        Column {
                                            Text(exp.title, color = SabTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Payé par ${exp.paidBy} (${exp.participantsCount} pers.)", color = SabTextMuted, fontSize = 11.sp)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${exp.totalAmount} €", color = SabAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("Part : ${String.format(Locale.FRANCE, "%.2f", exp.myShare)}€", color = SabTextMuted, fontSize = 10.sp)
                                        }

                                        IconButton(
                                            onClick = {
                                                val newList = groupExpenses.filter { it.id != exp.id }
                                                groupExpenses = newList
                                                manager.saveGroupExpenses(newList)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = SabTextMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(loans) { loan ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SabSurface),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, SabBorder, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = SabSurfaceElevated,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(loan.iconEmoji, fontSize = 20.sp)
                                            }
                                        }

                                        Spacer(Modifier.width(10.dp))

                                        Column {
                                            Text(loan.itemName, color = SabTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(if (loan.isLentByMe) "Prêté à ${loan.friendName}" else "Emprunté à ${loan.friendName}", color = SabTextMuted, fontSize = 11.sp)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = if (loan.isReturned) Color(0x264CAF50) else SabAccentSoft,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .border(1.dp, if (loan.isReturned) Color(0xFF4CAF50) else SabAccent, RoundedCornerShape(6.dp))
                                                .clickable {
                                                    val updatedLoans = loans.map {
                                                        if (it.id == loan.id) it.copy(isReturned = !it.isReturned) else it
                                                    }
                                                    loans = updatedLoans
                                                    manager.saveLoans(updatedLoans)
                                                }
                                        ) {
                                            Text(
                                                if (loan.isReturned) "✓ Rendu / Réglé" else "En cours",
                                                color = if (loan.isReturned) Color(0xFF4CAF50) else SabAccentText,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                val newList = loans.filter { it.id != loan.id }
                                                loans = newList
                                                manager.saveLoans(newList)
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = SabTextMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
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
                var amountInput by remember { mutableStateOf("") }

                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    containerColor = SabSurfaceElevated,
                    title = { Text(if (selectedTab == 0) "Ajouter un frais partagé" else "Nouveau prêt (Objet / Argent)", color = SabTextPrimary) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = titleInput,
                                onValueChange = { titleInput = it },
                                label = { Text(if (selectedTab == 0) "Titre (ex: Resto Le Vieux Port)" else "Objet ou Prêt (ex: Dépannage 50€)", color = SabTextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = SabTextPrimary, unfocusedTextColor = SabTextPrimary)
                            )
                            OutlinedTextField(
                                value = friendInput,
                                onValueChange = { friendInput = it },
                                label = { Text("Nom de l'ami", color = SabTextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = SabTextPrimary, unfocusedTextColor = SabTextPrimary)
                            )
                            if (selectedTab == 0) {
                                OutlinedTextField(
                                    value = amountInput,
                                    onValueChange = { amountInput = it },
                                    label = { Text("Montant total en €", color = SabTextMuted) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = SabTextPrimary, unfocusedTextColor = SabTextPrimary)
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (titleInput.isNotBlank() && friendInput.isNotBlank()) {
                                    if (selectedTab == 0) {
                                        val totalAmt = amountInput.toDoubleOrNull() ?: 0.0
                                        val newList = groupExpenses + GroupExpenseItem(System.currentTimeMillis().toString(), titleInput, totalAmt, paidBy = "Moi", participantsCount = 3, iconEmoji = "🍕", category = "Sorties")
                                        groupExpenses = newList
                                        manager.saveGroupExpenses(newList)
                                    } else {
                                        val moneyVal = titleInput.toDoubleOrNull()
                                        val isMoney = moneyVal != null || titleInput.contains("€")
                                        val icon = if (isMoney) "💰" else "📦"
                                        val newList = loans + LoanItem(System.currentTimeMillis().toString(), titleInput, friendInput, isLentByMe = true, amount = moneyVal ?: 0.0, isMoneyLoan = isMoney, iconEmoji = icon)
                                        loans = newList
                                        manager.saveLoans(newList)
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
