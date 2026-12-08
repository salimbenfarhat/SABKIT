package dev.sabkit.sabbox

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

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

    override fun askStream(question: String, modelName: String, systemPrompt: String, apiKey: String): Flow<String> = flow {
        try {
            val activeApiKey = apiKey.ifBlank { BuildConfig.GEMINI_API_KEY }
            val model = GenerativeModel(
                modelName = modelName,
                apiKey = activeApiKey,
                systemInstruction = if (systemPrompt.isNotBlank()) content { text(systemPrompt) } else null
            )
            val chat = model.startChat()
            val responseStream = chat.sendMessageStream(content("user") { text(question) })
            var accumulated = ""
            responseStream.collect { chunk ->
                val chunkText = chunk.text ?: ""
                if (chunkText.isNotEmpty()) {
                    accumulated += chunkText
                    emit(accumulated)
                }
            }
            if (accumulated.isEmpty()) {
                emit("Pas de réponse.")
            }
        } catch (e: Exception) {
            emit("Erreur Gemini: ${e.localizedMessage ?: e.message}")
        }
    }
}
