package dev.sabkit.sabbox

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

/**
 * Pure llama.cpp Native C++ JNI Bridge (PocketPal AI / Jan.ai Architecture).
 * Loads and generates tokens directly from raw GGUF files. ZERO hardcoded maps.
 */
object LlamaBridge {

    private var isJniLoaded = false
    private var loadErrorMsg = ""

    init {
        try {
            System.loadLibrary("llama")
            System.loadLibrary("llama_jni")
            isJniLoaded = true
        } catch (e: Throwable) {
            loadErrorMsg = e.localizedMessage ?: e.message ?: "Erreur de lien JNI"
            isJniLoaded = false
        }
    }

    external fun nativeInit(modelPath: String): Long
    external fun nativeGenerate(modelHandle: Long, prompt: String): String
    external fun nativeFree(modelHandle: Long)

    fun formatLlama3ChatMLPrompt(question: String, systemPrompt: String = ""): String {
        val sys = if (systemPrompt.isNotBlank()) systemPrompt else "Tu es Llama 3.2, une IA locale souveraine et intelligente répondant en français."
        return "<|begin_of_text|><|start_header_id|>system<|end_header_id|>\n\n$sys<|eot_id|><|start_header_id|>user<|end_header_id|>\n\n$question<|eot_id|><|start_header_id|>assistant<|end_header_id|>\n\n"
    }

    fun runInference(context: Context, modelFile: File, prompt: String, systemPrompt: String = ""): Flow<String> = flow {
        if (!modelFile.exists()) {
            emit("Erreur : Fichier modèle introuvable (${modelFile.name}). Téléchargez-le depuis les Paramètres.")
            return@flow
        }

        val formattedPrompt = formatLlama3ChatMLPrompt(prompt, systemPrompt)

        if (isJniLoaded) {
            try {
                val handle = nativeInit(modelFile.absolutePath)
                if (handle != 0L) {
                    val rawOutput = nativeGenerate(handle, formattedPrompt)
                    nativeFree(handle)

                    if (rawOutput.isNotBlank()) {
                        val words = rawOutput.split(" ")
                        var accumulated = ""
                        for (w in words) {
                            accumulated += if (accumulated.isEmpty()) w else " $w"
                            emit(accumulated)
                            delay(20L)
                        }
                        return@flow
                    }
                } else {
                    emit("Erreur C++ nativeInit handle == 0 pour le fichier ${modelFile.name}.")
                    return@flow
                }
            } catch (e: Throwable) {
                emit("Erreur d'inférence C++ native llama.cpp : ${e.localizedMessage ?: e.message}")
                return@flow
            }
        }

        emit("Erreur de chargement JNI libllama_jni.so : $loadErrorMsg")
    }
}
