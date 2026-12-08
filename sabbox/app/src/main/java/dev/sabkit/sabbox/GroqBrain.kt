package dev.sabkit.sabbox

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object GroqBrain : Brain {
    override val name = "Groq"

    private val client = OkHttpClient()
    private val mediaType = "application/json".toMediaType()

    override suspend fun ask(question: String, modelName: String, systemPrompt: String, apiKey: String): String = withContext(Dispatchers.IO) {
        try {
            val activeApiKey = apiKey.ifBlank { BuildConfig.GROQ_API_KEY }
            val messagesArray = JSONArray()
            if (systemPrompt.isNotBlank()) {
                messagesArray.put(JSONObject().put("role", "system").put("content", systemPrompt))
            }
            messagesArray.put(JSONObject().put("role", "user").put("content", question))

            val body = JSONObject().apply {
                put("model", modelName)
                put("messages", messagesArray)
            }.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url("https://api.groq.com/openai/v1/chat/completions")
                .addHeader("Authorization", "Bearer $activeApiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val json = response.body?.string() ?: return@use "Pas de réponse."
                val jsonObj = JSONObject(json)
                if (jsonObj.has("error")) {
                    return@use "Erreur Groq: ${jsonObj.getJSONObject("error").optString("message")}"
                }
                jsonObj.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
            }
        } catch (e: Exception) {
            "Erreur Groq: ${e.localizedMessage ?: e.message}"
        }
    }

    override fun askStream(question: String, modelName: String, systemPrompt: String, apiKey: String): Flow<String> = flow {
        val activeApiKey = apiKey.ifBlank { BuildConfig.GROQ_API_KEY }
        val messagesArray = JSONArray()
        if (systemPrompt.isNotBlank()) {
            messagesArray.put(JSONObject().put("role", "system").put("content", systemPrompt))
        }
        messagesArray.put(JSONObject().put("role", "user").put("content", question))

        val body = JSONObject().apply {
            put("model", modelName)
            put("messages", messagesArray)
            put("stream", true)
        }.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url("https://api.groq.com/openai/v1/chat/completions")
            .addHeader("Authorization", "Bearer $activeApiKey")
            .post(body)
            .build()

        var accumulated = ""
        try {
            val response = withContext(Dispatchers.IO) { client.newCall(request).execute() }
            response.body?.byteStream()?.bufferedReader()?.use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    if (line.startsWith("data: ")) {
                        val dataStr = line.removePrefix("data: ").trim()
                        if (dataStr == "[DONE]") break
                        try {
                            val jsonObj = JSONObject(dataStr)
                            val choices = jsonObj.optJSONArray("choices")
                            if (choices != null && choices.length() > 0) {
                                val delta = choices.getJSONObject(0).optJSONObject("delta")
                                val contentChunk = delta?.optString("content", "") ?: ""
                                if (contentChunk.isNotEmpty()) {
                                    accumulated += contentChunk
                                    emit(accumulated)
                                }
                            }
                        } catch (_: Exception) {}
                    }
                    line = reader.readLine()
                }
            }
            if (accumulated.isEmpty()) {
                emit("Pas de réponse.")
            }
        } catch (e: Exception) {
            emit("Erreur Groq: ${e.localizedMessage ?: e.message}")
        }
    }
}
