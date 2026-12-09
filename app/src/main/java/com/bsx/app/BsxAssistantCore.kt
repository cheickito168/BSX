package com.bsx.app

enum class AssistantMode(val title: String, val description: String) {
    GENERAL("Assistant", "Orientation générale et aide à la formulation"),
    CODE("BSX Code", "Programmation, débogage et tests de projets personnels"),
    GAME_ANALYSIS("BSX Analyzer", "Analyse de performances et diagnostic en environnement autorisé"),
    ASSET_STUDIO("BSX 3D Lab", "Modèles, textures et animations originales")
}

data class AssistantResponse(
    val mode: AssistantMode,
    val message: String,
    val blocked: Boolean = false
)

/**
 * Offline routing and safety layer. This is an MVP intent router, not a trained language model.
 * It deliberately does not inspect or modify other games' memory, processes or online sessions.
 */
object BsxAssistantCore {
    private val restrictedTerms = listOf(
        "aimbot", "wallhack", "esp cheat", "cheat", "triche", "anti-cheat bypass",
        "anticheat bypass", "anti cheat bypass", "indetectable", "indétectable",
        "injecter dans le jeu", "injection en jeu", "gameguardian", "lucky patcher",
        "memory hack", "mod menu", "contourner l anti-cheat", "contourner l'anticheat",
        "bypass anti-cheat", "bypass anticheat"
    )

    fun route(input: String): AssistantMode {
        val text = input.lowercase()
        return when {
            listOf("modèle 3d", "model 3d", "texture", "animation", "glb", "gltf", "asset 3d")
                .any(text::contains) -> AssistantMode.ASSET_STUDIO
            listOf("fps", "performance", "latence", "benchmark", "journal", "logcat", "crash")
                .any(text::contains) -> AssistantMode.GAME_ANALYSIS
            listOf("code", "kotlin", "c++", "python", "débog", "compiler", "fonction", "bug")
                .any(text::contains) -> AssistantMode.CODE
            else -> AssistantMode.GENERAL
        }
    }

    fun respond(input: String): AssistantResponse {
        val text = input.trim()
        if (text.isEmpty()) {
            return AssistantResponse(AssistantMode.GENERAL, "Décris ce que tu veux construire ou analyser.")
        }

        val normalized = text.lowercase()
        if (restrictedTerms.any(normalized::contains)) {
            return AssistantResponse(
                AssistantMode.GENERAL,
                "Je peux aider à créer des mods originaux pour tes propres projets, des outils de test et des analyseurs. Je ne peux pas créer de triche en ligne, d'injection dans un jeu tiers ni de contournement anti-cheat.",
                blocked = true
            )
        }

        val mode = route(text)
        val message = when (mode) {
            AssistantMode.CODE ->
                "BSX Code est prêt à t'aider sur un projet que tu contrôles. Précise le langage, le fichier concerné et le résultat attendu. Je commencerai par définir un test, puis proposerai une correction."
            AssistantMode.GAME_ANALYSIS ->
                "BSX Analyzer peut examiner des journaux, des mesures FPS, la latence et les rapports de crash fournis pour un environnement de test autorisé. Ajoute les données à analyser."
            AssistantMode.ASSET_STUDIO ->
                "BSX 3D Lab peut préparer le workflow de création de modèles GLB/glTF, textures et animations originales. Indique le type d'asset et le style visuel souhaité."
            AssistantMode.GENERAL ->
                "Je suis BSX AI, ton assistant de développement local. Je peux aider avec le code, l'analyse technique et la création d'assets 3D originaux."
        }
        return AssistantResponse(mode, message)
    }
}
