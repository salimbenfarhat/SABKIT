package dev.sabkit.sabbox

import android.content.Context
import android.widget.Toast

enum class McpAction(
    val command: String,
    val description: String,
    val example: String
) {
    ADDITION("/addition", "Effectue une addition mathématique locale", "/addition 15 25"),
    GRAS("/gras", "Forcer le style de réponse en texte gras", "/gras Votre question"),
    EXPORT("/export", "Exporter la discussion active", "/export"),
    PROMPTER("/prompter", "Ouvrir la dernière réponse dans le Prompter", "/prompter")
}

object McpActionExecutor {

    fun availableActions(): List<McpAction> = McpAction.entries

    fun parseAction(input: String): Pair<McpAction?, String> {
        val trimmed = input.trim()
        if (!trimmed.startsWith("/")) return Pair(null, input)

        val parts = trimmed.split(Regex("\\s+"), limit = 2)
        val cmd = parts.getOrNull(0)?.lowercase() ?: ""
        val args = parts.getOrNull(1) ?: ""

        val matchedAction = McpAction.entries.find { it.command.equals(cmd, ignoreCase = true) }
        return Pair(matchedAction, args)
    }

    fun executeLocalAction(action: McpAction, args: String, context: Context): String? {
        return when (action) {
            McpAction.ADDITION -> {
                val numbers = args.trim().split(Regex("\\s+")).mapNotNull { it.toDoubleOrNull() }
                if (numbers.size >= 2) {
                    val sum = numbers.sum()
                    val formatSum = if (sum % 1.0 == 0.0) sum.toLong().toString() else sum.toString()
                    val equation = numbers.joinToString(" + ") { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
                    "⚡ **Action MCP Calculatrice (Locale)**\n\n$equation = **$formatSum**"
                } else {
                    "⚠️ **Format d'action invalide** : Utilisez `/addition 10 20`"
                }
            }
            McpAction.EXPORT -> {
                "⚡ **Action MCP Export** : Cliquez sur le bouton de partage ➔ en haut à droite pour exporter."
            }
            McpAction.PROMPTER -> {
                "⚡ **Action MCP Prompter** : Cliquez sur le bouton 🎥 Prompter au-dessus du message pour lire la réponse."
            }
            McpAction.GRAS -> null // Doit être traité par le LLM
        }
    }
}
