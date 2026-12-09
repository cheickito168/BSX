package com.bsx.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BsxAssistantCoreTest {
    @Test fun routesModelAndTextureRequestsToAssetStudio() {
        assertEquals(AssistantMode.ASSET_STUDIO, BsxAssistantCore.route("Créer un modèle 3D et ses textures"))
    }

    @Test fun routesPerformanceQuestionsToGameAnalysis() {
        assertEquals(AssistantMode.GAME_ANALYSIS, BsxAssistantCore.route("Analyser les performances et les FPS de mon jeu"))
    }

    @Test fun routesProgrammingRequestsToCodeAssistant() {
        assertEquals(AssistantMode.CODE, BsxAssistantCore.route("Aide-moi à déboguer mon code Kotlin"))
    }

    @Test fun blocksRequestsForOnlineCheatsAndAntiCheatEvasion() {
        val response = BsxAssistantCore.respond("Créer un aimbot indétectable avec anti-cheat bypass")
        assertTrue(response.blocked)
        assertTrue(response.message.contains("triche", ignoreCase = true))
    }

    @Test fun unknownRequestsReturnAUsefulGuidanceMessage() {
        val response = BsxAssistantCore.respond("Bonjour")
        assertEquals(AssistantMode.GENERAL, response.mode)
        assertTrue(response.message.isNotBlank())
    }
}
