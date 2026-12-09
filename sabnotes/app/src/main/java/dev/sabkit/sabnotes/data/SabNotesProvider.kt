package dev.sabkit.sabnotes.data

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

class SabNotesProvider : ContentProvider() {

    override fun onCreate(): Boolean {
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val columns = arrayOf("_id", "content", "created_at", "status")
        val matrixCursor = MatrixCursor(columns)

        val context = context ?: return matrixCursor
        val repository = SabNotesRepository(context)
        val notes = repository.getAllNotes()

        notes.forEachIndexed { index, note ->
            matrixCursor.addRow(
                arrayOf<Any?>(
                    index.toLong() + 1,
                    note.content,
                    note.createdAt,
                    note.status.name
                )
            )
        }

        return matrixCursor
    }

    override fun getType(uri: Uri): String {
        return "vnd.android.cursor.dir/vnd.dev.sabkit.sabnotes.notes"
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val context = context ?: return null
        val content = values?.getAsString("content") ?: return null
        val repository = SabNotesRepository(context)
        val note = RawNote(content = content)
        repository.saveNote(note)
        return Uri.withAppendedPath(uri, note.id)
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        return 0
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        return 0
    }
}
