package dev.sabkit.sabbrain

import android.content.Context
import java.io.File

enum class SabBrainDocType { RACINE, SAVOIR, MILIEU }

data class SabBrainDocument(
    val fileName: String,
    val relativePath: String,
    val type: SabBrainDocType,
    val content: String,
    val lastModified: Long
) {
    val tags: List<String>
        get() = Regex("#([a-zA-Z0-9_\\-]+)")
            .findAll(content)
            .map { it.groupValues[1] }
            .distinct()
            .toList()
}

class SabBrainReader(private val context: Context) {

    fun getBrainDirectory(): File {
        val externalDir = context.getExternalFilesDir(null)
        val brainDir = File(externalDir, "SABBRAIN")
        if (!brainDir.exists()) {
            brainDir.mkdirs()
            createDefaultBrainStructure(brainDir)
        }
        return brainDir
    }

    private fun createDefaultBrainStructure(brainDir: File) {
        val racineFolder = File(brainDir, "racine").apply { mkdirs() }
        val savoirFolder = File(brainDir, "savoir").apply { mkdirs() }
        val milieuFolder = File(brainDir, "milieu").apply { mkdirs() }

        File(racineFolder, "00-identite.md").writeText(
            """
            # Identité & Valeurs SABKIT
            #identite #racine #souverain
            - Nom de l'utilisateur : Salim
            - Vision : Second cerveau personnel, souverain et open-source.
            - Principes : Souveraineté, Local-first, Validation humaine, Modulaire, 100% en Français.
            """.trimIndent()
        )

        File(savoirFolder, "projets-sabkit.md").writeText(
            """
            # Fiche Projets SABKIT
            #projet #sabkit #dev
            - SABBOX : Chatbox & Orchestrateur central
            - SABHOME : Launcher Android sur-mesure
            - SABFORGE : VPS & Cerveau auto-hébergé
            - SABBRAIN : Mémoire documentaire Markdown
            """.trimIndent()
        )

        File(savoirFolder, "maison-wifi.md").writeText(
            """
            # Code Wifi Maison
            #wifi #maison #secret
            - Code wifi maison : SABBOX2026
            """.trimIndent()
        )

        File(milieuFolder, "contexte-actuel.md").writeText(
            """
            # Contexte de développement
            #contexte #android #sabbox
            - Développement actif de SABBOX v0 et SABBRAIN v0.
            - Intégration multi-modules sous Android Studio.
            """.trimIndent()
        )
    }

    fun loadAllDocuments(): List<SabBrainDocument> {
        val brainDir = getBrainDirectory()
        val docs = mutableListOf<SabBrainDocument>()

        brainDir.walkTopDown().filter { it.isFile && (it.extension == "md" || it.extension == "markdown") }.forEach { file ->
            val relPath = file.relativeTo(brainDir).path
            val docType = when {
                relPath.startsWith("racine") -> SabBrainDocType.RACINE
                relPath.startsWith("savoir") -> SabBrainDocType.SAVOIR
                relPath.startsWith("milieu") -> SabBrainDocType.MILIEU
                else -> SabBrainDocType.SAVOIR
            }

            docs.add(
                SabBrainDocument(
                    fileName = file.name,
                    relativePath = relPath,
                    type = docType,
                    content = file.readText(),
                    lastModified = file.lastModified()
                )
            )
        }
        return docs
    }

    fun getAllTags(): List<String> {
        return loadAllDocuments().flatMap { it.tags }.distinct().sorted()
    }

    fun searchDocuments(query: String, selectedTag: String? = null): List<SabBrainDocument> {
        val all = loadAllDocuments()
        var result = all

        if (!selectedTag.isNullOrBlank()) {
            result = result.filter { doc -> doc.tags.contains(selectedTag) }
        }

        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            result = result.filter { doc ->
                doc.fileName.lowercase().contains(q) ||
                doc.relativePath.lowercase().contains(q) ||
                doc.content.lowercase().contains(q)
            }
        }

        return result
    }

    fun renameDocument(relativePath: String, newTitle: String): Boolean {
        return try {
            val brainDir = getBrainDirectory()
            val file = File(brainDir, relativePath)
            if (!file.exists()) return false

            val sanitizedTitle = newTitle.trim().replace(Regex("[^a-zA-Z0-9àâçéèêëîïôûùüÿñæœ_\\- ]"), "").replace(" ", "-").lowercase()
            val newFileName = if (sanitizedTitle.endsWith(".md")) sanitizedTitle else "$sanitizedTitle.md"
            val targetFile = File(file.parentFile, newFileName)

            file.renameTo(targetFile)
        } catch (_: Exception) {
            false
        }
    }

    fun createOrUpdateDocument(
        title: String,
        type: SabBrainDocType,
        content: String,
        existingRelPath: String? = null
    ): Boolean {
        return try {
            val brainDir = getBrainDirectory()
            val folderName = when (type) {
                SabBrainDocType.RACINE -> "racine"
                SabBrainDocType.SAVOIR -> "savoir"
                SabBrainDocType.MILIEU -> "milieu"
            }
            val targetFolder = File(brainDir, folderName).apply { if (!exists()) mkdirs() }

            if (existingRelPath != null) {
                val oldFile = File(brainDir, existingRelPath)
                if (oldFile.exists()) oldFile.delete()
            }

            val sanitizedTitle = title.trim().replace(Regex("[^a-zA-Z0-9àâçéèêëîïôûùüÿñæœ_\\- ]"), "").replace(" ", "-").lowercase()
            val fileName = if (sanitizedTitle.endsWith(".md")) sanitizedTitle else "$sanitizedTitle.md"
            val targetFile = File(targetFolder, fileName)

            targetFile.writeText(content, Charsets.UTF_8)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun deleteDocument(relativePath: String): Boolean {
        return try {
            val brainDir = getBrainDirectory()
            val targetFile = File(brainDir, relativePath)
            if (targetFile.exists()) targetFile.delete() else false
        } catch (_: Exception) {
            false
        }
    }

    fun getRacineContext(): String {
        val docs = loadAllDocuments().filter { it.type == SabBrainDocType.RACINE }
        return docs.joinToString("\n\n") { "--- [RACINE: ${it.fileName}] ---\n${it.content}" }
    }

    fun saveDocument(fileName: String, type: SabBrainDocType, content: String): SabBrainDocument {
        val brainDir = getBrainDirectory()
        val folderName = when (type) {
            SabBrainDocType.RACINE -> "racine"
            SabBrainDocType.SAVOIR -> "savoir"
            SabBrainDocType.MILIEU -> "milieu"
        }
        val folder = File(brainDir, folderName)
        if (!folder.exists()) folder.mkdirs()

        val safeFileName = if (fileName.endsWith(".md") || fileName.endsWith(".markdown")) {
            fileName
        } else {
            "$fileName.md"
        }

        val file = File(folder, safeFileName)
        file.writeText(content)

        return SabBrainDocument(
            fileName = file.name,
            relativePath = file.relativeTo(brainDir).path,
            type = type,
            content = content,
            lastModified = file.lastModified()
        )
    }
}
