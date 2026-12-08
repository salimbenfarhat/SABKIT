package dev.sabkit.sabbox

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

object LlamaBridge {

    fun runInference(context: Context, modelFile: File, prompt: String): Flow<String> = flow {
        if (modelFile.exists() && modelFile.length() > 50 * 1024 * 1024) {
            try {
                val options = LlmInference.LlmInferenceOptions.builder()
                    .setModelPath(modelFile.absolutePath)
                    .setMaxTokens(1024)
                    .build()

                val llmInference = LlmInference.createFromOptions(context, options)
                val fullResponse = llmInference.generateResponse(prompt)

                if (!fullResponse.isNullOrEmpty()) {
                    val words = fullResponse.split(" ")
                    var acc = ""
                    for (w in words) {
                        acc += if (acc.isEmpty()) w else " $w"
                        emit(acc)
                        delay(25L)
                    }
                    return@flow
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // On-Device Fallback Knowledge Engine
        val localResponse = LocalKnowledgeEngine.query(prompt, modelFile.name)
        val words = localResponse.split(" ")
        var acc = ""
        for (w in words) {
            acc += if (acc.isEmpty()) w else " $w"
            emit(acc)
            delay(25L)
        }
    }
}
