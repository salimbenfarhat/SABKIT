package dev.sabkit.sabbudget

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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
        val manager = BudgetManager(this)

        setContent {
            SabkitTheme {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = { showSplash = false }
                    )
                } else {
                    SabBudgetApp(manager)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SabBudgetApp(manager: BudgetManager) {
    var selectedTab by remember { mutableStateOf(0) }
    var subscriptions by remember { mutableStateOf(manager.getSubscriptions()) }
    var expenses by remember { mutableStateOf(manager.getExpenses()) }

    var showAddDialog by remember { mutableStateOf(false) }

    val totalFixed = subscriptions.sumOf { it.monthlyCost }
    val totalDaily = expenses.sumOf { it.amount }
    val totalBudget = totalFixed + totalDaily

    val chartSlices = remember(totalFixed, totalDaily) {
        listOf(
            ChartSlice(totalFixed.toFloat(), SabBrandGold, "Charges Fixes"),
            ChartSlice(totalDaily.toFloat(), Color(0xFF3F51B5), "Dépenses Quotidiennes")
        )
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
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SabAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "SABBUDGET",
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
                            "Budget Personnel",
                            color = SabAccentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Hero Budget Summary Card with Custom Animated Donut Chart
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
                            Text("SOLDE DÉPENSÉ DU MOIS", style = MaterialTheme.typography.labelSmall, color = SabTextMuted)
                            Text(
                                "${String.format(Locale.FRANCE, "%.2f", totalBudget)} €",
                                style = MaterialTheme.typography.titleLarge,
                                color = SabAccentText,
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = SabBrandGold, shape = RoundedCornerShape(4.dp), modifier = Modifier.size(10.dp)) {}
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Charges : ${String.format(Locale.FRANCE, "%.0f", totalFixed)}€",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SabTextPrimary,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = Color(0xFF3F51B5), shape = RoundedCornerShape(4.dp), modifier = Modifier.size(10.dp)) {}
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Quotidien : ${String.format(Locale.FRANCE, "%.0f", totalDaily)}€",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SabTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Custom Animated Donut Chart
                        SabDonutChart(
                            slices = chartSlices,
                            centerTitle = "TOTAL",
                            centerValue = totalBudget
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
                        text = { Text("Charges Fixes (${subscriptions.size})", color = if (selectedTab == 0) SabAccent else SabTextMuted, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Dépenses Quotidiennes (${expenses.size})", color = if (selectedTab == 1) SabAccent else SabTextMuted, fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                if (selectedTab == 0) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subscriptions) { sub ->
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
                                                Text(sub.iconEmoji, fontSize = 20.sp)
                                            }
                                        }

                                        Spacer(Modifier.width(10.dp))

                                        Column {
                                            Text(sub.name, color = SabTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("${sub.category} • Prélèvement le ${sub.renewalDay}", color = SabTextMuted, fontSize = 11.sp)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${sub.monthlyCost} €", color = SabAccent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        IconButton(
                                            onClick = {
                                                val newList = subscriptions.filter { it.id != sub.id }
                                                subscriptions = newList
                                                manager.saveSubscriptions(newList)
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
                        items(expenses) { exp ->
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
                                            Text("${exp.category} • ${exp.dateStr}", color = SabTextMuted, fontSize = 11.sp)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${exp.amount} €", color = SabTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        IconButton(
                                            onClick = {
                                                val newList = expenses.filter { it.id != exp.id }
                                                expenses = newList
                                                manager.saveExpenses(newList)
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
                var nameInput by remember { mutableStateOf("") }
                var amountInput by remember { mutableStateOf("") }

                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    containerColor = SabSurfaceElevated,
                    title = { Text(if (selectedTab == 0) "Ajouter une charge fixe" else "Ajouter une dépense", color = SabTextPrimary) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text(if (selectedTab == 0) "Nom (ex: Loyer / Netflix)" else "Titre (ex: Courses Carrefour)", color = SabTextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = SabTextPrimary, unfocusedTextColor = SabTextPrimary)
                            )
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it },
                                label = { Text("Montant en €", color = SabTextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = SabTextPrimary, unfocusedTextColor = SabTextPrimary)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val amount = amountInput.toDoubleOrNull() ?: 0.0
                                if (nameInput.isNotBlank() && amount > 0) {
                                    if (selectedTab == 0) {
                                        val newList = subscriptions + SubscriptionItem(System.currentTimeMillis().toString(), nameInput, amount, category = "Logement & Charges", iconEmoji = "⚡")
                                        subscriptions = newList
                                        manager.saveSubscriptions(newList)
                                    } else {
                                        val newList = expenses + DailyExpenseItem(System.currentTimeMillis().toString(), nameInput, amount, category = "Quotidien", iconEmoji = "🛒", dateStr = "Aujourd'hui")
                                        expenses = newList
                                        manager.saveExpenses(newList)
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
