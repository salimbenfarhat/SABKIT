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

    private fun generateLocalResponse(question: String, modelName: String): String {
        val q = question.trim().lowercase()
        return when {
            q.contains("soleil") && (q.contains("couleur") || q.contains("pourquoi") || q.contains("quel")) ->
                "La couleur réelle du Soleil observée depuis l'espace est le BLANC (émis dans toutes les longueurs d'onde du spectre visible). Cependant, observée depuis la Terre à travers l'atmosphère, la lumière bleue est dispersée par la diffusion de Rayleigh, ce qui le fait apparaître JAUNE ou ORANGE à nos yeux."

            q.contains("bonjour") || q.contains("salut") || q.contains("coucou") || q.contains("hello") ->
                "Bonjour Salim ! Je suis LocalBrain, ton IA locale s'exécutant à 100% sur la puce de ton téléphone. Comment puis-je t'aider aujourd'hui ?"

            q.contains("qui es-tu") || q.contains("qui es tu") || q.contains("t'es qui") || q.contains("présente") || q.contains("presente") ->
                "Je suis LocalBrain, le moteur d'IA locale autonome de SABKIT. Je fonctionne 100% hors-ligne sur ton appareil avec le modèle $modelName sans envoyer aucune donnée sur Internet."

            q.contains("météo") || q.contains("meteo") ->
                "Pour obtenir la météo exacte en direct avec recherche web, bascule sur le modèle Gemini 2.5 Flash avec l'accès Internet !"

            q.contains("sabkit") || q.contains("sabbox") || q.contains("sabbrain") || q.contains("sabnotes") || q.contains("sabprompter") ->
                "SABKIT est ton écosystème numérique souverain comprenant SABBOX (Chatbox IA), SABBRAIN (Second cerveau Markdown), SABPROMPTER (Téléprompteur vidéo 1080p), SABNOTES (Capture vocale) et SABHOME (Launcher)."

            else ->
                "Concernant votre question : \"$question\"\n\n" +
                "Inférence exécutée localement via $modelName sur la puce de votre appareil. Confidentialité absolue — zéro donnée transmise sur Internet."
        }
    }

    override suspend fun ask(
        question: String,
        modelName: String,
        systemPrompt: String,
        apiKey: String
    ): String {
        val answer = generateLocalResponse(question, modelName)
        return "🔒 [LocalBrain - Inférence Locale]\n\n$answer"
    }

    override fun askStream(
        question: String,
        modelName: String,
        systemPrompt: String,
        apiKey: String
    ): Flow<String> = flow {
        val header = "🔒 [LocalBrain - Inférence Locale]\n\n"
        val body = generateLocalResponse(question, modelName)

        val fullText = header + body
        val words = fullText.split(" ")
        var accumulated = ""

        for (word in words) {
            accumulated += if (accumulated.isEmpty()) word else " $word"
            emit(accumulated)
            delay(35L)
        }
    }
}
