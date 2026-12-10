package dev.sabkit.sabshare

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import java.util.Locale

class SabShareProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "dev.sabkit.sabshare.provider"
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
        val shareManager = ShareManager(ctx)
        val groupExpenses = shareManager.getGroupExpenses()
        val loans = shareManager.getLoans()

        val columns = arrayOf("_id", "filename", "relative_path", "type", "content", "last_modified")
        val cursor = MatrixCursor(columns)

        val groupContent = groupExpenses.joinToString("\n") {
            "• ${it.iconEmoji} ${it.title} : Total ${it.totalAmount}€ (Payé par ${it.paidBy}, ${it.participantsCount} personnes - Part/pers: ${String.format(Locale.FRANCE, "%.2f", it.myShare)}€)"
        }
        cursor.addRow(arrayOf<Any?>(1L, "frais-partages.md", "partage/frais-partages.md", "SHARE", "# Dépenses de Groupe entre Amis\n$groupContent", System.currentTimeMillis()))

        val loansContent = loans.joinToString("\n") {
            val status = if (it.isReturned) "[Rendu/Remboursé]" else "[En cours]"
            val details = if (it.isMoneyLoan) "${it.amount}€" else it.itemName
            if (it.isLentByMe) "• ${it.iconEmoji} Prêt d'argent/objet à ${it.friendName} : $details $status"
            else "• ${it.iconEmoji} Emprunt d'argent/objet à ${it.friendName} : $details $status"
        }
        cursor.addRow(arrayOf<Any?>(2L, "prets-objets-argent.md", "partage/prets-objets-argent.md", "SHARE", "# Prêts d'Objets & Dépannages d'Argent entre Amis\n$loansContent", System.currentTimeMillis()))

        return cursor
    }

    override fun getType(uri: Uri): String? = "vnd.android.cursor.dir/vnd.$AUTHORITY.notes"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
