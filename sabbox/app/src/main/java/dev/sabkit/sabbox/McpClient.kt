package dev.sabkit.sabbox

import android.content.Context
import android.net.Uri

data class McpNoteResource(
    val title: String,
    val content: String,
    val sourceApp: String
)

object McpClient {

    private val SABNOTES_PROVIDER_URI = Uri.parse("content://dev.sabkit.sabnotes.provider/notes")
    private val SABBRAIN_PROVIDER_URI = Uri.parse("content://dev.sabkit.sabbrain.provider/notes")

    fun querySatelliteResources(context: Context): List<McpNoteResource> {
        val resources = mutableListOf<McpNoteResource>()

        // 1. Query SABNOTES MCP Provider
        try {
            val cursor = context.contentResolver.query(
                SABNOTES_PROVIDER_URI,
                null, null, null, null
            )
            cursor?.use { c ->
                val titleIdx = if (c.getColumnIndex("title") >= 0) c.getColumnIndex("title") else c.getColumnIndex("filename")
                val contentIdx = c.getColumnIndex("content")
                while (c.moveToNext()) {
                    val title = if (titleIdx >= 0) c.getString(titleIdx) else "Note SABNOTES"
                    val content = if (contentIdx >= 0) c.getString(contentIdx) else ""
                    if (content.isNotBlank()) {
                        resources.add(McpNoteResource(title = title, content = content, sourceApp = "SABNOTES"))
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Query SABBRAIN MCP Provider
        try {
            val cursor = context.contentResolver.query(
                SABBRAIN_PROVIDER_URI,
                null, null, null, null
            )
            cursor?.use { c ->
                val titleIdx = if (c.getColumnIndex("filename") >= 0) c.getColumnIndex("filename") else c.getColumnIndex("title")
                val contentIdx = c.getColumnIndex("content")
                while (c.moveToNext()) {
                    val title = if (titleIdx >= 0) c.getString(titleIdx) else "Note SABBRAIN"
                    val content = if (contentIdx >= 0) c.getString(contentIdx) else ""
                    if (content.isNotBlank()) {
                        resources.add(McpNoteResource(title = title, content = content, sourceApp = "SABBRAIN"))
                    }
                }
            }
        } catch (_: Exception) {}

        return resources
    }
}
