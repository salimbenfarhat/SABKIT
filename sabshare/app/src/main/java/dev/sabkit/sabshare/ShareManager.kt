package dev.sabkit.sabshare

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class LoanItem(
    val id: String,
    val itemName: String,
    val friendName: String,
    val isLentByMe: Boolean, // true if I lent to friend, false if friend lent to me
    val isReturned: Boolean = false
) {
    fun toJson() = JSONObject().apply {
        put("id", id)
        put("itemName", itemName)
        put("friendName", friendName)
        put("isLentByMe", isLentByMe)
        put("isReturned", isReturned)
    }

    companion object {
        fun fromJson(json: JSONObject) = LoanItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            itemName = json.optString("itemName", "Objet"),
            friendName = json.optString("friendName", "Ami"),
            isLentByMe = json.optBoolean("isLentByMe", true),
            isReturned = json.optBoolean("isReturned", false)
        )
    }
}

data class SharedNoteItem(
    val id: String,
    val title: String,
    val content: String,
    val sharedWith: String
) {
    fun toJson() = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("content", content)
        put("sharedWith", sharedWith)
    }

    companion object {
        fun fromJson(json: JSONObject) = SharedNoteItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            title = json.optString("title", "Note"),
            content = json.optString("content", ""),
            sharedWith = json.optString("sharedWith", "Tous")
        )
    }
}

class ShareManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sabshare_prefs", Context.MODE_PRIVATE)

    fun getLoans(): List<LoanItem> {
        val str = prefs.getString("loans", null) ?: return defaultLoans()
        val array = JSONArray(str)
        val list = mutableListOf<LoanItem>()
        for (i in 0 until array.length()) {
            list.add(LoanItem.fromJson(array.getJSONObject(i)))
        }
        return list
    }

    fun saveLoans(list: List<LoanItem>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString("loans", array.toString()).apply()
    }

    fun getSharedNotes(): List<SharedNoteItem> {
        val str = prefs.getString("shared_notes", null) ?: return defaultSharedNotes()
        val array = JSONArray(str)
        val list = mutableListOf<SharedNoteItem>()
        for (i in 0 until array.length()) {
            list.add(SharedNoteItem.fromJson(array.getJSONObject(i)))
        }
        return list
    }

    fun saveSharedNotes(list: List<SharedNoteItem>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString("shared_notes", array.toString()).apply()
    }

    private fun defaultLoans() = listOf(
        LoanItem("l1", "Livre Harry Potter", "Lucas", isLentByMe = true, isReturned = false),
        LoanItem("l2", "Perceuse Bosch", "Julien", isLentByMe = false, isReturned = false)
    )

    private fun defaultSharedNotes() = listOf(
        SharedNoteItem("n1", "Liste de courses WE", "Pain, Eau, Fruits, Pâtes", "Groupe WE"),
        SharedNoteItem("n2", "Idées cadeaux Noël", "Jeu de société, Livre photo", "Famille")
    )
}
