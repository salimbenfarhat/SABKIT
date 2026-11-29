package dev.sabkit.sabbox

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object GoogleDriveManager {
    private val client = OkHttpClient()

    suspend fun uploadBackupToDrive(
        accessToken: String,
        jsonBackup: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val metadata = JSONObject().apply {
                put("name", "sabbox_backup_${System.currentTimeMillis()}.sabbox")
                put("mimeType", "application/json")
            }.toString()

            val boundary = "==SABBOX_BOUNDARY_${System.currentTimeMillis()}=="
            val multipartBody = buildString {
                append("--$boundary\r\n")
                append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
                append(metadata)
                append("\r\n--$boundary\r\n")
                append("Content-Type: application/json\r\n\r\n")
                append(jsonBackup)
                append("\r\n--$boundary--\r\n")
            }

            val request = Request.Builder()
                .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
                .addHeader("Authorization", "Bearer $accessToken")
                .post(multipartBody.toRequestBody("multipart/related; boundary=$boundary".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val fileObj = JSONObject(bodyStr)
                    Result.success(fileObj.optString("id", "OK"))
                } else {
                    Result.failure(Exception("Google Drive API Error (${response.code}): $bodyStr"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchGoogleOAuthWeb(context: Context) {
        val scope = "https://www.googleapis.com/auth/drive.file"
        val authUrl = "https://accounts.google.com/o/oauth2/v2/auth?" +
                "client_id=sabbox-app&" +
                "redirect_uri=https://sabkit.dev/oauth2redirect&" +
                "response_type=token&" +
                "scope=$scope"

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            BackupManager.shareBackupToCloud(context)
        }
    }
}
