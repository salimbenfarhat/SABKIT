package dev.sabkit.sabbox

enum class BrainProvider { GEMINI, GROQ }

interface Brain {
    val name: String
    suspend fun ask(question: String): String
}
