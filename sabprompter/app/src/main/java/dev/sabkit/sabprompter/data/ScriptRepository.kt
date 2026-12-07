package dev.sabkit.sabprompter.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

class ScriptRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("sabprompter_scripts", Context.MODE_PRIVATE)

    fun getAllScripts(): List<Script> {
        val jsonString = prefs.getString("scripts_json", null)
        if (jsonString.isNullOrEmpty()) {
            val defaultScript = createDefaultScript()
            saveScripts(listOf(defaultScript))
            return listOf(defaultScript)
        }
        return try {
            val list = mutableListOf<Script>()
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Script(
                        id = obj.optString("id"),
                        title = obj.optString("title"),
                        content = obj.optString("content"),
                        createdAt = obj.optLong("createdAt"),
                        scrollSpeed = obj.optDouble("scrollSpeed", 50.0).toFloat(),
                        fontSize = obj.optDouble("fontSize", 28.0).toFloat(),
                        isMirrored = obj.optBoolean("isMirrored", false)
                    )
                )
            }
            list.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            listOf(createDefaultScript())
        }
    }

    fun saveScript(script: Script) {
        val currentList = getAllScripts().toMutableList()
        val index = currentList.indexOfFirst { it.id == script.id }
        if (index >= 0) {
            currentList[index] = script
        } else {
            currentList.add(0, script)
        }
        saveScripts(currentList)
    }

    fun deleteScript(scriptId: String) {
        val currentList = getAllScripts().filter { it.id != scriptId }
        saveScripts(currentList)
    }

    fun importScriptFromUri(uri: Uri, defaultTitle: String = "Script Importé"): Script? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val reader = BufferedReader(InputStreamReader(inputStream))
            val stringBuilder = StringBuilder()
            var line: String? = reader.readLine()
            while (line != null) {
                stringBuilder.append(line).append("\n")
                line = reader.readLine()
            }
            reader.close()

            val content = stringBuilder.toString().trim()
            if (content.isEmpty()) return null

            val script = Script(
                title = defaultTitle,
                content = content
            )
            saveScript(script)
            script
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveScripts(scripts: List<Script>) {
        val array = JSONArray()
        for (script in scripts) {
            val obj = JSONObject().apply {
                put("id", script.id)
                put("title", script.title)
                put("content", script.content)
                put("createdAt", script.createdAt)
                put("scrollSpeed", script.scrollSpeed.toDouble())
                put("fontSize", script.fontSize.toDouble())
                put("isMirrored", script.isMirrored)
            }
            array.put(obj)
        }
        prefs.edit().putString("scripts_json", array.toString()).apply()
    }

    private fun createDefaultScript(): Script {
        return Script(
            title = "Bienvenue sur SABPROMPTER",
            content = """
                Bonjour et bienvenue dans SABPROMPTER !
                
                Ceci est votre téléprompteur mobile haute performance, conçu pour les créateurs de contenu, présentateurs et vidéastes.
                
                ---
                
                POINTS FORTS :
                
                1. Caméra Avant Optimisée (1080p / 720p).
                2. Synchronisation Audio-Vidéo Parfaite sans aucun décalage.
                3. Téléprompteur entièrement personnalisable (vitesse, taille de police, mode miroir).
                4. Création & Import de scripts (.txt, .md).
                5. Partage instantané de la vidéo finale.
                
                ---
                
                Appuyez sur Enregistrer pour démarrer votre session !
            """.trimIndent()
        )
    }
}
