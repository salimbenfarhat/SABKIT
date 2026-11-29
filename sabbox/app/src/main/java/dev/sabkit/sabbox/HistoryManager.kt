package dev.sabkit.sabbox

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

class HistoryManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sabbox_history", Context.MODE_PRIVATE)

    fun getThreads(): List<ChatThread> {
        val jsonString = prefs.getString("chat_threads", null) ?: return emptyList()
        return try {
            val array = JSONArray(jsonString)
            val list = mutableListOf<ChatThread>()
            for (i in 0 until array.length()) {
                list.add(ChatThread.fromJson(array.getJSONObject(i)))
            }
            list.sortedByDescending { it.updatedAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveThreads(threads: List<ChatThread>) {
        val array = JSONArray()
        threads.forEach { array.put(it.toJson()) }
        prefs.edit().putString("chat_threads", array.toString()).apply()
    }

    var activeThreadId: String?
        get() = prefs.getString("active_thread_id", null)
        set(value) {
            prefs.edit().putString("active_thread_id", value).apply()
        }

    fun getActiveThread(): ChatThread? {
        val threads = getThreads()
        val id = activeThreadId
        return if (id != null) threads.find { it.id == id } else threads.firstOrNull()
    }

    fun createNewThread(): ChatThread {
        val newThread = ChatThread()
        val current = getThreads().toMutableList()
        current.add(0, newThread)
        saveThreads(current)
        activeThreadId = newThread.id
        return newThread
    }

    fun updateThread(thread: ChatThread) {
        val current = getThreads().toMutableList()
        val index = current.indexOfFirst { it.id == thread.id }
        if (index >= 0) {
            current[index] = thread.copy(updatedAt = System.currentTimeMillis())
        } else {
            current.add(0, thread)
        }
        saveThreads(current)
    }

    fun renameThread(threadId: String, newTitle: String) {
        val current = getThreads().toMutableList()
        val index = current.indexOfFirst { it.id == threadId }
        if (index >= 0) {
            current[index] = current[index].copy(title = newTitle, updatedAt = System.currentTimeMillis())
            saveThreads(current)
        }
    }

    fun deleteThread(threadId: String) {
        val current = getThreads().toMutableList()
        current.removeAll { it.id == threadId }
        saveThreads(current)
        if (activeThreadId == threadId) {
            activeThreadId = current.firstOrNull()?.id
        }
    }

    fun clearAllHistory() {
        prefs.edit().remove("chat_threads").remove("active_thread_id").apply()
    }
}
