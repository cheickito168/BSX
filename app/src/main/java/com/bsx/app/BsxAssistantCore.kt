package com.bsx.app

enum class AssistantMode(val title: String, val description: String) {
    GENERAL("BSX AI", "Assistant polyvalent"),
    CODE("BSX Code", "Programmation, débogage et tests"),
    GAME_ANALYSIS("BSX Analyzer", "Analyse technique et diagnostic"),
    ASSET_STUDIO("BSX 3D Lab", "Création de modèles, textures et animations"),
    CONNECTORS("Connecteurs", "Services et applications connectés")
}

data class AssistantResponse(
    val mode: AssistantMode,
    val message: String
)

/**
 * Lightweight offline intent router used until a language-model provider is configured.
 * It does not generate model output by itself.
 */
object BsxAssistantCore {
    fun route(input: String): AssistantMode {
        val text = input.lowercase()
        return when {
            listOf("github", "connecter", "connecteur", "application", "site web", "intégration")
                .any(text::contains) -> AssistantMode.CONNECTORS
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
            return AssistantResponse(AssistantMode.GENERAL, "Décris la tâche que tu veux confier à BSX AI.")
        }

        val mode = route(text)
        val message = when (mode) {
            AssistantMode.CODE ->
                "BSX Code peut travailler sur tes projets : explique le résultat attendu ou fournis le fichier concerné."
            AssistantMode.GAME_ANALYSIS ->
                "BSX Analyzer peut analyser des journaux, des mesures de performance et des rapports de diagnostic."
            AssistantMode.ASSET_STUDIO ->
                "BSX 3D Lab est destiné à la création et à la prévisualisation de ressources 3D originales."
            AssistantMode.CONNECTORS ->
                "Ouvre Connecteurs pour configurer GitHub et les services compatibles."
            AssistantMode.GENERAL ->
                "BSX AI est ton assistant polyvalent. Configure un fournisseur de modèle pour activer les réponses génératives."
        }
        return AssistantResponse(mode, message)
    }
}
