package dev.sabkit.sabbox

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class PCloudSync(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("pcloud_sync_prefs", Context.MODE_PRIVATE)
    private val client = OkHttpClient()

    var authToken: String?
        get() = prefs.getString("pcloud_access_token", null)
        set(value) {
            prefs.edit().putString("pcloud_access_token", value).apply()
        }

    suspend fun syncBackupToPCloud(jsonContent: String): Result<String> = withContext(Dispatchers.IO) {
        val token = authToken ?: return@withContext Result.failure(Exception("Non connecté à pCloud."))

        try {
            val fileName = "sabbox_backup_${System.currentTimeMillis()}.json"
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("auth", token)
                .addFormDataPart("folderid", "0")
                .addFormDataPart("filename", fileName, jsonContent.toRequestBody("application/json".toMediaType()))
                .build()

            val request = Request.Builder()
                .url("https://api.pcloud.com/uploadfile")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string() ?: ""
                if (response.isSuccessful) {
                    val fileObj = JSONObject(bodyStr)
                    val resultId = fileObj.optInt("result", -1)
                    if (resultId == 0) {
                        Result.success("OK")
                    } else {
                        Result.failure(Exception("pCloud API Error ($resultId)"))
                    }
                } else {
                    Result.failure(Exception("Erreur pCloud (${response.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
