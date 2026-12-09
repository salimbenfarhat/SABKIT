package dev.sabkit.sabshare

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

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
        val loans = shareManager.getLoans()
        val sharedNotes = shareManager.getSharedNotes()

        val columns = arrayOf("_id", "filename", "relative_path", "type", "content", "last_modified")
        val cursor = MatrixCursor(columns)

        val loansContent = loans.joinToString("\n") {
            val status = if (it.isReturned) "[Rendu]" else "[En cours]"
            if (it.isLentByMe) "• Prêté à ${it.friendName} : ${it.itemName} $status"
            else "• Emprunté à ${it.friendName} : ${it.itemName} $status"
        }
        cursor.addRow(arrayOf<Any?>(1L, "prets-objets.md", "partage/prets-objets.md", "SHARE", "# Prêts & Emprunts d'Objets\n$loansContent", System.currentTimeMillis()))

        sharedNotes.forEachIndexed { idx, note ->
            cursor.addRow(arrayOf<Any?>((idx + 2).toLong(), "${note.title.lowercase().replace(" ", "-")}.md", "partage/${note.title}.md", "SHARE", "# ${note.title}\nPartagé avec : ${note.sharedWith}\n\n${note.content}", System.currentTimeMillis()))
        }

        return cursor
    }

    override fun getType(uri: Uri): String? = "vnd.android.cursor.dir/vnd.$AUTHORITY.notes"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
