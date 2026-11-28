package dev.sabkit.sabbox

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

object GeminiBrain : Brain {
    override val name = "Gemini"

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash-latest",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    override suspend fun ask(question: String): String = try {
        val chat = model.startChat()
        val response = chat.sendMessage(content("user") { text(question) })
        response.text ?: "Pas de réponse."
    } catch (e: Exception) {
        "Erreur Gemini: ${e.localizedMessage ?: e.message}"
    }
}
