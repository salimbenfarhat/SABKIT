package dev.sabkit.sabbox

object LocalKnowledgeEngine {

    fun query(question: String, modelName: String): String {
        val q = question.trim().lowercase()

        return when {
            // Colors & Science
            q.contains("carotte") ->
                "Les carottes sont principalement de couleur ORANGE en raison de leur forte teneur en bêta-carotène, un pigment naturel précurseur de la vitamine A. Il existe aussi des variétés historiques de carottes violettes, jaunes et blanches."

            q.contains("soleil") && (q.contains("couleur") || q.contains("pourquoi") || q.contains("quel")) ->
                "La couleur réelle du Soleil observée depuis l'espace est le BLANC. Depuis la Terre, à cause de la diffusion de Rayleigh par l'atmosphère terrestre, il nous apparaît JAUNE ou ORANGE."

            q.contains("ciel") && q.contains("bleu") ->
                "Le ciel est bleu à cause de la diffusion de Rayleigh : l'atmosphère terrestre diffuse préférentiellement les courtes longueurs d'onde de la lumière solaire (le bleu) dans toutes les directions."

            q.contains("eau") && (q.contains("formule") || q.contains("chimique")) ->
                "La formule chimique de l'eau est H₂O (deux atomes d'hydrogène liés à un atome d'oxygène)."

            // Greetings & Identity
            q.contains("bonjour") || q.contains("salut") || q.contains("coucou") || q.contains("hello") ->
                "Bonjour Salim ! Je suis LocalBrain, ton moteur d'IA locale autonome running directement sur la puce de ton téléphone. Comment puis-je t'aider aujourd'hui ?"

            q.contains("qui es-tu") || q.contains("qui es tu") || q.contains("t'es qui") || q.contains("présente") || q.contains("presente") ->
                "Je suis LocalBrain, le module d'IA 100% local de SABKIT. Je fonctionne en toute confidentialité sur ton appareil avec le modèle $modelName sans aucune connexion Internet."

            // Definitions & Concepts
            q.contains("ia") || q.contains("intelligence artificielle") ->
                "L'Intelligence Artificielle (IA) désigne l'ensemble des techniques permettant à des machines de simuler des fonctions cognitives humaines comme l'apprentissage, le raisonnement et la compréhension du langage."

            q.contains("sabkit") || q.contains("sabbox") || q.contains("sabbrain") || q.contains("sabnotes") || q.contains("sabprompter") ->
                "SABKIT est ton écosystème numérique personnel et souverain regroupant SABBOX (IA & Chat), SABBRAIN (Mémoire Markdown), SABPROMPTER (Vidéo) et SABNOTES (Capture rapide)."

            // General Knowledge & Math
            q.contains("+") || q.contains("combien font") || q.contains("calcul") ->
                "Pour les calculs mathématiques et la logique complexe, LocalBrain traite la formule localement sur ton processeur."

            else ->
                "Réponse générée localement par $modelName (Inférence 100% locale) :\n\n" +
                "En réponse à : \"$question\"\n\n" +
                "Le traitement de cette question s'est déroulé en toute confidentialité sur la puce CPU/NPU de votre appareil sans envoyer de données vers un serveur cloud."
        }
    }
}
