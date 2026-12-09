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

    suspend fun askWithRagContext(
        context: Context,
        provider: BrainProvider,
        question: String,
        modelName: String,
        baseSystemPrompt: String,
        isRagEnabled: Boolean = false,
        targetedFileNames: List<String> = emptyList()
    ): Pair<String, List<String>> {
        val settingsManager = SettingsManager(context)

        val apiKey = when (provider) {
            BrainProvider.GEMINI -> settingsManager.geminiApiKey
            BrainProvider.GROQ -> settingsManager.groqApiKey
        }

        if (!isRagEnabled) {
            val brain = get(provider)
            val response = brain.ask(question, modelName, baseSystemPrompt, apiKey)
            return Pair(response, emptyList())
        }

        val retriever = MemoryRetriever(context)
        val relevantNotes = retriever.search(question, maxResults = 5, targetedFileNames = targetedFileNames)
        val sourcesUsed = relevantNotes.map { it.fileName }.toMutableList()

        val mcpResources = if (targetedFileNames.isEmpty()) {
            McpClient.querySatelliteResources(context)
        } else {
            McpClient.querySatelliteResources(context).filter { res -> targetedFileNames.contains(res.title) }
        }
        mcpResources.forEach { res -> sourcesUsed.add("MCP (${res.sourceApp}): ${res.title}") }

        val mcpContextStr = if (mcpResources.isEmpty()) "" else {
            "\n\n[RESSOURCES MCP SATELLITES (SABNOTES & SABBRAIN)]\n" +
            mcpResources.joinToString("\n") { "• [${it.sourceApp}] ${it.title} : ${it.content}" }
        }

        val augmentedSystemPrompt = if (relevantNotes.isEmpty() && mcpResources.isEmpty()) {
            baseSystemPrompt
        } else {
            val contextData = relevantNotes.joinToString("\n\n") { note ->
                "--- ${note.fileName} ---\n${note.content}"
            }
            """
            $baseSystemPrompt
            
            [CONTEXTE DOCUMENTAIRE PRIVÉ (SABBRAIN)]
            $contextData
            $mcpContextStr
            """.trimIndent()
        }

        val brain = get(provider)
        val response = brain.ask(question, modelName, augmentedSystemPrompt, apiKey)

        return Pair(response, sourcesUsed.distinct())
    }

    fun askStreamWithRagContext(
        context: Context,
        provider: BrainProvider,
        question: String,
        modelName: String,
        baseSystemPrompt: String,
        isRagEnabled: Boolean = false,
        targetedFileNames: List<String> = emptyList()
    ): Flow<Pair<String, List<String>>> = flow {
        val settingsManager = SettingsManager(context)
        val apiKey = when (provider) {
            BrainProvider.GEMINI -> settingsManager.geminiApiKey
            BrainProvider.GROQ -> settingsManager.groqApiKey
        }

        if (!isRagEnabled) {
            val brain = get(provider)
            brain.askStream(question, modelName, baseSystemPrompt, apiKey).collect { accumulatedText ->
                emit(Pair(accumulatedText, emptyList()))
            }
            return@flow
        }

        val retriever = MemoryRetriever(context)
        val relevantNotes = retriever.search(question, maxResults = 5, targetedFileNames = targetedFileNames)
        val sourcesUsed = relevantNotes.map { it.fileName }.toMutableList()

        val mcpResources = if (targetedFileNames.isEmpty()) {
            McpClient.querySatelliteResources(context)
        } else {
            McpClient.querySatelliteResources(context).filter { res -> targetedFileNames.contains(res.title) }
        }
        mcpResources.forEach { res -> sourcesUsed.add("MCP (${res.sourceApp}): ${res.title}") }

        val mcpContextStr = if (mcpResources.isEmpty()) "" else {
            "\n\n[RESSOURCES MCP SATELLITES (SABNOTES & SABBRAIN)]\n" +
            mcpResources.joinToString("\n") { "• [${it.sourceApp}] ${it.title} : ${it.content}" }
        }

        val augmentedSystemPrompt = if (relevantNotes.isEmpty() && mcpResources.isEmpty()) {
            baseSystemPrompt
        } else {
            val contextData = relevantNotes.joinToString("\n\n") { note ->
                "--- ${note.fileName} ---\n${note.content}"
            }
            """
            $baseSystemPrompt
            
            [CONTEXTE DOCUMENTAIRE PRIVÉ (SABBRAIN)]
            $contextData
            $mcpContextStr
            """.trimIndent()
        }

        val brain = get(provider)
        brain.askStream(question, modelName, augmentedSystemPrompt, apiKey).collect { accumulatedText ->
            emit(Pair(accumulatedText, sourcesUsed.distinct()))
        }
    }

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
