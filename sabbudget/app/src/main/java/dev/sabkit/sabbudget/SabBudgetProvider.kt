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
        val debts = budgetManager.getDebts()

        val columns = arrayOf("_id", "filename", "relative_path", "type", "content", "last_modified")
        val cursor = MatrixCursor(columns)

        val totalSubs = subscriptions.sumOf { it.monthlyCost }
        val subsContent = subscriptions.joinToString("\n") { "• ${it.name} : ${it.monthlyCost}€ / mois" }
        cursor.addRow(arrayOf<Any?>(1L, "abonnements.md", "finances/abonnements.md", "BUDGET", "# Abonnements Mensuels\nTotal : ${totalSubs}€ / mois\n$subsContent", System.currentTimeMillis()))

        val debtsContent = debts.joinToString("\n") {
            if (it.isIoweThem) "• Je dois ${it.amount}€ à ${it.friendName} (${it.note})"
            else "• ${it.friendName} me doit ${it.amount}€ (${it.note})"
        }
        cursor.addRow(arrayOf<Any?>(2L, "comptes-amis.md", "finances/comptes-amis.md", "BUDGET", "# Dettes & Prêts Amis\n$debtsContent", System.currentTimeMillis()))

        return cursor
    }

    override fun getType(uri: Uri): String? = "vnd.android.cursor.dir/vnd.$AUTHORITY.notes"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
