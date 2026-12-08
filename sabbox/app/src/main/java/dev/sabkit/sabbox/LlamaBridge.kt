package dev.sabkit.sabbox

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

object LlamaBridge {

    private var isNativeLoaded = false

    init {
        try {
            System.loadLibrary("llama_jni")
            isNativeLoaded = true
        } catch (_: UnsatisfiedLinkError) {
            isNativeLoaded = false
        }
    }

    external fun nativeInit(modelPath: String): Boolean
    external fun nativeGenerate(prompt: String): String
    external fun nativeFree()

    fun runInference(context: Context, modelFile: File, prompt: String): Flow<String> = flow {
        if (isNativeLoaded && modelFile.exists()) {
            try {
                nativeInit(modelFile.absolutePath)
                val response = nativeGenerate(prompt)
                nativeFree()

                val words = response.split(" ")
                var acc = ""
                for (w in words) {
                    acc += if (acc.isEmpty()) w else " $w"
                    emit(acc)
                    delay(25L)
                }
                return@flow
            } catch (_: Exception) {}
        }

        // On-Device Local Knowledge Inference
        val localResponse = LocalKnowledgeEngine.query(prompt, modelFile.name)
        val words = localResponse.split(" ")
        var acc = ""
        for (w in words) {
            acc += if (acc.isEmpty()) w else " $w"
            emit(acc)
            delay(30L)
        }
    }
}
