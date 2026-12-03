package dev.sabkit.sabbox

import org.json.JSONArray
import org.json.JSONObject

data class ChatMessage(
    val id: String = "msg_${System.currentTimeMillis()}_${(0..999).random()}",
    val role: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val sources: List<String> = emptyList() // Liste des noms de fichiers sources (pour l'Issue #31)
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("role", role)
        put("text", text)
        put("timestamp", timestamp)
        val sourceArray = JSONArray()
        sources.forEach { sourceArray.put(it) }
        put("sources", sourceArray)
    }

    companion object {
        fun fromJson(json: JSONObject): ChatMessage {
            val sourceArray = json.optJSONArray("sources")
            val sourceList = mutableListOf<String>()
            if (sourceArray != null) {
                for (i in 0 until sourceArray.length()) {
                    sourceList.add(sourceArray.getString(i))
                }
            }
            return ChatMessage(
                id = json.optString("id", "msg_${System.currentTimeMillis()}"),
                role = json.optString("role", "Toi"),
                text = json.optString("text", ""),
                timestamp = json.optLong("timestamp", System.currentTimeMillis()),
                sources = sourceList
            )
        }
    }
}

data class ChatThread(
    val id: String = "thread_${System.currentTimeMillis()}",
    val title: String = "Nouvelle conversation",
    val messages: List<ChatMessage> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
        val msgArray = JSONArray()
        messages.forEach { msgArray.put(it.toJson()) }
        put("messages", msgArray)
    }

    companion object {
        fun fromJson(json: JSONObject): ChatThread {
            val msgArray = json.optJSONArray("messages") ?: JSONArray()
            val msgList = mutableListOf<ChatMessage>()
            for (i in 0 until msgArray.length()) {
                msgList.add(ChatMessage.fromJson(msgArray.getJSONObject(i)))
            }
            return ChatThread(
                id = json.optString("id", "thread_${System.currentTimeMillis()}"),
                title = json.optString("title", "Nouvelle conversation"),
                messages = msgList,
                createdAt = json.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = json.optLong("updatedAt", System.currentTimeMillis())
            )
        }
    }
}
