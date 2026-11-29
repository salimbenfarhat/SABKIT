package dev.sabkit.sabbox

import android.content.Context
import android.content.Intent
import android.net.Uri

object CloudOAuthManager {

    private const val REDIRECT_URI = "dev.sabkit.sabbox://oauth2redirect"

    fun launchOAuthFlow(context: Context, provider: CloudProvider) {
        val authUrl = when (provider) {
            CloudProvider.GOOGLE_DRIVE -> {
                "https://accounts.google.com/o/oauth2/v2/auth?" +
                        "client_id=sabbox-app&" +
                        "redirect_uri=$REDIRECT_URI&" +
                        "response_type=token&" +
                        "scope=https://www.googleapis.com/auth/drive.file"
            }
            CloudProvider.ONEDRIVE -> {
                "https://login.live.com/oauth20_authorize.srf?" +
                        "client_id=sabbox-app&" +
                        "redirect_uri=$REDIRECT_URI&" +
                        "response_type=token&" +
                        "scope=Files.ReadWrite"
            }
            CloudProvider.DROPBOX -> {
                "https://www.dropbox.com/oauth2/authorize?" +
                        "client_id=sabbox-app&" +
                        "redirect_uri=$REDIRECT_URI&" +
                        "response_type=token"
            }
            CloudProvider.PCLOUD -> {
                "https://my.pcloud.com/oauth2/authorize?" +
                        "client_id=sabbox-app&" +
                        "redirect_uri=$REDIRECT_URI&" +
                        "response_type=token"
            }
            CloudProvider.LOCAL_STORAGE -> return
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            BackupManager.shareBackupToCloud(context)
        }
    }

    fun parseAccessTokenFromUri(uri: Uri): String? {
        val fragment = uri.fragment ?: return uri.getQueryParameter("access_token")
        val params = fragment.split("&")
        for (param in params) {
            val parts = param.split("=")
            if (parts.size == 2 && parts[0] == "access_token") {
                return parts[1]
            }
        }
        return null
    }
}
