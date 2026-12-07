package dev.sabkit.sabbox

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Représente un document issu de la mémoire documentaire de SABBRAIN.
 */
data class BrainNote(
    val id: Long,
    val fileName: String,
    val relativePath: String,
    val type: String,
    val content: String,
    val lastModified: Long
)

/**
 * Interface définissant un guichet d'informations.
 * Respect de l'architecture par adaptateurs (MCP-like).
 */
interface KnowledgeSource {
    /**
     * Recherche les notes pertinentes par rapport à une requête.
     */
    suspend fun search(query: String, maxResults: Int = 3): List<BrainNote>
}

/**
 * Implémentation de KnowledgeSource qui va toquer au ContentProvider de SABBRAIN,
 * avec repli automatique vers le stockage local si nécessaire.
 */
class MemoryRetriever(private val context: Context) : KnowledgeSource {

    private val providerUri: Uri = Uri.parse("content://dev.sabkit.sabbrain.provider/notes")

    override suspend fun search(query: String, maxResults: Int): List<BrainNote> = withContext(Dispatchers.IO) {
        val allNotes = fetchAllNotes()
        if (query.isBlank()) return@withContext emptyList()

        val searchTerms = query.lowercase().split(Regex("\\s+")).filter { it.length > 2 }
        if (searchTerms.isEmpty()) return@withContext emptyList()

        val scoredNotes = allNotes.map { note ->
            val contentLower = note.content.lowercase()
            val titleLower = note.fileName.lowercase()

            var score = 0
            searchTerms.forEach { term ->
                if (titleLower.contains(term)) score += 5
                val occurrences = contentLower.split(term).size - 1
                score += occurrences
            }

            Pair(note, score)
        }

        scoredNotes
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(maxResults)
            .map { it.first }
    }

    private fun fetchAllNotes(): List<BrainNote> {
        val notes = mutableListOf<BrainNote>()

        // 1. Essaie de lire via ContentProvider (IPC inter-applications)
        try {
            val cursor = context.contentResolver.query(
                providerUri,
                null,
                null,
                null,
                null
            )

            cursor?.use {
                val idIdx = it.getColumnIndexOrThrow("_id")
                val fileNameIdx = it.getColumnIndexOrThrow("filename")
                val pathIdx = it.getColumnIndexOrThrow("relative_path")
                val typeIdx = it.getColumnIndexOrThrow("type")
                val contentIdx = it.getColumnIndexOrThrow("content")
                val lastModIdx = it.getColumnIndexOrThrow("last_modified")

                while (it.moveToNext()) {
                    notes.add(
                        BrainNote(
                            id = it.getLong(idIdx),
                            fileName = it.getString(fileNameIdx),
                            relativePath = it.getString(pathIdx),
                            type = it.getString(typeIdx),
                            content = it.getString(contentIdx),
                            lastModified = it.getLong(lastModIdx)
                        )
                    )
                }
            }
        } catch (_: Exception) {}

        // 2. Repli : Accès direct au dossier local SABBRAIN si le provider n'a rien renvoyé
        if (notes.isEmpty()) {
            try {
                val externalDir = context.getExternalFilesDir(null)
                val brainDir = File(externalDir, "SABBRAIN")
                if (brainDir.exists()) {
                    var idCounter = 1L
                    brainDir.walkTopDown().filter { it.isFile && (it.extension == "md" || it.extension == "markdown") }.forEach { file ->
                        val relPath = file.relativeTo(brainDir).path
                        val typeStr = when {
                            relPath.startsWith("racine") -> "RACINE"
                            relPath.startsWith("savoir") -> "SAVOIR"
                            relPath.startsWith("milieu") -> "MILIEU"
                            else -> "SAVOIR"
                        }
                        notes.add(
                            BrainNote(
                                id = idCounter++,
                                fileName = file.name,
                                relativePath = relPath,
                                type = typeStr,
                                content = file.readText(),
                                lastModified = file.lastModified()
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
        }

        return notes
    }
}
