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
    private val SABBUDGET_PROVIDER_URI = Uri.parse("content://dev.sabkit.sabbudget.provider/notes")
    private val SABSHARE_PROVIDER_URI = Uri.parse("content://dev.sabkit.sabshare.provider/notes")

    fun querySatelliteResources(context: Context): List<McpNoteResource> {
        val resources = mutableListOf<McpNoteResource>()

        val providers = listOf(
            Triple(SABNOTES_PROVIDER_URI, "SABNOTES", "title"),
            Triple(SABBRAIN_PROVIDER_URI, "SABBRAIN", "filename"),
            Triple(SABBUDGET_PROVIDER_URI, "SABBUDGET", "filename"),
            Triple(SABSHARE_PROVIDER_URI, "SABSHARE", "filename")
        )

        providers.forEach { (uri, appName, preferredTitleCol) ->
            try {
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use { c ->
                    val titleIdx = if (c.getColumnIndex(preferredTitleCol) >= 0) c.getColumnIndex(preferredTitleCol)
                                   else if (c.getColumnIndex("title") >= 0) c.getColumnIndex("title")
                                   else c.getColumnIndex("filename")
                    val contentIdx = c.getColumnIndex("content")

                    while (c.moveToNext()) {
                        val title = if (titleIdx >= 0) c.getString(titleIdx) else "Ressource $appName"
                        val content = if (contentIdx >= 0) c.getString(contentIdx) else ""
                        if (content.isNotBlank()) {
                            resources.add(McpNoteResource(title = title, content = content, sourceApp = appName))
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        return resources
    }
}
