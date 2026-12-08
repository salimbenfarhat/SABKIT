package dev.sabkit.sabbox

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

object BrainRouter {
    fun get(provider: BrainProvider): Brain = when (provider) {
        BrainProvider.GEMINI -> GeminiBrain
        BrainProvider.GROQ -> GroqBrain
    }

    /**
     * Intercepte la question, l'enrichit avec le contexte RAG (SABBRAIN), et interroge le LLM.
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

    /**
     * Inférence IA en Streaming temps réel avec RAG contextuel.
     * Émet des paires (Texte accumulé, Liste des sources) au fur et à mesure de l'inférence.
     */
    fun askStreamWithRagContext(
        context: Context,
        provider: BrainProvider,
        question: String,
        modelName: String,
        baseSystemPrompt: String
    ): Flow<Pair<String, List<String>>> = flow {
        val retriever = MemoryRetriever(context)
        val settingsManager = SettingsManager(context)

        val apiKey = when (provider) {
            BrainProvider.GEMINI -> settingsManager.geminiApiKey
            BrainProvider.GROQ -> settingsManager.groqApiKey
        }

        val relevantNotes = retriever.search(question, maxResults = 3)
        val sourcesUsed = relevantNotes.map { it.fileName }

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

        val brain = get(provider)
        brain.askStream(question, modelName, augmentedSystemPrompt, apiKey).collect { accumulatedText ->
            emit(Pair(accumulatedText, sourcesUsed))
        }
    }

    /**
     * Vision / OCR : Inférence multimodale avec image/document via Gemini Vision.
     */
    fun askWithImageStream(
        context: Context,
        question: String,
        bitmap: Bitmap,
        modelName: String = "gemini-2.5-flash",
        baseSystemPrompt: String = ""
    ): Flow<Pair<String, List<String>>> = flow {
        val settingsManager = SettingsManager(context)
        val apiKey = settingsManager.geminiApiKey

        GeminiBrain.askWithImageStream(
            question = question,
            bitmap = bitmap,
            modelName = modelName,
            systemPrompt = baseSystemPrompt,
            apiKey = apiKey
        ).collect { accumulatedText ->
            emit(Pair(accumulatedText, listOf("Pièce jointe / Image OCR")))
        }
    }
}
