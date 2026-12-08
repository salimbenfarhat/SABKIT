package dev.sabkit.sabbox

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ModelCapability(
    val modelName: String,
    val provider: String,
    val description: String,
    val tags: List<String>
)

object ModelGuideData {
    val models = listOf(
        ModelCapability(
            modelName = "gemini-2.5-flash",
            provider = "Google Gemini",
            description = "Le modèle polyvalent recommandé. Ultra-rapide pour toutes les questions du quotidien et les recherches d'informations.",
            tags = listOf("⚡ Vitesse Éclair", "🌐 Recherche Web", "🧠 Raisonnement")
        ),
        ModelCapability(
            modelName = "gemini-1.5-pro",
            provider = "Google Gemini",
            description = "Le modèle le plus puissant pour l'analyse complexe, la rédaction de documents longs et la résolution de problèmes avancés.",
            tags = listOf("📚 Contexte Long", "🧠 Raisonnement Avancé", "🌐 Recherche Web")
        ),
        ModelCapability(
            modelName = "gemini-1.5-flash",
            provider = "Google Gemini",
            description = "Modèle rapide et léger optimisé pour les réponses instantanées et la capture d'idées.",
            tags = listOf("⚡ Réponses Rapides", "📝 Synthèse")
        ),
        ModelCapability(
            modelName = "llama-3.3-70b-versatile",
            provider = "Groq LLaMA",
            description = "Inférence ultra-rapide (500+ tokens/sec). Excellent pour le développement de code Kotlin/Python et la logique complexe.",
            tags = listOf("🚀 Inférence 500 tok/s", "💻 Code & Logique", "🧠 70B Paramètres")
        ),
        ModelCapability(
            modelName = "llama-3.1-8b-instant",
            provider = "Groq LLaMA",
            description = "Modèle compact à réponse quasi-instantanée sur l'infrastructure d'accélération Groq LPU.",
            tags = listOf("⚡ Réponse Instantanée", "💬 Discussion")
        ),
        ModelCapability(
            modelName = "LocalBrain (Pico Models)",
            provider = "Hors-Ligne / Local",
            description = "Inférence IA 100% locale s'exécutant sur la puce de votre téléphone. Confidentialité absolue sans aucune donnée envoyée sur internet.",
            tags = listOf("🔒 100% Confidentiel", "📴 Hors-Ligne", "⚡ Local")
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SabSurfaceElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = SabAccent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Guide des Modèles IA & Capacités",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SabTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Voici un résumé des modèles disponibles dans SABBOX et de ce qu'ils savent faire :",
                    style = MaterialTheme.typography.bodySmall.copy(color = SabTextMuted)
                )

                ModelGuideData.models.forEach { model ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SabSurface),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SabBorder, RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = model.modelName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = SabTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                )

                                Surface(
                                    color = SabAccentSoft,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.border(1.dp, SabAccent, RoundedCornerShape(6.dp))
                                ) {
                                    Text(
                                        text = model.provider,
                                        color = SabAccentText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = model.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = SabTextSecondary,
                                    fontSize = 12.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                model.tags.forEach { tag ->
                                    Surface(
                                        color = SabSurfaceElevated,
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.border(1.dp, SabBorder, RoundedCornerShape(4.dp))
                                    ) {
                                        Text(
                                            text = tag,
                                            color = SabTextMuted,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SabAccent,
                    contentColor = SabOnAccent
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Compris !", fontWeight = FontWeight.Bold)
            }
        }
    )
}
