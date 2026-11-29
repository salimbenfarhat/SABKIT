package dev.sabkit.sabbox

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

object BackupManager {

    fun generateBackupJson(context: Context): String {
        val profileManager = ProfileManager(context)
        val historyManager = HistoryManager(context)
        val settingsManager = SettingsManager(context)

        val root = JSONObject()
        root.put("version", "1.0")
        root.put("exportDate", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()))

        // Export Profiles
        val profilesArray = JSONArray()
        profileManager.getProfiles().forEach { profilesArray.put(it.toJson()) }
        root.put("profiles", profilesArray)

        // Export Chat Threads
        val threadsArray = JSONArray()
        historyManager.getThreads().forEach { threadsArray.put(it.toJson()) }
        root.put("threads", threadsArray)

        // Export Settings
        val settingsObj = JSONObject().apply {
            put("defaultProvider", settingsManager.defaultProvider.name)
            put("isDarkMode", settingsManager.isDarkModeEnabled)
        }
        root.put("settings", settingsObj)

        return root.toString(2)
    }

    fun restoreBackupJson(context: Context, jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)

            val profileManager = ProfileManager(context)
            val historyManager = HistoryManager(context)
            val settingsManager = SettingsManager(context)

            // Restore Profiles
            if (root.has("profiles")) {
                val profilesArray = root.getJSONArray("profiles")
                val restoredProfiles = mutableListOf<Profile>()
                for (i in 0 until profilesArray.length()) {
                    restoredProfiles.add(Profile.fromJson(profilesArray.getJSONObject(i)))
                }
                if (restoredProfiles.isNotEmpty()) {
                    profileManager.saveProfiles(restoredProfiles)
                }
            }

            // Restore Threads
            if (root.has("threads")) {
                val threadsArray = root.getJSONArray("threads")
                val restoredThreads = mutableListOf<ChatThread>()
                for (i in 0 until threadsArray.length()) {
                    restoredThreads.add(ChatThread.fromJson(threadsArray.getJSONObject(i)))
                }
                if (restoredThreads.isNotEmpty()) {
                    historyManager.saveThreads(restoredThreads)
                }
            }

            // Restore Settings
            if (root.has("settings")) {
                val settingsObj = root.getJSONObject("settings")
                val providerName = settingsObj.optString("defaultProvider", BrainProvider.GEMINI.name)
                try {
                    settingsManager.defaultProvider = BrainProvider.valueOf(providerName)
                } catch (_: Exception) {}
                settingsManager.isDarkModeEnabled = settingsObj.optBoolean("isDarkMode", true)
            }

            true
        } catch (e: Exception) {
            false
        }
    }

    fun writeBackupToUri(context: Context, uri: Uri, jsonContent: String): Boolean {
        return try {
            val outputStream: OutputStream? = context.contentResolver.openOutputStream(uri)
            outputStream?.use {
                it.write(jsonContent.toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readBackupFromUri(context: Context, uri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            inputStream?.use {
                it.bufferedReader(Charsets.UTF_8).readText()
            }
        } catch (_: Exception) {
            null
        }
    }

    fun shareBackupToCloud(context: Context, providerTitle: String = "Cloud") {
        try {
            val jsonContent = generateBackupJson(context)
            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "sabbox_backup_$dateStr.sabbox"

            val cacheDir = File(context.cacheDir, "backups")
            if (!cacheDir.exists()) cacheDir.mkdirs()

            val backupFile = File(cacheDir, fileName)
            backupFile.writeText(jsonContent, Charsets.UTF_8)

            val fileUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                backupFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, "Sauvegarde SABBOX ($dateStr)")
                putExtra(Intent.EXTRA_TEXT, "Fichier de sauvegarde des conversations et profils SABBOX.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Exporter vers $providerTitle")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (_: Exception) {}
    }
}
