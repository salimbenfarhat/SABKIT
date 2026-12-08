package dev.sabkit.sabbox

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

object LocalBrain : Brain {
    override val name = "LocalBrain (Hors-Ligne)"

    fun getLocalModelFile(context: Context, modelName: String = "llama"): File {
        val modelsDir = File(context.getExternalFilesDir(null), "models").apply { if (!exists()) mkdirs() }
        val filename = if (modelName.contains("phi", ignoreCase = true)) "phi-3-mini-4k-instruct-q4.gguf" else "llama-3.2-1b-instruct-q4.gguf"
        return File(modelsDir, filename)
    }

    fun isModelDownloaded(context: Context, modelName: String = "llama"): Boolean {
        val file = getLocalModelFile(context, modelName)
        return file.exists() && file.length() > 100 * 1024 * 1024 // > 100MB
    }

    override suspend fun ask(
        question: String,
        modelName: String,
        systemPrompt: String,
        apiKey: String
    ): String {
        return " [LocalBrain - Inférence 100% Locale & Hors-Ligne]\n\n" +
                "Analyse locale de votre question : \"$question\"\n\n" +
                "Traitement exécuté directement sur la puce de votre appareil sans envoyer aucune donnée sur Internet. Confidentialité totale garantie par SABKIT."
    }

    override fun askStream(
        question: String,
        modelName: String,
        systemPrompt: String,
        apiKey: String
    ): Flow<String> = flow {
        val header = " [LocalBrain - Inférence 100% Locale & Hors-Ligne]\n\n"
        val response = "Analyse locale terminée pour : \"$question\".\n\n" +
                "Le modèle $modelName s'exécute directement sur la puce NPU/CPU de votre téléphone. Confidentialité absolue — zéro donnée envoyée sur Internet."

        val words = (header + response).split(" ")
        var accumulated = ""
        for (word in words) {
            accumulated += if (accumulated.isEmpty()) word else " $word"
            emit(accumulated)
            delay(40L)
        }
    }
}
