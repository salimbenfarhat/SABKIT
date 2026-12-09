package dev.sabkit.sabbox

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

object LocalBrain : Brain {
    override val name = "LocalBrain (Hors-Ligne)"

    fun getLocalModelFile(context: Context, modelName: String = "llama"): File {
        val isPhi = modelName.contains("phi", ignoreCase = true)
        val targetName = if (isPhi) "phi-3-mini-4k-instruct-q4.gguf" else "llama-3.2-1b-instruct-q4.gguf"

        val modelsFolder = File(context.getExternalFilesDir(null), "models").apply { if (!exists()) mkdirs() }
        val internalFile = File(modelsFolder, targetName)

        val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val publicFile = if (isPhi) {
            File(downloadDir, "Phi-3-mini-4k-instruct-q4.gguf")
        } else {
            File(downloadDir, "Llama-3.2-1B-Instruct-Q4_K_M.gguf")
        }

        if (publicFile.exists() && publicFile.length() > 50 * 1024 * 1024) {
            if (!internalFile.exists() || internalFile.length() != publicFile.length()) {
                try {
                    publicFile.copyTo(internalFile, overwrite = true)
                } catch (_: Exception) {
                    return publicFile
                }
            }
            return internalFile
        }

        val candidates = if (isPhi) {
            listOf(
                internalFile,
                File(downloadDir, "Phi-3-mini-4k-instruct-q4.gguf"),
                File(downloadDir, "phi-3-mini-4k-instruct-q4.gguf"),
                File("/sdcard/Download/Phi-3-mini-4k-instruct-q4.gguf")
            )
        } else {
            listOf(
                internalFile,
                File(downloadDir, "Llama-3.2-1B-Instruct-Q4_K_M.gguf"),
                File(downloadDir, "llama-3.2-1b-instruct-q4.gguf"),
                File("/sdcard/Download/Llama-3.2-1B-Instruct-Q4_K_M.gguf")
            )
        }

        return candidates.find { it.exists() && it.length() > 50 * 1024 * 1024 } ?: candidates.first()
    }

    fun isModelDownloaded(context: Context, modelName: String = "llama"): Boolean {
        val file = getLocalModelFile(context, modelName)
        return file.exists() && file.length() > 50 * 1024 * 1024
    }

    fun askStreamWithContext(
        context: Context,
        question: String,
        modelName: String,
        systemPrompt: String = ""
    ): Flow<String> {
        val modelFile = getLocalModelFile(context, modelName)
        return LlamaBridge.runInference(context, modelFile, question, systemPrompt)
    }

    override suspend fun ask(
        question: String,
        modelName: String,
        systemPrompt: String,
        apiKey: String
    ): String {
        return "Inférence C++ native llama.cpp"
    }

    override fun askStream(
        question: String,
        modelName: String,
        systemPrompt: String,
        apiKey: String
    ): Flow<String> = flow {
        emit("Inférence C++ native llama.cpp")
    }
}
