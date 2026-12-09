package dev.sabkit.sabbudget

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class SubscriptionItem(
    val id: String,
    val name: String,
    val monthlyCost: Double,
    val category: String = "Streaming",
    val iconEmoji: String = "🎬",
    val renewalDay: Int = 1
) {
    fun toJson() = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("monthlyCost", monthlyCost)
        put("category", category)
        put("iconEmoji", iconEmoji)
        put("renewalDay", renewalDay)
    }

    companion object {
        fun fromJson(json: JSONObject) = SubscriptionItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            name = json.optString("name", "Abonnement"),
            monthlyCost = json.optDouble("monthlyCost", 0.0),
            category = json.optString("category", "Général"),
            iconEmoji = json.optString("iconEmoji", "💳"),
            renewalDay = json.optInt("renewalDay", 1)
        )
    }
}

data class DailyExpenseItem(
    val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val iconEmoji: String,
    val dateStr: String
) {
    fun toJson() = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("amount", amount)
        put("category", category)
        put("iconEmoji", iconEmoji)
        put("dateStr", dateStr)
    }

    companion object {
        fun fromJson(json: JSONObject) = DailyExpenseItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            title = json.optString("title", "Dépense"),
            amount = json.optDouble("amount", 0.0),
            category = json.optString("category", "Quotidien"),
            iconEmoji = json.optString("iconEmoji", "🛒"),
            dateStr = json.optString("dateStr", "Aujourd'hui")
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

    fun getExpenses(): List<DailyExpenseItem> {
        val str = prefs.getString("expenses", null) ?: return defaultExpenses()
        val array = JSONArray(str)
        val list = mutableListOf<DailyExpenseItem>()
        for (i in 0 until array.length()) {
            list.add(DailyExpenseItem.fromJson(array.getJSONObject(i)))
        }
        return list
    }

    fun saveExpenses(list: List<DailyExpenseItem>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString("expenses", array.toString()).apply()
    }

    private fun defaultSubscriptions() = listOf(
        SubscriptionItem("sub1", "Loyer Appartement", 750.00, "Logement", "🏠", 1),
        SubscriptionItem("sub2", "Netflix Premium", 19.99, "Streaming", "🎬", 15),
        SubscriptionItem("sub3", "Spotify Famille", 17.99, "Musique", "🎵", 10),
        SubscriptionItem("sub4", "Électricité & Gaz", 85.00, "Charges", "⚡", 5)
    )

    private fun defaultExpenses() = listOf(
        DailyExpenseItem("e1", "Courses Bio Carrefour", 64.50, "Alimentation", "🛒", "09/12"),
        DailyExpenseItem("e2", "Plein Essence Total", 55.00, "Transports", "⛽", "08/12"),
        DailyExpenseItem("e3", "Pharmacie & Soins", 22.30, "Santé", "💊", "05/12")
    )
}
