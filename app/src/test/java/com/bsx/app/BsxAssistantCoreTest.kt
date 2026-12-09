package com.bsx.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BsxAssistantCoreTest {
    @Test fun routes3dAssetRequests() {
        assertEquals(AssistantMode.ASSET_STUDIO, BsxAssistantCore.route("Créer un modèle 3D et ses textures"))
    }

    @Test fun routesPerformanceQuestions() {
        assertEquals(AssistantMode.GAME_ANALYSIS, BsxAssistantCore.route("Analyser les performances et les FPS"))
    }

    @Test fun routesProgrammingRequests() {
        assertEquals(AssistantMode.CODE, BsxAssistantCore.route("Déboguer mon code Kotlin"))
    }

    @Test fun routesIntegrationRequests() {
        assertEquals(AssistantMode.CONNECTORS, BsxAssistantCore.route("Connecter mon compte GitHub"))
    }

    @Test fun emptyRequestsReturnGuidance() {
        val response = BsxAssistantCore.respond("")
        assertEquals(AssistantMode.GENERAL, response.mode)
        assertTrue(response.message.isNotBlank())
    }
}
