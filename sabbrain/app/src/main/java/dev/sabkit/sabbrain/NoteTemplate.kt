package dev.sabkit.sabbrain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class NoteTemplate(
    val title: String,
    val icon: String,
    val defaultFileName: String,
    val defaultType: SabBrainDocType,
    val content: String
)

object NoteTemplates {
    val list = listOf(
        NoteTemplate(
            title = "Fiche Projet",
            icon = "📁",
            defaultFileName = "nouveau-projet",
            defaultType = SabBrainDocType.SAVOIR,
            content = """
                # Fiche Projet : [Nom du Projet]
                
                - **Statut** : 🛠️ En Développement
                - **Date de création** : ${SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())}
                - **Lié à** : [[projets-sabkit]]
                
                ---
                
                ## 🎯 Objectifs
                - [ ] Objectif principal 1
                - [ ] Objectif principal 2
                
                ## 🚀 Fonctionnalités Clés
                - Feature A
                - Feature B
                
                ## 📝 Notes & Architecture
                Explication technique ou choix d'architecture...
            """.trimIndent()
        ),
        NoteTemplate(
            title = "Compte-Rendu",
            icon = "📝",
            defaultFileName = "reunion-date",
            defaultType = SabBrainDocType.MILIEU,
            content = """
                # Compte-Rendu : [Sujet de la Réunion]
                
                - **Date** : ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date())}
                - **Participants** : Salim
                
                ---
                
                ## 📌 Points Abordés
                1. Point 1
                2. Point 2
                
                ## ✅ Décisions Prises
                - Décision A
                - Décision B
                
                ## 📋 Actions à Venir
                - [ ] Action 1 (Responsable)
                - [ ] Action 2 (Responsable)
            """.trimIndent()
        ),
        NoteTemplate(
            title = "Fiche Savoir",
            icon = "💡",
            defaultFileName = "fiche-connaissance",
            defaultType = SabBrainDocType.SAVOIR,
            content = """
                # Connaissance : [Sujet]
                
                - **Catégorie** : Développement / Android / IA
                - **Mots-clés** : Kotlin, Architecture, SABKIT
                
                ---
                
                ## 📖 Résumé
                Brève description de la notion ou technologie...
                
                ## 💻 Exemple de Code
                ```kotlin
                fun main() {
                    println("Exemple d'implémentation")
                }
                ```
                
                ## 🔗 Liens Utiles
                - [[00-identite]]
            """.trimIndent()
        ),
        NoteTemplate(
            title = "Journal Quotidien",
            icon = "📅",
            defaultFileName = "journal-${SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())}",
            defaultType = SabBrainDocType.MILIEU,
            content = """
                # Journal du ${SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date())}
                
                ## 🎯 Priorités du jour
                - [ ] Tâche 1
                - [ ] Tâche 2
                
                ## 📝 Notes & Avancées
                - Notes sur le travail de la journée...
                
                ## 💡 Idées & Réflexions
                - Idée 1
            """.trimIndent()
        )
    )
}
