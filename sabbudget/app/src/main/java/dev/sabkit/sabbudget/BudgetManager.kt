package dev.sabkit.sabbudget

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class SubscriptionItem(
    val id: String,
    val name: String,
    val monthlyCost: Double,
    val category: String = "Abonnement"
) {
    fun toJson() = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("monthlyCost", monthlyCost)
        put("category", category)
    }

    companion object {
        fun fromJson(json: JSONObject) = SubscriptionItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            name = json.optString("name", "Abonnement"),
            monthlyCost = json.optDouble("monthlyCost", 0.0),
            category = json.optString("category", "Abonnement")
        )
    }
}

data class DebtItem(
    val id: String,
    val friendName: String,
    val amount: Double,
    val isIoweThem: Boolean, // true if I owe them, false if they owe me
    val note: String = ""
) {
    fun toJson() = JSONObject().apply {
        put("id", id)
        put("friendName", friendName)
        put("amount", amount)
        put("isIoweThem", isIoweThem)
        put("note", note)
    }

    companion object {
        fun fromJson(json: JSONObject) = DebtItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            friendName = json.optString("friendName", "Ami"),
            amount = json.optDouble("amount", 0.0),
            isIoweThem = json.optBoolean("isIoweThem", false),
            note = json.optString("note", "")
        )
    }
}

class BudgetManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sabbudget_prefs", Context.MODE_PRIVATE)

    fun getSubscriptions(): List<SubscriptionItem> {
        val str = prefs.getString("subscriptions", null) ?: return defaultSubscriptions()
        val array = JSONArray(str)
        val list = mutableListOf<SubscriptionItem>()
        for (i in 0 until array.length()) {
            list.add(SubscriptionItem.fromJson(array.getJSONObject(i)))
        }
        return list
    }

    fun saveSubscriptions(list: List<SubscriptionItem>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString("subscriptions", array.toString()).apply()
    }

    fun getDebts(): List<DebtItem> {
        val str = prefs.getString("debts", null) ?: return defaultDebts()
        val array = JSONArray(str)
        val list = mutableListOf<DebtItem>()
        for (i in 0 until array.length()) {
            list.add(DebtItem.fromJson(array.getJSONObject(i)))
        }
        return list
    }

    fun saveDebts(list: List<DebtItem>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString("debts", array.toString()).apply()
    }

    private fun defaultSubscriptions() = listOf(
        SubscriptionItem("sub1", "Netflix Premium", 19.99),
        SubscriptionItem("sub2", "Spotify Famille", 17.99),
        SubscriptionItem("sub3", "ChatGPT Plus", 20.00)
    )

    private fun defaultDebts() = listOf(
        DebtItem("d1", "Thomas", 15.00, isIoweThem = false, note = "Restaurant"),
        DebtItem("d2", "Sami", 25.00, isIoweThem = true, note = "Covoiturage")
    )
}
