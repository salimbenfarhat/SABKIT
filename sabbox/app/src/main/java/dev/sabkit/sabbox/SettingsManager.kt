package dev.sabkit.sabbox

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sabbox_prefs", Context.MODE_PRIVATE)

    var defaultProvider: BrainProvider
        get() {
            val name = prefs.getString("default_provider", BrainProvider.GEMINI.name)
            return try {
                BrainProvider.valueOf(name ?: BrainProvider.GEMINI.name)
            } catch (_: Exception) {
                BrainProvider.GEMINI
            }
        }
        set(value) {
            prefs.edit().putString("default_provider", value.name).apply()
        }

    fun getDefaultModelFor(provider: BrainProvider): String {
        val saved = prefs.getString("default_model_${provider.name}", null)
        return if (saved != null && provider.getModels().contains(saved)) {
            saved
        } else {
            provider.getDefaultModel()
        }
    }

    fun setDefaultModelFor(provider: BrainProvider, model: String) {
        prefs.edit().putString("default_model_${provider.name}", model).apply()
    }

    var isDarkModeEnabled: Boolean
        get() = prefs.getBoolean("dark_mode", true)
        set(value) {
            prefs.edit().putBoolean("dark_mode", value).apply()
        }

    var geminiApiKey: String
        get() {
            val custom = prefs.getString("gemini_api_key", "") ?: ""
            return custom.ifBlank { BuildConfig.GEMINI_API_KEY }
        }
        set(value) {
            prefs.edit().putString("gemini_api_key", value.trim()).apply()
        }

    var groqApiKey: String
        get() {
            val custom = prefs.getString("groq_api_key", "") ?: ""
            return custom.ifBlank { BuildConfig.GROQ_API_KEY }
        }
        set(value) {
            prefs.edit().putString("groq_api_key", value.trim()).apply()
        }
}
