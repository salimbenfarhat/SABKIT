package dev.sabkit.sabbudget

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

class SabBudgetProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "dev.sabkit.sabbudget.provider"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/notes")
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val ctx = context ?: return null
        val budgetManager = BudgetManager(ctx)
        val subscriptions = budgetManager.getSubscriptions()
        val expenses = budgetManager.getExpenses()

        val columns = arrayOf("_id", "filename", "relative_path", "type", "content", "last_modified")
        val cursor = MatrixCursor(columns)

        val totalSubs = subscriptions.sumOf { it.monthlyCost }
        val subsContent = subscriptions.joinToString("\n") { "${it.iconEmoji} ${it.name} (${it.category}) : ${it.monthlyCost}€ / mois (prélèvement le ${it.renewalDay})" }
        cursor.addRow(arrayOf<Any?>(1L, "abonnements-charges.md", "finances/abonnements-charges.md", "BUDGET", "# Abonnements & Charges Fixes Mensuelles\nTotal charges fixes : ${totalSubs}€ / mois\n\nDétail des charges :\n$subsContent", System.currentTimeMillis()))

        val totalExpenses = expenses.sumOf { it.amount }
        val expContent = expenses.joinToString("\n") { "${it.iconEmoji} ${it.title} [${it.category}] : ${it.amount}€ (${it.dateStr})" }
        cursor.addRow(arrayOf<Any?>(2L, "depenses-quotidien.md", "finances/depenses-quotidien.md", "BUDGET", "# Dépenses du Quotidien\nTotal dépenses récentes : ${totalExpenses}€\n\nDétail des dépenses :\n$expContent", System.currentTimeMillis()))

        return cursor
    }

    override fun getType(uri: Uri): String? = "vnd.android.cursor.dir/vnd.$AUTHORITY.notes"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
