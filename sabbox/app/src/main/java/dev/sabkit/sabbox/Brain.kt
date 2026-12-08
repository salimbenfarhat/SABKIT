package dev.sabkit.sabbox

import kotlinx.coroutines.flow.Flow

enum class BrainProvider(val displayName: String) {
    GEMINI("Gemini"),
    GROQ("Groq");

    fun getModels(): List<String> = when (this) {
        GEMINI -> listOf("gemini-2.5-flash", "gemini-1.5-flash", "gemini-1.5-pro")
        GROQ -> listOf("llama-3.3-70b-versatile", "llama-3.1-8b-instant")
    }

    fun getDefaultModel(): String = getModels().first()
}

interface Brain {
    val name: String
    suspend fun ask(question: String, modelName: String, systemPrompt: String = "", apiKey: String = ""): String
    fun askStream(question: String, modelName: String, systemPrompt: String = "", apiKey: String = ""): Flow<String>
}
