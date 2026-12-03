package dev.sabkit.sabbox

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
 * Implémentation de KnowledgeSource qui va toquer au ContentProvider de SABBRAIN.
 * C'est le moteur de recherche RAG Local de SABBOX.
 */
class MemoryRetriever(private val context: Context) : KnowledgeSource {

    private val providerUri: Uri = Uri.parse("content://dev.sabkit.sabbrain.provider/notes")

    /**
     * 1. Lit toutes les notes depuis SABBRAIN.
     * 2. Scanne le contenu avec un algorithme textuel simple pour trouver les plus pertinentes.
     */
    override suspend fun search(query: String, maxResults: Int): List<BrainNote> = withContext(Dispatchers.IO) {
        val allNotes = fetchAllNotes()
        if (query.isBlank()) return@withContext emptyList()

        val searchTerms = query.lowercase().split(Regex("\\s+")).filter { it.length > 2 }
        if (searchTerms.isEmpty()) return@withContext emptyList()

        // Algorithme de scoring très basique :
        // On compte combien de mots de la requête sont présents dans la note (titre ou contenu)
        val scoredNotes = allNotes.map { note ->
            val contentLower = note.content.lowercase()
            val titleLower = note.fileName.lowercase()

            var score = 0
            searchTerms.forEach { term ->
                // Poids plus lourd si le terme est dans le titre
                if (titleLower.contains(term)) score += 5

                // On compte les occurrences approximatives dans le texte
                val occurrences = contentLower.split(term).size - 1
                score += occurrences
            }

            Pair(note, score)
        }

        // On filtre celles qui ont un score > 0, on trie par score décroissant, et on garde le top N
        scoredNotes
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(maxResults)
            .map { it.first }
    }

    /**
     * Fait appel au ContentProvider (le Guichet) de SABBRAIN pour lister l'intégralité du savoir.
     */
    private fun fetchAllNotes(): List<BrainNote> {
        val notes = mutableListOf<BrainNote>()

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
        } catch (e: Exception) {
            e.printStackTrace()
            // SABBRAIN n'est peut-être pas installé ou SABBOX n'a pas la permission de signature.
        }

        return notes
    }
}
