package dev.sabkit.sabbox

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class DropboxSync(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("dropbox_sync_prefs", Context.MODE_PRIVATE)
    private val client = OkHttpClient()

    var authToken: String?
        get() = prefs.getString("dropbox_access_token", null)
        set(value) {
            prefs.edit().putString("dropbox_access_token", value).apply()
        }

    suspend fun syncBackupToDropbox(jsonContent: String): Result<String> = withContext(Dispatchers.IO) {
        val token = authToken ?: return@withContext Result.failure(Exception("Non connecté à Dropbox."))

        try {
            val fileName = "sabbox_backup_${System.currentTimeMillis()}.json"
            val apiArg = JSONObject().apply {
                put("path", "/$fileName")
                put("mode", "add")
                put("autorename", true)
                put("mute", false)
            }.toString()

            val request = Request.Builder()
                .url("https://content.dropboxapi.com/2/files/upload")
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Dropbox-API-Arg", apiArg)
                .post(jsonContent.toRequestBody("application/octet-stream".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val fileObj = JSONObject(bodyStr)
                    Result.success(fileObj.optString("id", "OK"))
                } else {
                    Result.failure(Exception("Erreur Dropbox API (${response.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
