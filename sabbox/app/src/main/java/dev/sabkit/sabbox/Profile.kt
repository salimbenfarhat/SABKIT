package dev.sabkit.sabbox

import org.json.JSONObject

data class Profile(
    val id: String,
    val name: String,
    val systemPrompt: String = "",
    val provider: BrainProvider = BrainProvider.GEMINI,
    val model: String = BrainProvider.GEMINI.getDefaultModel()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("systemPrompt", systemPrompt)
        put("provider", provider.name)
        put("model", model)
    }

    companion object {
        fun fromJson(json: JSONObject): Profile {
            val providerEnum = try {
                BrainProvider.valueOf(json.optString("provider", BrainProvider.GEMINI.name))
            } catch (_: Exception) {
                BrainProvider.GEMINI
            }
            return Profile(
                id = json.optString("id", "profile_${System.currentTimeMillis()}"),
                name = json.optString("name", "Nouveau Profil"),
                systemPrompt = json.optString("systemPrompt", ""),
                provider = providerEnum,
                model = json.optString("model", providerEnum.getDefaultModel())
            )
        }

        val DEFAULT_PROFILES = listOf(
            Profile(
                id = "default",
                name = "SABBOX Default",
                systemPrompt = "Tu es SABBOX, l'assistant central souverain du système SABKIT. Tu es concis, précis et serviable.",
                provider = BrainProvider.GEMINI,
                model = "gemini-2.5-flash"
            ),
            Profile(
                id = "dev_android",
                name = "Expert Android",
                systemPrompt = "Tu es un développeur Senior Android expert en Kotlin, Jetpack Compose, Material 3 et architecture propre. Tu réponds de façon claire avec des exemples de code idiomes.",
                provider = BrainProvider.GEMINI,
                model = "gemini-2.5-flash"
            ),
            Profile(
                id = "copywriter",
                name = "Rédacteur Pro",
                systemPrompt = "Tu es un rédacteur professionnel d'élite. Tu rédiges des textes percutants, structurés et sans fautes.",
                provider = BrainProvider.GROQ,
                model = "llama-3.3-70b-versatile"
            ),
            Profile(
                id = "product_manager",
                name = "Directeur Produit",
                systemPrompt = "Tu es un Product Manager d'expérience. Tu aides à cadrer les spécifications, découper les fonctionnalités en User Stories et prioriser l'impact.",
                provider = BrainProvider.GROQ,
                model = "llama-3.3-70b-versatile"
            )
        )
    }
}
