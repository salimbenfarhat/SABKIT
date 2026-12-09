package dev.sabkit.sabbrain

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

class SabBrainProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "dev.sabkit.sabbrain.provider"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/notes")

        // Colonnes du curseur pour renvoyer les données des notes
        const val COLUMN_ID = "_id"
        const val COLUMN_FILENAME = "filename"
        const val COLUMN_RELATIVE_PATH = "relative_path"
        const val COLUMN_TYPE = "type"
        const val COLUMN_CONTENT = "content"
        const val COLUMN_LAST_MODIFIED = "last_modified"
    }

    private lateinit var brainReader: SabBrainReader

    override fun onCreate(): Boolean {
        context?.let {
            brainReader = SabBrainReader(it)
            return true
        }
        return false
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        // Seule l'URI /notes est supportée pour le moment
        if (uri.path != "/notes") return null

        val documents = brainReader.loadAllDocuments()

        // Création d'un Cursor en mémoire (MatrixCursor)
        val columnNames = arrayOf(
            COLUMN_ID,
            COLUMN_FILENAME,
            COLUMN_RELATIVE_PATH,
            COLUMN_TYPE,
            COLUMN_CONTENT,
            COLUMN_LAST_MODIFIED
        )
        val cursor = MatrixCursor(columnNames)

        documents.forEachIndexed { index, doc ->
            cursor.addRow(
                arrayOf<Any?>(
                    index.toLong(),
                    doc.fileName,
                    doc.relativePath,
                    doc.type.name,
                    doc.content,
                    doc.lastModified
                )
            )
        }

        return cursor
    }

    override fun getType(uri: Uri): String? {
        return if (uri.path == "/notes") {
            "vnd.android.cursor.dir/vnd.$AUTHORITY.notes"
        } else {
            null
        }
    }

    // Le ContentProvider de SABBRAIN est en LECTURE SEULE.
    // SABBOX ne doit pas modifier la base documentaire de SABBRAIN directement via ce guichet.
    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        throw UnsupportedOperationException("Insert not supported. SABBRAIN memory is read-only for clients.")
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        throw UnsupportedOperationException("Delete not supported. SABBRAIN memory is read-only for clients.")
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException("Update not supported. SABBRAIN memory is read-only for clients.")
    }
}
