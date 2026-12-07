package dev.sabkit.sabnotes.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class SabNotesRepository(context: Context) {
    private val prefs = context.getSharedPreferences("sabnotes_prefs", Context.MODE_PRIVATE)

    fun getAllNotes(): List<RawNote> {
        val jsonString = prefs.getString("notes_json", null)
        if (jsonString.isNullOrEmpty()) {
            val defaults = listOf(
                RawNote(
                    content = "Bienvenue dans SABNOTES ! Cette boîte de réception rapide enregistre vos idées brutes en 1 clic.",
                    status = NoteStatus.INBOX
                ),
                RawNote(
                    content = "Penser à tester la dictée vocale et l'export direct vers SABBOX et SABBRAIN.",
                    status = NoteStatus.INBOX
                )
            )
            saveNotes(defaults)
            return defaults
        }
        return try {
            val list = mutableListOf<RawNote>()
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val statusStr = obj.optString("status", NoteStatus.INBOX.name)
                val statusEnum = try { NoteStatus.valueOf(statusStr) } catch (_: Exception) { NoteStatus.INBOX }
                val tagsArray = obj.optJSONArray("tags")
                val tagsList = mutableListOf<String>()
                if (tagsArray != null) {
                    for (j in 0 until tagsArray.length()) {
                        tagsList.add(tagsArray.getString(j))
                    }
                }
                list.add(
                    RawNote(
                        id = obj.optString("id"),
                        content = obj.optString("content"),
                        createdAt = obj.optLong("createdAt"),
                        status = statusEnum,
                        tags = tagsList
                    )
                )
            }
            list.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveNote(note: RawNote) {
        val currentList = getAllNotes().toMutableList()
        val index = currentList.indexOfFirst { it.id == note.id }
        if (index >= 0) {
            currentList[index] = note
        } else {
            currentList.add(0, note)
        }
        saveNotes(currentList)
    }

    fun deleteNote(noteId: String) {
        val currentList = getAllNotes().filter { it.id != noteId }
        saveNotes(currentList)
    }

    fun updateStatus(noteId: String, newStatus: NoteStatus) {
        val currentList = getAllNotes().toMutableList()
        val index = currentList.indexOfFirst { it.id == noteId }
        if (index >= 0) {
            currentList[index] = currentList[index].copy(status = newStatus)
            saveNotes(currentList)
        }
    }

    private fun saveNotes(notes: List<RawNote>) {
        val array = JSONArray()
        for (note in notes) {
            val obj = JSONObject().apply {
                put("id", note.id)
                put("content", note.content)
                put("createdAt", note.createdAt)
                put("status", note.status.name)
                val tagsArray = JSONArray()
                note.tags.forEach { tagsArray.put(it) }
                put("tags", tagsArray)
            }
            array.put(obj)
        }
        prefs.edit().putString("notes_json", array.toString()).apply()
    }
}
