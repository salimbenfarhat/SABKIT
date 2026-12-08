package dev.sabkit.sabbox

import android.content.Context
import android.content.Intent
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ChatExportHelper {

    fun exportChatThread(context: Context, thread: ChatThread) {
        if (thread.messages.isEmpty()) {
            Toast.makeText(context, "La conversation est vide.", Toast.LENGTH_SHORT).show()
            return
        }

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val dateStr = dateFormat.format(Date(thread.updatedAt))

        val markdownBuilder = StringBuilder().apply {
            append("# ${thread.title}\n")
            append("*Date : $dateStr*\n\n")
            append("---\n\n")

            thread.messages.forEach { msg ->
                append("### ${msg.role}\n")
                append("${msg.text}\n\n")
                if (msg.sources.isNotEmpty()) {
                    append("> **Sources SABBRAIN :** ${msg.sources.joinToString(", ")}\n\n")
                }
            }
        }

        val exportText = markdownBuilder.toString()

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/markdown"
            putExtra(Intent.EXTRA_SUBJECT, "Discussion SABBOX - ${thread.title}")
            putExtra(Intent.EXTRA_TEXT, exportText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(Intent.createChooser(shareIntent, "Exporter la conversation SABBOX"))
        } catch (_: Exception) {
            Toast.makeText(context, "Erreur lors de l'exportation.", Toast.LENGTH_SHORT).show()
        }
    }
}
