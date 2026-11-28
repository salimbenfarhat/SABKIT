package dev.sabkit.sabbox

object BrainRouter {
    fun get(provider: BrainProvider): Brain = when (provider) {
        BrainProvider.GEMINI -> GeminiBrain
        BrainProvider.GROQ -> GroqBrain
    }
}
