package dev.sabkit.sabbox

import android.content.Context

object BrainRouter {
    fun get(provider: BrainProvider): Brain = when (provider) {
        BrainProvider.GEMINI -> GeminiBrain
        BrainProvider.GROQ -> GroqBrain
    }

    /**
     * Intercepte la question, l'enrichit avec le contexte RAG (SABBRAIN), et interroge le LLM avec la clé API configurée.
     * Résout l'Issue #29 (Injection dynamique de contexte) et la configuration dynamique des clés API.
     * 
     * @return Pair(Réponse du LLM, Liste des sources utilisées)
     */
    suspend fun askWithRagContext(
        context: Context,
        provider: BrainProvider,
        question: String,
        modelName: String,
        baseSystemPrompt: String
    ): Pair<String, List<String>> {
        val retriever = MemoryRetriever(context)
        val settingsManager = SettingsManager(context)

        val apiKey = when (provider) {
            BrainProvider.GEMINI -> settingsManager.geminiApiKey
            BrainProvider.GROQ -> settingsManager.groqApiKey
        }

        // 1. Recherche dans SABBRAIN (RAG)
        val relevantNotes = retriever.search(question, maxResults = 3)
        val sourcesUsed = relevantNotes.map { it.fileName }

        // 2. Construction dynamique du System Prompt
        val augmentedSystemPrompt = if (relevantNotes.isEmpty()) {
            baseSystemPrompt
        } else {
            val contextData = relevantNotes.joinToString("\n\n") { note ->
                "--- ${note.fileName} ---\n${note.content}"
            }
            """
            $baseSystemPrompt
            
            [CONTEXTE DOCUMENTAIRE PRIVÉ (SABBRAIN)]
            Utilise les informations suivantes pour répondre à la question si elles sont pertinentes :
            
            $contextData
            """.trimIndent()
        }

        // 3. Appel au moteur (LLM) avec le prompt enrichi et la clé API
        val brain = get(provider)
        val response = brain.ask(question, modelName, augmentedSystemPrompt, apiKey)

        return Pair(response, sourcesUsed)
    }
}
