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
    suspend fun search(query: String, maxResults: Int = 5, targetedFileNames: List<String> = emptyList()): List<BrainNote>
}

/**
 * Implémentation de KnowledgeSource qui va toquer au ContentProvider de SABBRAIN,
 * avec repli automatique vers le stockage local si nécessaire.
 */
class MemoryRetriever(private val context: Context) : KnowledgeSource {

    private val providerUri: Uri = Uri.parse("content://dev.sabkit.sabbrain.provider/notes")

    private val stopWords = setOf(
        "c'est", "est", "quoi", "les", "des", "dans", "pour", "avec", "sur", "par",
        "une", "un", "du", "de", "le", "la", "mon", "ma", "mes", "tes", "ses", "nos", "vos", "leurs"
    )

    override suspend fun search(query: String, maxResults: Int, targetedFileNames: List<String>): List<BrainNote> = withContext(Dispatchers.IO) {
        val allNotes = fetchAllNotes()
        if (allNotes.isEmpty()) return@withContext emptyList()

        // Filtrage strict si l'utilisateur a joint/ciblé des notes précises
        val candidateNotes = if (targetedFileNames.isNotEmpty()) {
            allNotes.filter { note -> targetedFileNames.contains(note.fileName) || targetedFileNames.contains(note.relativePath) }
        } else {
            allNotes
        }

        if (candidateNotes.isEmpty()) return@withContext emptyList()
        if (query.isBlank()) return@withContext candidateNotes.take(maxResults)

        val rawTerms = query.lowercase().split(Regex("\\s+")).map { it.trim('?', '!', '.', ',', '\'') }
        val searchTerms = rawTerms.filter { it.length > 1 && !stopWords.contains(it) }
        val finalTerms = if (searchTerms.isEmpty()) rawTerms.filter { it.length > 2 } else searchTerms

        val scoredNotes = candidateNotes.map { note ->
            val contentLower = note.content.lowercase()
            val titleLower = note.fileName.lowercase()

            var score = 0
            finalTerms.forEach { term ->
                if (titleLower.contains(term)) score += 10
                val occurrences = contentLower.split(term).size - 1
                score += (occurrences * 3)
            }

            Pair(note, if (targetedFileNames.isNotEmpty()) score + 100 else score)
        }

        scoredNotes
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(maxResults)
            .map { it.first }
    }

    fun fetchAllNotes(): List<BrainNote> {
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
