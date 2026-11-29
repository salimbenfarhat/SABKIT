package dev.sabkit.sabbox

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

class ProfileManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sabbox_profiles", Context.MODE_PRIVATE)

    fun getProfiles(): List<Profile> {
        val jsonString = prefs.getString("custom_profiles", null) ?: return Profile.DEFAULT_PROFILES
        return try {
            val array = JSONArray(jsonString)
            val list = mutableListOf<Profile>()
            for (i in 0 until array.length()) {
                list.add(Profile.fromJson(array.getJSONObject(i)))
            }
            if (list.isEmpty()) Profile.DEFAULT_PROFILES else list
        } catch (_: Exception) {
            Profile.DEFAULT_PROFILES
        }
    }

    fun saveProfiles(profiles: List<Profile>) {
        val array = JSONArray()
        profiles.forEach { array.put(it.toJson()) }
        prefs.edit().putString("custom_profiles", array.toString()).apply()
    }

    var activeProfileId: String
        get() = prefs.getString("active_profile_id", Profile.DEFAULT_PROFILES.first().id) ?: Profile.DEFAULT_PROFILES.first().id
        set(value) {
            prefs.edit().putString("active_profile_id", value).apply()
        }

    fun getActiveProfile(): Profile {
        val profiles = getProfiles()
        return profiles.find { it.id == activeProfileId } ?: profiles.firstOrNull() ?: Profile.DEFAULT_PROFILES.first()
    }

    fun addOrUpdateProfile(profile: Profile) {
        val current = getProfiles().toMutableList()
        val index = current.indexOfFirst { it.id == profile.id }
        if (index >= 0) {
            current[index] = profile
        } else {
            current.add(profile)
        }
        saveProfiles(current)
    }

    fun deleteProfile(profileId: String) {
        val current = getProfiles().toMutableList()
        current.removeAll { it.id == profileId && it.id != "default" }
        saveProfiles(current)
        if (activeProfileId == profileId) {
            activeProfileId = Profile.DEFAULT_PROFILES.first().id
        }
    }
}
