package dev.sabkit.sabbox

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

object GeminiBrain : Brain {
    override val name = "Gemini"

    override suspend fun ask(question: String, modelName: String, systemPrompt: String, apiKey: String): String = try {
        val activeApiKey = apiKey.ifBlank { BuildConfig.GEMINI_API_KEY }
        val model = GenerativeModel(
            modelName = modelName,
            apiKey = activeApiKey,
            systemInstruction = if (systemPrompt.isNotBlank()) content { text(systemPrompt) } else null
        )
        val chat = model.startChat()
        val response = chat.sendMessage(content("user") { text(question) })
        response.text ?: "Pas de réponse."
    } catch (e: Exception) {
        "Erreur Gemini: ${e.localizedMessage ?: e.message}"
    }
}
