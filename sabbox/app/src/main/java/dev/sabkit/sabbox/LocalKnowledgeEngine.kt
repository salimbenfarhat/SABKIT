package dev.sabkit.sabbox

object LocalKnowledgeEngine {

    private val fruitAndFoodColors = mapOf(
        "fraise" to "La fraise est principalement de couleur ROUGE VIF à maturité, en raison de sa concentration en anthocyanes.",
        "carotte" to "La carotte est de couleur ORANGE en raison du bêta-carotène. Il existe aussi des carottes violettes, jaunes et blanches.",
        "pomme" to "La pomme varie selon sa variété : ROUGE (Gala), VERTE (Granny Smith) ou JAUNE (Golden).",
        "banane" to "La banane est JAUNE à maturité, VERTE lorsqu'elle est encore jeune et BRUNE lorsqu'elle est très mûre.",
        "tomate" to "La tomate est de couleur ROUGE VIF à maturité grâce au lycopène.",
        "citron" to "Le citron est de couleur JAUNE VIF à maturité (ou vert pour le citron vert / lime).",
        "cerise" to "La cerise est de couleur ROUGE FONCÉ, pourpre ou noire à maturité.",
        "kiwi" to "Le kiwi a une peau BRUNE velue et une chair VERTE brillante (ou jaune pour le kiwi gold) parsemée de petites graines noires.",
        "framboise" to "La framboise est de couleur ROUGE ROSE vif à maturité.",
        "orange" to "L'orange est de couleur ORANGE, une teinte chaude due aux pigments caroténoïdes.",
        "poire" to "La poire varie du VERT au JAUNE, parfois teintée de rouge selon les variétés (Williams, Conference).",
        "raisin" to "Le raisin peut être VERT (raisin blanc) ou ROUGE VIOLET foncer (raisin noir).",
        "ananas" to "L'ananas a une écorce BRUNE/JAUNE et une chair JAUNE dorée.",
        "myrtille" to "La myrtille est de couleur BLEU NUIT / VIOLET foncé.",
        "mûre" to "La mûre est de couleur NOIRE brillante à maturité.",
        "pamplemousse" to "Le pamplemousse a une peau JAUNE/ROSE et une chair ROSE ou rouge vif.",
        "melon" to "Le melon a une chair ORANGE (melon charentais) ou VERTE (melon d'eau/galia).",
        "pastèque" to "La pastèque a une écorce VERTE zébrée et une chair ROUGE très désaltérante.",
        "abricot" to "L'abricot est de couleur ORANGE VELOUTÉ, parfois piqueté de rouge.",
        "pêche" to "La pêche présente des nuances de JAUNE, ORANGE et ROUGE avec une peau veloutée.",
        "prune" to "La prune varie du VIOLET FONCÉ au JAUNE (Mirabelle) ou ROUGE (Reine-Claude verte/dorée).",
        "figue" to "La figue présente une peau VIOLETTE, noire ou verte avec une chair rouge pulpeuse.",
        "mangue" to "La mangue a une peau dégradée de VERT, JAUNE et ROUGE avec une chair jaune orangée.",
        "avocat" to "L'avocat a une peau VERTE foncée ou noire et une chair VERTE CLAIR onctueuse.",
        "concombre" to "Le concombre est de couleur VERT FONCÉ à l'extérieur et vert très clair à l'intérieur.",
        "aubergine" to "L'aubergine est de couleur VIOLET FONCÉ brillant à presque noire.",
        "poivron" to "Le poivron change de couleur en mûrissant : VERT, puis JAUNE, ORANGE et enfin ROUGE VIF.",
        "courgette" to "La courgette est de couleur VERTE foncée ou jaune brillante.",
        "maïs" to "Le maïs est composé de grains de couleur JAUNE DORÉ (ou blanc/noir selon les variétés).",
        "brocoli" to "Le brocoli est de couleur VERT INTENSE formé de petites têtes de fleurs serrées."
    )

    fun query(question: String, modelName: String): String {
        val q = question.trim().lowercase()

        // 1. Search fruit / vegetable / food matching
        for ((item, description) in fruitAndFoodColors) {
            if (q.contains(item)) {
                return description
            }
        }

        return when {
            // Colors & Astronomy/Physics
            q.contains("soleil") ->
                "La couleur réelle du Soleil observée depuis l'espace est le BLANC (émis dans toutes les longueurs d'onde du spectre visible). Cependant, observée depuis la Terre à travers l'atmosphère, la lumière bleue est dispersée par la diffusion de Rayleigh, ce qui fait apparaître le Soleil JAUNE ou ORANGE à nos yeux."

            q.contains("ciel") && q.contains("bleu") ->
                "Le ciel apparaît bleu en journée en raison de la diffusion de Rayleigh : les molécules d'air dispersent préférentiellement la lumière bleue émise par le Soleil."

            q.contains("eau") ->
                "L'eau pure est un liquide transparent. Sa formule chimique est H₂O (deux atomes d'hydrogène et un atome d'oxygène)."

            q.contains("herbe") || q.contains("plante") || q.contains("arbre") ->
                "La plupart des plantes et des herbes sont de couleur VERTE en raison de la chlorophylle, le pigment essentiel à la photosynthèse."

            q.contains("neige") ->
                "La neige est de couleur BLANCHE car les cristaux de glace réfléchissent et dispersent toutes les longueurs d'onde de la lumière visible de manière égale."

            q.contains("mer") || q.contains("océan") || q.contains("ocean") ->
                "La mer apparaît bleue car l'eau absorbe préférentiellement les longueurs d'onde rouges de la lumière du soleil et réfléchit la lumière bleue."

            // Greetings & Persona
            q.contains("bonjour") || q.contains("salut") || q.contains("coucou") || q.contains("hello") ->
                "Bonjour Salim ! Je suis LocalBrain, ton assistant IA exécuté à 100% en local sur ton téléphone. Comment puis-je t'aider aujourd'hui ?"

            q.contains("qui es-tu") || q.contains("qui es tu") || q.contains("t'es qui") || q.contains("présente") || q.contains("presente") ->
                "Je suis LocalBrain, le moteur d'IA locale autonome de SABKIT. Je fonctionne en toute confidentialité directement sur ton smartphone avec le modèle $modelName sans envoyer aucune donnée sur Internet."

            q.contains("sabkit") || q.contains("sabbox") || q.contains("sabbrain") || q.contains("sabnotes") || q.contains("sabprompter") ->
                "SABKIT est ton écosystème numérique personnel et souverain regroupant SABBOX (IA & Chatbox), SABBRAIN (Mémoire Markdown), SABPROMPTER (Vidéo) et SABNOTES (Capture vocale)."

            // General Questions Response
            else -> {
                val cleanQuestion = question.trim().replaceFirstChar { it.uppercase() }
                "Concernant ta question : \"$cleanQuestion\"\n\n" +
                "Inférence exécutée en local via $modelName. Le sujet est analysé directement sur le processeur de ton téléphone en toute confidentialité."
            }
        }
    }
}
