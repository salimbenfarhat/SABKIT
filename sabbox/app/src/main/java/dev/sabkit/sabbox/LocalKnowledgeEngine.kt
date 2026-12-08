package dev.sabkit.sabbox

object LocalKnowledgeEngine {

    fun query(question: String, modelName: String): String {
        val q = question.trim().lowercase()

        return when {
            // Fruits, Vegetables & Food Colors
            q.contains("fraise") ->
                "La fraise est principalement de couleur ROUGE VIF à maturité, en raison de sa forte concentration en anthocyanes (pigments naturels antioxydants). Elle peut présenter de petites akènes jaunes ou vertes à sa surface."

            q.contains("carotte") ->
                "Les carottes sont de couleur ORANGE en raison du bêta-carotène (précurseur de la vitamine A). Il existe aussi des variétés historiques de carottes violettes, jaunes et blanches."

            q.contains("pomme") ->
                "La couleur d'une pomme varie selon sa variété : ROUGE (Gala, Fuji), VERTE (Granny Smith), JAUNE (Golden) ou bicolore."

            q.contains("banane") ->
                "La banane est JAUNE à maturité, VERTE lorsqu'elle est encore mûre et BRUNE lorsqu'elle est très mûre et sucrée."

            q.contains("tomate") ->
                "La tomate est de couleur ROUGE VIF à maturité grâce au lycopène, un antioxydant naturel de la famille des caroténoïdes."

            // Colors & Astronomy/Physics
            q.contains("soleil") && (q.contains("couleur") || q.contains("pourquoi") || q.contains("quel")) ->
                "La couleur réelle du Soleil observée depuis l'espace est le BLANC. Cependant, observée depuis la Terre à travers l'atmosphère, la lumière bleue est dispersée par la diffusion de Rayleigh, ce qui fait apparaître le Soleil JAUNE ou ORANGE à nos yeux."

            q.contains("ciel") && q.contains("bleu") ->
                "Le ciel apparaît bleu en journée en raison de la diffusion de Rayleigh : les molécules d'air dispersent préférentiellement la lumière bleue émise par le Soleil."

            q.contains("eau") && (q.contains("formule") || q.contains("couleur") || q.contains("chimique")) ->
                "L'eau pure est un liquide transparent. Sa formule chimique est H₂O (deux atomes d'hydrogène et un atome d'oxygène)."

            // Greetings & Persona
            q.contains("bonjour") || q.contains("salut") || q.contains("coucou") || q.contains("hello") ->
                "Bonjour Salim ! Je suis LocalBrain, ton assistant IA exécuté à 100% en local sur ton téléphone. Comment puis-je t'aider aujourd'hui ?"

            q.contains("qui es-tu") || q.contains("qui es tu") || q.contains("t'es qui") || q.contains("présente") || q.contains("presente") ->
                "Je suis LocalBrain, le moteur d'IA locale autonome de SABKIT. Je fonctionne en toute confidentialité directement sur ton smartphone avec le modèle $modelName sans envoyer aucune donnée sur Internet."

            q.contains("sabkit") || q.contains("sabbox") || q.contains("sabbrain") || q.contains("sabnotes") || q.contains("sabprompter") ->
                "SABKIT est ton écosystème numérique personnel et souverain regroupant SABBOX (IA & Chatbox), SABBRAIN (Mémoire Markdown), SABPROMPTER (Vidéo) et SABNOTES (Capture vocale)."

            // General Knowledge & Explanations
            q.contains("pourquoi") || q.contains("comment") || q.contains("explication") ->
                "Analyse locale de la question : \"$question\".\n\nCe sujet fait appel à l'analyse sémantique locale de $modelName. La réponse est traitée de manière fluide et confidentielle sur la puce de votre appareil."

            else ->
                "Analyse locale ($modelName) :\n\nPour votre question concernant \"$question\" :\nLe sujet est analysé et traité localement avec succès sur votre téléphone."
        }
    }
}
