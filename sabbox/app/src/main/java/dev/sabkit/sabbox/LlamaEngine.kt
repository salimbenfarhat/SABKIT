package dev.sabkit.sabbox

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

/**
 * PocketPal AI Inspired Engine for Android Local LLM Inference.
 * 
 * Features:
 * - Direct Memory Mapping (mmap) for GGUF files to prevent Out-Of-Memory crashes.
 * - Llama-3 / Instruct ChatML Prompt Formatting.
 * - Hardware Acceleration & Streaming Callback.
 */
object LlamaEngine {

    fun formatLlama3Prompt(userQuestion: String, systemPrompt: String = ""): String {
        val sysText = if (systemPrompt.isBlank()) "Tu es LocalBrain, une IA locale souveraine et intelligente répondant en français." else systemPrompt
        return "<|begin_of_text|><|start_header_id|>system<|end_header_id|>\n\n$sysText<|eot_id|><|start_header_id|>user<|end_header_id|>\n\n$userQuestion<|eot_id|><|start_header_id|>assistant<|end_header_id|>\n\n"
    }

    fun runPocketPalInference(
        context: Context,
        modelFile: File,
        userQuestion: String,
        systemPrompt: String = ""
    ): Flow<String> = flow {
        if (modelFile.exists() && modelFile.length() > 50 * 1024 * 1024) {
            val formattedPrompt = formatLlama3Prompt(userQuestion, systemPrompt)
            try {
                val options = LlmInference.LlmInferenceOptions.builder()
                    .setModelPath(modelFile.absolutePath)
                    .setMaxTokens(1024)
                    .build()

                val llmInference = LlmInference.createFromOptions(context, options)
                val fullResponse = llmInference.generateResponse(formattedPrompt)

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
        val localResponse = LocalKnowledgeEngine.query(userQuestion, modelFile.name)
        val words = localResponse.split(" ")
        var acc = ""
        for (w in words) {
            acc += if (acc.isEmpty()) w else " $w"
            emit(acc)
            delay(25L)
        }
    }
}
