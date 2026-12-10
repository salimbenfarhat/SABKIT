package dev.sabkit.sabshare

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class GroupExpenseItem(
    val id: String,
    val title: String,
    val totalAmount: Double,
    val paidBy: String,
    val participantsCount: Int,
    val iconEmoji: String,
    val category: String
) {
    val myShare: Double
        get() = if (participantsCount > 0) totalAmount / participantsCount else totalAmount

    fun toJson() = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("totalAmount", totalAmount)
        put("paidBy", paidBy)
        put("participantsCount", participantsCount)
        put("iconEmoji", iconEmoji)
        put("category", category)
    }

    companion object {
        fun fromJson(json: JSONObject) = GroupExpenseItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            title = json.optString("title", "Dépense de groupe"),
            totalAmount = json.optDouble("totalAmount", 0.0),
            paidBy = json.optString("paidBy", "Moi"),
            participantsCount = json.optInt("participantsCount", 2),
            iconEmoji = json.optString("iconEmoji", "🍕"),
            category = json.optString("category", "Sorties")
        )
    }
}

data class LoanItem(
    val id: String,
    val itemName: String,
    val friendName: String,
    val isLentByMe: Boolean, // true if I lent to friend, false if friend lent to me
    val isReturned: Boolean = false,
    val amount: Double = 0.0,
    val isMoneyLoan: Boolean = false,
    val iconEmoji: String = "📦"
) {
    fun toJson() = JSONObject().apply {
        put("id", id)
        put("itemName", itemName)
        put("friendName", friendName)
        put("isLentByMe", isLentByMe)
        put("isReturned", isReturned)
        put("amount", amount)
        put("isMoneyLoan", isMoneyLoan)
        put("iconEmoji", iconEmoji)
    }

    companion object {
        fun fromJson(json: JSONObject) = LoanItem(
            id = json.optString("id", System.currentTimeMillis().toString()),
            itemName = json.optString("itemName", "Objet"),
            friendName = json.optString("friendName", "Ami"),
            isLentByMe = json.optBoolean("isLentByMe", true),
            isReturned = json.optBoolean("isReturned", false),
            amount = json.optDouble("amount", 0.0),
            isMoneyLoan = json.optBoolean("isMoneyLoan", false),
            iconEmoji = json.optString("iconEmoji", "📦")
        )
    }
}

class ShareManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sabshare_prefs", Context.MODE_PRIVATE)

    fun getGroupExpenses(): List<GroupExpenseItem> {
        val str = prefs.getString("group_expenses", null) ?: return defaultGroupExpenses()
        val array = JSONArray(str)
        val list = mutableListOf<GroupExpenseItem>()
        for (i in 0 until array.length()) {
            list.add(GroupExpenseItem.fromJson(array.getJSONObject(i)))
        }
        return list
    }

    fun saveGroupExpenses(list: List<GroupExpenseItem>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString("group_expenses", array.toString()).apply()
    }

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

    private fun defaultGroupExpenses() = listOf(
        GroupExpenseItem("g1", "Resto Le Vieux Port", 120.00, "Thomas", 4, "🍕", "Restos"),
        GroupExpenseItem("g2", "Hôtel WE Marseille", 240.00, "Moi", 3, "🏨", "Voyages"),
        GroupExpenseItem("g3", "Courses Soirée Barbecue", 60.00, "Sami", 5, "🍖", "Soirées")
    )

    private fun defaultLoans() = listOf(
        LoanItem("l1", "Prêt de dépannage 50€", "Lucas", isLentByMe = true, isReturned = false, amount = 50.0, isMoneyLoan = true, iconEmoji = "💰"),
        LoanItem("l2", "Avance Billet Concert 35€", "Sami", isLentByMe = false, isReturned = false, amount = 35.0, isMoneyLoan = true, iconEmoji = "💸"),
        LoanItem("l3", "Perceuse Bosch & Forets", "Lucas", isLentByMe = true, isReturned = false, amount = 0.0, isMoneyLoan = false, iconEmoji = "🛠️"),
        LoanItem("l4", "BD Tintin & Astérix", "Julien", isLentByMe = false, isReturned = false, amount = 0.0, isMoneyLoan = false, iconEmoji = "📚")
    )
}
