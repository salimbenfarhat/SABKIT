package dev.sabkit.sabprompter.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class RecordingRepository(context: Context) {
    private val prefs = context.getSharedPreferences("sabprompter_recordings", Context.MODE_PRIVATE)

    fun getAllRecordings(): List<RecordingEntry> {
        val jsonString = prefs.getString("recordings_json", null) ?: return emptyList()
        return try {
            val list = mutableListOf<RecordingEntry>()
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    RecordingEntry(
                        id = obj.optString("id"),
                        scriptId = obj.optString("scriptId"),
                        scriptTitle = obj.optString("scriptTitle"),
                        scriptContent = obj.optString("scriptContent"),
                        videoUriString = obj.optString("videoUriString"),
                        durationMs = obj.optLong("durationMs"),
                        recordedAt = obj.optLong("recordedAt")
                    )
                )
            }
            list.sortedByDescending { it.recordedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getRecordingsForScript(scriptId: String): List<RecordingEntry> {
        return getAllRecordings().filter { it.scriptId == scriptId }
    }

    fun saveRecording(recording: RecordingEntry) {
        val currentList = getAllRecordings().toMutableList()
        currentList.add(0, recording)
        saveRecordings(currentList)
    }

    fun deleteRecording(recordingId: String) {
        val currentList = getAllRecordings().filter { it.id != recordingId }
        saveRecordings(currentList)
    }

    private fun saveRecordings(recordings: List<RecordingEntry>) {
        val array = JSONArray()
        for (rec in recordings) {
            val obj = JSONObject().apply {
                put("id", rec.id)
                put("scriptId", rec.scriptId)
                put("scriptTitle", rec.scriptTitle)
                put("scriptContent", rec.scriptContent)
                put("videoUriString", rec.videoUriString)
                put("durationMs", rec.durationMs)
                put("recordedAt", rec.recordedAt)
            }
            array.put(obj)
        }
        prefs.edit().putString("recordings_json", array.toString()).apply()
    }
}
