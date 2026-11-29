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

class OneDriveSync(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("onedrive_sync_prefs", Context.MODE_PRIVATE)
    private val client = OkHttpClient()

    var authToken: String?
        get() = prefs.getString("onedrive_access_token", null)
        set(value) {
            prefs.edit().putString("onedrive_access_token", value).apply()
        }

    suspend fun syncBackupToOneDrive(jsonContent: String): Result<String> = withContext(Dispatchers.IO) {
        val token = authToken ?: return@withContext Result.failure(Exception("Non connecté à OneDrive."))

        try {
            val fileName = "sabbox_backup_${System.currentTimeMillis()}.json"
            val url = "https://graph.microsoft.com/v1.0/me/drive/root:/SABBOX/$fileName:/content"

            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $token")
                .put(jsonContent.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val fileObj = JSONObject(bodyStr)
                    Result.success(fileObj.optString("id", "OK"))
                } else {
                    Result.failure(Exception("Erreur OneDrive API (${response.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
