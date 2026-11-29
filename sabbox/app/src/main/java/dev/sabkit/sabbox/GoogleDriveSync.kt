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

class GoogleDriveSync(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("google_drive_sync_prefs", Context.MODE_PRIVATE)
    private val client = OkHttpClient()

    var authToken: String?
        get() = prefs.getString("google_access_token", null)
        set(value) {
            prefs.edit().putString("google_access_token", value).apply()
        }

    val isConnected: Boolean
        get() = !authToken.isNull_or_blank()

    suspend fun syncBackupToDrive(jsonContent: String): Result<String> = withContext(Dispatchers.IO) {
        val token = authToken ?: return@withContext Result.failure(Exception("Non connecté à Google Drive."))

        try {
            val metadata = JSONObject().apply {
                put("name", "sabbox_backup_${System.currentTimeMillis()}.json")
                put("mimeType", "application/json")
            }.toString()

            val boundary = "==SABBOX_BOUNDARY_${System.currentTimeMillis()}=="
            val multipartBody = buildString {
                append("--$boundary\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(metadata)
                append("\r\n--$boundary\r\n")
                append("Content-Type: application/json\r\n\r\n")
                append(jsonContent)
                append("\r\n--$boundary--\r\n")
            }

            val request = Request.Builder()
                .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
                .addHeader("Authorization", "Bearer $token")
                .post(multipartBody.toRequestBody("multipart/related; boundary=$boundary".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val fileObj = JSONObject(bodyStr)
                    Result.success(fileObj.optString("id", "OK"))
                } else {
                    Result.failure(Exception("Erreur Drive API (${response.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun String?.isNull_or_blank(): Boolean = this == null || this.trim().isEmpty()
}
